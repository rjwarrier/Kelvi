package voice.features.bookOverview.views

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import voice.core.ui.ThemeMode
import voice.core.ui.VoiceTheme
import voice.features.bookOverview.overview.BookOverviewViewState

@RunWith(AndroidJUnit4::class)
@Config(sdk = [28], qualifiers = "en-rUS-w400dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class HomeActionsTest {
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

  private var addClicks = 0
  private var statsClicks = 0
  private var folderClicks = 0

  @Test
  fun `stats opens before listening data exists`() {
    showHome()
    compose.onNodeWithTag("library_stats").performClick()
    assertEquals(1, statsClicks)
  }

  @Test
  fun `add book action remains reachable with large text in dark mode`() {
    showHome(fontScale = 2F, dark = true)
    compose.onNodeWithTag("library_add_book").assertIsDisplayed().performClick()
    assertEquals(1, addClicks)
    assertEquals(0, folderClicks)
  }

  private fun showHome(fontScale: Float = 1F, dark: Boolean = false) {
    compose.setContent {
      CompositionLocalProvider(
        LocalDensity provides Density(LocalDensity.current.density, fontScale),
      ) {
        VoiceTheme(themeMode = if (dark) ThemeMode.Dark else ThemeMode.Light) {
          BookOverview(
            viewState =
              BookOverviewViewState.Loading.copy(showEmptyLibrary = true, isLoading = false),
            onSettingsClick = {},
            onBookClick = {},
            onBookLongClick = {},
            onSeriesClick = {},
            onSeriesLongClick = {},
            onAuthorClick = {},
            onAuthorLongClick = {},
            onPlayButtonClick = {},
            onSearchClick = {},
            onPermissionBugCardClick = {},
            onListeningClick = { statsClicks++ },
            onSurveyClick = {},
            onSurveyDismiss = {},
            onSupportCardClick = {},
            onSupportCardDismiss = {},
            onShowFoldersClick = { folderClicks++ },
            onAddBookClick = { addClicks++ },
            onShowHiddenBooksChange = {},
            onGroupingChange = {},
            onShowNotDownloadedBooksChange = {},
            onSourceChange = { _, _ -> },
            onSelectionToggle = {},
            onSelectAll = {},
            onSelectionClose = {},
            onSelectionEdit = {},
            onSelectionHide = {},
            onSelectionShow = {},
          )
        }
      }
    }
  }
}
