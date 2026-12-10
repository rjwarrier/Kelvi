package voice.app.vayana

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.util.JsonWriter
import androidx.core.content.edit
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import java.io.FileNotFoundException
import java.io.IOException
import java.io.OutputStreamWriter
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import voice.core.common.rootGraphAs
import voice.core.common.rootGraphIsReady
import voice.core.data.repo.BookContentRepo
import voice.core.data.repo.BookRepository
import voice.core.data.repo.internals.AppDb
import voice.core.logging.api.Logger
import voice.features.bookOverview.details.BookDescriptionsStore

@ContributesTo(AppScope::class)
interface UsageStatsGraph {
  val usageDatabase: AppDb
  val usageBooks: BookRepository
  val usageContents: BookContentRepo
  val usageDescriptions: BookDescriptionsStore
}

class UsageStatsProvider : ContentProvider() {
  override fun onCreate(): Boolean = true

  override fun getType(uri: Uri): String =
    if (uri.pathSegments.firstOrNull() == "covers") "image/*" else "application/json"

  override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
    if (callingPackage != "com.vayana.app") throw SecurityException("Only Vayana can read usage")
    val coverId =
      uri.pathSegments
        .takeIf { it.size == 2 && it[0] == "covers" }
        ?.get(1)
        ?.takeIf { it.matches(Regex("[a-f0-9]{64}")) }
    if (
      mode != "r" ||
        (uri.path != "/snapshot" && coverId == null) ||
        uri.authority != "${requireNotNull(context).packageName}.usage"
    ) {
      throw FileNotFoundException("Unknown usage resource")
    }
    return openPipeHelper(uri, "application/json", null, Unit) { output, _, _, _, _ ->
      val ready = CountDownLatch(1)
      Handler(Looper.getMainLooper()).post { ready.countDown() }
      try {
        ParcelFileDescriptor.AutoCloseOutputStream(output).use { stream ->
          if (!ready.await(30, TimeUnit.SECONDS) || !rootGraphIsReady) return@use
          if (coverId != null) {
            val cover = runBlocking {
              rootGraphAs<UsageStatsGraph>()
                .usageBooks
                .all()
                .firstOrNull { usageId(it.id.value) == coverId }
                ?.cover
            }
            cover?.takeIf { it.isFile }?.inputStream()?.use { it.copyTo(stream) }
          } else {
            JsonWriter(OutputStreamWriter(stream, Charsets.UTF_8)).use { writer ->
              runBlocking { writeSnapshot(writer, exportSince(uri.getQueryParameter("since"))) }
            }
          }
        }
      } catch (_: IOException) {
        // The reader can close its pipe before the export finishes.
      } catch (error: Exception) {
        Logger.w(error, "Usage export failed")
      }
    }
  }

  private suspend fun writeSnapshot(writer: JsonWriter, since: Long?) {
    val graph = rootGraphAs<UsageStatsGraph>()
    val descriptions = graph.usageDescriptions.data.first()
    val preferences = requireNotNull(context).getSharedPreferences("vayana_usage", 0)
    val source =
      synchronized(this) {
        preferences.getString("source_id", null)
          ?: UUID.randomUUID().toString().also {
            preferences.edit(commit = true) { putString("source_id", it) }
          }
      }
    writer.beginObject()
    writer.name("schemaVersion").value(1)
    writer.name("sourceId").value(source)
    writer.name("exportedAt").value(System.currentTimeMillis())
    writer.name("since").value(since)
    writer.name("books").beginArray()
    for (content in graph.usageContents.all()) {
      val book = graph.usageBooks.get(content.id) ?: continue
      writer.beginObject()
      writer.name("id").value(usageId(book.id.value))
      writer.name("title").value(book.name)
      writer.name("author").value(book.author)
      writer.name("series").value(book.series)
      writer.name("seriesNumber").value(book.part)
      writer.name("description").value(descriptions[book.id.value])
      writer.name("narrator").value(content.metadata.narrator)
      writer.name("genre").value(content.metadata.genre)
      writer.name("chapterCount").value(book.chapters.size)
      writer.name("coverAvailable").value(book.cover?.isFile == true)
      writer.name("coverUpdatedAt").value(book.cover?.lastModified() ?: 0L)
      writer.name("positionMillis").value(book.position)
      writer.name("durationMillis").value(book.duration)
      writer.name("playbackSpeed").value(content.playbackSpeed)
      writer.name("skipSilence").value(content.skipSilence)
      writer.name("gain").value(content.gain)
      writer.name("addedAt").value(content.addedAt.toEpochMilliseconds())
      writer.name("lastPlayedAt").value(content.lastPlayedAt.toEpochMilliseconds())
      writer.name("markedCompletedAt").value(content.markedCompletedAt?.toEpochMilliseconds())
      writer.name("active").value(content.isActive)
      writer.endObject()
    }
    writer.endArray()
    val database = graph.usageDatabase
    val from = since ?: 0L
    writer.rows(
      database,
      "sessions",
      "SELECT id, bookId, startedAtMillis, endedAtMillis, listenedMillis, audioMillis, utcOffsetSeconds, reachedEnd FROM listening_session WHERE endedAtMillis >= ? ORDER BY id",
      from,
    )
    writer.rows(
      database,
      "events",
      "SELECT id, bookId, type, source, atMillis, chapterId, time, toChapterId, toTime FROM listening_event WHERE atMillis >= ? ORDER BY id",
      from,
    )
    writer.rows(
      database,
      "tallies",
      "SELECT day, bookId, name, number FROM listening_tally WHERE day >= ? ORDER BY day, bookId, name",
      sinceDay(from),
    )
    writer.endObject()
  }

  override fun query(
    uri: Uri,
    projection: Array<out String>?,
    selection: String?,
    selectionArgs: Array<out String>?,
    sortOrder: String?,
  ): Cursor? = throw UnsupportedOperationException("Read the snapshot stream")

  override fun insert(uri: Uri, values: ContentValues?): Uri? =
    throw UnsupportedOperationException("Read only")

  override fun update(
    uri: Uri,
    values: ContentValues?,
    selection: String?,
    selectionArgs: Array<out String>?,
  ): Int = throw UnsupportedOperationException("Read only")

  override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
    throw UnsupportedOperationException("Read only")
}

private fun JsonWriter.rows(database: AppDb, name: String, sql: String, from: Any) {
  name(name).beginArray()
  database.openHelper.readableDatabase.query(sql, arrayOf(from)).use { cursor ->
    while (cursor.moveToNext()) {
      beginObject()
      cursor.columnNames.forEachIndexed { index, column ->
        name(column)
        when {
          cursor.isNull(index) -> nullValue()
          column in setOf("bookId", "chapterId", "toChapterId") ->
            value(usageId(cursor.getString(index)))
          cursor.getType(index) == Cursor.FIELD_TYPE_INTEGER -> value(cursor.getLong(index))
          else -> value(cursor.getString(index))
        }
      }
      endObject()
    }
  }
  endArray()
}

internal fun exportSince(value: String?): Long? = value?.toLongOrNull()?.takeIf { it > 0 }

// Counters have a local date and no time, so one day earlier covers every time zone.
internal fun sinceDay(since: Long): String =
  Instant.ofEpochMilli(since).atOffset(ZoneOffset.UTC).toLocalDate().minusDays(1).toString()

internal fun usageId(value: String): String =
  MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8)).joinToString("") {
    "%02x".format(it)
  }
