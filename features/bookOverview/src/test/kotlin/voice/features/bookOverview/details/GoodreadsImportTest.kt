package voice.features.bookOverview.details

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import voice.core.data.BookId
import voice.core.data.CustomMetadata
import voice.core.data.repo.BookRepository
import voice.features.bookOverview.MemoryDataStore

class GoodreadsImportTest {
  @Test
  fun `imports selected details while preserving the cover and unchecked fields`() = runTest {
    val id = BookId("content://book/one")
    val original =
      CustomMetadata(
        id,
        name = "Original",
        author = "Original author",
        cover = File("original.webp"),
      )
    var saved = original
    val books = mockk<BookRepository>()
    coEvery { books.get(id) } returns mockk()
    coEvery { books.updateCustomMetadata(id, any()) } coAnswers
      {
        saved = secondArg<(CustomMetadata) -> CustomMetadata>()(saved)
      }
    val descriptions = BookDescriptionsStore(MemoryDataStore(mapOf(id.value to "My description")))
    val details = GoodreadsDetailsStore(MemoryDataStore(emptyMap()))
    val model =
      LibraryToolsViewModel(
        books = books,
        stats = mockk(),
        descriptions = descriptions,
        goodreads = details,
        folders = mockk(),
        application = mockk(),
        scanner = mockk(),
        navigator = mockk(),
        currentBook = mockk(),
        player = mockk(),
        bookHider = mockk(),
      )
    val metadata =
      GoodreadsMetadata(
        url = "https://www.goodreads.com/book/show/123",
        title = "New title",
        author = "New author",
        series = "Series",
        part = "3",
        description = "New description",
        genres = listOf("Fantasy"),
      )
    model.importGoodreads(
      id,
      metadata,
      setOf(GoodreadsField.Author, GoodreadsField.Series, GoodreadsField.Genres),
    )
    assertEquals(original.copy(author = "New author", series = "Series", part = "3"), saved)
    assertEquals("My description", descriptions.data.first()[id.value])
    assertEquals(listOf("Fantasy"), details.data.first()[id.value]?.genres)
    assertEquals("New author", details.data.first()[id.value]?.author)
    assertEquals("Series", details.data.first()[id.value]?.series)
    assertEquals(null, details.data.first()[id.value]?.title)
    assertEquals("", details.data.first()[id.value]?.url)
    coVerify(exactly = 0) { books.updateBook(any(), any()) }
  }
}
