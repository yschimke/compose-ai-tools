@file:OptIn(org.jetbrains.kotlin.buildtools.api.ExperimentalBuildToolsApi::class)

package ee.schimke.composeai.daemon.bta

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import ee.schimke.composeai.testsupport.skipUnless
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.jar.JarEntry
import java.util.jar.JarOutputStream
import javax.tools.ToolProvider
import kotlin.io.path.writeText
import kotlin.test.assertTrue
import org.jetbrains.kotlin.buildtools.api.arguments.CompilerPlugin

/**
 * Android variants reduced to their one distinctive compiler input. AGP turns resources, manifest,
 * AIDL, BuildConfig and R into ordinary jars before `compileKotlin*`, so the question is whether
 * BTA (with the Compose plugin) compiles Kotlin referencing a synthetic R class from a jar on its
 * classpath. If so, Android needs only classpath assembly; source-generating tooling (KSP, KAPT)
 * still falls back to `gradle --continuous`.
 *
 * The R.jar is built with `ToolProvider.getSystemJavaCompiler()`; the test skips on a JRE without
 * javac.
 */
val BtaCompilerAndroidRJarTest by testSuite {
  testFixture {
    object {
      val tmp = TempFolder()

      /** Compiles a one-field `fixture.R` via javac and bundles the result into a single jar. */
      fun buildSyntheticRJar(workDir: Path, javac: javax.tools.JavaCompiler): Path {
        val javaDir = workDir.resolve("java/fixture").also { it.toFile().mkdirs() }
        val javaSrc = javaDir.resolve("R.java")
        javaSrc.writeText(
          """
          package fixture;
          public final class R {
            public static final class string {
              public static final int app_name = 0x7f100000;
            }
          }
          """
            .trimIndent(),
        )

        val classesDir = workDir.resolve("classes").also { it.toFile().mkdirs() }
        val rc = javac.run(null, null, null, "-d", classesDir.toString(), javaSrc.toString())
        check(rc == 0) { "javac exit=$rc compiling synthetic R.java" }

        val jar = workDir.resolve("R.jar")
        JarOutputStream(jar.toFile().outputStream()).use { jos ->
          classesDir
            .toFile()
            .walkTopDown()
            .filter { it.isFile && it.extension == "class" }
            .forEach { f ->
              val entryName =
                f.toRelativeString(classesDir.toFile()).replace(File.separatorChar, '/')
              jos.putNextEntry(JarEntry(entryName))
              jos.write(f.readBytes())
              jos.closeEntry()
            }
        }
        return jar
      }

      fun splitRuntimeClasspath(): ClasspathSplit {
        val raw =
          System.getProperty("composeai.bta.testRuntimeClasspath")
            ?: error("rerun via `./gradlew :daemon:bta-host:test`")
        val runtimeClasspath = raw.split(File.pathSeparator).map { Path.of(it) }
        val implPrefixes = listOf("kotlin-", "kotlinx-", "annotations-", "jna-", "trove4j-")
        val implClasspath = runtimeClasspath.filter { jar ->
          implPrefixes.any { jar.fileName.toString().startsWith(it) }
        }
        val composePluginJar = runtimeClasspath.first {
          it.fileName.toString().startsWith("kotlin-compose-compiler-plugin-embeddable")
        }
        val userOnlyExclusions =
          setOf(composePluginJar) +
            implClasspath
              .filter { jar ->
                val n = jar.fileName.toString()
                n.startsWith("kotlin-build-tools-") ||
                  n.startsWith("kotlin-compiler-") ||
                  n.startsWith("kotlin-daemon-")
              }
              .toSet()
        val compileClasspath = runtimeClasspath - userOnlyExclusions
        return ClasspathSplit(implClasspath, composePluginJar, compileClasspath)
      }

      fun indexOf(haystack: ByteArray, needle: ByteArray): Int {
        if (needle.isEmpty()) return 0
        outer@ for (i in 0..haystack.size - needle.size) {
          for (j in needle.indices) {
            if (haystack[i + j] != needle[j]) continue@outer
          }
          return i
        }
        return -1
      }
    }
  }
    .closeWith {
      tmp.close()
    }
    .asContextForEach {
      test("BTA compiles a @Composable that references a synthetic Android R class") {
        val javac = ToolProvider.getSystemJavaCompiler()
        skipUnless(javac != null) {
          "No javac on this JRE — synthetic R.jar can't be built. Re-run under a JDK."
        }

        val (implClasspath, composePluginJar, baseCompileClasspath) = splitRuntimeClasspath()

        // Synthesize a minimal `fixture.R` with a single nested `string` table — same shape AGP
        // emits, just trimmed to one field. The compile classpath gets the jar appended; the
        // Compose plugin sees it as any other dependency.
        val rJar = buildSyntheticRJar(tmp.newFolder("rjar").toPath(), javac)
        // `listOf`: `Path` is itself `Iterable<Path>`, so `+ rJar` would append its name components
        // instead of the jar.
        val compileClasspath = baseCompileClasspath + listOf(rJar)

        val src = tmp.newFolder("src").toPath()
        val source = src.resolve("Hi.kt")
        source.writeText(
          """
          package fixture
          import androidx.compose.runtime.Composable
          @Composable
          fun Hi(): Int = R.string.app_name
          """
            .trimIndent(),
        )

        val compiler = BtaCompiler(implClasspath = implClasspath)
        val out = tmp.newFolder("out").toPath()
        val produced =
          compiler.compile(
            sources = listOf(source),
            compileClasspath = compileClasspath,
            outputDir = out,
            compilerPlugins =
              listOf(
                CompilerPlugin(
                  "androidx.compose.compiler.plugins.kotlin",
                  listOf(composePluginJar),
                  emptyList(),
                  emptySet(),
                ),
              ),
          )

        val hiClass = produced.firstOrNull { it.fileName.toString() == "HiKt.class" }
        assertTrue(
          hiClass != null,
          "BTA compile produced no HiKt.class — Android-style R-jar classpath wiring failed. " +
            "produced=$produced",
        )

        // Sanity: the Compose plugin still ran (compose-aware compile against an Android-style
        // synthetic R). Same byte-search shape as the structural test.
        val bytes = Files.readAllBytes(hiClass!!)
        val composeDescriptor =
          "(Landroidx/compose/runtime/Composer;I)I".toByteArray(Charsets.US_ASCII)
        assertTrue(
          indexOf(bytes, composeDescriptor) >= 0,
          "Hi bytecode missing the Compose-transformed `Composer + int` trailing args — Compose " +
            "plugin didn't run against the R-jar classpath",
        )

        // Kotlin inlines `public static final int` R values (as against AGP's R.jar), so check for
        // the
        // inlined constant rather than a `fixture/R$string` reference.
        val expectedValue = 0x7f100000
        val expectedBytes =
          byteArrayOf(
            (expectedValue ushr 24).toByte(),
            ((expectedValue ushr 16) and 0xff).toByte(),
            ((expectedValue ushr 8) and 0xff).toByte(),
            (expectedValue and 0xff).toByte(),
          )
        assertTrue(
          indexOf(bytes, expectedBytes) >= 0,
          "Hi bytecode missing the inlined R.string.app_name value (0x7f100000) — the synthetic " +
            "R.jar wasn't resolved or Kotlin failed to inline the constant",
        )
      }
    }
}

private data class ClasspathSplit(
  val implClasspath: List<Path>,
  val composePluginJar: Path,
  val compileClasspath: List<Path>,
)
