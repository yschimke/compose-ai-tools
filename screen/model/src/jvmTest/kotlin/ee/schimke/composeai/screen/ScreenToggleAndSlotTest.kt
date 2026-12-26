package ee.schimke.composeai.screen

import de.infix.testBalloon.framework.core.testSuite
import ee.schimke.composeai.discovery.*
import kotlin.test.assertTrue

/**
 * A component that exposes a toggle as an intent passes it to `onCheckedChange` ignoring the
 * reported value, and an optional slot the document left empty is absent rather than `{}`.
 */
val ScreenToggleAndSlotTest by testSuite {
  testFixture {
    object {
      val checkbox =
        record(
          "Checkbox",
          parameter("checked", "Boolean", "kotlin.Boolean"),
          parameter("onCheckedChange", "((Boolean) -> Unit)?", "kotlin.Function1", nullable = true),
        )

      // A Boolean callback on something that is not a toggle (no `checked`): its value is
      // information.
      val permission =
        record(
          "Permission",
          parameter("onCheckedChange", "(Boolean) -> Unit", "kotlin.Function1"),
        )

      val field =
        record(
          "Field",
          parameter("onValueChange", "(String) -> Unit", "kotlin.Function1"),
        )

      val item =
        record(
          "Item",
          parameter("headline", "@Composable () -> Unit", null, slot = true),
          parameter(
            "label",
            "(@Composable () -> Unit)?",
            null,
            hasDefault = true,
            nullable = true,
            slot = true,
          ),
          parameter("icon", "(@Composable () -> Unit)?", null, nullable = true, slot = true),
        )

      fun record(name: String, vararg parameters: TargetParameter): ComponentRecord =
        ComponentRecord.Builder(
            canonicalId = "test/$name",
            symbol =
              ComponentSymbol.Builder(
                  jvmOwner = "androidx.compose.material3.${name}Kt",
                  callable = "androidx.compose.material3.$name",
                  name = name,
                  origin = ComponentOrigin.LIBRARY,
                )
                .build(),
          )
          .also { b ->
            b.componentIds = listOf(name.lowercase())
            b.parameters = parameters.toList()
            b.signatureKnown = true
            b.code =
              ComponentCode.Builder()
                .also { c ->
                  c.call = "$name()"
                  c.imports = listOf("androidx.compose.material3.$name")
                }
                .build()
          }
          .build()

      fun parameter(
        name: String,
        type: String,
        typeFqn: String?,
        hasDefault: Boolean = false,
        nullable: Boolean = false,
        slot: Boolean = false,
      ) =
        TargetParameter.Builder(name = name, type = type)
          .also { b ->
            b.typeFqn = typeFqn
            b.hasDefault = hasDefault
            b.nullable = nullable
            b.composableSlot = slot
          }
          .build()

      fun generate(root: ScreenNode, function: ScreenFunction) =
        ScreenGenerator.generate(
          ScreenDocument(
            "ToggleScreen",
            ScreenNode("", function = function.name),
            functions = listOf(function),
          ),
          M3Palette.records
            .newBuilder()
            .also {
              it.components = M3Palette.records.components + checkbox + field + item + permission
            }
            .build(),
          expressionPackages = M3Palette.expressionPackages,
          frame = null,
          output = ScreenGenerator.Output.COMPONENTS,
        )
    }
  }
    .asContextForEach {
      test("a toggle intent ignores the value the toggle reports") {
        val box =
          ScreenNode(
            "checkbox",
            arguments =
              mapOf(
                "checked" to ScreenValue.ParameterRead("checked", "kotlin.Boolean"),
                "onCheckedChange" to
                  ScreenValue.ParameterRead("onBoxCheckedChange", "kotlin.Function0"),
              ),
          )
        val function =
          ScreenFunction(
            "Toggle",
            listOf(
              ScreenParameter.Value("checked", "kotlin.Boolean"),
              ScreenParameter.Callback("onBoxCheckedChange"),
            ),
            box,
          )
        val result = generate(box, function)
        assertTrue(result is ScreenGenerator.Result.Emitted, result.toString())
        val source = (result as ScreenGenerator.Result.Emitted).source
        assertTrue("onCheckedChange = { _ -> onBoxCheckedChange() }" in source, source)
      }

      test("any other reported value still refuses an intent") {
        val text =
          ScreenNode(
            "field",
            arguments =
              mapOf("onValueChange" to ScreenValue.ParameterRead("onEdit", "kotlin.Function0")),
          )
        val function = ScreenFunction("Edit", listOf(ScreenParameter.Callback("onEdit")), text)
        val result = generate(text, function)
        assertTrue(result is ScreenGenerator.Result.Refused, result.toString())
        assertTrue(
          (result as ScreenGenerator.Result.Refused).reasons.any { "zero-argument" in it },
          result.toString(),
        )
      }

      test("a Boolean callback without a checked state still refuses an intent") {
        val node =
          ScreenNode(
            "permission",
            arguments =
              mapOf("onCheckedChange" to ScreenValue.ParameterRead("onResult", "kotlin.Function0")),
          )
        val result =
          generate(node, ScreenFunction("Ask", listOf(ScreenParameter.Callback("onResult")), node))
        assertTrue(result is ScreenGenerator.Result.Refused, result.toString())
      }

      test("an empty optional slot is null, even with a default") {
        val node =
          ScreenNode(
            "item",
            slots =
              mapOf(
                "headline" to
                  listOf(ScreenNode("text", arguments = mapOf("text" to ScreenValue.Text("Hi")))),
                "label" to emptyList(),
                "icon" to emptyList(),
              ),
          )
        val result = generate(node, ScreenFunction("Row", emptyList(), node))
        assertTrue(result is ScreenGenerator.Result.Emitted, result.toString())
        val source = (result as ScreenGenerator.Result.Emitted).source
        assertTrue("label = null" in source, source)
        assertTrue("icon = null" in source, source)
      }
    }
}
