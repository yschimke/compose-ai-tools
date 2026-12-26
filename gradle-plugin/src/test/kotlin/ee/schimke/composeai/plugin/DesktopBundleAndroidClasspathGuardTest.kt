package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import kotlin.test.assertFailsWith
import org.gradle.api.GradleException
import org.gradle.testfixtures.ProjectBuilder

/**
 * Pack-time backstop for `backend: desktop` with `*-android` deps.
 * [ValidateComposePreviewClasspathTask] matches path substrings, which AGP-transformed
 * `…/transformed/<name>/jars/classes.jar` paths hide, so this check runs in the pack, where Maven
 * coordinates are exact.
 */
val DesktopBundleAndroidClasspathGuardTest by testSuite {
  testFixture {
    object {
      val tmp = TempFolder()

      fun task(): BundlePreviewTask {
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()
        val extension = project.extensions.create("composePreview", PreviewExtension::class.java)
        ComposePreviewTasks.registerBundleTask(
          project = project,
          extension = extension,
          previewOutputDir = project.layout.buildDirectory.dir("compose-previews"),
          sourceClassDirs = project.files("build/classes/kotlin/main"),
          resolveDependencyConfigName = { "runtimeClasspath" },
          discoverTaskName = "composePreviewDiscover",
        )
        return project.tasks.getByName("composePreviewBundle") as BundlePreviewTask
      }

      /**
       * Backs each decision with a real file, so `assembleClasspath(embed = true)` takes its
       * genuine embedding branch rather than the "no file to embed" coordinate fallback.
       */
      fun dep(
        coordinate: String?,
        kept: Boolean = true,
        projectPath: String? = null,
      ): DependencyDecision {
        val name = (coordinate ?: projectPath!!).replace(':', '_').replace('.', '_') + ".jar"
        val file = tmp.newFile(name).apply { writeText("stub") }
        return DependencyDecision(
          sourcePath = file.absolutePath,
          coordinate = coordinate,
          projectPath = projectPath,
          totalClasses = 10,
          reachableClasses = if (kept) 5 else 0,
          originalBytes = 1024,
          kept = kept,
        )
      }

      fun jarsFor(deps: List<DependencyDecision>) = deps.map { java.io.File(it.sourcePath) }

      /**
       * The shape shipped in meshcore-mobile's `:meshcore-components` bundle. A function, since
       * [dep] needs [tmp]'s root, which exists only after the rule runs.
       */
      fun androidComposeDeps() =
        listOf(
          dep("androidx.compose.ui:ui-android:1.11.4:aar"),
          dep("androidx.compose.material3:material3-android:1.5.0-alpha08:aar"),
          dep("org.jetbrains.kotlin:kotlin-stdlib:2.4.10:jar"),
        )
    }
  }
    .closeWith {
      tmp.close()
    }
    .asContextForEach {
      test("desktop bundle carrying android artifacts fails the pack") {
        val e =
          assertFailsWith<GradleException> {
            task().failOnAndroidClasspathInDesktopBundle("desktop", androidComposeDeps())
          }
        assertThat(e).hasMessageThat().contains("NoClassDefFoundError: android/os/Parcelable")
        assertThat(e).hasMessageThat().contains("androidx.compose.ui:ui-android:1.11.4")
        assertThat(e).hasMessageThat().contains("androidx.compose.material3:material3-android")
        // Actionable next step, not just a diagnosis.
        assertThat(e).hasMessageThat().contains("jvm(\"desktop\")")
        // Pure-JVM entries are not reported as offenders.
        assertThat(e).hasMessageThat().doesNotContain("kotlin-stdlib")
      }

      /**
       * `--embed-deps` turns kept deps into coordinate-free `ClasspathEntry.Embedded`, so the guard
       * keys on [DependencyDecision.coordinate], identical in both modes.
       */
      test("embed mode is covered because the check reads decisions not assembled entries") {
        val deps = androidComposeDeps()
        val embedded =
          task()
            .assembleClasspath(jars = jarsFor(deps), deps = deps, embed = true)
            .entries
            .filterIsInstance<ClasspathEntry.Maven>()
        // Precondition: embed mode really does erase the Maven metadata the naive guard relied on.
        assertThat(embedded).isEmpty()

        val e =
          assertFailsWith<GradleException> {
            task().failOnAndroidClasspathInDesktopBundle("desktop", deps)
          }
        assertThat(e).hasMessageThat().contains("ui-android")
      }

      test("an android bundle may carry android artifacts") {
        // The Robolectric sandbox supplies android.jar, so this is the correct, expected shape.
        task().failOnAndroidClasspathInDesktopBundle("android", androidComposeDeps())
      }

      test("a clean desktop classpath passes") {
        task()
          .failOnAndroidClasspathInDesktopBundle(
            "desktop",
            listOf(
              dep("org.jetbrains.compose.ui:ui-desktop:1.11.1:jar"),
              dep("org.jetbrains.kotlin:kotlin-stdlib:2.4.10:jar"),
              dep(coordinate = null, projectPath = ":meshcore-core"),
            ),
          )
      }

      test("a dropped dependency is not an offender") {
        // Not on the bundle's classpath at all — nothing to fail over.
        task()
          .failOnAndroidClasspathInDesktopBundle(
            "desktop",
            listOf(dep("androidx.compose.ui:ui-android:1.11.4:aar", kept = false)),
          )
      }

      test("an aar is flagged even when its artifact id does not end in -android") {
        val e =
          assertFailsWith<GradleException> {
            task()
              .failOnAndroidClasspathInDesktopBundle(
                "desktop",
                listOf(dep("androidx.versionedparcelable:versionedparcelable:1.1.1:aar")),
              )
          }
        assertThat(e).hasMessageThat().contains("versionedparcelable")
      }
    }
}
