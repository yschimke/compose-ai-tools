package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import org.gradle.testfixtures.ProjectBuilder

/**
 * Pins the contract of `composePreview.enforcePreviewToolingDependency` — the explicit escape hatch
 * covering the CMP-Android `:composeApp -> :shared` shape that the IP-banned cross-project walk
 * used to handle implicitly (issues #241, #1546, #1549).
 *
 * The plugin's `apply(...)` sets the convention chain — gradleProperty first, then `true`. An
 * explicit `composePreview { enforcePreviewToolingDependency = … }` in the build script still wins
 * via `Property.set`.
 */
val EnforcePreviewToolingDependencyTest by testSuite {
  testFixture {
    object {
      val tmp = TempFolder()
    }
  }
    .closeWith {
      tmp.close()
    }
    .asContextForEach {
      test("default convention is true") {
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()
        project.plugins.apply(ComposePreviewPlugin::class.java)

        val extension = project.extensions.getByType(PreviewExtension::class.java)
        assertThat(extension.enforcePreviewToolingDependency.get()).isTrue()
      }

      test("consumer DSL set wins over default") {
        val project = ProjectBuilder.builder().withProjectDir(tmp.root).build()
        project.plugins.apply(ComposePreviewPlugin::class.java)

        val extension = project.extensions.getByType(PreviewExtension::class.java)
        extension.enforcePreviewToolingDependency.set(false)

        assertThat(extension.enforcePreviewToolingDependency.get()).isFalse()
      }
    }
}
