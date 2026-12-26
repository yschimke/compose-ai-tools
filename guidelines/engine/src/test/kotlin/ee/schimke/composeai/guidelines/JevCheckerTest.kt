package ee.schimke.composeai.guidelines

import com.google.common.truth.Truth.assertThat
import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.guidelines.protocol.CatalogGuidelinesV1
import ee.schimke.composeai.guidelines.protocol.GuidelineEvidenceNeedV1
import ee.schimke.composeai.guidelines.protocol.GuidelineRequestV1
import ee.schimke.composeai.guidelines.protocol.GuidelineVerdictV1
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.util.Base64
import java.util.Collections
import javax.imageio.ImageIO
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** The experimental decision-model checker, over a fake decisions API: no network. */
val JevCheckerTest by testSuite {
  testFixture {
    JevCheckerFixture()
  }
    .asContextForEach {
      test("the checker defaults to vision and is parsed by name") {
        val options = GuidelineRunOptions()
        assertThat(options.checker).isEqualTo(GuidelineChecker.VISION)
        assertThat(options.cacheModel).isEqualTo(OpenRouterClient.DEFAULT_MODEL)
        assertThat(GuidelineChecker.parse("jev")).isEqualTo(GuidelineChecker.JEV)
        assertThat(GuidelineChecker.parse(" Vision ")).isEqualTo(GuidelineChecker.VISION)
        assertThat(GuidelineChecker.parse("gpt")).isNull()
        // Neither builder drops what the other set.
        val both =
          options.withChecker(GuidelineChecker.JEV).withRetry(GuidelineRetry(maxAttempts = 1))
        assertThat(both.checker).isEqualTo(GuidelineChecker.JEV)
        assertThat(both.retry.maxAttempts).isEqualTo(1)
        assertThat(both.withChecker(GuidelineChecker.JEV).retry.maxAttempts).isEqualTo(1)
        assertThat(both.answeringModel).isEqualTo(JevTriage.MODEL)
        assertThat(both.cacheModel).startsWith("checker:jev@")
      }

      test("round 0 is minimal - an excerpt, the summary line and the rule's own facts") {
        val model = FakeDecisions()
        jev(model, A11yHost()).run(guidelines, listOf(subject("a")))

        val body = model.bodies.single()
        val state = stateOf(body)
        // The wrapper's signature, not its body.
        val excerpt = state["source_excerpt"]!!.jsonPrimitive.content
        assertThat(excerpt).contains("fun Frame(content: @Composable () -> Unit) {")
        assertThat(excerpt).doesNotContain("Box { content() }")
        // The summary line, not the node list.
        assertThat(state["accessibility"]).isInstanceOf(JsonPrimitive::class.java)
        assertThat(state["accessibility"]!!.jsonPrimitive.content)
          .contains("1 node(s), none scrollable; ATF: 1 ERROR TouchTargetSizeCheck")
        assertThat(state["facts"]!!.jsonPrimitive.content).contains("touch-target 2 (2 flagged)")
        // The touch rule is handed its facts, decisive first.
        val touch =
          questions(body).entries.single { ruleOf(body, it.key) == "touch" }.value.jsonObject
        val facts = touch["instructions"]!!.jsonObject["relevant_facts"].toString()
        assertThat(facts).contains("24dp short of the 48dp minimum touch target")
        assertThat(facts)
          .contains("ATF TouchTargetSizeCheck ERROR on 'Add': measured 24dp, needs 48dp")
        assertThat(touch["criteria"]!!.jsonObject.keys.toList())
          .containsExactly(
            "cannot_tell",
            "needs:a11y",
            "needs:source",
            "needs:facts",
            "not_applicable",
            "fail",
            "pass",
          )
          .inOrder()
        assertThat(touch["criteria"]!!.jsonObject["fail"].toString()).contains("smaller than 48dp")
        // Jev sees the render, so the visual rule is asked too.
        assertThat(questions(body).toString()).contains("glyph")
        assertThat(state["task"]!!.jsonPrimitive.content)
          .contains("Judge from the render (the images after this text)")
        // The 40px render, grown by whole pixels to Jev's least size: 7× is 280×280, 78,400 pixels.
        // Captioned in the text, and sent as a top-level state item after it, where every decisions
        // model reads images.
        assertThat(state["render"]!!.jsonArray.single().jsonPrimitive.content)
          .contains("7.00× its pixels")
        val image = pictureParts(body).single()
        assertThat(image["type"]!!.jsonPrimitive.content).isEqualTo("image_url")
        val url = image["image_url"]!!.jsonObject["url"]!!.jsonPrimitive.content
        assertThat(url).startsWith("data:image/png;base64,")
        val decoded =
          ImageIO.read(
            ByteArrayInputStream(Base64.getDecoder().decode(url.substringAfter("base64,"))),
          )
        assertThat(decoded.width to decoded.height).isEqualTo(280 to 280)
      }

      test("with pictures off, a subject is asked from text alone and its visual rules unchecked") {
        val model = FakeDecisions()
        val checker =
          JevChecker(
              model,
              A11yHost(),
              null,
              GuidelineRunOptions(triage = false).withChecker(GuidelineChecker.JEV),
              System::currentTimeMillis,
            )
            .also { it.sleep = {} }
        assertThat(checker.pictures).isTrue()
        checker.pictures = false
        val run = checker.run(guidelines, listOf(subject("a")))

        val body = model.bodies.single()
        assertThat(stateOf(body).keys).doesNotContain("render")
        assertThat(stateOf(body)["task"]!!.jsonPrimitive.content)
          .contains("You cannot see the render")
        assertThat(questions(body).toString()).doesNotContain("glyph")
        val result = run.results.single()
        assertThat(result.unchecked).containsExactly("clipping")
        assertThat(result.record.verdicts.single { it.ruleId == "clipping" }.reason)
          .isEqualTo(JevChecker.TEXT_ONLY_REASON)
        assertThat(result.record.verdicts.single { it.ruleId == "touch" }.reason)
          .startsWith("Jev (text-only, round 1): ")
        assertThat(run.problems.joinToString("\n")).contains("1 visual rule(s) never asked")
      }

      test(
        "a fail Jev judged from the render says so rather than citing a fact that did not decide it",
      ) {
        val model =
          FakeDecisions(
            answer = { _, rule, key ->
              if (rule == "clipping" && !isNode(key)) "fail" to 0.9 else null
            },
          )
        val result = jev(model, A11yHost()).run(guidelines, listOf(subject("a"))).results.single()
        assertThat(result.record.verdicts.single { it.ruleId == "clipping" }.reason)
          .isEqualTo("Jev (with the render, round 1): judged broken from the render (p 0.90).")
      }

      test("an image-processing outage is asked again, outside the run's retry allowance") {
        val model = ImageDown(down = JevChecker.IMAGE_ATTEMPTS - 1)
        val run = jev(model, A11yHost()).run(guidelines, listOf(subject("a")))
        assertThat(model.withPicture).containsExactly(true, true, true, true)
        val result = run.results.single()
        assertThat(result.failures()).isEmpty()
        assertThat(result.record.verdicts.single { it.ruleId == "clipping" }.verdict)
          .isEqualTo(GuidelineVerdictV1.PASS)
        assertThat(run.problems.joinToString("\n")).doesNotContain("text alone")
      }

      test("a render Jev's image processing never takes is asked from text alone, not failed") {
        val model = ImageDown(down = Int.MAX_VALUE)
        val run = jev(model, A11yHost()).run(guidelines, listOf(subject("a")))
        // Every try with the picture, then once without it.
        assertThat(model.withPicture)
          .containsExactlyElementsIn(List(JevChecker.IMAGE_ATTEMPTS) { true } + false)
          .inOrder()
        val result = run.results.single()
        assertThat(result.failures()).isEmpty()
        assertThat(result.record.verdicts.single { it.ruleId == "clipping" }.reason)
          .isEqualTo(JevChecker.IMAGE_DOWN_REASON)
        assertThat(result.record.verdicts.single { it.ruleId == "touch" }.reason)
          .startsWith("Jev (text-only, round 1): ")
        assertThat(run.problems.joinToString("\n"))
          .contains("1 preview(s) were asked from text alone")
      }

      test("a recheck asks the vision model only what Jev left unsure, and takes its verdict") {
        val model =
          JevThenVision(
            jevAnswers = { _, rule, key ->
              when {
                isNode(key) -> null
                rule == "clipping" -> "pass" to 0.6
                rule == "described" -> "cannot_tell" to 0.7
                else -> "pass" to 0.95
              }
            },
            vision = "fail",
          )
        val run = rechecking(model).run(guidelines, listOf(subject("a")))

        // One vision request, for the two rules Jev was unsure of, not the one it settled.
        assertThat(model.models).containsExactly("big/vision")
        assertThat(model.asked.single().rules.asked.map { it.id })
          .containsExactly("clipping", "described")
        val result = run.results.single()
        val clipping = result.record.verdicts.single { it.ruleId == "clipping" }
        assertThat(clipping.verdict).isEqualTo(GuidelineVerdictV1.FAIL)
        assertThat(clipping.reason).startsWith("Rechecked by big/vision (Jev: pass p 0.60): ")
        assertThat(result.record.verdicts.single { it.ruleId == "described" }.reason)
          .startsWith("Rechecked by big/vision (Jev: undecided): ")
        // Jev's firm answer stands.
        assertThat(result.record.verdicts.single { it.ruleId == "touch" }.reason)
          .startsWith("Jev (")
        assertThat(result.unchecked).isEmpty()
        assertThat(result.jev).isNotNull()
        assertThat(run.costUsd).isGreaterThan(0.01)
        assertThat(run.recheckModel).isEqualTo("big/vision")
        assertThat(run.recheckCostUsd).isWithin(1e-9).of(0.01)
        assertThat(run.recheckRequests).isEqualTo(1)
        assertThat(run.problems.joinToString("\n"))
          .contains("(1 request(s), $0.0100; Jev's own pass cost $")
        val problems = run.problems.joinToString("\n")
        assertThat(problems).contains("2 rule verdict(s) on 1 preview(s)")
        assertThat(problems).contains("2 changed, 0 still unchecked")
        assertThat(problems).doesNotContain("were left unchecked (")
      }

      test("a recheck with nothing unsure asks no vision model") {
        val model =
          JevThenVision(
            jevAnswers = { _, _, key -> if (isNode(key)) null else "pass" to 0.95 },
            vision = "fail",
          )
        val run = rechecking(model).run(guidelines, listOf(subject("a")))
        assertThat(model.asked).isEmpty()
        assertThat(
            run.results.single().record.verdicts.all { it.verdict == GuidelineVerdictV1.PASS },
          )
          .isTrue()
      }

      test("a render that is not an image is asked from text alone") {
        val model = FakeDecisions()
        val blind =
          subject("a")
            .copy(pictures = listOf(SubjectPicture("device", byteArrayOf(1, 2, 3), 40, 40)))
        val result = jev(model, A11yHost()).run(guidelines, listOf(blind)).results.single()
        assertThat(stateOf(model.bodies.single()).keys).doesNotContain("render")
        assertThat(result.record.verdicts.single { it.ruleId == "clipping" }.reason)
          .isEqualTo(JevChecker.TEXT_ONLY_REASON)
      }

      test("pictures are fitted into Jev's image limits") {
        fun fits(w: Int, h: Int): JevPictures.Layout {
          val layout = JevPictures.layout(w, h)
          assertThat(layout.canvasWidth).isIn(280..1_568)
          assertThat(layout.canvasHeight).isIn(280..1_568)
          assertThat(layout.canvasWidth.toLong() * layout.canvasHeight).isIn(78_400L..2_458_624L)
          assertThat(layout.width).isAtMost(layout.canvasWidth)
          assertThat(layout.height).isAtMost(layout.canvasHeight)
          return layout
        }
        // Already inside: untouched.
        fits(454, 454).let {
          assertThat(it.scale).isEqualTo(1.0)
          assertThat(it.padded).isFalse()
        }
        // A phone screen: shrunk to the longest side Jev reads.
        fits(1_080, 2_400).let {
          assertThat(it.scale).isLessThan(1.0)
          assertThat(it.height).isEqualTo(1_568)
          assertThat(it.padded).isFalse()
        }
        // A small icon: grown by a whole factor.
        fits(48, 48).let {
          assertThat(it.scale).isEqualTo(6.0)
          assertThat(it.padded).isFalse()
        }
        // A long, thin strip: shrunk along its length, padded across it.
        fits(4_000, 40).let { assertThat(it.padded).isTrue() }
        // A short row: grown as far as its length allows, then padded.
        fits(1_000, 100).let {
          assertThat(it.scale).isEqualTo(1.0)
          assertThat(it.padded).isTrue()
        }
        fits(1, 1)
        fits(3_000, 3_000)
      }

      test("a fail carries the decisive fact as its reason and the fact's node") {
        val model =
          FakeDecisions(
            answer = { _, rule, key ->
              if (rule == "touch" && !isNode(key)) "fail" to 0.88 else null
            },
          )
        val run = jev(model, A11yHost()).run(guidelines, listOf(subject("a")))
        val fail = run.results.single().failures().single()
        assertThat(fail.ruleId).isEqualTo("touch")
        assertThat(fail.nodeIds).containsExactly("add")
        assertThat(fail.reason).startsWith("Jev (with the render, round 1): ")
        assertThat(fail.reason).contains("48dp")
        val record = run.results.single().record
        assertThat(record.model).isEqualTo(JevTriage.MODEL)
        assertThat(record.servedModel).isEqualTo("typesafe/jev-1.13-20260917")
        assertThat(record.provider).isEqualTo("TypeSafe")
        assertThat(record.costUsd).isWithin(1e-12).of(0.00002)
        val trace = run.results.single().jev!!
        assertThat(trace.rounds).isEqualTo(1)
        assertThat(trace.rules.single { it.ruleId == "touch" }.facts)
          .contains(GuidelineFacts.TOUCH_TARGET)
      }

      test("a rule that asks for a11y is re-asked alone with the full nodes, fetched for it only") {
        val host = A11yHost(inHand = false)
        val model =
          FakeDecisions(
            answer = { body, rule, key ->
              val full = stateOf(body)["accessibility"] is JsonObject
              when {
                isNode(key) -> if (full && name(body) == "a") "add" to 0.8 else null
                rule == "described" && name(body) == "a" && !full -> "needs:a11y" to 0.7
                rule == "described" && name(body) == "a" -> "fail" to 0.8
                else -> null
              }
            },
          )
        val run = jev(model, host).run(guidelines, listOf(subject("a"), subject("b")))

        // Round 0 had nothing in hand: no fetch, and the state says so.
        val first = model.bodies.first { name(it) == "a" }
        assertThat(stateOf(first)["accessibility"]!!.jsonPrimitive.content).isEqualTo("not fetched")
        // One prefetch, for the subject that asked only.
        assertThat(host.prefetched).containsExactly(setOf("a"))
        val followUp = model.bodies.filter { name(it) == "a" }[1]
        assertThat(followUp["state"].toString()).contains("add | Button | Add")
        assertThat(questions(followUp).keys.mapNotNull { ruleOf(followUp, it) })
          .containsExactly("described")
        assertThat(model.bodies.count { name(it) == "b" }).isEqualTo(1)

        val a = run.results.single { it.previewId == "a" }
        val fail = a.failures().single()
        assertThat(fail.ruleId).isEqualTo("described")
        assertThat(fail.nodeIds).containsExactly("add")
        assertThat(fail.reason).startsWith("Jev (with the render, round 2)")
        assertThat(a.jev!!.rules.single { it.ruleId == "described" }.requested)
          .containsExactly("a11y")
        assertThat(run.problems.joinToString("\n")).contains("Jev asked for more evidence: a11y ×1")
      }

      test(
        "cannot_tell asks for everything still offered, and is unchecked only after the last round",
      ) {
        val model =
          FakeDecisions(
            answer = { _, rule, key ->
              if (rule == "described" && !isNode(key)) "cannot_tell" to 0.7 else null
            },
          )
        val run = jev(model, A11yHost(), rounds = 1).run(guidelines, listOf(subject("a")))

        assertThat(model.bodies).hasSize(2)
        val last = model.bodies[1]
        assertThat(last["state"].toString()).contains("add | Button | Add")
        assertThat(stateOf(last).keys).contains("source")
        // The last round offers nothing more: decide, or cannot_tell.
        val options = questions(last).values.first().jsonObject["criteria"]!!.jsonObject.keys
        assertThat(options.none { it.startsWith("needs:") }).isTrue()

        val result = run.results.single()
        // The visual rule was asked of the render, and answered.
        assertThat(result.unchecked).containsExactly("described")
        val described = result.record.verdicts.single { it.ruleId == "described" }
        assertThat(described.verdict).isEqualTo(GuidelineVerdictV1.NEEDS_EVIDENCE)
        assertThat(described.reason).startsWith(JevChecker.UNDECIDED_REASON)
        assertThat(described.reason).contains("from the render and the text after 2 round(s)")
        assertThat(result.record.verdicts.single { it.ruleId == "clipping" }.verdict)
          .isEqualTo(GuidelineVerdictV1.PASS)
        assertThat(result.failures()).isEmpty()
        val problems = run.problems.joinToString("\n")
        assertThat(problems).contains("1 rule verdict(s) on 1 preview(s)")
        assertThat(problems).contains("0 visual rule(s) never asked")
        assertThat(problems).contains("set-scoped rule(s) were not asked")
      }

      test("a weak answer is not taken as a verdict") {
        val model =
          FakeDecisions(
            answer = { _, rule, key ->
              if (rule == "touch" && !isNode(key)) "pass" to 0.4 else null
            },
          )
        val result = jev(model, rounds = 0).run(guidelines, listOf(subject("a"))).results.single()
        assertThat(result.unchecked).contains("touch")
        assertThat(result.record.verdicts.single { it.ruleId == "touch" }.reason)
          .startsWith(JevChecker.UNDECIDED_REASON)
      }

      test("the full-a11y-up-front path is an internal option, off by default") {
        val host = A11yHost(inHand = false)
        val model = FakeDecisions()
        val checker =
          JevChecker(
            model,
            host,
            null,
            GuidelineRunOptions(triage = false).withChecker(GuidelineChecker.JEV),
            System::currentTimeMillis,
          )
        assertThat(checker.a11yUpFront).isFalse()
        checker.a11yUpFront = true
        checker.run(guidelines, listOf(subject("a")))
        assertThat(host.prefetched).containsExactly(setOf("a"))
        assertThat(model.bodies.single()["state"].toString()).contains("add | Button | Add")
      }

      test("vision and jev results never answer for each other, and the trace survives the cache") {
        val dir = Files.createTempDirectory("jev-cache").toFile()
        try {
          val cache = GuidelineResultCache(dir)
          // Jev cannot tell the visual rule: the one verdict left unchecked.
          jev(
              FakeDecisions(
                answer = { _, rule, key ->
                  if (rule == "clipping" && !isNode(key)) "cannot_tell" to 0.7 else null
                },
              ),
              cache = cache,
              rounds = 0,
            )
            .run(guidelines, listOf(subject("a")))
          val options = GuidelineRunOptions(triage = false)
          assertThat(cache.get(subject("a"), guidelines, options.cacheModel)).isNull()
          val jevOptions = options.withChecker(GuidelineChecker.JEV)
          assertThat(cache.get(subject("a"), guidelines, jevOptions.cacheModel)).isNotNull()
          assertThat(jevOptions.cacheModel).isNotEqualTo(options.cacheModel)

          val again = FakeDecisions()
          val run = jev(again, cache = cache).run(guidelines, listOf(subject("a")))
          assertThat(again.bodies).isEmpty()
          assertThat(run.results.single().fromCache).isTrue()
          assertThat(run.results.single().jev).isNotNull()
          // A run answered wholly from the cache still says what it left unchecked.
          val problems = run.problems.joinToString("\n")
          assertThat(problems).contains("1 rule verdict(s) on 1 preview(s)")
          assertThat(problems).contains("set-scoped rule(s) were not asked")
        } finally {
          dir.deleteRecursively()
        }
      }

      test("answers to questions nobody asked are dropped and counted") {
        val model =
          object : GuidelineModel {
            override fun complete(request: GuidelineRequestV1, model: String) = error("unused")

            override fun decide(body: JsonObject) =
              ModelResponse(
                200,
                """{"model":"typesafe/jev-1.13","answers":{
              "r1":{"type":"choice","choice":"pass","probabilities":{"pass":0.9}},
              "r2":{"type":"choice","choice":"pass","probabilities":{"pass":0.9}},
              "clipping":{"type":"choice","choice":"fail","probabilities":{"fail":0.9}}},
              "usage":{"input_tokens":1,"output_tokens":1}}""",
              )
          }
        val run = jev(model, rounds = 0).run(guidelines, listOf(subject("a")))
        assertThat(run.results.single().record.verdicts.map { it.ruleId })
          .containsExactly("described", "touch", "clipping")
        assertThat(run.results.single().failures()).isEmpty()
        assertThat(run.problems.joinToString("\n")).contains("1 answer(s) named a question")
      }

      test("a failed request is retried, then reported pending rather than passed") {
        val flaky = FakeDecisions(status = { call -> if (call == 1) 503 else 200 })
        val ok = jev(flaky).run(guidelines, listOf(subject("a")))
        assertThat(flaky.bodies).hasSize(2)
        assertThat(ok.failedRequests).isEqualTo(0)

        val down = FakeDecisions(status = { 401 })
        val run = jev(down).run(guidelines, listOf(subject("a")))
        assertThat(down.bodies).hasSize(1)
        assertThat(run.failedRequests).isEqualTo(1)
        assertThat(run.results.single().pending).isTrue()
        assertThat(run.results.single().unchecked).containsExactly("described", "touch", "clipping")
      }

      test("a failure with no cost does not price the pool for the requests waiting on it") {
        // The first reply is a 503 with no usage: the next requests must still go one at a time
        // until a priced reply, so the cap is not crossed by requests reserved at zero.
        val model = FakeDecisions(status = { call -> if (call == 1) 503 else 200 })
        val checker =
          JevChecker(
            model,
            GuidelineEvidenceHost.None,
            null,
            GuidelineRunOptions(triage = false, maxCostUsd = 0.00003)
              .withChecker(GuidelineChecker.JEV),
            System::currentTimeMillis,
          )
        checker.sleep = {}
        checker.parallelism = 4
        val run = checker.run(guidelines, (1..8).map { subject("c$it") })
        // The failed one, its retry (priced at 0.00002), and nothing more under a 0.00003 cap.
        assertThat(model.bodies).hasSize(2)
        assertThat(run.costUsd).isAtMost(0.00003)
      }

      test("a subject only set rules apply to is not reported as checked") {
        val setOnly =
          CatalogGuidelinesLoader.parse(
              """
          {"schema": "compose-ui-builder/catalog-guidelines/v1", "catalog": "wear-m3",
           "platform": "wear", "version": 1, "rules": [
            {"id": "consistent", "kind": "structure", "severity": "info", "guidance": "g",
             "check": "one primary?", "source": "https://developer.android.com/e", "scope": "set"}
          ]}
          """,
            )
            .guidelines!!
        val model = FakeDecisions()
        val run = jev(model).run(setOnly, listOf(subject("a")))
        assertThat(model.bodies).isEmpty()
        assertThat(run.results.single().noRules).contains("only set-scoped rules")
      }

      test("under a cap, never-checked subjects are asked before stale ones") {
        val dir = Files.createTempDirectory("jev-order").toFile()
        try {
          val cache = GuidelineResultCache(dir)
          // `old` was checked once, under another render: stale now.
          jev(FakeDecisions(), cache = cache).run(guidelines, listOf(subject("old")))
          val changed = subject("old").copy(renderHash = "h-old-2")
          val model = FakeDecisions()
          val checker =
            JevChecker(
              model,
              GuidelineEvidenceHost.None,
              cache,
              GuidelineRunOptions(triage = false, maxCostUsd = 0.00003)
                .withChecker(GuidelineChecker.JEV),
              System::currentTimeMillis,
            )
          checker.parallelism = 4
          val run = checker.run(guidelines, listOf(changed, subject("new")))
          assertThat(model.bodies.map { name(it) }).containsExactly("new")
          assertThat(run.results.single { it.previewId == "old" }.pending).isTrue()
        } finally {
          dir.deleteRecursively()
        }
      }

      test("a subject split into chunks keeps the verdicts of a chunk asked before the cap") {
        // Thirty rules with long guidance: more than one request's worth of questions.
        val long = "x".repeat(8_000)
        val many =
          CatalogGuidelinesLoader.parse(
              """
          {"schema": "compose-ui-builder/catalog-guidelines/v1", "catalog": "wear-m3",
           "platform": "wear", "version": 1, "rules": [""" +
                (1..30).joinToString(",") { i ->
                  """{"id": "rule$i", "kind": "structure", "severity": "info", "guidance": "$long",
                  "check": "check $i?", "source": "https://developer.android.com/r$i"}"""
                } +
                "]}",
            )
            .guidelines!!
        val model = FakeDecisions()
        val checker =
          JevChecker(
            model,
            GuidelineEvidenceHost.None,
            null,
            GuidelineRunOptions(triage = false, maxCostUsd = 0.00003)
              .withChecker(GuidelineChecker.JEV),
            System::currentTimeMillis,
          )
        val result = checker.run(many, listOf(subject("a"))).results.single()
        assertThat(model.bodies).hasSize(1)
        val asked = questions(model.bodies.single()).keys.count { !isNode(it) }
        assertThat(asked).isLessThan(30)
        val passed = result.record.verdicts.count { it.verdict == GuidelineVerdictV1.PASS }
        assertThat(passed).isEqualTo(asked)
        assertThat(result.unchecked).hasSize(30 - asked)
        assertThat(result.pending).isFalse()
      }

      test("a rate limit pauses every worker for the wait the server asked") {
        val waits = Collections.synchronizedList(mutableListOf<Long>())
        var calls = 0
        val inner = FakeDecisions()
        val limited =
          object : GuidelineModel by inner {
            override fun decide(body: JsonObject): ModelResponse {
              if (synchronized(this) { calls++ } == 0) {
                return ModelResponse(429, """{"error":{"message":"rate limited"}}""").also {
                  it.retryAfterMillis = 40
                }
              }
              return inner.decide(body)
            }
          }
        val engine = jev(limited)
        engine.sleep = {
          waits += it
          Thread.sleep(it)
        }
        val run = engine.run(guidelines, (1..3).map { subject("c$it") })
        assertThat(run.failedRequests).isEqualTo(0)
        assertThat(inner.bodies).hasSize(3)
        // The pause was waited out, not a per-request backoff.
        assertThat(waits).isNotEmpty()
        assertThat(waits.all { it <= 40 }).isTrue()
      }

      test("a Retry-After past the retry ceiling pauses no one") {
        val inner = FakeDecisions()
        var calls = 0
        val limited =
          object : GuidelineModel by inner {
            override fun decide(body: JsonObject): ModelResponse {
              if (synchronized(this) { calls++ } == 0) {
                return ModelResponse(429, """{"error":{"message":"rate limited"}}""").also {
                  it.retryAfterMillis = 3_600_000
                }
              }
              return inner.decide(body)
            }
          }
        val waits = Collections.synchronizedList(mutableListOf<Long>())
        val engine = jev(limited)
        engine.sleep = { waits += it }
        val run = engine.run(guidelines, (1..3).map { subject("c$it") })
        // The hour is not waited, by the request that met it or by any other: that one fails, the
        // rest are asked.
        assertThat(waits.none { it > 60_000 }).isTrue()
        assertThat(run.failedRequests).isEqualTo(1)
        assertThat(inner.bodies).hasSize(2)
      }

      test("a host that throws for one preview fails that preview alone") {
        val host =
          object : GuidelineEvidenceHost {
            override val available = listOf(PreviewGuidelineRequests.KIND_A11Y)

            override fun available(previewId: String): List<String> =
              if (previewId == "bad") error("no data for $previewId") else available
          }
        val model = FakeDecisions()
        val run = jev(model, host).run(guidelines, listOf(subject("good"), subject("bad")))
        assertThat(run.results.single { it.previewId == "good" }.pending).isFalse()
        assertThat(run.results.single { it.previewId == "bad" }.pending).isTrue()
        assertThat(run.failedEvidence).isEqualTo(1)
        assertThat(run.failedRequests).isEqualTo(0)
        assertThat(model.bodies.map { name(it) }).containsExactly("good")
      }

      test("a fetch that throws fails the previews it was for, not silently") {
        val host =
          object : GuidelineEvidenceHost {
            override val available = listOf(PreviewGuidelineRequests.KIND_A11Y)

            override fun prefetch(needs: Map<String, List<GuidelineEvidenceNeedV1>>) =
              error("daemon gone")
          }
        val model =
          FakeDecisions(
            answer = { _, rule, key ->
              if (rule == "touch" && !isNode(key)) "needs:a11y" to 0.8 else null
            },
          )
        val run = jev(model, host).run(guidelines, listOf(subject("a"), subject("b")))
        // One batched fetch failed: one evidence failure, however many previews it was for, and no
        // model request is reported failed.
        assertThat(run.failedEvidence).isEqualTo(1)
        assertThat(run.failedRequests).isEqualTo(0)
        assertThat(run.problems.joinToString("\n"))
          .contains("the evidence host's fetch for 2 preview(s) failed: daemon gone (a, b)")
        val result = run.results.single { it.previewId == "a" }
        // What round 0 decided stands; the rule waiting on the fetch is unchecked, not passed.
        assertThat(result.unchecked).contains("touch")
        assertThat(result.record.verdicts.single { it.ruleId == "described" }.verdict)
          .isEqualTo(GuidelineVerdictV1.PASS)
      }

      test("a host summary that throws while a round is built is an evidence failure") {
        val host =
          object : GuidelineEvidenceHost {
            override val available = emptyList<String>()

            override fun summary(previewId: String): String? =
              if (previewId == "bad") error("summary broke") else null
          }
        val model = FakeDecisions()
        val run = jev(model, host).run(guidelines, listOf(subject("good"), subject("bad")))
        assertThat(run.failedEvidence).isEqualTo(1)
        assertThat(run.failedRequests).isEqualTo(0)
        assertThat(run.results.single { it.previewId == "bad" }.pending).isTrue()
      }

      test("subjects are asked in parallel and each gets its own answers") {
        val model =
          FakeDecisions(
            answer = { body, rule, key ->
              if (name(body) == "c3" && rule == "touch" && !isNode(key)) "fail" to 0.9 else null
            },
          )
        val subjects = (1..9).map { subject("c$it") }
        val run = jev(model).run(guidelines, subjects)
        assertThat(model.bodies).hasSize(9)
        assertThat(run.results.map { it.previewId })
          .containsExactlyElementsIn(subjects.map { it.previewId })
        assertThat(run.results.filter { it.failures().isNotEmpty() }.map { it.previewId })
          .containsExactly("c3")
        assertThat(run.costUsd).isWithin(1e-12).of(9 * 0.00002)
      }

      test("a key at its spending limit stops every later request and says so") {
        val model = FakeDecisions(status = { 402 })
        val checker =
          JevChecker(
            model,
            GuidelineEvidenceHost.None,
            null,
            GuidelineRunOptions(triage = false).withChecker(GuidelineChecker.JEV),
            System::currentTimeMillis,
          )
        checker.parallelism = 1
        val run = checker.run(guidelines, (1..4).map { subject("k$it") })
        assertThat(model.bodies).hasSize(1)
        assertThat(run.keyLimitReached).isTrue()
        assertThat(run.failedRequests).isEqualTo(0)
        assertThat(run.results.all { it.pending }).isTrue()
        assertThat(run.problems.joinToString("\n")).contains("spending limit is reached")
      }

      test("the cost cap stops asking, even with requests in parallel") {
        val model = FakeDecisions()
        val checker =
          JevChecker(
            model,
            GuidelineEvidenceHost.None,
            null,
            GuidelineRunOptions(triage = false, maxCostUsd = 0.00003)
              .withChecker(GuidelineChecker.JEV),
            System::currentTimeMillis,
          )
        // Four at once: before the first answer the price is unknown, so the others wait for it
        // rather than all reserving at zero and crossing the cap together.
        checker.parallelism = 4
        val run = checker.run(guidelines, (1..8).map { subject("c$it") })
        assertThat(model.bodies).hasSize(1)
        assertThat(run.results.count { it.pending }).isEqualTo(7)
        assertThat(run.problems.joinToString("\n")).contains("the cost cap")
      }
    }
}

