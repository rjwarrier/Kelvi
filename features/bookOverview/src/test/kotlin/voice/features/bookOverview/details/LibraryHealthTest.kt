package voice.features.bookOverview.details

import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import voice.core.data.Book

class LibraryHealthTest {
  @Test
  fun `matching titles authors and durations are flagged for review`() {
    val original = book("A book", "Author", 60_000)
    val duplicate = book(" a BOOK ", "AUTHOR", 60_000)
    val edition = book("A book", "Author", 120_000)
    val otherAuthor = book("A book", "Other", 60_000)
    assertEquals(
      listOf(listOf(original, duplicate)),
      possibleDuplicates(listOf(original, duplicate, edition, otherAuthor)),
    )
  }

  @Test
  fun `unknown durations are not treated as duplicate evidence`() {
    assertTrue(possibleDuplicates(listOf(book("Book", null, 0), book("Book", null, 0))).isEmpty())
  }

  private fun book(title: String, authorName: String?, durationMillis: Long): Book = mockk {
    every { name } returns title
    every { author } returns authorName
    every { duration } returns durationMillis
  }
}
