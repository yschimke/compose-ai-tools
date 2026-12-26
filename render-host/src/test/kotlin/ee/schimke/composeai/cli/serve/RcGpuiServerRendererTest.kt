package ee.schimke.composeai.cli.serve

import com.sun.net.httpserver.HttpServer
import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.testSuite
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.InetSocketAddress
import java.nio.file.Path
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.createTempDirectory
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * [RcGpuiServerRenderer] against a stand-in `rc-gpui-render`: a Python script speaking the same
 * one-shot flags and worker frames, so host gating, platform asset selection, binary resolution,
 * the pooled path, the one-shot fallback and the release download are tested on any CI host.
 */
val RcGpuiServerRendererTest by
  testSuite(compartment = { TestCompartment.Sequential }) {
    testFixture {
      object {
        val temp: Path = createTempDirectory()
        val saved = mutableMapOf<String, String?>()

        init {
          setProperty("os.name", "Linux")
          setProperty("os.arch", "amd64")
          setProperty(
            RcGpuiServerRenderer.SYS_PROP_CACHE_DIR,
            File(temp.toFile(), "cache").absolutePath,
          )
          setProperty(RcGpuiServerRenderer.SYS_PROP_DOWNLOAD, "off")
          setProperty(RcGpuiServerRenderer.SYS_PROP_BINARY, null)
          RcGpuiServerRenderer.resetForTests()
        }

        fun setProperty(key: String, value: String?) {
          if (key !in saved) saved[key] = System.getProperty(key)
          if (value == null) System.clearProperty(key) else System.setProperty(key, value)
        }

        fun fakeBinary(): File =
          File(temp.toFile(), "rc-gpui-render").apply {
            if (!isFile) {
              writeText(FAKE_RC_GPUI_RENDER)
              setExecutable(true)
            }
          }

        fun assetZip(asset: String, binary: ByteArray): ByteArray {
          val out = ByteArrayOutputStream()
          ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("$asset/bin/rc-gpui-render"))
            zip.write(binary)
            zip.closeEntry()
          }
          return out.toByteArray()
        }

        fun sha256(bytes: ByteArray): String =
          MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

        fun withRelease(
          asset: String,
          zip: ByteArray,
          checksum: String,
          block: (String) -> Unit,
        ) {
          val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
          val path = "/v9.9.9/$asset.zip"
          server.createContext("/") { exchange ->
            val body =
              when (exchange.requestURI.path) {
                path -> zip
                "$path.sha256" -> "$checksum  $asset.zip\n".toByteArray()
                else -> null
              }
            if (body == null) {
              exchange.sendResponseHeaders(404, -1)
            } else {
              exchange.sendResponseHeaders(200, body.size.toLong())
              exchange.responseBody.use { it.write(body) }
            }
            exchange.close()
          }
          server.start()
          try {
            block("http://127.0.0.1:${server.address.port}")
          } finally {
            server.stop(0)
          }
        }
      }
    }
      .closeWith {
        RcGpuiServerRenderer.resetForTests()
        for ((key, value) in saved) {
          if (value == null) System.clearProperty(key) else System.setProperty(key, value)
        }

        temp.toFile().deleteRecursively()
      }
      .asContextForEach {
        test("selects platform asset for Linux x86_64, Linux arm64 and macOS arm64") {
          setProperty("os.name", "Linux")
          setProperty("os.arch", "amd64")
          assertEquals("rc-gpui-render-linux-x86_64", RcGpuiServerRenderer.assetName())

          setProperty("os.name", "Linux")
          setProperty("os.arch", "aarch64")
          assertEquals("rc-gpui-render-linux-arm64", RcGpuiServerRenderer.assetName())

          setProperty("os.name", "Mac OS X")
          setProperty("os.arch", "aarch64")
          assertEquals("rc-gpui-render-macos-arm64", RcGpuiServerRenderer.assetName())

          setProperty("os.name", "Windows 11")
          setProperty("os.arch", "amd64")
          assertNull(RcGpuiServerRenderer.assetName())
          assertFalse(RcGpuiServerRenderer.isSupportedHost())
        }

        test("unsupported hosts are declined cleanly") {
          setProperty("os.name", "Windows 11")
          setProperty("os.arch", "amd64")
          setProperty(RcGpuiServerRenderer.SYS_PROP_BINARY, fakeBinary().absolutePath)
          assertFalse(RcGpuiServerRenderer.isAvailable())
          val result = RcGpuiServerRenderer.render(DOC, SPEC)
          assertIs<RcJvmServerRenderer.RenderResult.Unavailable>(result)
          assertTrue(result.reason.contains("rust-gpui"), result.reason)
        }

        test("a named binary renders through the pooled worker") {
          setProperty(RcGpuiServerRenderer.SYS_PROP_BINARY, fakeBinary().absolutePath)
          assertTrue(RcGpuiServerRenderer.isAvailable())
          val result =
            RcGpuiServerRenderer.render(
              DOC,
              SPEC,
              theme = RcJvmServerRenderer.RenderTheme.DARK,
            )
          assertIs<RcJvmServerRenderer.RenderResult.Ok>(result)
          assertEquals("worker 64x32 dark doc=${DOC.size}", String(result.bytes))
        }

        test("scaled text takes the one-shot path") {
          setProperty(RcGpuiServerRenderer.SYS_PROP_BINARY, fakeBinary().absolutePath)
          val result = RcGpuiServerRenderer.render(DOC, SPEC.copy(fontScale = 1.5f))
          assertIs<RcJvmServerRenderer.RenderResult.Ok>(result)
          assertEquals("oneshot 64x32 light fontScale=1.5", String(result.bytes))
        }

        test("a missing named binary is unavailable rather than silently replaced") {
          setProperty(
            RcGpuiServerRenderer.SYS_PROP_BINARY,
            File(temp.toFile(), "nope").absolutePath,
          )
          setProperty(RcGpuiServerRenderer.SYS_PROP_DOWNLOAD, null)
          assertFalse(RcGpuiServerRenderer.isAvailable())
          assertIs<RcJvmServerRenderer.RenderResult.Unavailable>(
            RcGpuiServerRenderer.render(DOC, SPEC),
          )
        }

        test("the release asset is downloaded, verified and cached") {
          val asset = RcGpuiServerRenderer.assetName()!!
          val zip = assetZip(asset, fakeBinary().readBytes())
          withRelease(asset, zip, sha256(zip)) { base ->
            setProperty(RcGpuiServerRenderer.SYS_PROP_DOWNLOAD, null)
            setProperty(RcGpuiServerRenderer.SYS_PROP_VERSION, "9.9.9")
            setProperty(RcGpuiServerRenderer.SYS_PROP_RELEASE_BASE_URL, base)
            assertTrue(
              RcGpuiServerRenderer.isAvailable(),
              "a downloadable asset counts as available",
            )
            val result = RcGpuiServerRenderer.render(DOC, SPEC)
            assertIs<RcJvmServerRenderer.RenderResult.Ok>(result)
            val cached = File(temp.toFile(), "cache/9.9.9/$asset/bin/rc-gpui-render")
            assertTrue(cached.canExecute(), "unpacked into the versioned cache")
            assertContentEquals(fakeBinary().readBytes(), cached.readBytes())
          }
        }

        test("a checksum mismatch is refused and remembered") {
          val asset = RcGpuiServerRenderer.assetName()!!
          val zip = assetZip(asset, fakeBinary().readBytes())
          withRelease(asset, zip, "0".repeat(64)) { base ->
            setProperty(RcGpuiServerRenderer.SYS_PROP_DOWNLOAD, null)
            setProperty(RcGpuiServerRenderer.SYS_PROP_VERSION, "9.9.9")
            setProperty(RcGpuiServerRenderer.SYS_PROP_RELEASE_BASE_URL, base)
            val result = RcGpuiServerRenderer.render(DOC, SPEC)
            assertIs<RcJvmServerRenderer.RenderResult.Unavailable>(result)
            assertTrue(result.reason.contains("checksum mismatch"), result.reason)
            assertFalse(
              RcGpuiServerRenderer.isAvailable(),
              "a failed download is not retried per call",
            )
          }
        }

        test("forwards explicit Linux Vulkan ICD env vars and falls back to Lavapipe when unset") {
          assertEquals(
            mapOf("VK_ICD_FILENAMES" to "/custom/icd.json"),
            RcGpuiServerRenderer.extraProcessEnv(
              osName = "Linux",
              envLookup = { if (it == "VK_ICD_FILENAMES") "/custom/icd.json" else null },
              icdExists = { true },
            ),
          )
          assertEquals(
            mapOf(
              "VK_DRIVER_FILES" to "/custom/drivers.json",
              "VK_ICD_FILENAMES" to "/custom/icd.json",
            ),
            RcGpuiServerRenderer.extraProcessEnv(
              osName = "Linux",
              envLookup = {
                when (it) {
                  "VK_DRIVER_FILES" -> "/custom/drivers.json"
                  "VK_ICD_FILENAMES" -> "/custom/icd.json"
                  else -> null
                }
              },
              icdExists = { true },
            ),
          )
          assertEquals(
            mapOf("VK_ICD_FILENAMES" to "/usr/share/vulkan/icd.d/lvp_icd.json"),
            RcGpuiServerRenderer.extraProcessEnv(
              osName = "Linux",
              envLookup = { null },
              icdExists = { it == "/usr/share/vulkan/icd.d/lvp_icd.json" },
            ),
          )
          assertEquals(
            emptyMap(),
            RcGpuiServerRenderer.extraProcessEnv(
              osName = "Mac OS X",
              envLookup = { "/custom/icd.json" },
              icdExists = { true },
            ),
          )
        }
      }
  }

