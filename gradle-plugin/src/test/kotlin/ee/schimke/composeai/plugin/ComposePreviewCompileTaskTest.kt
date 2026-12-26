package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import org.gradle.api.DefaultTask
import org.gradle.testfixtures.ProjectBuilder

val ComposePreviewCompileTaskTest by testSuite {
  test("compile-only task picks up compile task registered later") {
    val project = ProjectBuilder.builder().build()
    val extension = project.extensions.create("composePreview", PreviewExtension::class.java)

    val compileOnly =
      ComposePreviewTasks.registerCompileOnlyTask(
        project,
        extension,
        compileTaskNames = listOf("compileDebugKotlin"),
      )
    val compileTask = project.tasks.register("compileDebugKotlin", DefaultTask::class.java)

    val deps = compileOnly.get().taskDependencies.getDependencies(compileOnly.get())

    assertThat(deps).contains(compileTask.get())
  }

  test("compile-only task wires whichever candidate exists") {
    // Issue #1492 / Confetti `:shared`: KMP+com.android.library modules expose
    // `compileDebugKotlinAndroid` instead of `compileDebugKotlin`. The Android
    // path in [AndroidPreviewSupport.registerAndroidTasks] passes both names as
    // candidates so whichever shape the consumer is in resolves cleanly. The
    // lazy `tasks.matching` membership check inside `registerCompileOnlyTask`
    // must tolerate the missing name without crashing.
    val project = ProjectBuilder.builder().build()
    val extension = project.extensions.create("composePreview", PreviewExtension::class.java)

    val compileOnly =
      ComposePreviewTasks.registerCompileOnlyTask(
        project,
        extension,
        compileTaskNames = listOf("compileDebugKotlin", "compileDebugKotlinAndroid"),
      )
    // Only the KMP-Android-flavored name is registered — the plain
    // `compileDebugKotlin` doesn't exist on this project.
    val kmpCompileTask =
      project.tasks.register("compileDebugKotlinAndroid", DefaultTask::class.java)

    val deps = compileOnly.get().taskDependencies.getDependencies(compileOnly.get())

    assertThat(deps).contains(kmpCompileTask.get())
  }

  test("desktop discover task picks up compile task registered later") {
    val project = ProjectBuilder.builder().build()
    val extension = project.extensions.create("composePreview", PreviewExtension::class.java)
    project.configurations.create("runtimeClasspath") {
      isCanBeResolved = true
      isCanBeConsumed = false
    }

    ComposePreviewTasks.registerDesktopTasks(project, extension)
    val compileTask = project.tasks.register("compileKotlin", DefaultTask::class.java)

    val discover = project.tasks.named("composePreviewDiscover").get()
    val deps = discover.taskDependencies.getDependencies(discover)

    assertThat(deps).contains(compileTask.get())
  }

  test("desktop integrity check uses only the highest priority active compilation output") {
    val project = ProjectBuilder.builder().build()
    val extension = project.extensions.create("composePreview", PreviewExtension::class.java)
    project.configurations.create("runtimeClasspath") {
      isCanBeResolved = true
      isCanBeConsumed = false
    }

    ComposePreviewTasks.registerDesktopTasks(project, extension)
    project.tasks.register("compileKotlin", DefaultTask::class.java)
    project.tasks.register("compileKotlinDesktop", DefaultTask::class.java)

    val discover =
      project.tasks.named("composePreviewDiscover", DiscoverPreviewsTask::class.java).get()
    val buildDir = project.layout.buildDirectory.get().asFile.invariantSeparatorsPath

    assertThat(discover.activeClassDirs.files).hasSize(1)
    assertThat(discover.activeClassDirs.singleFile.invariantSeparatorsPath)
      .endsWith("/build/classes/kotlin/desktop/main")
    assertThat(discover.classDirs.files.map { it.invariantSeparatorsPath })
      .containsAtLeast("$buildDir/classes/kotlin/main", "$buildDir/classes/kotlin/jvm/main")
  }
}
