package voice.features.settings.views

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import voice.core.ui.ThemeMode
import voice.core.ui.VoiceTheme
import voice.features.settings.SettingsListener
import voice.features.settings.SettingsViewState

@RunWith(AndroidJUnit4::class)
@Config(sdk = [28], qualifiers = "en-rUS-w400dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class SettingsNavigationTest {
  @get:Rule
  val compose =
    createComposeRule(
      ComposeUiTestConfig(
        effectContext =
          object : MotionDurationScale {
            override val scaleFactor = 0F
          },
      ),
    )

  @Test
  fun `search finds listening controls and back preserves the query`() {
    showSettings()
    compose.onNodeWithTag("settings_search").performTextInput("rewind")
    compose.onNodeWithTag("settings_category_Listening").performClick()
    compose.onNodeWithText("Auto rewind").assertIsDisplayed()
    compose.onNodeWithContentDescription("Close").performClick()
    compose.onNodeWithTag("settings_category_Listening").assertIsDisplayed()
    compose.onNodeWithTag("settings_category_Library").assertDoesNotExist()
  }

  @Test
  fun `original author credit remains reachable with large text in dark mode`() {
    showSettings(dark = true, fontScale = 2F)
    compose
      .onNodeWithTag("settings_home")
      .performScrollToNode(hasTestTag("settings_category_About"))
    compose.onNodeWithTag("settings_category_About").performClick()
    compose
      .onNodeWithText("Based on Voice by Paul Woitaschek and contributors.")
      .performScrollTo()
      .assertIsDisplayed()
  }

  @Test
  @Config(qualifiers = "en-rUS-w1100dp-h700dp")
  fun `wide settings show categories beside the selected controls`() {
    showSettings()
    compose.onNodeWithTag("settings_home").assertIsDisplayed()
    compose.onNodeWithTag("settings_category_Listening").performClick()
    compose.onNodeWithTag("settings_detail").assertIsDisplayed()
    compose.onNodeWithText("Auto rewind").assertIsDisplayed()
  }

  @Test
  @Config(qualifiers = "ar-rEG-w400dp-h900dp")
  fun `categories open correctly from right to left`() {
    showSettings(rtl = true)
    compose.onNodeWithTag("settings_category_Appearance").performClick()
    compose.onNodeWithTag("settings_detail").assertIsDisplayed()
  }

  private fun showSettings(dark: Boolean = false, fontScale: Float = 1F, rtl: Boolean = false) {
    compose.setContent {
      CompositionLocalProvider(
        LocalDensity provides Density(LocalDensity.current.density, fontScale),
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
      ) {
        VoiceTheme(themeMode = if (dark) ThemeMode.Dark else ThemeMode.Light) {
          Settings(SettingsViewState.preview(), SettingsListener.noop())
        }
      }
    }
  }
}
