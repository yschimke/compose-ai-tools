package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.testsupport.TempFolder
import java.io.File

/**
 * Pins [resolveIrSidecar] — how the bundle finds a preview's captured IR (`.rc` Remote Compose doc
 * / `.tilelayout` protolayout) next to its render. An exact `<stem>.<ext>` wins; otherwise the
 * first (min-named) `@PreviewParameter` / multi-variant sibling is used, matching the
 * representative cover PNG the bundle bakes for the same preview. Before this, param-driven Remote
 * Compose / tile previews found their cover PNG but no IR and dropped back to bytecode carriage.
 */
val ResolveIrSidecarTest by testSuite {
  testFixture {
    object {
      val tmp = TempFolder()

      fun write(name: String, content: String = "doc") = File(tmp.root, name).writeText(content)
    }
  }
    .closeWith {
      tmp.close()
    }
    .asContextForEach {
      test("exact stem wins over any sibling") {
        write("Foo.rc")
        write("Foo_PARAM_0.rc")
        assertThat(resolveIrSidecar(tmp.root, "Foo", "rc")?.name).isEqualTo("Foo.rc")
      }

      test("falls back to the first min-named PreviewParameter sibling") {
        write("Foo_PARAM_2.rc")
        write("Foo_PARAM_0.rc")
        write("Foo_PARAM_1.rc")
        // The same representative resolvePreviewPng picks (min-named), so the packed IR and cover
        // agree.
        assertThat(resolveIrSidecar(tmp.root, "Foo", "rc")?.name).isEqualTo("Foo_PARAM_0.rc")
      }

      test("matches dimension-suffixed multi-variant siblings") {
        write("Foo--wearos_small_round.rc")
        assertThat(resolveIrSidecar(tmp.root, "Foo", "rc")?.name)
          .isEqualTo("Foo--wearos_small_round.rc")
      }

      test("ignores a different extension and a different stem") {
        write("Foo_PARAM_0.tilelayout")
        write("Bar_PARAM_0.rc")
        assertThat(resolveIrSidecar(tmp.root, "Foo", "rc")).isNull()
      }

      test("skips an empty sidecar") {
        write("Foo.rc", "")
        assertThat(resolveIrSidecar(tmp.root, "Foo", "rc")).isNull()
      }

      test("null when no sidecar exists") {
        assertThat(resolveIrSidecar(tmp.root, "Foo", "rc")).isNull()
      }
    }
}
