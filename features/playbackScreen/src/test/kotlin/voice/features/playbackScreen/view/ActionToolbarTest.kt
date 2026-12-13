package voice.features.playbackScreen.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import voice.core.ui.ThemeMode
import voice.core.ui.VoiceTheme
import voice.features.playbackScreen.BookPlayViewState

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en-rUS-w412dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ActionToolbarTest {
  @get:Rule val compose = createComposeRule()

  @Test
  fun `expanded labels wrap and keep every control inside a narrow toolbar`() {
    compose.setContent {
      CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2F)) {
        VoiceTheme(themeMode = ThemeMode.Dark) {
          Surface {
            Box(Modifier.width(280.dp).testTag("toolbar_bounds")) {
              ActionToolbar(
                showChapters = true,
                sleepTimerState =
                  BookPlayViewState.SleepTimerViewState.Enabled.WithDuration(45.minutes),
                playbackSpeed = 1.75F,
                skipSilence = true,
                volumeBoostActive = true,
                onChaptersClick = {},
                onSleepTimerClick = {},
                onSpeedClick = {},
                onBookmarkClick = {},
                onBookmarkLongClick = {},
                onSkipSilenceClick = {},
                onVolumeBoostClick = {},
              )
            }
          }
        }
      }
    }
    val bounds = compose.onNodeWithTag("toolbar_bounds").getBoundsInRoot()
    val controls = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()
    assertEquals(6, controls.size)
    controls.forEach {
      val node = it.boundsInRoot
      val right = with(compose.density) { node.right.toDp() }
      val bottom = with(compose.density) { node.bottom.toDp() }
      assertTrue(node.left >= 0F && right <= bounds.right)
      assertTrue(node.top >= 0F && bottom <= bounds.bottom)
    }
    val output = File("build/reports/design/toolbar-large-text.png")
    requireNotNull(output.parentFile).mkdirs()
    output.outputStream().use {
      compose
        .onRoot()
        .captureToImage()
        .asAndroidBitmap()
        .compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
    }
  }
}
