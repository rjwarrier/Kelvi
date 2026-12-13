package voice.core.data.repo

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import voice.core.data.Book
import voice.core.data.BookContent
import voice.core.data.BookId
import voice.core.data.CustomMetadata
import voice.core.data.GoodreadsDetailsStore
import voice.core.data.GoodreadsMetadata
import voice.core.logging.api.Logger

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
public class BookRepositoryImpl(
  private val chapterRepo: ChapterRepoImpl,
  private val contentRepo: BookContentRepo,
  private val customMetadataRepo: CustomMetadataRepo,
  private val goodreads: GoodreadsDetailsStore,
) : BookRepository {

  private var warmedUp = false
  private val built = ConcurrentHashMap<BookId, BuiltBook>()
  private val mutex = Mutex()

  private suspend fun warmUp() {
    if (warmedUp) return
    mutex.withLock {
      if (warmedUp) return@withLock
      val chapters = contentRepo.all().filter { it.isActive }.flatMap { it.chapters }
      chapterRepo.warmup(chapters)
      warmedUp = true
    }
  }

  override fun flow(): Flow<List<Book>> {
    return combine(contentRepo.flow(), customMetadataRepo.flow(), goodreads.data) {
      contents,
      customs,
      details ->
      contents
        .filter { it.isActive }
        .mapNotNull { content ->
          content.book(customs[content.id] ?: CustomMetadata(content.id), details[content.id.value])
        }
    }
  }

  override suspend fun all(): List<Book> {
    val details = goodreads.data.first()
    return contentRepo
      .all()
      .filter { it.isActive }
      .mapNotNull { it.book(customMetadataRepo.get(it.id), details[it.id.value]) }
  }

  override fun flow(id: BookId): Flow<Book?> {
    return combine(contentRepo.flow(id), customMetadataRepo.flow(id), goodreads.data) {
      content,
      custom,
      details ->
      content?.book(custom, details[id.value])
    }
  }

  override suspend fun get(id: BookId): Book? {
    return contentRepo.get(id)?.book(customMetadataRepo.get(id), goodreads.data.first()[id.value])
  }

  override suspend fun updateBook(
    id: BookId,
    update: (BookContent) -> BookContent,
  ) {
    updateBooks(setOf(id), update)
  }

  override suspend fun updateBooks(
    ids: Set<BookId>,
    update: (BookContent) -> BookContent,
  ) {
    mutex.withLock {
      val updated = ids.mapNotNull { id ->
        val content = contentRepo.get(id) ?: return@mapNotNull null
        update(content).takeIf { it != content }
      }
      contentRepo.put(updated)
    }
  }

  override suspend fun updateCustomMetadata(
    id: BookId,
    update: (CustomMetadata) -> CustomMetadata,
  ) {
    mutex.withLock {
      val content = contentRepo.get(id) ?: return
      val custom = customMetadataRepo.get(id)
      val details = goodreads.data.first()[id.value]
      val updated =
        update(custom)
          .followingFiles(
            content.metadata.copy(
              name = details?.title ?: content.metadata.name,
              author = details?.author ?: content.metadata.author,
              series = details?.series ?: content.metadata.series,
              part = if (details?.series != null) details.part else content.metadata.part,
            ),
          )
      if (updated != custom) {
        customMetadataRepo.put(updated)
      }
    }
  }

  private suspend fun BookContent.book(custom: CustomMetadata, details: GoodreadsMetadata?): Book? {
    warmUp()
    val chapterVersion = chapterRepo.version
    // a position save replaces one content, so the others are the same objects as before
    built[id]?.let {
      if (
        it.book.content === this &&
          it.book.custom == custom &&
          it.book.goodreads == details &&
          it.chapterVersion == chapterVersion
      ) {
        return it.book
      }
    }
    val book =
      Book(
        content = this,
        chapters =
          chapters.map { chapterId ->
            val chapter = chapterRepo.get(chapterId)
            if (chapter == null) {
              Logger.w("A book misses one of its ${chapters.size} chapters")
              return null
            }
            chapter
          },
        custom = custom,
        goodreads = details,
      )
    built[id] = BuiltBook(book, chapterVersion)
    return book
  }

  private class BuiltBook(val book: Book, val chapterVersion: Int)
}
