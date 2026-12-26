package ee.schimke.composeai.render.session.subprocess

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.daemon.client.DaemonClientFactory
import ee.schimke.composeai.daemon.protocol.DaemonLaunchDescriptor
import ee.schimke.composeai.render.session.RenderSessionConfig
import ee.schimke.composeai.render.session.RenderSessionException
import java.io.File
import kotlinx.serialization.json.Json
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem

/**
 * `SubprocessRenderSessions.open` must reject a descriptor `schemaVersion` it doesn't understand
 * before using its fields: the reader ignores unknown keys, so a newer descriptor would otherwise
 * launch silently on defaults.
 *
 * The descriptors are deliberately off the writer's version; `check-daemon-launch-schema.py`
 * excludes test sources for this reason.
 */
val DescriptorSchemaVersionTest by testSuite {
  testFixture {
    object {
      val json = Json { encodeDefaults = true }
      val fileSystem = FakeFileSystem()

      /** Never reached by a refused descriptor; reaching it is how the accept case is proven. */
      val spawnMarker = "spawn reached"

      val factory = DaemonClientFactory { _, _ -> throw IllegalStateException(spawnMarker) }

      fun openWithSchemaVersion(schemaVersion: Int): RenderSessionException {
        val path = "/workspace/module/build/compose-previews/daemon-launch.json"
        fileSystem.createDirectories(path.toPath().parent!!)
        fileSystem.write(path.toPath()) { writeUtf8(descriptor(schemaVersion)) }

        return runCatching {
          SubprocessRenderSessions.open(
            config = RenderSessionConfig(descriptorPath = File(path)),
            factory = factory,
            fileSystem = fileSystem,
          )
        }
          .exceptionOrNull() as? RenderSessionException
          ?: error("expected a RenderSessionException from open(schemaVersion=$schemaVersion)")
      }

      fun descriptor(schemaVersion: Int): String =
        json.encodeToString(
          DaemonLaunchDescriptor.serializer(),
          DaemonLaunchDescriptor.Builder(
              schemaVersion = schemaVersion,
              modulePath = ":module",
              variant = "desktop",
              enabled = true,
              mainClass = "ee.schimke.composeai.daemon.DaemonMain",
              classpath = listOf("/lib/daemon.jar"),
              jvmArgs = listOf("-Xmx512m"),
              systemProperties =
                mapOf("composeai.daemon.userClassDirs" to "/workspace/module/classes"),
              workingDirectory = "/workspace/module",
              manifestPath = "/workspace/module/build/compose-previews/previews.json",
            )
            .build(),
        )
    }
  }
    .asContextForEach {
      test("a newer descriptor is refused, naming the remedy the caller can act on") {
        val e = openWithSchemaVersion(99)

        assertThat(e).hasMessageThat().contains("schemaVersion=99")
        assertThat(e).hasMessageThat().contains("speaks version 2")
        assertThat(e).hasMessageThat().contains("newer compose-preview plugin")
        assertThat(e).hasMessageThat().contains("Upgrade the consumer")
        // The gate fires before the spawn, so no daemon JVM is forked against an unreadable
        // contract.
        assertThat(e).hasMessageThat().doesNotContain(spawnMarker)
      }

      test("an older descriptor is refused, and its remedy is to regenerate it") {
        val e = openWithSchemaVersion(1)

        assertThat(e).hasMessageThat().contains("schemaVersion=1")
        assertThat(e).hasMessageThat().contains("older compose-preview plugin")
        assertThat(e).hasMessageThat().contains("composePreviewDaemonStart")
        assertThat(e).hasMessageThat().doesNotContain(spawnMarker)
      }

      test("a matching descriptor passes the gate and reaches the spawn") {
        // The injected factory always throws, so `open` cannot return a session here. What the test
        // asserts is *which* failure it gets: the spawn's, not the gate's.
        val e = openWithSchemaVersion(2)

        assertThat(e).hasMessageThat().contains("Failed to spawn daemon subprocess")
        assertThat(e).hasMessageThat().contains(spawnMarker)
        assertThat(e).hasMessageThat().doesNotContain("schemaVersion")
      }
    }
}