/** A host holding accessibility data: [inHand] without fetching, as a staged handoff does. */
private class A11yHost(val inHand: Boolean = true) : GuidelineEvidenceHost {
  val prefetched = mutableListOf<Set<String>>()
  private val fetched = mutableSetOf<String>()

  override val available = listOf(PreviewGuidelineRequests.KIND_A11Y)

  override fun prefetch(needs: Map<String, List<GuidelineEvidenceNeedV1>>) {
    prefetched += needs.keys
    fetched += needs.keys
  }

  override fun summary(previewId: String): String? =
    if (inHand || previewId in fetched)
      PreviewGuidelineRequests.a11ySummary(nodes(previewId), checks(previewId))
    else null

  // A 24dp icon button: 24px at one pixel a dp.
  override fun nodes(previewId: String) =
    listOf(PreviewNode("add", "Button", "Add", 1, 1, 25, 25, listOf("clickable")))

  override fun checks(previewId: String) =
    listOf(
      PreviewCheck(
        "TouchTargetSizeCheck",
        "ERROR",
        "This item's height is 24dp. Consider making the height of this touch target 48dp or " +
          "larger.",
        "Add",
        "1,1,25,25",
      ),
    )
}

private class JevCheckerFixture {
  val guidelines: CatalogGuidelinesV1 =
    CatalogGuidelinesLoader.parse(
        """
        {
          "schema": "compose-ui-builder/catalog-guidelines/v1",
          "catalog": "wear-m3", "platform": "wear", "version": 6,
          "rules": [
            {"id": "described", "kind": "structure", "severity": "warning", "guidance": "label icons",
             "check": "Does every icon-only control carry a content description?",
             "source": "https://developer.android.com/a"},
            {"id": "touch", "kind": "structure", "severity": "warning", "guidance": "48dp",
             "check": "Is the tap area of every tappable control at least 48dp?",
             "source": "https://developer.android.com/t"},
            {"id": "clipping", "kind": "visual", "severity": "warning", "guidance": "whole",
             "check": "Is every glyph drawn whole?", "source": "https://developer.android.com/c"},
            {"id": "consistent", "kind": "visual", "severity": "info", "guidance": "g",
             "check": "one primary?", "source": "https://developer.android.com/e", "scope": "set"}
          ]
        }
        """,
      )
      .guidelines!!

