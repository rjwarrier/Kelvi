package voice.features.bookOverview.details

import androidx.core.text.HtmlCompat
import androidx.datastore.core.DataStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.net.URI
import java.net.URLEncoder
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import org.json.JSONObject
import voice.core.datastore.VoiceDataStoreFactory

@Serializable
data class GoodreadsMetadata(
  val url: String,
  val title: String? = null,
  val author: String? = null,
  val series: String? = null,
  val part: String? = null,
  val description: String? = null,
  val genres: List<String> = emptyList(),
  val year: Int? = null,
  val rating: Double? = null,
  val ratingsCount: Int? = null,
)

internal enum class GoodreadsField {
  Title,
  Author,
  Series,
  Description,
  Genres,
  Info,
}

internal fun GoodreadsMetadata.fields(): Set<GoodreadsField> = buildSet {
  if (title != null) add(GoodreadsField.Title)
  if (author != null) add(GoodreadsField.Author)
  if (series != null) add(GoodreadsField.Series)
  if (description != null) add(GoodreadsField.Description)
  if (genres.isNotEmpty()) add(GoodreadsField.Genres)
  add(GoodreadsField.Info)
}

internal fun goodreadsBookId(url: String): String? {
  val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return null
  if (
    uri.scheme != "https" ||
      uri.userInfo != null ||
      uri.port !in listOf(-1, 443) ||
      uri.host?.lowercase() !in setOf("goodreads.com", "www.goodreads.com")
  )
    return null
  return Regex("/(?:[a-z]{2}/)?book/show/([0-9]{1,18})(?:[.\\-][^/]*)?/?")
    .matchEntire(uri.path.orEmpty())
    ?.groupValues
    ?.get(1)
}

internal fun goodreadsSearchUrl(input: String): String {
  val text = input.trim()
  val url =
    if (text.startsWith("goodreads.com/") || text.startsWith("www.goodreads.com/")) "https://$text"
    else text
  val id = goodreadsBookId(url) ?: text.takeIf { it.length in 1..18 && it.all(Char::isDigit) }
  return if (id != null) "https://www.goodreads.com/book/show/$id"
  else "https://www.goodreads.com/search?q=" + URLEncoder.encode(text, "UTF-8")
}

internal fun parseGoodreadsMetadata(json: String, url: String): GoodreadsMetadata? {
  val id = goodreadsBookId(url)?.toLongOrNull() ?: return null
  if (json.length > 8 * 1024 * 1024) return null
  return runCatching {
    val state =
      JSONObject(json)
        .optJSONObject("props")
        ?.optJSONObject("pageProps")
        ?.optJSONObject("apolloState") ?: return null
    val book =
      state
        .keys()
        .asSequence()
        .filter { it.startsWith("Book:") }
        .mapNotNull { state.optJSONObject(it) }
        .firstOrNull { it.optLong("legacyId") == id } ?: return null
    fun resolve(value: JSONObject?): JSONObject? =
      value?.text("__ref")?.let { state.optJSONObject(it) } ?: value
    val edge = book.optJSONArray("bookSeries")?.optJSONObject(0)
    val work = resolve(book.optJSONObject("work"))
    val stats = work?.optJSONObject("stats")
    val author =
      resolve(book.optJSONObject("primaryContributorEdge")?.optJSONObject("node"))
        ?: resolve(book.optJSONArray("contributors")?.optJSONObject(0))
    val genres = book.optJSONArray("bookGenres")
    GoodreadsMetadata(
      url = "https://www.goodreads.com/book/show/$id",
      title = book.text("title"),
      author = author?.text("name"),
      series = resolve(edge?.optJSONObject("series"))?.text("title"),
      part = edge?.text("userPosition")?.trimStart('#')?.trim()?.takeIf(String::isNotEmpty),
      description =
        (book.text("description({\"stripped\":true})") ?: book.text("description"))?.let {
          HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_LEGACY)
            .toString()
            .trim()
            .take(10_000)
            .ifBlank { null }
        },
      genres =
        (0 until (genres?.length() ?: 0))
          .mapNotNull {
            resolve(genres?.optJSONObject(it)?.optJSONObject("genre"))?.text("name")
          }
          .distinctBy { it.lowercase() }
          .take(5),
      year =
        work
          ?.optJSONObject("details")
          ?.takeIf { it.has("publicationTime") && !it.isNull("publicationTime") }
          ?.optLong("publicationTime")
          ?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).year }
          ?.takeIf { it in -5000..3000 },
      rating = stats?.optDouble("averageRating")?.takeIf { it.isFinite() && it in 0.0..5.0 },
      ratingsCount =
        stats
          ?.takeIf { it.has("ratingsCount") && !it.isNull("ratingsCount") }
          ?.optLong("ratingsCount")
          ?.takeIf { it >= 0 }
          ?.coerceAtMost(Int.MAX_VALUE.toLong())
          ?.toInt(),
    )
  }
    .getOrNull()
}

private fun JSONObject.text(key: String): String? =
  if (isNull(key)) null else optString(key).trim().takeIf { it.isNotEmpty() && it != "null" }

@SingleIn(AppScope::class)
class GoodreadsDetailsStore(store: DataStore<Map<String, GoodreadsMetadata>>) :
  DataStore<Map<String, GoodreadsMetadata>> by store {
  @Inject
  constructor(
    factory: VoiceDataStoreFactory,
  ) : this(
    factory.create(
      MapSerializer(String.serializer(), GoodreadsMetadata.serializer()),
      emptyMap(),
      "goodreadsDetails",
    ),
  )
}
