package ee.schimke.composeai.preview.themepin

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertSame

@OptIn(ExperimentalTestApi::class)
val PreviewMaterialThemeTest by testSuite {
  testFixture {
    object {
      val selected = darkColorScheme(primary = Color(0xFF1E88E5))
      val appDefault = lightColorScheme(primary = Color(0xFFE53935))
      val appTypography = Typography(bodyLarge = TextStyle(fontSize = 31.sp))

      /**
       * The app's own theme, as it reaches `MaterialTheme` once the compiler plugin redirects it.
       */
      @Composable
      fun AppTheme(colorScheme: ColorScheme, content: @Composable () -> Unit) {
        PreviewMaterialTheme(
          colorScheme = colorScheme,
          typography = appTypography,
          content = content,
        )
      }
    }
  }
    .asContextForEach {
      test("with nothing pinned the apps own scheme is used") {
        runComposeUiTest {
          var seen: ColorScheme? = null
          setContent { AppTheme(appDefault) { seen = MaterialTheme.colorScheme } }
          waitForIdle()
          assertSame(appDefault, seen)
        }
      }

      test("a pinned scheme wins over a theme installed further in") {
        runComposeUiTest {
          var seen: ColorScheme? = null
          setContent {
            // The generated provider: the app's theme with the selected palette, pinned around the
            // preview — which then installs the app's default theme again, as Heron's scaffold
            // does.
            AppTheme(selected) {
              PinMaterialTheme { AppTheme(appDefault) { seen = MaterialTheme.colorScheme } }
            }
          }
          waitForIdle()
          assertSame(selected, seen)
        }
      }

      test("only the colour scheme is pinned") {
        runComposeUiTest {
          var seen: Typography? = null
          setContent {
            PreviewMaterialTheme(colorScheme = selected) {
              PinMaterialTheme { AppTheme(appDefault) { seen = MaterialTheme.typography } }
            }
          }
          waitForIdle()
          assertEquals(31.sp, seen?.bodyLarge?.fontSize)
        }
      }
    }
}
