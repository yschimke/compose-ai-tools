package ee.schimke.composeai.plugin

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.TestCompartment
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.discovery.PreviewInfo
import org.gradle.api.GradleException

/**
 * The preview-**id** filter, the per-fan-out-member counterpart of [selectNamedPreviews]
 * (see #2966). Fixture: one `@Preview` fanned out over themes; all ids share `functionName`, so
 * only an id filter can keep one.
 */
val SelectPreviewIdsTest by
  testSuite(compartment = { TestCompartment.Sequential }) {
    test("empty filter returns every preview") {
      assertThat(selectPreviewIds(all, emptyList())).isEqualTo(all)
    }

    test("blank-only filter returns every preview") {
      assertThat(selectPreviewIds(all, listOf("  ", ""))).isEqualTo(all)
    }

    test("glob selects one member per function across the whole module") {
      // The catalog case: bake the light palette, leave the rest to the live preview server.
      val selected = selectPreviewIds(all, listOf("*_Light"))
      assertThat(selected.map { it.id })
        .containsExactly("FilledButton_Light", "OutlinedButton_Light")
    }

    test("id filter splits a single function's fan-out, which a name filter cannot") {
      val byId = selectPreviewIds(all, listOf("FilledButton_Dark"))
      assertThat(byId.map { it.id }).containsExactly("FilledButton_Dark")
      // Contrast: the name filter keeps every member of the function, all three palettes.
      val byName = selectNamedPreviews(all, listOf("FilledButton"))
      assertThat(byName.map { it.id })
        .containsExactly("FilledButton_Light", "FilledButton_Dark", "FilledButton_HighContrast")
    }

    test("plain pattern matches as a substring") {
      val selected = selectPreviewIds(all, listOf("Outlined"))
      assertThat(selected.map { it.id })
        .containsExactly("OutlinedButton_Light", "OutlinedButton_Dark")
    }

    test("several patterns are OR-ed") {
      val selected = selectPreviewIds(all, listOf("FilledButton_Light", "OutlinedButton_Dark"))
      assertThat(selected.map { it.id })
        .containsExactly("FilledButton_Light", "OutlinedButton_Dark")
    }

    test("composes with the name filter, most-specific last") {
      // What `--preview FilledButton --preview-id *_Light` does: the name filter runs first.
      val selected =
        selectPreviewIds(selectNamedPreviews(all, listOf("FilledButton")), listOf("*_Light"))
      assertThat(selected.map { it.id }).containsExactly("FilledButton_Light")
    }

    test("no match fails fast and lists available ids") {
      // Same select-or-fail policy as the name filter: a stale spec or a typo'd glob must be loud,
      // not
      // a silent zero-preview render that surfaces later as a bundle of missing stickers.
      val thrown =
        try {
          selectPreviewIds(all, listOf("*_Sepia"))
          null
        } catch (e: GradleException) {
          e
        }
      assertThat(thrown).isNotNull()
      val message = thrown!!.message!!
      assertThat(message).contains("--preview-id matched no previews")
      assertThat(message).contains("'*_Sepia'")
      assertThat(message).contains("Available preview ids:")
      assertThat(message).contains("FilledButton_Light")
    }

    /**
     * `compose-preview --filter` resolves ASCII requests to full ids itself, so a `?` in a
     * requested id is a non-ASCII character mangled by argument encoding, and the message should
     * say so (see #5172).
     */
    test("a mangled non-ASCII id names the argument encoding") {
      val previous = System.getProperty("sun.jnu.encoding")
      System.setProperty("sun.jnu.encoding", "ANSI_X3.4-1968")
      val thrown =
        try {
          selectPreviewIds(all, listOf("=FilledButton_Cadence ? Sync ready"))
          null
        } catch (e: GradleException) {
          e
        } finally {
          if (previous == null) System.clearProperty("sun.jnu.encoding")
          else System.setProperty("sun.jnu.encoding", previous)
        }
      val message = thrown!!.message!!
      assertThat(message).contains("ANSI_X3.4-1968")
      assertThat(message).contains("LC_ALL=C.UTF-8")
      assertThat(message).contains("composePreview.idFilterFile")
    }

    test("an unmatched ASCII id says nothing about encodings") {
      val thrown =
        try {
          selectPreviewIds(all, listOf("=NoSuchPreview"))
          null
        } catch (e: GradleException) {
          e
        }
      assertThat(thrown!!.message).doesNotContain("argument")
    }

    test("no match with no discovered previews explains the empty module") {
      val thrown =
        try {
          selectPreviewIds(emptyList(), listOf("Anything"))
          null
        } catch (e: GradleException) {
          e
        }
      assertThat(thrown!!.message).contains("no discovered previews")
    }

    test("exclusion drops the named members and keeps everything else") {
      // The deferral case: bake every primary, skip the dark palettes.
      val kept = excludePreviewIds(all, listOf("*_Dark"))
      assertThat(kept.map { it.id })
        .containsExactly("FilledButton_Light", "FilledButton_HighContrast", "OutlinedButton_Light")
    }

    test("exclusion is the only polarity that can express a deferred palette") {
      // A component's untagged primary sticker carries no theme suffix, so a positive `*_Light`
      // filter
      // would drop it along with the deferred palettes — the failure exclusion exists to avoid.
      val withUntagged = all + preview("PlainCard", "PlainCard")
      assertThat(selectPreviewIds(withUntagged, listOf("*_Light")).map { it.id })
        .doesNotContain("PlainCard")
      assertThat(excludePreviewIds(withUntagged, listOf("*_Dark")).map { it.id })
        .contains("PlainCard")
    }

    test("an empty or blank exclusion list is a no-op") {
      assertThat(excludePreviewIds(all, emptyList())).isEqualTo(all)
      assertThat(excludePreviewIds(all, listOf(" ", ""))).isEqualTo(all)
    }

    test("an exclusion matching nothing is a no-op, not a failure") {
      // Fails safe: a stale pattern renders more than intended (caught by the publish) rather than
      // silently rendering none.
      assertThat(excludePreviewIds(all, listOf("*_Sepia"))).isEqualTo(all)
    }

    test("excluding every preview fails loudly") {
      val thrown =
        try {
          excludePreviewIds(all, listOf("*Button*"))
          null
        } catch (e: GradleException) {
          e
        }
      assertThat(thrown).isNotNull()
      assertThat(thrown!!.message).contains("excluded every one of the 5 preview(s)")
      assertThat(thrown.message).contains("nothing would render")
    }

    test("exclusion applies after the id filter") {
      val kept =
        excludePreviewIds(selectPreviewIds(all, listOf("FilledButton*")), listOf("*_HighContrast"))
      assertThat(kept.map { it.id }).containsExactly("FilledButton_Light", "FilledButton_Dark")
    }

    test("an anchored exclusion does not take the variants of the id it names") {
      // The sharding bug (issue #3559): ids are hierarchical, so a base id is a substring of its
      // own
      // fan-out members. Unanchored, excluding one shard's `FilledButton_Light` also deleted
      // `FilledButton_Light_VARIANT_off` — work the excluding shard was itself assigned.
      val previews =
        listOf(
          preview("FilledButton_Light", "FilledButton"),
          preview("FilledButton_Light_VARIANT_off", "FilledButton"),
          preview("FilledButton_Dark", "FilledButton"),
        )

      val unanchored = excludePreviewIds(previews, listOf("FilledButton_Light"))
      assertThat(unanchored.map { it.id }).containsExactly("FilledButton_Dark")

      val anchored = excludePreviewIds(previews, listOf("=FilledButton_Light"))
      assertThat(anchored.map { it.id })
        .containsExactly("FilledButton_Light_VARIANT_off", "FilledButton_Dark")
        .inOrder()
    }

    test("an anchored selection matches only the id it names") {
      val previews =
        listOf(
          preview("FilledButton_Light", "FilledButton"),
          preview("FilledButton_Light_VARIANT_off", "FilledButton"),
        )
      assertThat(selectPreviewIds(previews, listOf("=FilledButton_Light")).map { it.id })
        .containsExactly("FilledButton_Light")
    }

    // --- per-pattern exclusion reporting (issue #5064)
    // ---------------------------------------------
    test("exclusion match counts are reported per pattern, in the order given") {
      val matches = previewIdExclusionMatches(all, listOf("*_Dark", "*_HighContrast"))

      assertThat(matches.map { it.pattern }).containsExactly("*_Dark", "*_HighContrast").inOrder()
      assertThat(matches.map { it.matched }).containsExactly(2, 1).inOrder()
      assertThat(matches.map { it.total }).containsExactly(5, 5).inOrder()
    }

    test("a pattern that matches nothing is reported at zero, with the reason it usually happens") {
      // The concrete failure from #5064: a pattern copied off a PNG filename, whose underscores the
      // id does not have. Silence turned that into a 26-minute render that then failed on exactly
      // the previews the exclusion was meant to remove.
      val matches = previewIdExclusionMatches(all, listOf("*_Sepia"))

      assertThat(matches).hasSize(1)
      assertThat(matches.single().matched).isEqualTo(0)
      assertThat(matches.single().line).contains("matched 0 of 5 preview(s)")
      assertThat(matches.single().line).contains("preview ids keep spaces")
    }

    test("a matching pattern's line states the count and adds no advice") {
      val line = previewIdExclusionMatches(all, listOf("*_Dark")).single().line

      assertThat(line).isEqualTo("--exclude-preview-id '*_Dark' matched 2 of 5 preview(s)")
    }

    test("a short exclusion list is logged one line per pattern") {
      val report =
        previewIdExclusionReport(previewIdExclusionMatches(all, listOf("*_Dark", "*_Sepia")))

      assertThat(report.map { it.second }).containsExactly(false, true).inOrder()
      assertThat(report.first().first)
        .isEqualTo("--exclude-preview-id '*_Dark' matched 2 of 5 preview(s)")
    }

    test(
      "a generated exclusion list is summarised, keeping only the patterns that matched nothing",
    ) {
      // A render sharder passes every id it does not own: thousands of patterns, one log line each.
      val patterns = all.map { "=${it.id}" } + (1..30).map { "=Missing$it" }

      val report =
        previewIdExclusionReport(previewIdExclusionMatches(all, patterns), detailLimit = 20)

      assertThat(report.first().first)
        .isEqualTo(
          "--exclude-preview-id: 35 pattern(s) over 5 preview(s); 5 matched, 30 matched nothing " +
            "(per-pattern lines are listed only for up to 20 patterns)",
        )
      // The summary, 20 unmatched patterns, and a tail count: bounded however long the list is.
      assertThat(report).hasSize(22)
      assertThat(report.drop(1).all { it.second }).isTrue()
      assertThat(report.last().first).contains("and 10 more pattern(s) matched nothing")
    }

    test("overlapping patterns are each counted in full, so the counts need not sum") {
      // Deliberate: the reader is diagnosing which pattern did the work, not reconciling a total.
      val matches = previewIdExclusionMatches(all, listOf("*_Dark", "FilledButton*"))

      assertThat(matches.map { it.matched }).containsExactly(2, 3).inOrder()
      assertThat(excludePreviewIds(all, listOf("*_Dark", "FilledButton*"))).hasSize(1)
    }

    test("blank patterns are reported no more than they are applied") {
      assertThat(previewIdExclusionMatches(all, listOf(" ", ""))).isEmpty()
      assertThat(previewIdExclusionMatches(all, emptyList())).isEmpty()
    }
  }

private val all =
  listOf(
    preview("FilledButton_Light", "FilledButton"),
    preview("FilledButton_Dark", "FilledButton"),
    preview("FilledButton_HighContrast", "FilledButton"),
    preview("OutlinedButton_Light", "OutlinedButton"),
    preview("OutlinedButton_Dark", "OutlinedButton"),
  )

private fun preview(id: String, functionName: String, pkg: String = "com.example.preview") =
  PreviewInfo(id = id, functionName = functionName, className = "$pkg.PreviewsKt")