private val DOC = "a remote compose document".toByteArray()

private val SPEC = RcJvmRenderSpec(widthPx = 64, heightPx = 32, density = 2f)

private val FAKE_RC_GPUI_RENDER =
  """
  #!/usr/bin/env python3
  import struct, sys
  if sys.argv[1:] == ["--worker"]:
      out, inp = sys.stdout.buffer, sys.stdin.buffer
      out.write(struct.pack(">ii", 0x52435731, 2)); out.flush()
      while True:
          head = inp.read(4)
          if len(head) < 4: sys.exit(0)
          rid, w, h, _density, _fmt, theme, seeds_len = struct.unpack(">iiiiiii", inp.read(28))
          inp.read(seeds_len)
          (doc_len,) = struct.unpack(">i", inp.read(4))
          inp.read(doc_len)
          body = ("worker %dx%d %s doc=%d" % (w, h, "dark" if theme == 1 else "light", doc_len)).encode()
          out.write(struct.pack(">iiii", 0x52435231, rid, 0, len(body)) + body); out.flush()
  args = dict(zip(sys.argv[1::2], sys.argv[2::2]))
  with open(args["--output"], "w") as f:
      f.write("oneshot %sx%s %s fontScale=%s" % (args["--width"], args["--height"], args["--theme"], args["--fontScale"]))
  """
    .trimIndent()
