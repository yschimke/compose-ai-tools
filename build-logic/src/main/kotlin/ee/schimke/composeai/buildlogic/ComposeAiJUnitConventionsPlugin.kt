// test-only: begin
package ee.schimke.composeai.buildlogic

import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.HasUnitTest
import java.io.File
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

/**
 * TestBalloon for a module's unit tests. Nothing here reaches what a module publishes: the compiler
 * plugin and the dependencies are for test compilations only.
 *
 * `gradle/test-support` is compiled into each module's tests, because TestBalloon finds a
 * `TestSession` only in the compilation it configures. A module with a source set of its own for
 * other tests (`functionalTest`) adds what it needs of it.
 */
class ComposeAiJUnitConventionsPlugin : Plugin<Project> {
  override fun apply(project: Project) {
    with(project) {
      pluginManager.withPlugin("org.jetbrains.kotlin.jvm") { configureJvm() }
      pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") { configureMultiplatform() }
      pluginManager.withPlugin("com.android.application") { configureAndroid() }
      pluginManager.withPlugin("com.android.library") { configureAndroid() }
    }
  }

  private fun Project.configureJvm() {
    pluginManager.apply(TEST_BALLOON)
    addPlatformDependencies("testImplementation")
    dependencies.add("testRuntimeOnly", library("junit-platform-launcher"))
    tasks.withType<Test>().configureEach { useJUnitPlatform() }
    if (hasTests("test")) {
      val test = extensions.getByType<KotlinJvmProjectExtension>().target.compilations.named("test")
      test.configure {
        defaultSourceSet.kotlin.srcDirs(testSupport("common", "platform", "session"))
      }
    }
  }

  private fun Project.configureMultiplatform() {
    pluginManager.apply(TEST_BALLOON)
    addPlatformDependencies("commonTestImplementation")
    tasks.withType<Test>().configureEach { useJUnitPlatform() }
    extensions.getByType<KotlinMultiplatformExtension>().targets.configureEach {
      if (platformType != KotlinPlatformType.jvm || !hasTests("${name}Test")) return@configureEach
      compilations
        .matching { it.name == "test" }
        .configureEach {
          defaultSourceSet.kotlin.srcDirs(testSupport("common", "platform", "session"))
        }
    }
  }

  /**
   * TestBalloon runs an Android module's unit tests through JUnit 4, as Gradle does by default.
   * Without `junit:junit` it would find no suites and still report success.
   */
  private fun Project.configureAndroid() {
    if (!hasTests("test")) return
    pluginManager.apply(TEST_BALLOON)
    for (alias in listOf("junit", "testballoon-framework-core", "kotlin-test")) {
      dependencies.add("testImplementation", library(alias))
    }
    val support = testSupport("common", "android").map { it.path }
    extensions.getByType(AndroidComponentsExtension::class.java).onVariants { variant ->
      val unitTest = (variant as? HasUnitTest)?.unitTest ?: return@onVariants
      support.forEach { unitTest.sources.kotlin?.addStaticSourceDirectory(it) }
    }
    tasks
      .withType<Test>()
      .matching { it.name.endsWith("UnitTest") }
      // `TestConfig.robolectric` has no setting for `@GraphicsMode`.
      .configureEach { systemProperty("robolectric.graphicsMode", "NATIVE") }
  }

  private fun Project.addPlatformDependencies(configuration: String) {
    dependencies.add(configuration, dependencies.platform(library("junit-bom")))
    dependencies.add(configuration, library("testballoon-framework-core"))
    dependencies.add(configuration, library("kotlin-test"))
    // For `skipUnless`; TestBalloon reports its exception as a skipped test.
    dependencies.add(configuration, library("opentest4j"))
  }

  private fun Project.library(alias: String) =
    extensions.getByType<VersionCatalogsExtension>().named("libs").findLibrary(alias).get()

  // A module without tests of its own must stay without: a test task that has sources and finds no
  // suite in them fails.
  private fun Project.hasTests(sourceSet: String) = file("src/$sourceSet").isDirectory

  private fun Project.testSupport(vararg directories: String): List<File> {
    // `gradle-plugin` is a build of its own, one level down.
    val root = if (rootDir.name == "gradle-plugin") rootDir.parentFile else rootDir
    return directories.map { root.resolve("gradle/test-support/$it") }
  }

  private companion object {
    const val TEST_BALLOON = "de.infix.testBalloon"
  }
}
// test-only: end
