package voice.features.bookOverview.bottomSheet

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import voice.core.data.BookCategory
import voice.core.data.BookId
import voice.core.ui.ThemeMode
import voice.core.ui.VoiceTheme
import voice.features.bookOverview.overview.BookOverviewItemViewState

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en-rUS-w412dp-h900dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BookActionsContentTest {
  @get:Rule val compose = createComposeRule()
  private var selected: BookCategory? = null

  @Test
  fun `details and status controls have separate layout space`() {
    render(412.dp, 1F)
    val details = compose.onNodeWithTag("book_details_action").getBoundsInRoot()
    val statuses = compose.onNodeWithTag("book_status_picker").getBoundsInRoot()
    assertTrue(statuses.top - details.bottom >= 16.dp)
    compose.onNodeWithTag("book_status_CURRENT").performClick()
    assertEquals(BookCategory.CURRENT, selected)
    saveImage("book-actions-phone.png")
  }

  @Test
  fun `light right to left layout keeps details clear of the statuses`() {
    render(360.dp, 1F, ThemeMode.Light, LayoutDirection.Rtl)
    val details = compose.onNodeWithTag("book_details_action").getBoundsInRoot()
    val statuses = compose.onNodeWithTag("book_status_picker").getBoundsInRoot()
    assertTrue(statuses.top - details.bottom >= 16.dp)
    compose.onNodeWithTag("book_status_FINISHED").performScrollTo().performClick()
    assertEquals(BookCategory.FINISHED, selected)
    saveImage("book-actions-light-rtl.png")
  }

  @Test
  fun `large text stacks statuses without clipping the controls`() {
    render(320.dp, 2F)
    compose.onNodeWithTag("book_status_FINISHED").performScrollTo().assertIsDisplayed()
    val first = compose.onNodeWithTag("book_status_NOT_STARTED").getBoundsInRoot()
    val second = compose.onNodeWithTag("book_status_CURRENT").getBoundsInRoot()
    val third = compose.onNodeWithTag("book_status_FINISHED").getBoundsInRoot()
    assertTrue(second.top >= first.bottom + 8.dp)
    assertTrue(third.top >= second.bottom + 8.dp)
    assertTrue(first.left >= 0.dp && first.right <= 320.dp)
    assertTrue(second.bottom - second.top >= 48.dp)
    saveImage("book-actions-large-text.png")
  }

  private fun render(
    width: Dp,
    fontScale: Float,
    theme: ThemeMode = ThemeMode.Dark,
    direction: LayoutDirection = LayoutDirection.Ltr,
  ) {
    compose.setContent {
      CompositionLocalProvider(
        LocalDensity provides Density(LocalDensity.current.density, fontScale),
        LocalLayoutDirection provides direction,
      ) {
        VoiceTheme(themeMode = theme) {
          Surface {
            Box(Modifier.requiredSize(width, 900.dp)) {
              BookActionsContent(
                book =
                  BookOverviewItemViewState(
                    name = "The Will of the Many (Unabridged)",
                    author = "James Islington",
                    cover = null,
                    progress = 0.42F,
                    id = BookId("book"),
                    remainingTime = "28:14:34",
                  ),
                source = null,
                download = null,
                bookSize = 0,
                category = BookCategory.NOT_STARTED,
                items =
                  listOf(
                    BottomSheetItem.Select,
                    BottomSheetItem.Edit,
                    BottomSheetItem.InternetCover,
                    BottomSheetItem.FileCover,
                    BottomSheetItem.Hide,
                    BottomSheetItem.DeleteBook,
                  ),
                onItemClick = {},
                onStatusChange = { selected = it },
              )
            }
          }
        }
      }
    }
  }

  private fun saveImage(name: String) {
    val image = compose.onRoot().captureToImage().asAndroidBitmap()
    val destination =
      File("build/reports/book-actions", name).apply { requireNotNull(parentFile).mkdirs() }
    destination.outputStream().use {
      image.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
    }
  }
}
