package ee.schimke.composeai.guidelines

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite

val GuidelinesIncludesTest by testSuite {
  testFixture {
    object {
      val packUrl = "https://raw.githubusercontent.com/o/r/v1/compose-ui.guidelines.json"

      val pack =
        """
        {
          "schema": "compose-ui-builder/catalog-guidelines/v1",
          "catalog": "general", "platform": "any", "version": 1,
          "frames": [{"kind": "device"}, {"kind": "unrolled", "heightFactor": 3, "whenScrolls": true}],
          "rules": [
            {"id": "general.everywhere", "kind": "structure", "severity": "info", "guidance": "g",
             "check": "everywhere?", "source": "https://developer.android.com/a"},
            {"id": "general.phone-only", "platforms": ["mobile"], "kind": "structure",
             "severity": "warning", "guidance": "g", "check": "phone?",
             "source": "https://developer.android.com/b"},
            {"id": "general.wear-only", "platforms": ["wear"], "kind": "structure",
             "severity": "warning", "guidance": "g", "check": "wear?",
             "source": "https://developer.android.com/c", "surfaces": ["screen"]},
            {"id": "general.overridden", "kind": "structure", "severity": "info", "guidance": "pack",
             "check": "pack?", "source": "https://developer.android.com/d"},
            {"id": "general.excluded", "kind": "structure", "severity": "info", "guidance": "g",
             "check": "excluded?", "source": "https://developer.android.com/e"},
            {"id": "general.v7", "kind": "structure", "severity": "info", "guidance": "g",
             "check": "v7?", "source": "https://developer.android.com/f",
             "profiles": ["launcher-widgets-v7"]}
          ]
        }
        """
          .trimIndent()

      val packBytes = pack.toByteArray()
      val pin = GuidelinesIncludes.sha256(packBytes)
      val fetched = mutableListOf<String>()

      val fetch: (String) -> ByteArray = { url ->
        fetched += url
        if (url == packUrl) packBytes else error("unexpected $url")
      }

      fun catalog(include: String, platform: String = "wear") =
        """
    {
      "schema": "compose-ui-builder/catalog-guidelines/v1",
      "catalog": "wear-m3", "platform": "$platform", "version": 4,
      "frames": [{"kind": "device"}],
      "rules": [
        {"id": "wear.own", "kind": "visual", "severity": "warning", "guidance": "g",
         "check": "own?", "source": "https://developer.android.com/w"},
        {"id": "general.overridden", "kind": "structure", "severity": "warning",
         "guidance": "catalog", "check": "catalog?", "source": "https://developer.android.com/x"}
      ],
      "includes": [$include]
    }
    """
          .trimIndent()
    }
  }
    .asContextForEach {
      test("a pinned pack is merged by platform, override and exclusion") {
        val loaded =
          CatalogGuidelinesLoader.parse(
            catalog("""{"url": "$packUrl", "sha256": "$pin", "exclude": ["general.excluded"]}"""),
            "wear-m3",
            fetch,
          )
        val guidelines = loaded.guidelines!!
        assertThat(loaded.problem).isNull()
        assertThat(guidelines.rules.map { it.id })
          .containsExactly(
            "general.everywhere",
            "general.wear-only",
            "general.overridden",
            "general.v7",
            "wear.own",
          )
          .inOrder()
        // The catalog's own rule of the same id wins, where the pack's stood.
        assertThat(guidelines.rules.single { it.id == "general.overridden" }.guidance)
          .isEqualTo("catalog")
        // The catalog's device frame is kept once; the pack's unrolled frame is added.
        assertThat(guidelines.frames.map { it.kind })
          .containsExactly("device", "unrolled")
          .inOrder()
        assertThat(guidelines.version).isEqualTo(4)
        assertThat(guidelines.platform).isEqualTo("wear")
        assertThat(fetched).containsExactly(packUrl)
      }

      test("a later pack overrides an earlier one by id, and the catalog overrides both") {
        val formFactorUrl = "https://raw.githubusercontent.com/o/r/v1/wear-compose.guidelines.json"
        val formFactor =
          """
          {"schema": "compose-ui-builder/catalog-guidelines/v1", "catalog": "wear-compose",
           "platform": "wear", "version": 1, "rules": [
            {"id": "general.everywhere", "kind": "structure", "severity": "warning",
             "guidance": "wear", "check": "wear version?", "source": "https://developer.android.com/w"},
            {"id": "general.overridden", "kind": "structure", "severity": "warning",
             "guidance": "wear", "check": "wear version?", "source": "https://developer.android.com/w"}
          ]}
          """
            .trimIndent()
            .toByteArray()
        val includes =
          """{"url": "$packUrl", "sha256": "$pin"},
         {"url": "$formFactorUrl", "sha256": "${GuidelinesIncludes.sha256(formFactor)}"}"""
        val guidelines =
          CatalogGuidelinesLoader.parse(catalog(includes), null) { url ->
              if (url == formFactorUrl) formFactor else fetch(url)
            }
            .guidelines!!
        val byId = guidelines.rules.associateBy { it.id }
        assertThat(byId.getValue("general.everywhere").guidance).isEqualTo("wear")
        assertThat(byId.getValue("general.overridden").guidance).isEqualTo("catalog")
        assertThat(guidelines.rules.map { it.id }).containsNoDuplicates()
        assertThat(guidelines.rules.first().id).isEqualTo("general.everywhere")
      }

      test("a phone catalog takes the phone rules and not the wear ones") {
        val guidelines =
          CatalogGuidelinesLoader.parse(
              catalog("""{"url": "$packUrl", "sha256": "$pin"}""", platform = "mobile"),
              null,
              fetch,
            )
            .guidelines!!
        assertThat(guidelines.rules.map { it.id }).contains("general.phone-only")
        assertThat(guidelines.rules.map { it.id }).doesNotContain("general.wear-only")
      }

      test("an include's profiles narrow only the rules naming none") {
        val guidelines =
          CatalogGuidelinesLoader.parse(
              catalog("""{"url": "$packUrl", "sha256": "$pin", "profiles": ["androidx"]}"""),
              null,
              fetch,
            )
            .guidelines!!
        val byId = guidelines.rules.associateBy { it.id }
        assertThat(byId.getValue("general.everywhere").profiles).containsExactly("androidx")
        assertThat(byId.getValue("general.v7").profiles).containsExactly("launcher-widgets-v7")
        assertThat(byId.getValue("wear.own").profiles).isEmpty()
      }

      test("a pack that does not match its pin refuses the file") {
        val loaded =
          CatalogGuidelinesLoader.parse(
            catalog("""{"url": "$packUrl", "sha256": "${"0".repeat(64)}"}"""),
            null,
            fetch,
          )
        assertThat(loaded.guidelines).isNull()
        assertThat(loaded.problem).contains("does not match its pin")
      }

      test("an include is https and pinned, or nothing is fetched") {
        val http =
          CatalogGuidelinesLoader.parse(
            catalog("""{"url": "http://example.com/p.json", "sha256": "$pin"}"""),
            null,
            fetch,
          )
        assertThat(http.problem).contains("not an https URL")
        val unpinned =
          CatalogGuidelinesLoader.parse(
            catalog("""{"url": "$packUrl", "sha256": "ABC"}"""),
            null,
            fetch,
          )
        assertThat(unpinned.problem).contains("no sha256")
        assertThat(fetched).isEmpty()
      }

      test("a fetch that fails refuses the file rather than checking part of it") {
        val loaded =
          CatalogGuidelinesLoader.parse(
            catalog("""{"url": "$packUrl", "sha256": "$pin"}"""),
            null,
          ) {
            throw java.io.IOException("offline")
          }
        assertThat(loaded.guidelines).isNull()
        assertThat(loaded.problem).contains("could not be read: offline")
      }

      test("includes are not resolved without a fetcher, and packs may not nest") {
        val unresolved =
          CatalogGuidelinesLoader.parse(catalog("""{"url": "$packUrl", "sha256": "$pin"}"""))
        assertThat(unresolved.guidelines).isNull()
        assertThat(unresolved.problem).contains("not resolved")

        val nestingPack =
          pack.replaceFirst(
            "\"rules\"",
            "\"includes\": [{\"url\": \"$packUrl\", \"sha256\": \"$pin\"}], \"rules\"",
          )
        val nestingBytes = nestingPack.toByteArray()
        val nesting =
          CatalogGuidelinesLoader.parse(
            catalog(
              """{"url": "$packUrl", "sha256": "${GuidelinesIncludes.sha256(nestingBytes)}"}""",
            ),
            null,
          ) {
            nestingBytes
          }
        assertThat(nesting.problem).contains("may not nest")
      }

      test("a flat file parses as it always did") {
        val flat = catalog("").replace(",\n  \"includes\": []", "")
        val loaded = CatalogGuidelinesLoader.parse(flat, "wear-m3")
        assertThat(loaded.problem).isNull()
        assertThat(loaded.guidelines!!.rules).hasSize(2)
      }

      test("more includes than the bound refuse the file") {
        val many =
          (1..GuidelinesIncludes.MAX_INCLUDES + 1).joinToString(",") {
            """{"url": "$packUrl", "sha256": "$pin"}"""
          }
        val loaded = CatalogGuidelinesLoader.parse(catalog(many), null, fetch)
        assertThat(loaded.problem).contains("more than")
        assertThat(fetched).isEmpty()
      }
    }
}
