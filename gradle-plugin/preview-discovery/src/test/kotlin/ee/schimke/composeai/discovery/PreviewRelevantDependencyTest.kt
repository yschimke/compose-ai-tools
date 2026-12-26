package ee.schimke.composeai.discovery

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

val PreviewRelevantDependencyTest by testSuite {
  testFixture {
    object {
      val temp = TempFolder()

      fun jar(vararg entries: String) =
        temp.newFile("design-system.jar").also { file ->
          ZipOutputStream(file.outputStream()).use { zip ->
            entries.forEach {
              zip.putNextEntry(ZipEntry(it))
              zip.closeEntry()
            }
          }
        }
    }
  }
    .closeWith {
      temp.close()
    }
    .asContextForEach {
      test("remote material project jars stay on the component inference classpath") {
        assertThat(
            PreviewDiscovery.isPreviewRelevant(
              "/checkout/vendor/remote-material3/build/intermediates/full_jar/full.jar",
            ),
          )
          .isTrue()
      }

      test("glimmer AAR classes stay on the component inference classpath") {
        assertThat(PreviewDiscovery.isPreviewRelevant("androidx.xr.glimmer:glimmer:1.0.0-alpha19"))
          .isTrue()
      }

      test("unrelated project jars remain outside the scan") {
        assertThat(PreviewDiscovery.isPreviewRelevant("/checkout/feature/build/libs/feature.jar"))
          .isFalse()
      }

      test("a configured component library stays on the scan classpath whatever its coordinate") {
        val jar = jar("com/acme/design/ButtonKt.class", "com/acme/design/util/Shapes.class")
        assertThat(PreviewDiscovery.isPreviewRelevant("com.acme:design-system:1.0")).isFalse()
        assertThat(PreviewDiscovery.holdsComponentLibrary(jar, listOf("com.acme.design."))).isTrue()
        assertThat(PreviewDiscovery.holdsComponentLibrary(jar, listOf("com.acme.design.ButtonKt")))
          .isTrue()
        assertThat(PreviewDiscovery.holdsComponentLibrary(jar, listOf("com.acme.design.Button")))
          .isFalse()
        assertThat(PreviewDiscovery.holdsComponentLibrary(jar, listOf("com.other."))).isFalse()
        assertThat(PreviewDiscovery.holdsComponentLibrary(jar, emptyList())).isFalse()
      }
    }
}
