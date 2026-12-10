package voice.app.navigation

import android.content.Intent
import androidx.core.net.toUri
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [28], manifest = Config.NONE, application = android.app.Application::class)
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class BookLinkTest {
  @Test
  fun `book links accept the opaque usage identifier`() {
    val id = "a".repeat(64)
    assertEquals(id, bookLinkId(Intent(Intent.ACTION_VIEW, "kelvi://book/$id".toUri())))
  }

  @Test
  fun `book links reject paths and other schemes`() {
    listOf(
        "file:///private/book",
        "kelvi://book/../../book",
        "kelvi://book/abc",
        "https://book/${"a".repeat(64)}",
      )
      .forEach {
        assertNull(bookLinkId(Intent(Intent.ACTION_VIEW, it.toUri())))
      }
  }

  @Test
  fun `ordinary launch intents are not book links`() {
    assertNull(bookLinkId(Intent(Intent.ACTION_MAIN)))
  }
}
