package ee.schimke.composeai.discovery

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite

val PreviewNameFilterTest by testSuite {
  test("empty filter matches everything") {
    assertThat(PreviewNameFilter.matches(emptyList(), fn, cls)).isTrue()
  }

  test("blank-only filter matches everything") {
    assertThat(PreviewNameFilter.matches(listOf("  ", ""), fn, cls)).isTrue()
  }

  test("exact simple name matches") {
    assertThat(PreviewNameFilter.matches(listOf("ExportHelpDialogPreview"), fn, cls)).isTrue()
  }

  test("substring of simple name matches") {
    assertThat(PreviewNameFilter.matches(listOf("ExportHelpDialog"), fn, cls)).isTrue()
  }

  test("exact package-qualified name matches") {
    assertThat(
        PreviewNameFilter.matches(listOf("com.example.preview.ExportHelpDialogPreview"), fn, cls),
      )
      .isTrue()
  }

  test("leading-star glob matches simple name") {
    assertThat(PreviewNameFilter.matches(listOf("*ExportHelpDialogPreview"), fn, cls)).isTrue()
  }

  test("star glob matches package-qualified name") {
    assertThat(PreviewNameFilter.matches(listOf("com.example.*.ExportHelpDialogPreview"), fn, cls))
      .isTrue()
  }

  test("interior star glob matches simple name") {
    assertThat(PreviewNameFilter.matches(listOf("Export*Preview"), fn, cls)).isTrue()
  }

  test("question-mark glob matches a single char") {
    assertThat(PreviewNameFilter.matches(listOf("ExportHelpDialogPrevie?"), fn, cls)).isTrue()
  }

  test("glob is anchored - partial glob does not match") {
    // A glob is full-matched, so a bare stem without a trailing wildcard must not match a longer
    // name (unlike the plain-substring path).
    assertThat(PreviewNameFilter.matches(listOf("Export*Dialog"), fn, cls)).isFalse()
  }

  test("dot in glob is a literal, not any-char") {
    // `com.example` must not match `comXexample` — the escaped dot proves the glob isn't leaking
    // regex metacharacters.
    assertThat(
        PreviewNameFilter.matches(listOf("com.example.preview.*"), fn, "comXexampleXpreviewXKt"),
      )
      .isFalse()
  }

  test("non-matching name is rejected") {
    assertThat(PreviewNameFilter.matches(listOf("SomethingElse"), fn, cls)).isFalse()
  }

  test("matching is case-sensitive") {
    assertThat(PreviewNameFilter.matches(listOf("exporthelpdialogpreview"), fn, cls)).isFalse()
  }

  test("any pattern in the list matching keeps the preview") {
    assertThat(PreviewNameFilter.matches(listOf("Nope", "*DialogPreview"), fn, cls)).isTrue()
  }

  test("fqName uses the class package, not the synthetic Kt holder") {
    assertThat(PreviewNameFilter.fqName(cls, fn))
      .isEqualTo("com.example.preview.ExportHelpDialogPreview")
  }

  test("fqName falls back to the bare function name in the default package") {
    assertThat(PreviewNameFilter.fqName("FooKt", "BarPreview")).isEqualTo("BarPreview")
  }

  test("matchesId with an empty filter keeps every id") {
    assertThat(PreviewNameFilter.matchesId(emptyList(), "FilledButton_Dark")).isTrue()
    assertThat(PreviewNameFilter.matchesId(listOf("  ", ""), "FilledButton_Dark")).isTrue()
  }

  test("matchesId globs a fan-out suffix") {
    // The catalog case: keep one palette per component, defer the rest to the live preview server.
    assertThat(PreviewNameFilter.matchesId(listOf("*_Light"), "FilledButton_Light")).isTrue()
    assertThat(PreviewNameFilter.matchesId(listOf("*_Light"), "FilledButton_Dark")).isFalse()
  }

  test("matchesId treats a glob-free pattern as equality-or-substring, like matches") {
    assertThat(PreviewNameFilter.matchesId(listOf("FilledButton_Dark"), "FilledButton_Dark"))
      .isTrue()
    assertThat(PreviewNameFilter.matchesId(listOf("Filled"), "FilledButton_Dark")).isTrue()
    assertThat(PreviewNameFilter.matchesId(listOf("Outlined"), "FilledButton_Dark")).isFalse()
  }

  test("matchesId does not treat a dot in an id as a wildcard") {
    // Ids can carry package-qualified forms; `.` must stay literal, as it does for fqName matching.
    assertThat(PreviewNameFilter.matchesId(listOf("com.example.Foo"), "comXexampleXFoo")).isFalse()
  }
}

private val cls = "com.example.preview.ExportHelpDialogKt"

private val fn = "ExportHelpDialogPreview"