  val png: ByteArray =
    ByteArrayOutputStream()
      .also { ImageIO.write(BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB), "png", it) }
      .toByteArray()

  /** A decisions API answering each question with [answer]'s choice for it, else `pass`. */
  inner class FakeDecisions(
    val answer: (body: JsonObject, rule: String?, key: String) -> Pair<String, Double>? =
      { _, _, _ ->
        null
      },
    val status: (call: Int) -> Int = { 200 },
  ) : GuidelineModel {
    val bodies: MutableList<JsonObject> = Collections.synchronizedList(mutableListOf())

    override fun complete(request: GuidelineRequestV1, model: String): ModelResponse =
      error("the jev checker must not ask the vision model")

    override fun decide(body: JsonObject): ModelResponse {
      bodies += body
      val call = bodies.size
      val code = status(call)
      if (code !in 200..299) return ModelResponse(code, """{"error":{"message":"busy"}}""")
      val answers =
        questions(body).keys.joinToString(",") { key ->
          val rule = ruleOf(body, key.removeSuffix("_node"))
          val (choice, p) =
            answer(body, rule, key)
              ?: if (isNode(key)) JevRuleRequests.NO_NODE to 0.9 else "pass" to 0.9
          """"$key":{"type":"choice","choice":"$choice","confidence":$p,
             "probabilities":{"$choice":$p}}"""
        }
      return ModelResponse(
        200,
        """{"id":"gen-dec-$call","model":"typesafe/jev-1.13-20260917","provider":"TypeSafe",
           "answers":{$answers},"usage":{"input_tokens":400,"output_tokens":20,"cost":0.00002}}""",
      )
    }
  }

  /** A decisions API whose image processing answers 503 for the first [down] requests with one. */
  inner class ImageDown(val down: Int) : GuidelineModel {
    val inner = FakeDecisions()
    var refused = 0
    val withPicture = mutableListOf<Boolean>()

    override fun complete(request: GuidelineRequestV1, model: String): ModelResponse =
      error("the jev checker must not ask the vision model")

    override fun decide(body: JsonObject): ModelResponse {
      val picture = pictureParts(body).isNotEmpty()
      withPicture += picture
      if (picture && refused < down) {
        refused++
        return ModelResponse(
          503,
          """{"error":{"message":"HTTP 503: {\"detail\":{\"error_type\":\"api_usage_error\",""" +
            """\"message\":\"Image processing is unavailable.\"}}","code":503}}""",
        )
      }
      return inner.decide(body)
    }
  }

  /**
   * Jev through [jevAnswers], and a vision model answering every rule it is asked with [vision].
   */
  inner class JevThenVision(
    jevAnswers: (body: JsonObject, rule: String?, key: String) -> Pair<String, Double>?,
    val vision: String,
  ) : GuidelineModel {
    val jev = FakeDecisions(answer = jevAnswers)
    val asked = mutableListOf<GuidelineRequestV1>()
    val models = mutableListOf<String>()

    override fun complete(request: GuidelineRequestV1, model: String): ModelResponse {
      asked += request
      models += model
      val content =
        """{"verdicts":[""" +
          request.rules.asked.joinToString(",") {
            """{"subjectId":"s1","ruleId":"${it.id}","verdict":"$vision","confidence":0.9,""" +
              """"nodeIds":[],"reason":"seen.","needs":[],"regions":[]}"""
          } +
          """],"others":[]}"""
      val reply =
        """{"id":"gen-v","model":"vision","provider":"P","usage":{"cost":0.01},""" +
          """"choices":[{"message":{"content":${JsonPrimitive(content)}}}]}"""
      return ModelResponse(200, reply)
    }

    override fun decide(body: JsonObject): ModelResponse = jev.decide(body)
  }

  fun subject(id: String) =
    PreviewSubject(
      previewId = id,
      label = id,
      renderHash = "h-$id",
      // 40px at 40dp: one pixel a dp, so node sizes read straight off their bounds.
      pictures = listOf(SubjectPicture("device", png, 40, 40)),
      source =
        "@Preview @Composable fun $id() = Frame { IconButton(onClick = {}) { Icon(Icons.Add, " +
          "null) } }\n\n// Frame, which the preview calls (Frame.kt:3):\n" +
          "@Composable\nfun Frame(content: @Composable () -> Unit) {\n  Box { content() }\n}",
    )

  fun questions(body: JsonObject): JsonObject = body["questions"]!!.jsonObject

  /** The request's text state: `state` itself, or the first item when pictures follow it. */
  fun stateOf(body: JsonObject): JsonObject =
    when (val state = body["state"]!!) {
      is JsonArray -> state.first().jsonObject
      else -> state.jsonObject
    }

  /** The image parts after the text state: none for a text-only request. */
  fun pictureParts(body: JsonObject): List<JsonObject> =
    (body["state"] as? JsonArray)?.drop(1)?.map { it.jsonObject }.orEmpty()

  fun name(body: JsonObject): String =
    stateOf(body)["preview"]!!.jsonObject["name"]!!.jsonPrimitive.content

  /** The rule a question key asks, read back from its instructions. */
  fun ruleOf(body: JsonObject, key: String): String? =
    (questions(body)[key]?.jsonObject?.get("instructions") as? JsonObject)
      ?.get("rule")
      ?.jsonPrimitive
      ?.content

  fun isNode(key: String) = key.endsWith("_node")

  fun jev(
    model: GuidelineModel,
    host: GuidelineEvidenceHost = GuidelineEvidenceHost.None,
    cache: GuidelineResultCache? = null,
    rounds: Int = 3,
  ) =
    GuidelineEngine(
        model,
        host,
        cache,
        GuidelineRunOptions(triage = false, maxRounds = rounds).withChecker(GuidelineChecker.JEV),
      )
      .also { it.sleep = {} }

  fun rechecking(model: GuidelineModel) =
    GuidelineEngine(
        model,
        A11yHost(),
        null,
        GuidelineRunOptions(triage = false, maxRounds = 0)
          .withChecker(GuidelineChecker.JEV)
          .withRecheck(GuidelineRecheck("big/vision")),
      )
      .also { it.sleep = {} }
}
