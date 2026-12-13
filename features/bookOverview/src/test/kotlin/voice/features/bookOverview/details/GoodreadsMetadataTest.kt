package voice.features.bookOverview.details

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlinx.serialization.json.Json
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GoodreadsMetadataTest {
  @Test
  fun `reads only book details from the selected edition`() {
    val metadata =
      requireNotNull(
        parseGoodreadsMetadata(fixture, "https://www.goodreads.com/book/show/123-title"),
      )
    assertEquals("The Book", metadata.title)
    assertEquals("The Author", metadata.author)
    assertEquals("The Series", metadata.series)
    assertEquals("2.5", metadata.part)
    assertEquals("A story & more.", metadata.description)
    assertEquals(listOf("Fiction"), metadata.genres)
    assertEquals(2012, metadata.year)
    assertEquals(4.2, metadata.rating)
    assertEquals(12345, metadata.ratingsCount)
    val serialized = Json.encodeToString(GoodreadsMetadata.serializer(), metadata)
    assertFalse(serialized.contains("cover", ignoreCase = true))
    assertFalse(serialized.contains("quote", ignoreCase = true))
  }

  @Test
  fun `rejects unrelated pages and invalid data`() {
    assertNull(parseGoodreadsMetadata(fixture, "https://www.goodreads.com/book/show/789"))
    assertNull(parseGoodreadsMetadata("not json", "https://www.goodreads.com/book/show/123"))
    assertNull(parseGoodreadsMetadata("{}", "https://www.goodreads.com/book/show/123"))
  }

  @Test
  fun `accepts Goodreads book links and refuses lookalike hosts`() {
    assertEquals(
      "123",
      goodreadsBookId("https://www.goodreads.com/en/book/show/123.the-book?from=search"),
    )
    listOf(
        "http://goodreads.com/book/show/123",
        "https://evilgoodreads.com/book/show/123",
        "https://goodreads.com.evil.test/book/show/123",
        "https://user@goodreads.com/book/show/123",
        "https://goodreads.com/work/quotes/123",
      )
      .forEach { assertNull(goodreadsBookId(it)) }
    assertEquals(
      "https://www.goodreads.com/book/show/123",
      goodreadsSearchUrl("goodreads.com/book/show/123"),
    )
    assertEquals(
      "https://www.goodreads.com/search?q=Title+Author",
      goodreadsSearchUrl("Title Author"),
    )
  }

  @Test
  fun `missing fields do not become destructive import options`() {
    val metadata =
      parseGoodreadsMetadata(
        """{"props":{"pageProps":{"apolloState":{"Book:one":{"legacyId":123}}}}}""",
        "https://goodreads.com/book/show/123",
      )!!
    assertEquals(setOf(GoodreadsField.Info), metadata.fields())
    assertNull(metadata.title)
    assertNull(metadata.year)
    assertNull(metadata.ratingsCount)
  }

  private val fixture =
    """
    {"props":{"pageProps":{"apolloState":{
      "Book:chosen":{"legacyId":123,"title":"The Book",
        "primaryContributorEdge":{"node":{"__ref":"Contributor:one"}},
        "bookSeries":[{"series":{"__ref":"Series:one"},"userPosition":"#2.5"}],
        "description":"A story &amp; more.",
        "bookGenres":[{"genre":{"name":"Fiction"}},{"genre":{"name":"Fiction"}}],
        "work":{"__ref":"Work:one"},"imageUrl":"https://example.test/cover.jpg"},
      "Book:other":{"legacyId":456,"title":"Wrong Book"},
      "Contributor:one":{"name":"The Author"},"Series:one":{"title":"The Series"},
      "Work:one":{"legacyId":999,"details":{"publicationTime":1341878400000},
        "stats":{"averageRating":4.2,"ratingsCount":12345}}
    }}}}
    """
      .trimIndent()
}
