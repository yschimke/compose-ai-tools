package ee.schimke.composeai.cli

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals

val PackPreviewIdExclusionsTest by testSuite {
  testFixture {
    object {
      val tmpRoot: java.io.File =
        java.nio.file.Files.createTempDirectory("pack-id-exclusions-").toFile().also {
          it.deleteOnExit()
        }

      /**
       * The id shape that motivated the file flag: `@Preview(widthDp = …, heightDp = …)` mints an
       * id with commas in it, so the comma-separated flag cannot carry one.
       */
      val commaBearingIds =
        listOf(
          "ee.schimke.wearm3catalog.remote.CatalogPreviewsKt." +
            "CustomShapeRemoteButton_width=227dp, height=100dp, dpi=320",
          "ee.schimke.wearm3catalog.remote.CatalogPreviewsKt." +
            "NamedLabelRemoteButton_width=227dp, height=100dp, dpi=320",
        )

      val noEnv: (String) -> String? = { null }
      val ids = listOf("Foo_Light", "Foo_Dark", "FooLarge_Dark", "Bar_Light")

      fun fileWith(lines: List<String>): java.io.File =
        java.io.File.createTempFile("excludes-", ".txt", tmpRoot).apply {
          deleteOnExit()
          writeText(lines.joinToString("\n"))
        }

      fun envWith(value: String): (String) -> String? = { name ->
        if (name == PackPreviewIdExclusions.ENV_VAR) value else null
      }
    }
  }
    .asContextForEach {
      test("a file carries an id that contains commas, intact") {
        val f = fileWith(commaBearingIds)
        assertEquals(
          commaBearingIds,
          PackPreviewIdExclusions.fromArgs(
            listOf("pack", "--exclude-preview-id-file", f.path),
            noEnv,
          ),
        )
      }

      test("the comma flag shatters the same ids - the regression the file flag exists for") {
        // Not aspirational: this is what `--exclude-preview-id` does, and why it must not be used
        // for
        // a generated list. Each id becomes three fragments.
        val shattered =
          PackPreviewIdExclusions.fromArgs(
            listOf("pack", "--exclude-preview-id", commaBearingIds.joinToString(",")),
            noEnv,
          )
        assertEquals(6, shattered.size)
        assertEquals(true, shattered.contains("dpi=320"))
      }

      test("a shattered fragment excludes every preview, but the file form excludes only its own") {
        // The live failure: `dpi=320` is a substring of every id in the module, and a plain pattern
        // matches on substring — so the render was left with nothing to draw.
        val all = commaBearingIds + listOf("ee.schimke.Other.ThirdSticker_width=227dp, dpi=320")
        val shattered =
          PackPreviewIdExclusions.fromArgs(
            listOf("pack", "--exclude-preview-id", commaBearingIds.joinToString(",")),
            noEnv,
          )
        assertEquals(emptyList(), PackPreviewIdExclusions.retain(all, shattered))

        val f = fileWith(commaBearingIds)
        val fromFile =
          PackPreviewIdExclusions.fromArgs(
            listOf("pack", "--exclude-preview-id-file", f.path),
            noEnv,
          )
        assertEquals(listOf(all[2]), PackPreviewIdExclusions.retain(all, fromFile))
      }

      test("the file wins over both the flag and the env var") {
        val f = fileWith(listOf("OnlyThis"))
        assertEquals(
          listOf("OnlyThis"),
          PackPreviewIdExclusions.fromArgs(
            listOf("pack", "--exclude-preview-id-file", f.path, "--exclude-preview-id", "Ignored"),
            envWith("AlsoIgnored"),
          ),
        )
      }

      test("blank lines are dropped and entries trimmed") {
        val f = fileWith(listOf("  Foo_Dark  ", "", "   ", "Bar_Dark"))
        assertEquals(
          listOf("Foo_Dark", "Bar_Dark"),
          PackPreviewIdExclusions.fromArgs(
            listOf("pack", "--exclude-preview-id-file", f.path),
            noEnv,
          ),
        )
      }

      test("a missing file fails loudly rather than excluding nothing") {
        val missing = java.io.File(tmpRoot, "nope.txt")
        val e =
          kotlin
            .runCatching {
              PackPreviewIdExclusions.fromArgs(
                listOf("pack", "--exclude-preview-id-file", missing.path),
                noEnv,
              )
            }
            .exceptionOrNull()
        assertEquals(true, e is IllegalStateException)
        assertEquals(true, e!!.message!!.contains("not a readable file"))
      }

      test("no flag and no env yields no patterns") {
        assertEquals(
          emptyList(),
          PackPreviewIdExclusions.fromArgs(listOf("pack", "--module", "app"), noEnv),
        )
      }

      test("repeatable flag collects every value") {
        val args = listOf("--exclude-preview-id", "Foo_Dark", "--exclude-preview-id", "Bar_Dark")
        assertEquals(listOf("Foo_Dark", "Bar_Dark"), PackPreviewIdExclusions.fromArgs(args, noEnv))
      }

      test("one value may be comma-separated") {
        val args = listOf("--exclude-preview-id", "Foo_Dark, Bar_Dark ,")
        assertEquals(listOf("Foo_Dark", "Bar_Dark"), PackPreviewIdExclusions.fromArgs(args, noEnv))
      }

      test("env var is used when the flag is absent") {
        assertEquals(
          listOf("Foo_Dark", "Bar_Dark"),
          PackPreviewIdExclusions.fromArgs(listOf("pack"), envWith("Foo_Dark,Bar_Dark")),
        )
      }

      test("an explicit flag wins over the env var rather than merging") {
        assertEquals(
          listOf("Foo_Dark"),
          PackPreviewIdExclusions.fromArgs(
            listOf("--exclude-preview-id", "Foo_Dark"),
            envWith("Everything_Dark"),
          ),
        )
      }

      test("env var name is the Gradle property's ORG_GRADLE_PROJECT form") {
        assertEquals("ORG_GRADLE_PROJECT_composePreview.idExclude", PackPreviewIdExclusions.ENV_VAR)
      }

      test("row labels come from their own flag and env var") {
        val args =
          listOf("--exclude-preview-row", "Dark, ExtraDark", "--exclude-preview-id", "Foo_Dark")
        assertEquals(listOf("Dark", "ExtraDark"), PackPreviewIdExclusions.rowsFromArgs(args, noEnv))
        // The two axes are independent: an id pattern never lands in the row list, or a pack would
        // skip
        // rows it was only asked to skip whole previews for.
        assertEquals(listOf("Foo_Dark"), PackPreviewIdExclusions.fromArgs(args, noEnv))
      }

      test("row labels fall back to the row env var only") {
        val env = { name: String ->
          when (name) {
            PackPreviewIdExclusions.ROW_ENV_VAR -> "Dark"
            PackPreviewIdExclusions.ENV_VAR -> "Foo_Dark"
            else -> null
          }
        }
        assertEquals(listOf("Dark"), PackPreviewIdExclusions.rowsFromArgs(listOf("pack"), env))
        assertEquals(
          "ORG_GRADLE_PROJECT_composePreview.rowExclude",
          PackPreviewIdExclusions.ROW_ENV_VAR,
        )
      }

      test("no patterns retains every id") {
        assertEquals(ids, PackPreviewIdExclusions.retain(ids, emptyList()))
        assertEquals(ids, PackPreviewIdExclusions.retain(ids, listOf(" ", "")))
      }

      test("an exact pattern drops that id") {
        assertEquals(
          listOf("Foo_Light", "FooLarge_Dark", "Bar_Light"),
          PackPreviewIdExclusions.retain(ids, listOf("Foo_Dark")),
        )
      }

      test("a plain pattern also matches as a substring, like the plugin's matchesId") {
        // The render-side filter (PreviewNameFilter.matchesId) substring-matches a glob-free
        // pattern,
        // so
        // this must too — otherwise a plain pattern would thin the render but not the semantics
        // pass.
        assertEquals(
          listOf("Foo_Light", "Bar_Light"),
          PackPreviewIdExclusions.retain(ids, listOf("_Dark")),
        )
      }

      test("a glob drops the whole family") {
        assertEquals(
          listOf("Foo_Light", "Bar_Light"),
          PackPreviewIdExclusions.retain(ids, listOf("*_Dark")),
        )
      }

      test("matching is case-sensitive") {
        assertEquals(ids, PackPreviewIdExclusions.retain(ids, listOf("foo_dark")))
      }

      test("a substring pattern is as wide as it reads") {
        // `Foo` matches `Foo_Light`, `Foo_Dark` AND `FooLarge_Dark` — the same width the
        // render-side
        // filter gives it. Reach for a glob (`Foo_*`) when that's not what you meant.
        assertEquals(listOf("Bar_Light"), PackPreviewIdExclusions.retain(ids, listOf("Foo")))
      }

      test("an anchored pattern drops only the id it names, not its fan-out") {
        // Issue #3559: ids are hierarchical, so a base id is a substring of its own variants.
        // Unanchored, excluding a base id also dropped every variant of it — which is what silently
        // cost a sharded render three quarters of its captures.
        val ids =
          listOf("FilledButton_Light", "FilledButton_Light_VARIANT_off", "FilledButton_Dark")

        assertEquals(
          listOf("FilledButton_Dark"),
          PackPreviewIdExclusions.retain(ids, listOf("FilledButton_Light")),
        )
        assertEquals(
          listOf("FilledButton_Light_VARIANT_off", "FilledButton_Dark"),
          PackPreviewIdExclusions.retain(ids, listOf("=FilledButton_Light")),
        )
      }

      // --- --id-file: the include-side twin (the composePreviewBundle failure) ---
      test("an id file carries a comma-bearing id intact") {
        val f = fileWith(commaBearingIds)
        assertEquals(
          commaBearingIds,
          PackPreviewIdExclusions.idFileFromArgs(listOf("pack", "--id-file", f.path))!!.let(
            PackPreviewIdExclusions::linesOf,
          ),
        )
      }

      test("no --id-file yields null, leaving --id in charge") {
        assertEquals(null, PackPreviewIdExclusions.idFileFromArgs(listOf("pack", "--id", "Foo")))
      }

      /**
       * The live failure: `--id` comma-splits, so the first fragment is what `composePreviewBundle`
       * reports as `preview id not found`. Pinned so the shattering is a documented behaviour of
       * the flag rather than a surprise.
       *
       * Through [PackPreviewIdExclusions.selectedIds] — the selection `bundle pack` actually makes.
       * This test used to rebuild `args.drop(2).flatMap { it.split(',') }` by hand, which would
       * keep passing if the real parsing stopped splitting, changed its trimming, or lost the
       * file's precedence over the flag: a regression test that cannot see the code it guards.
       */
      test("--id shatters a comma-bearing id into its fragments") {
        val shattered =
          PackPreviewIdExclusions.selectedIds(listOf("pack", "--id", commaBearingIds[0]))
        assertEquals(3, shattered.size)
        assertEquals(
          "ee.schimke.wearm3catalog.remote.CatalogPreviewsKt.CustomShapeRemoteButton_width=227dp",
          shattered[0],
        )
      }

      test("an id file survives the comma that shatters --id, and outranks it") {
        // The two halves the hand-rolled version could not reach: the file keeps a comma-bearing id
        // whole, and having both forms is not a merge — the file wins, because it is the one that
        // survives a comma.
        val file = fileWith(commaBearingIds)
        assertEquals(
          commaBearingIds,
          PackPreviewIdExclusions.selectedIds(listOf("pack", "--id-file", file.path)),
        )
        assertEquals(
          commaBearingIds,
          PackPreviewIdExclusions.selectedIds(
            listOf("pack", "--id", "SomethingElse", "--id-file", file.path),
          ),
        )
      }

      test("repeated --id flags accumulate, and blanks are dropped") {
        assertEquals(
          listOf("Alpha", "Beta", "Gamma"),
          PackPreviewIdExclusions.selectedIds(
            listOf("pack", "--id", " Alpha , Beta ", "--id", "", "--id", "Gamma"),
          ),
        )
      }

      test("no selector at all selects nothing, which the caller reads as every preview") {
        assertEquals(
          emptyList(),
          PackPreviewIdExclusions.selectedIds(listOf("pack", "--out", "x.zip")),
        )
      }

      test("a missing id file fails loudly rather than packing nothing") {
        val missing = java.io.File(tmpRoot, "nope-ids.txt")
        val e =
          kotlin
            .runCatching {
              PackPreviewIdExclusions.linesOf(
                PackPreviewIdExclusions.idFileFromArgs(listOf("pack", "--id-file", missing.path))!!,
              )
            }
            .exceptionOrNull()
        assertEquals(true, e is IllegalStateException)
      }

      // --- an empty file is not "no selection"
      // ------------------------------------------------------
      /**
       * The trap: for BOTH flags an empty list reads as *everything*, not nothing. `--id-file`
       * leaves `-PbundlePreviewIds` unset and `bundle pack` packs the whole catalog; an empty
       * exclusion list excludes nothing and the whole sheet renders. A generated shard file that
       * came out empty would silently do the opposite of what it asked, on every shard, and report
       * success.
       */
      test("a present but empty file is refused rather than read as no selection") {
        for (content in listOf("", "\n", "   \n\t\n   ")) {
          val f = fileWith(emptyList()).apply { writeText(content) }
          val e = kotlin.runCatching { PackPreviewIdExclusions.linesOf(f) }.exceptionOrNull()
          assertEquals(
            true,
            e is IllegalStateException,
            "expected a throw for ${content.length} blank char(s)",
          )
          assertEquals(true, e!!.message!!.contains("contains no preview ids"))
        }
      }

      test("a file with one id among blank lines is still a selection") {
        val f = fileWith(listOf("", "   ", commaBearingIds[0], ""))
        assertEquals(listOf(commaBearingIds[0]), PackPreviewIdExclusions.linesOf(f))
      }

      // --- per-pattern match reporting (issue #5064)
      // ------------------------------------------------
      test("matches reports one entry per pattern, in order, with per-pattern counts") {
        val ids = listOf("Foo_Light", "Foo_Dark", "Bar_Light")

        val matches = PackPreviewIdExclusions.matches(ids, listOf("*_Dark", "Foo*"))

        assertEquals(listOf("*_Dark", "Foo*"), matches.map { it.pattern })
        assertEquals(listOf(1, 2), matches.map { it.matched })
        assertEquals(listOf(3, 3), matches.map { it.total })
      }

      test("a pattern matching nothing reports zero and says why that usually happens") {
        val line =
          PackPreviewIdExclusions.matches(
              listOf("Foo Content with dialog"),
              listOf("*Foo_Content*"),
            )
            .single()
            .line

        assertEquals(true, line.contains("matched 0 of 1 preview(s)"))
        assertEquals(true, line.contains("preview ids keep spaces"))
      }

      test("a short exclusion list is reported one line per pattern") {
        val ids = listOf("Foo_Light", "Foo_Dark")

        val lines =
          PackPreviewIdExclusions.reportLines(
            PackPreviewIdExclusions.matches(ids, listOf("*_Dark", "Nope")),
          )

        assertEquals(listOf(false, true), lines.map { it.warn })
        assertEquals("--exclude-preview-id '*_Dark' matched 1 of 2 preview(s)", lines.first().text)
      }

      test("a generated exclusion list is summarised instead of echoed per pattern") {
        // m3-catalog's shards each passed ~3100 exact ids; one stderr line per id buried the log
        // tail.
        val ids = (1..100).map { "Preview$it" }
        val patterns = ids.map { "=$it" } + (1..25).map { "=Gone$it" }

        val lines =
          PackPreviewIdExclusions.reportLines(
            PackPreviewIdExclusions.matches(ids, patterns),
            detailLimit = 20,
          )

        assertEquals(
          "--exclude-preview-id: 125 pattern(s) over 100 preview(s); 100 matched, 25 matched " +
            "nothing (per-pattern lines are listed only for up to 20 patterns)",
          lines.first().text,
        )
        assertEquals(22, lines.size)
        assertEquals(true, lines.drop(1).all { it.warn })
        assertEquals(true, lines.last().text.contains("and 5 more pattern(s) matched nothing"))
      }

      test("blank patterns are neither applied nor reported") {
        assertEquals(emptyList(), PackPreviewIdExclusions.matches(listOf("Foo"), listOf(" ", "")))
      }

      test("the reported count agrees with what retain actually drops for a single pattern") {
        // One pattern, so overlap cannot explain a difference: if these two disagree, the log is
        // lying.
        val ids = listOf("Foo_Light", "Foo_Dark", "Bar_Dark")
        val pattern = "*_Dark"

        val reported = PackPreviewIdExclusions.matches(ids, listOf(pattern)).single().matched
        val dropped = ids.size - PackPreviewIdExclusions.retain(ids, listOf(pattern)).size

        assertEquals(dropped, reported)
      }
    }
}
