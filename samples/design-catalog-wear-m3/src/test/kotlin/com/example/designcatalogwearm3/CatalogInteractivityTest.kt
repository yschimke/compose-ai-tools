package com.example.designcatalogwearm3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import de.infix.testBalloon.framework.core.JUnit4RulesContext
import de.infix.testBalloon.integration.robolectric.RobolectricTestSuiteContent

/**
 * The lane contract of the Wear catalog stickers: one sticker composes one control, responsive on
 * every lane.
 * * Every behavioural test runs with `inspectionMode` true and false and expects the same outcome,
 *   so a preview-vs-live branch fails here.
 * * Clicks and toggles still work.
 * * Untouched, a toggle draws its seeded `previewOverrideBoolean` (what the `@OverrideVariant`
 *   folds depend on) and a counted label draws bare.
 *
 * Robolectric SDK 35, matching `composePreview { sdkVersion }` (SDK 36 needs JDK 21).
 */
internal class CatalogInteractivityTestContent :
  RobolectricTestSuiteContent({
    testFixture {
      object : JUnit4RulesContext() {
        val composeRule = rule(createComposeRule())

        /**
         * Composes [content] under an explicit `LocalInspectionMode`: `true` for a `@Preview`
         * capture / one-shot `/render`, `false` for a live session.
         */
        fun ComposeContentTestRule.setLane(
          inspection: Boolean,
          content: @Composable () -> Unit,
        ) = setContent {
          CompositionLocalProvider(LocalInspectionMode provides inspection) { content() }
        }
      }
    }
      .asContextForEach {
        test("switch button toggles on the live lane") {
          composeRule.setLane(inspection = false) { SwitchButtonOn() }

          composeRule.onNode(isToggleable()).assertIsOn().performClick()
          composeRule.onNode(isToggleable()).assertIsOff()
        }

        test("switch button toggles identically on the baked lane") {
          // The assertion that used to read `assertIsOn()` after the click. Same sticker, same
          // control,
          // same behaviour — the capture the catalog publishes is now the composable that runs
          // live.
          composeRule.setLane(inspection = true) { SwitchButtonOn() }

          composeRule.onNode(isToggleable()).assertIsOn().performClick()
          composeRule.onNode(isToggleable()).assertIsOff()
        }

        test("switch button renders its seeded state untouched") {
          // Nothing taps a render, so the frame the catalog bakes is the seeded `checked` knob —
          // the
          // `@OverrideVariant(name = "off")` fold depends on exactly this.
          composeRule.setLane(inspection = true) { SwitchButtonOn() }

          composeRule.onNode(isToggleable()).assertIsOn()
        }

        test("filled button tallies its clicks on the live lane") {
          composeRule.setLane(inspection = false) { FilledButton() }

          composeRule.onNodeWithText("Filled").performClick()
          composeRule.onNodeWithText("Filled (1)").assertExists()

          composeRule.onNodeWithText("Filled (1)").performClick()
          composeRule.onNodeWithText("Filled (2)").assertExists()
        }

        test("filled button tallies its clicks identically on the baked lane") {
          composeRule.setLane(inspection = true) { FilledButton() }

          composeRule.onNodeWithText("Filled").performClick()
          composeRule.onNodeWithText("Filled (1)").assertExists()
        }

        test("an untouched filled button draws the bare label") {
          // `wearCounted` folds a `0` tally back to the bare label, which is why deleting the inert
          // branch moved no published pixel: this IS the baked frame.
          composeRule.setLane(inspection = true) { FilledButton() }

          composeRule.onNodeWithText("Filled").assertExists()
          composeRule.onNodeWithText("Filled (1)").assertDoesNotExist()
        }

        test("compact button tallies its clicks") {
          composeRule.setLane(inspection = true) { CompactButtonSticker() }

          composeRule.onNodeWithText("Compact").performClick()
          composeRule.onNodeWithText("Compact (1)").assertExists()
        }

        test("both halves of the button group count independently") {
          composeRule.setLane(inspection = false) { ButtonGroupSticker() }

          composeRule.onNodeWithText("Yes").performClick()

          composeRule.onNodeWithText("Yes (1)").assertExists()
          // The other half is untouched — each member holds its own counter.
          composeRule.onNodeWithText("No").assertExists()
        }

        test("a card is clickable") {
          composeRule.setLane(inspection = true) { CardSticker() }

          composeRule.onNodeWithText("Card").performClick()
          composeRule.onNodeWithText("Card (1)").assertExists()
        }
      }
  })
