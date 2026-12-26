// test-only: begin
package ee.schimke.composeai.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named

/**
 * Runs a JVM module's `test` task on the JUnit 6 platform. JUnit 4 tests keep running, on the
 * vintage engine; without that engine the platform leaves them out and still reports success.
 *
 * Only modules with the `java` plugin: Android modules' unit tests run on Robolectric's JUnit 4
 * runner.
 */
class ComposeAiJUnitConventionsPlugin : Plugin<Project> {
  override fun apply(project: Project) {
    project.pluginManager.withPlugin("java") {
      val catalog = project.extensions.getByType<VersionCatalogsExtension>().named("libs")
      fun library(alias: String) = catalog.findLibrary(alias).get()
      project.dependencies.apply {
        add("testImplementation", platform(library("junit-bom")))
        add("testImplementation", library("junit-jupiter"))
        add("testRuntimeOnly", library("junit-vintage-engine"))
        add("testRuntimeOnly", library("junit-platform-launcher"))
      }
      project.tasks.named<Test>("test") { useJUnitPlatform() }
    }
  }
}
// test-only: end
