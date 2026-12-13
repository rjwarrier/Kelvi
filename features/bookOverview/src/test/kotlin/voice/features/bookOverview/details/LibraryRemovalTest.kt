package voice.features.bookOverview.details

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlin.test.Test
import kotlinx.coroutines.test.runTest
import voice.core.data.BookId
import voice.core.data.repo.BookRepository
import voice.features.bookOverview.hideBook.BookHider
import voice.navigation.Navigator

class LibraryRemovalTest {
  private val id = BookId("content://books/one")
  private val books = mockk<BookRepository>()
  private val hider = mockk<BookHider>()
  private val navigator = mockk<Navigator>(relaxUnitFun = true)
  private val model =
    LibraryToolsViewModel(
      books = books,
      stats = mockk(),
      descriptions = mockk(),
      goodreads = mockk(),
      folders = mockk(),
      application = mockk(),
      scanner = mockk(),
      navigator = navigator,
      currentBook = mockk(),
      player = mockk(),
      bookHider = hider,
    )

  @Test
  fun `removing from details uses the reversible library action and closes details`() = runTest {
    coEvery { hider.hide(listOf(id)) } returns Unit
    model.removeFromLibrary(id)
    coVerify(exactly = 1) { hider.hide(listOf(id)) }
    verify(exactly = 1) { navigator.goBack() }
    coVerify(exactly = 0) { books.updateBook(any(), any()) }
  }

  @Test
  fun `restoring keeps details open`() = runTest {
    coEvery { hider.show(listOf(id)) } returns Unit
    model.restoreToLibrary(id)
    coVerify(exactly = 1) { hider.show(listOf(id)) }
    verify(exactly = 0) { navigator.goBack() }
  }
}
