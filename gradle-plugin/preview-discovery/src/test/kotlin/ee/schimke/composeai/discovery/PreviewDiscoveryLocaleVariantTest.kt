package ee.schimke.composeai.discovery

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import java.io.File
import org.objectweb.asm.ClassWriter
import org.objectweb.asm.Opcodes

/**
 * Multipreview variants differing by `locale` (both with a shared `group`, like Horologist's
 * `@WearLocalePreview`, and without a `group`) must receive distinct preview IDs and render output
 * filenames (#6902).
 */
val PreviewDiscoveryLocaleVariantTest by testSuite {
  testFixture {
    object {
      val tempDir = TempFolder()

      fun discover(classDir: File): PreviewDiscovery.Outcome.Success {
        val outcome =
          PreviewDiscovery.discover(
            PreviewDiscovery.Input(
              classDirs = listOf(classDir),
              dependencyJars = emptyList(),
              sourceFiles = emptyList(),
              moduleName = ":media:audio-ui",
              variantName = "debug",
              projectDirectory = classDir,
              failOnEmpty = false,
            ),
          )
        assertThat(outcome).isInstanceOf(PreviewDiscovery.Outcome.Success::class.java)
        return outcome as PreviewDiscovery.Outcome.Success
      }

      fun writeMultiPreviewAnnotation(
        outDir: File,
        internalName: String,
        previews: List<PreviewSpec>,
      ) {
        val cw = ClassWriter(0)
        cw.visit(
          Opcodes.V17,
          Opcodes.ACC_PUBLIC or
            Opcodes.ACC_INTERFACE or
            Opcodes.ACC_ABSTRACT or
            Opcodes.ACC_ANNOTATION,
          internalName,
          null,
          "java/lang/Object",
          arrayOf("java/lang/annotation/Annotation"),
        )
        val container =
          cw.visitAnnotation("Landroidx/compose/ui/tooling/preview/Preview\$Container;", false)
        val array = container.visitArray("value")
        for (spec in previews) {
          val av = array.visitAnnotation(null, "Landroidx/compose/ui/tooling/preview/Preview;")
          spec.name?.let { av.visit("name", it) }
          spec.group?.let { av.visit("group", it) }
          spec.locale?.let { av.visit("locale", it) }
          spec.device?.let { av.visit("device", it) }
          av.visitEnd()
        }
        array.visitEnd()
        container.visitEnd()
        cw.visitEnd()

        val classFile = File(outDir, "$internalName.class")
        classFile.parentFile.mkdirs()
        classFile.writeBytes(cw.toByteArray())
      }

      fun writePreviewMethod(
        outDir: File,
        internalName: String,
        methodName: String,
        annotationDescriptor: String,
      ) {
        val cw = ClassWriter(0)
        cw.visit(
          Opcodes.V17,
          Opcodes.ACC_PUBLIC or Opcodes.ACC_FINAL or Opcodes.ACC_SUPER,
          internalName,
          null,
          "java/lang/Object",
          null,
        )
        val mv =
          cw.visitMethod(Opcodes.ACC_PUBLIC or Opcodes.ACC_STATIC, methodName, "()V", null, null)
        mv.visitAnnotation(annotationDescriptor, false).visitEnd()
        mv.visitCode()
        mv.visitInsn(Opcodes.RETURN)
        mv.visitMaxs(0, 0)
        mv.visitEnd()
        cw.visitEnd()

        val classFile = File(outDir, "$internalName.class")
        classFile.parentFile.mkdirs()
        classFile.writeBytes(cw.toByteArray())
      }
    }
  }
    .closeWith {
      tempDir.close()
    }
    .asContextForEach {
      test(
        "multipreview variants sharing a group and differing by locale get distinct ids and render filenames",
      ) {
        val classDir = tempDir.newFolder("classes")
        writeMultiPreviewAnnotation(
          classDir,
          internalName = "test/WearLocalePreview",
          previews =
            listOf(
              PreviewSpec(group = "Locales", locale = "en", device = "id:wearos_large_round"),
              PreviewSpec(group = "Locales", locale = "ar", device = "id:wearos_large_round"),
              PreviewSpec(group = "Locales", locale = "ar-rEG", device = "id:wearos_large_round"),
              PreviewSpec(group = "Locales", locale = "zh-rTW", device = "id:wearos_large_round"),
            ),
        )
        writePreviewMethod(
          classDir,
          internalName = "test/VolumeScreenLocalePreviewKt",
          methodName = "VolumeScreenLocalePreview",
          annotationDescriptor = "Ltest/WearLocalePreview;",
        )

        val previews = discover(classDir).manifest.previews

        assertThat(previews).hasSize(4)
        assertThat(previews.map { it.id })
          .containsExactly(
            "test.VolumeScreenLocalePreviewKt.VolumeScreenLocalePreview_Locales_en",
            "test.VolumeScreenLocalePreviewKt.VolumeScreenLocalePreview_Locales_ar",
            "test.VolumeScreenLocalePreviewKt.VolumeScreenLocalePreview_Locales_ar-rEG",
            "test.VolumeScreenLocalePreviewKt.VolumeScreenLocalePreview_Locales_zh-rTW",
          )
        val renderOutputs = previews.map { it.captures.single().renderOutput }
        assertThat(renderOutputs.toSet()).hasSize(4)
        assertThat(renderOutputs.map { it.lowercase() }.toSet()).hasSize(4)
        for (output in renderOutputs) {
          assertThat(output)
            .matches("""renders/VolumeScreenLocalePreview_Locales_[A-Za-z0-9_]+-[0-9a-f]{8}\.png""")
        }
      }

      test(
        "multipreview variants without group or name differing by locale get distinct ids and render filenames",
      ) {
        val classDir = tempDir.newFolder("classes")
        writeMultiPreviewAnnotation(
          classDir,
          internalName = "test/LocaleOnlyPreview",
          previews =
            listOf(
              PreviewSpec(locale = "en"),
              PreviewSpec(locale = "ar-rEG"),
              PreviewSpec(locale = "ja"),
            ),
        )
        writePreviewMethod(
          classDir,
          internalName = "test/GreetingPreviewKt",
          methodName = "GreetingPreview",
          annotationDescriptor = "Ltest/LocaleOnlyPreview;",
        )

        val previews = discover(classDir).manifest.previews

        assertThat(previews).hasSize(3)
        assertThat(previews.map { it.id })
          .containsExactly(
            "test.GreetingPreviewKt.GreetingPreview_en",
            "test.GreetingPreviewKt.GreetingPreview_ar-rEG",
            "test.GreetingPreviewKt.GreetingPreview_ja",
          )
        val renderOutputs = previews.map { it.captures.single().renderOutput }
        assertThat(renderOutputs.toSet()).hasSize(3)
      }

      test("grouped multipreview without locale keeps existing group-only variant suffix") {
        val classDir = tempDir.newFolder("classes")
        writeMultiPreviewAnnotation(
          classDir,
          internalName = "test/WearDevicesPreview",
          previews =
            listOf(
              PreviewSpec(group = "Devices - Large Round", device = "id:wearos_large_round"),
              PreviewSpec(group = "Devices - Small Round", device = "id:wearos_small_round"),
            ),
        )
        writePreviewMethod(
          classDir,
          internalName = "test/WatchPreviewKt",
          methodName = "WatchPreview",
          annotationDescriptor = "Ltest/WearDevicesPreview;",
        )

        val previews = discover(classDir).manifest.previews

        assertThat(previews.map { it.id })
          .containsExactly(
            "test.WatchPreviewKt.WatchPreview_Devices - Large Round",
            "test.WatchPreviewKt.WatchPreview_Devices - Small Round",
          )
      }
    }
}

private data class PreviewSpec(
  val name: String? = null,
  val group: String? = null,
  val locale: String? = null,
  val device: String? = null,
)
