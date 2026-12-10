package voice.features.bookOverview.views

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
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
import voice.core.data.BookId
import voice.core.ui.ThemeMode
import voice.core.ui.VoiceTheme
import voice.features.bookOverview.overview.BookOverviewItemViewState

@RunWith(AndroidJUnit4::class)
@Config(sdk = [28], qualifiers = "en-rUS-w400dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class LibraryMiniPlayerTest {
  @get:Rule val compose = createComposeRule()

  @Test
  fun `play and open remain separate actions with large text`() {
    var plays = 0
    var opens = 0
    compose.setContent {
      CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
        VoiceTheme(themeMode = ThemeMode.Dark) {
          LibraryMiniPlayer(
            book =
              BookOverviewItemViewState(
                "A very long audiobook title",
                "Author",
                null,
                .5f,
                BookId("book"),
                "01:00",
              ),
            playing = false,
            onOpen = { opens++ },
            onPlay = { plays++ },
          )
        }
      }
    }
    compose.onNodeWithTag("mini_player_toggle").assertIsDisplayed().performClick()
    assertEquals(1, plays)
    assertEquals(0, opens)
    compose.onNodeWithTag("library_mini_player").performClick()
    assertEquals(1, opens)
  }
}
