package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Which build the CLI drives (issue #5031).
 *
 * The old rule — "the nearest ancestor with a `gradlew`" — walked straight past a nested build that
 * borrows its parent repository's wrapper, and silently drove the enclosing build instead. These
 * pin the rule that replaced it: **the nearest ancestor with a settings file**, with the wrapper
 * search kept only as a fallback for a build that has no settings file at all.
 */
val GradleBuildRootTest by testSuite {
  testFixture {
    object {
      val tmp: File = Files.createTempDirectory("build-root").toFile()

      fun dir(path: String): File = File(tmp, path).apply { mkdirs() }

      fun touch(dir: File, name: String): File =
        File(dir, name).apply {
          parentFile.mkdirs()
          writeText("")
        }
    }
  }
    .closeWith {
      tmp.deleteRecursively()
    }
    .asContextForEach {
      test("a nested build with its own settings and no wrapper is the root") {
        val repo = dir("repo").also { touch(it, "gradlew") }
        touch(repo, "settings.gradle.kts")
        val components = dir("repo/components").also { touch(it, "settings.gradle.kts") }

        assertEquals(components, findGradleProjectRoot(components))
        // …and the wrapper that drives it is still the repository's.
        assertEquals(repo, findGradleWrapperRoot(components))
      }

      test("a subproject resolves to the build that contains it") {
        val repo = dir("repo").also { touch(it, "gradlew") }
        touch(repo, "settings.gradle.kts")
        val app = dir("repo/app").also { touch(it, "build.gradle.kts") }

        assertEquals(repo, findGradleProjectRoot(app))
      }

      test("a groovy settings file counts") {
        val repo = dir("groovy").also { touch(it, "settings.gradle") }
        assertEquals(repo, findGradleProjectRoot(dir("groovy/lib")))
      }

      test("falls back to the wrapper when nothing declares settings") {
        val repo = dir("wrapper-only").also { touch(it, "gradlew") }
        assertEquals(repo, findGradleProjectRoot(dir("wrapper-only/app")))
      }

      test("null when there is neither settings nor a wrapper") {
        assertNull(findGradleProjectRoot(dir("bare/deep")))
      }

      test("a lightbuild project resolves to its generated gradle build") {
        val project = dir("lb").also { touch(it, LIGHTBUILD_PROJECT_FILE) }
        val generated = dir("lb/$LIGHTBUILD_GRADLE_DIR").also { touch(it, "settings.gradle") }
        touch(generated, "gradlew")

        assertEquals(generated, findGradleProjectRoot(project))
        assertEquals(generated, findGradleProjectRoot(dir("lb/app-core/src/main")))
        // Inside the generated build itself, its own settings file is found first.
        assertEquals(generated, findGradleProjectRoot(generated))
      }

      test("only lightbuild's generated build counts as one pin must not write to") {
        val project = dir("lb").also { touch(it, LIGHTBUILD_PROJECT_FILE) }
        val generated = dir("lb/$LIGHTBUILD_GRADLE_DIR").also { touch(it, "settings.gradle") }

        assertTrue(isLightbuildGradleRoot(generated))
        // findGradleProjectRoot hands back `<project>/./.lightbuild/gradle` when started from `.`.
        assertTrue(isLightbuildGradleRoot(File(File(project, "."), LIGHTBUILD_GRADLE_DIR)))
        assertFalse(isLightbuildGradleRoot(project))
        val plain = dir("plain").also { touch(it, "settings.gradle.kts") }
        assertFalse(isLightbuildGradleRoot(plain))
      }

      test("an unbuilt lightbuild project does not fall through to an enclosing build") {
        val repo = dir("repo").also { touch(it, "gradlew") }
        touch(repo, "settings.gradle.kts")
        val project = dir("repo/lb").also { touch(it, LIGHTBUILD_PROJECT_FILE) }

        assertNull(findGradleProjectRoot(dir("repo/lb/app")))
        assertEquals(project, findLightbuildProjectRoot(dir("repo/lb/app")))
      }
    }
}
