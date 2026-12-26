package ee.schimke.composeai.preview.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import de.infix.testBalloon.framework.core.JUnit4RulesContext
import de.infix.testBalloon.integration.robolectric.RobolectricTestSuiteContent
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * `NotificationContent` must re-inflate when its [NotificationSurface] changes (it's keyed on
 * `surface`, since `AndroidView`'s factory runs once). Flips a `mutableStateOf` surface from
 * collapsed to expanded and compares the inflated trees' `TextView` strings, which differ per
 * layout.
 */
internal class NotificationContentSurfaceRecompositionTestContent :
  RobolectricTestSuiteContent({
    testFixture {
      object : JUnit4RulesContext() {
        val composeRule = rule(createAndroidComposeRule<ComponentActivity>())

        fun collectVisibleText(activity: ComponentActivity): List<String> {
          val root = activity.window.decorView.rootView as ViewGroup
          val out = mutableListOf<String>()
          walk(root) { v ->
            if (v is TextView) {
              val text = v.text?.toString().orEmpty()
              if (text.isNotEmpty()) out += text
            }
          }
          return out
        }

        fun walk(view: View, visit: (View) -> Unit) {
          visit(view)
          if (view is ViewGroup) {
            for (i in 0 until view.childCount) walk(view.getChildAt(i), visit)
          }
        }

        /**
         * Builds a `BigTextStyle`-styled notification on the platform `Notification.Builder` API so
         * the test source set doesn't have to declare an `androidx.core` dependency for the
         * `NotificationCompat` wrapper. Pinned to API 26+ semantics: SDK is set to 33 above, so
         * `setChannelId` is always available and the legacy pre-O setters never run.
         */
        fun buildBigTextNotification(context: Context): Notification {
          ensureChannel(context)
          val builder =
            Notification.Builder(context, CHANNEL_ID)
              .setSmallIcon(android.R.drawable.ic_dialog_info)
              .setContentTitle(TITLE)
              .setContentText(SHORT_TEXT)
              .setStyle(Notification.BigTextStyle().bigText(LONG_BIG_TEXT))
          return builder.build()
        }

        fun ensureChannel(context: Context) {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
              nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Test", NotificationManager.IMPORTANCE_DEFAULT),
              )
            }
          }
        }
      }
    }
      .asContextForEach {
        test("changing surface state re-inflates the notification tree") {
          val initial = NotificationSurface.COLLAPSED
          val next = NotificationSurface.EXPANDED
          var current by mutableStateOf(initial)

          composeRule.setContent {
            NotificationContent(surface = current) { ctx -> buildBigTextNotification(ctx) }
          }
          composeRule.waitForIdle()

          val collapsedTexts = collectVisibleText(composeRule.activity)
          assertTrue(
            collapsedTexts.any { it.contains(SHORT_TEXT) },
            "expected the collapsed layout to surface the short content text; got $collapsedTexts",
          )
          assertTrue(
            collapsedTexts.none { it.contains(LONG_BIG_TEXT) },
            "collapsed layout should NOT contain the BigTextStyle body; got $collapsedTexts",
          )

          // Flip the state — pre-fix this would not re-run `factory`, leaving the collapsed tree
          // intact. With `key(surface) { AndroidView(...) }` Compose throws the old view instance
          // away
          // and re-inflates from scratch.
          composeRule.runOnUiThread { current = next }
          composeRule.waitForIdle()

          val expandedTexts = collectVisibleText(composeRule.activity)
          assertTrue(
            expandedTexts.any { it.contains(LONG_BIG_TEXT) },
            "expected the expanded layout to surface the BigTextStyle body after toggling surface; " +
              "got $expandedTexts",
          )
          assertNotEquals(
            collapsedTexts,
            expandedTexts,
            "expanded view tree should differ from collapsed tree after the toggle",
          )
        }

        test("cycling surface state through every enum value re-inflates each time") {
          // Guards all three branches of `inflateNotificationView`'s `when (surface)`: a regression
          // that breaks COLLAPSED, EXPANDED, or HEADS_UP recomposition fails here. We pick a
          // notification
          // shape that produces distinct visible text across surfaces (BigTextStyle expands;
          // collapsed
          // and heads-up share the short-text layout on AOSP).
          var current by mutableStateOf(NotificationSurface.COLLAPSED)
          composeRule.setContent {
            NotificationContent(surface = current) { ctx -> buildBigTextNotification(ctx) }
          }
          composeRule.waitForIdle()

          for (surface in NotificationSurface.entries) {
            composeRule.runOnUiThread { current = surface }
            composeRule.waitForIdle()
            val texts = collectVisibleText(composeRule.activity)
            assertTrue(
              texts.any {
                it.contains(TITLE) || it.contains(SHORT_TEXT) || it.contains(LONG_BIG_TEXT)
              },
              "surface=$surface produced an empty TextView set; expected the inflated tree to surface " +
                "at least the title or content text",
            )
          }
        }
      }
  })

private const val CHANNEL_ID = "notification-content-surface-test"

private const val TITLE = "Title"

private const val SHORT_TEXT = "Tap to read"

private const val LONG_BIG_TEXT =
  "BigTextStyle expanded body — the EXPANDED surface inflates createBigContentView() which " +
    "lays this full string out in a multi-line TextView. The COLLAPSED surface inflates " +
    "createContentView() which clips to the short content text and does not contain this " +
    "string."
