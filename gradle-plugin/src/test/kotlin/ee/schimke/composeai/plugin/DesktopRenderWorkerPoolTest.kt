package ee.schimke.composeai.plugin

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import java.io.File
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * [DesktopRenderWorkerPool] against [DesktopRenderWorkerPoolStub], which speaks the real frames
 * without Compose or Skiko. Key distinction: `Failed` means the renderer can't draw that capture
 * (don't fork a retry), `Unusable` means the pool couldn't serve (forking is correct).
 */
val DesktopRenderWorkerPoolTest by testSuite {
  testFixture {
    object {
      val tempFolder = TempFolder()

      fun assertOk(result: DesktopRenderWorkerPool.WorkerResult) {
        assertTrue(result is DesktopRenderWorkerPool.WorkerResult.Ok, "expected Ok, got $result")
      }

      fun assertUnusable(
        result: DesktopRenderWorkerPool.WorkerResult,
      ): DesktopRenderWorkerPool.WorkerResult.Unusable {
        assertTrue(
          result is DesktopRenderWorkerPool.WorkerResult.Unusable,
          "expected Unusable, got $result",
        )
        return result as DesktopRenderWorkerPool.WorkerResult.Unusable
      }

      fun argsFor(target: File) = listOf("ignored.ClassKt", target.absolutePath)

      fun pool(
        mode: String = "ok",
        maxRendersPerWorker: Int = 100,
        workerMainClass: String = STUB_MAIN_CLASS,
        workingDir: File = tempFolder.root,
        stderrSink: (String) -> Unit = {},
      ) =
        DesktopRenderWorkerPool(
          classpath = System.getProperty("java.class.path").split(File.pathSeparator).map(::File),
          javaExecutable =
            File(System.getProperty("java.home"), "bin/java").let {
              if (it.canExecute()) it.absolutePath else "java"
            },
          jvmArgs = listOf("-Dstub.mode=$mode"),
          maxWorkers = 1,
          maxRendersPerWorker = maxRendersPerWorker,
          workingDir = workingDir,
          stderrSink = stderrSink,
          workerMainClass = workerMainClass,
        )
    }
  }
    .closeWith {
      tempFolder.close()
    }
    .asContextForEach {
      test("a warm worker serves successive captures and carries the request") {
        pool().use { pool ->
          val first = tempFolder.newFile("first.txt")
          val second = tempFolder.newFile("second.txt")

          assertOk(pool.render(argsFor(first), null))
          assertOk(pool.render(argsFor(second), null))

          // `#2` is the point of the pool: the second capture was drawn by the same process, so it
          // paid no JVM boot. A fresh worker would report `#1` again.
          assertEquals("2::#1", first.readText())
          assertEquals("2::#2", second.readText())
          assertEquals(2, pool.servedWarm.get())
        }
      }

      test("the override seed rides the request rather than the worker environment") {
        pool().use { pool ->
          val seeded = tempFolder.newFile("seeded.txt")
          val plain = tempFolder.newFile("plain.txt")
          pool.render(argsFor(seeded), """{"name":"v"}""")
          pool.render(argsFor(plain), null)

          // Same worker, different seeds — the per-capture seed must not stick to the process, or a
          // preview would render with the variant knobs of whatever ran before it.
          assertTrue(seeded.readText().contains("""{"name":"v"}"""), seeded.readText())
          assertEquals("2::#2", plain.readText())
        }
      }

      test("the parameter knobs ride the request rather than the worker environment") {
        pool().use { pool ->
          val knobbed = tempFolder.newFile("knobbed.txt")
          val plain = tempFolder.newFile("plain.txt")
          val payload = """[{"name":"title","index":0,"type":"STRING","default":"hi"}]"""
          pool.render(argsFor(knobbed), null, payload)
          pool.render(argsFor(plain), null)

          // Same worker, different previews. A knob list left in the process would declare one
          // preview's controls into the NEXT capture's overrides sidecar and bind its seeds to
          // parameters of a different function — the same hazard the override seed above has.
          assertTrue(knobbed.readText().contains(payload), knobbed.readText())
          assertEquals("2::#2", plain.readText())
        }
      }

      test("workers start in the task project directory") {
        // `javaexec` defaulted its working directory to the task's project, so a preview reading a
        // relative path resolved it there. A worker inheriting the Gradle daemon's directory
        // instead
        // would resolve the same path somewhere else — a difference between the warm and forked
        // lanes.
        val projectDir = tempFolder.newFolder("subproject")
        pool(workingDir = projectDir).use { pool ->
          val marker = File(projectDir, "cwd.txt")
          // A *relative* output path: it can only land in `projectDir` if the worker started there.
          assertOk(pool.render(listOf("ignored.ClassKt", "cwd.txt"), null))
          assertTrue(marker.isFile, "worker did not run in the task project directory")
        }
      }

      test("renderer diagnostics from a successful capture reach the sink") {
        // Most renderer diagnostics ride a *successful* request — the renderer handles the problem
        // and
        // returns normally — so a pool that kept stderr only for its own failure messages would
        // drop
        // exactly the output the forked lane used to surface.
        val seen = java.util.Collections.synchronizedList(mutableListOf<String>())
        pool(mode = "chatty", stderrSink = { seen.add(it) }).use { pool ->
          assertOk(pool.render(argsFor(tempFolder.newFile("x.txt")), null))
          val deadline = System.currentTimeMillis() + 10_000
          while (
            seen.none { it.contains("stub diagnostic") } && System.currentTimeMillis() < deadline
          ) {
            Thread.sleep(20)
          }
          assertTrue(
            seen.any { it.contains("stub diagnostic") },
            "renderer stderr never reached the sink: $seen",
          )
        }
      }

      test("a capture the renderer rejects is failed not unusable") {
        pool(mode = "failed").use { pool ->
          val result = pool.render(argsFor(tempFolder.newFile("x.txt")), null)
          assertTrue(
            result is DesktopRenderWorkerPool.WorkerResult.Failed,
            "expected Failed, got $result",
          )
          val failed = result as DesktopRenderWorkerPool.WorkerResult.Failed
          assertTrue(failed.reason.contains("stub refused"), failed.reason)
        }
      }

      test("a worker that dies mid capture is unusable so the caller forks") {
        pool(mode = "crash").use { pool ->
          assertUnusable(pool.render(argsFor(tempFolder.newFile("x.txt")), null))
        }
      }

      test("a renderer speaking another protocol version is refused") {
        pool(mode = "badVersion").use { pool ->
          val result = pool.render(argsFor(tempFolder.newFile("x.txt")), null)
          val unusable = assertUnusable(result)
          assertTrue(unusable.reason.contains("protocol"), unusable.reason)
        }
      }

      test("a worker is retired after its capture budget") {
        pool(maxRendersPerWorker = 1).use { pool ->
          val first = tempFolder.newFile("a.txt")
          val second = tempFolder.newFile("b.txt")
          pool.render(argsFor(first), null)
          pool.render(argsFor(second), null)
          // Both `#1`: the budget of one retired the first worker, bounding any native leak.
          assertEquals("2::#1", first.readText())
          assertEquals("2::#1", second.readText())
        }
      }

      test("closing the pool releases a worker that is mid capture") {
        // A checked-out worker is absent from the idle set, so a shutdown that drains only `idle`
        // leaves its JVM alive and its caller blocked on a pipe read forever — and stopping the
        // watchdog removes the scheduled kill that was the only other way out.
        val pool = pool(mode = "hang")
        val outcome = ArrayBlockingQueue<DesktopRenderWorkerPool.WorkerResult>(1)
        val thread = Thread { outcome.add(pool.render(argsFor(tempFolder.newFile("x.txt")), null)) }
        thread.start()
        Thread.sleep(2_000)

        pool.close()

        val result =
          outcome.poll(60, TimeUnit.SECONDS)
            ?: error("closing the pool left a mid-capture caller blocked — it never returned")
        assertUnusable(result)
        thread.join(10_000)
        assertTrue(!thread.isAlive, "render thread did not finish after shutdown")
      }

      test("repeated start failures disable the pool so the cost is paid once") {
        pool(workerMainClass = "ee.schimke.composeai.plugin.NoSuchWorkerMain").use { pool ->
          val reasons =
            (1..DesktopRenderWorkerPool.MAX_START_FAILURES + 1).map {
              assertUnusable(pool.render(argsFor(tempFolder.newFile("x$it.txt")), null)).reason
            }
          // Every attempt is unusable, so every capture still gets rendered by a fork; once the
          // pool
          // has given up it says so rather than spawning a doomed JVM per capture.
          assertTrue(reasons.last().contains("disabled after"), reasons.last())
        }
      }
    }
}

private const val STUB_MAIN_CLASS = "ee.schimke.composeai.plugin.DesktopRenderWorkerPoolStub"
