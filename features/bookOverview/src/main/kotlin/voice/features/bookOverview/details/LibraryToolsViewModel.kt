package voice.features.bookOverview.details

import android.app.Application
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import voice.core.data.Book
import voice.core.data.BookId
import voice.core.data.folders.AudiobookFolders
import voice.core.data.isRemote
import voice.core.data.repo.BookRepository
import voice.core.data.repo.ListeningStatsRepo
import voice.core.data.store.CurrentBookStore
import voice.core.playback.PlayerController
import voice.core.scanner.MediaScanTrigger
import voice.features.bookOverview.di.BookOverviewScope
import voice.features.bookOverview.hideBook.BookHider
import voice.navigation.Destination
import voice.navigation.Navigator

internal data class LibraryHealthReport(
  val missing: List<Book>,
  val duplicateGroups: List<List<Book>>,
  val inaccessibleFolders: Int,
)

internal fun possibleDuplicates(books: List<Book>): List<List<Book>> =
  books
    .filter { it.duration > 0 }
    .groupBy {
      Triple(
        it.name.trim().lowercase(Locale.ROOT),
        it.author?.trim()?.lowercase(Locale.ROOT),
        it.duration / 1000,
      )
    }
    .values
    .filter { it.size > 1 }

@Inject
@SingleIn(BookOverviewScope::class)
class LibraryToolsViewModel(
  val books: BookRepository,
  val stats: ListeningStatsRepo,
  val descriptions: BookDescriptionsStore,
  val goodreads: GoodreadsDetailsStore,
  private val folders: AudiobookFolders,
  private val application: Application,
  private val scanner: MediaScanTrigger,
  private val navigator: Navigator,
  private val currentBook: CurrentBookStore,
  private val player: PlayerController,
  private val bookHider: BookHider,
) {
  private val scope = MainScope()

  fun close() {
    navigator.goBack()
  }

  fun showFolders() {
    navigator.goTo(Destination.FolderPicker)
  }

  fun details(id: BookId) {
    navigator.goTo(Destination.BookDetails(id))
  }

  internal suspend fun removeFromLibrary(id: BookId) {
    bookHider.hide(listOf(id))
    navigator.goBack()
  }

  internal suspend fun restoreToLibrary(id: BookId) {
    bookHider.show(listOf(id))
  }

  fun scan() {
    scanner.scan(restartIfScanning = true)
  }

  fun saveDescription(id: BookId, description: String) {
    scope.launch { descriptions.updateData { it + (id.value to description.trim().take(10_000)) } }
  }

  fun findCover(id: BookId) {
    navigator.goTo(Destination.CoverBrowser(id))
  }

  internal suspend fun importGoodreads(
    id: BookId,
    metadata: GoodreadsMetadata,
    fields: Set<GoodreadsField>,
  ) {
    if (books.get(id) == null) return
    books.updateCustomMetadata(id) { custom ->
      custom.copy(
        name = if (GoodreadsField.Title in fields) metadata.title ?: custom.name else custom.name,
        author =
          if (GoodreadsField.Author in fields) metadata.author ?: custom.author else custom.author,
        series =
          if (GoodreadsField.Series in fields) metadata.series ?: custom.series else custom.series,
        part =
          if (GoodreadsField.Series in fields && metadata.series != null) metadata.part
          else custom.part,
      )
    }
    val description = metadata.description
    if (GoodreadsField.Description in fields && description != null) {
      descriptions.updateData { it + (id.value to description) }
    }
    goodreads.updateData { stored ->
      val previous = stored[id.value]
      stored +
        (id.value to
          GoodreadsMetadata(
            url = if (GoodreadsField.Info in fields) metadata.url else previous?.url.orEmpty(),
            title = if (GoodreadsField.Title in fields) metadata.title else previous?.title,
            author = if (GoodreadsField.Author in fields) metadata.author else previous?.author,
            series = if (GoodreadsField.Series in fields) metadata.series else previous?.series,
            part = if (GoodreadsField.Series in fields) metadata.part else previous?.part,
            description =
              if (GoodreadsField.Description in fields) metadata.description
              else previous?.description,
            genres =
              if (GoodreadsField.Genres in fields) metadata.genres else previous?.genres.orEmpty(),
            year = if (GoodreadsField.Info in fields) metadata.year else previous?.year,
            rating = if (GoodreadsField.Info in fields) metadata.rating else previous?.rating,
            ratingsCount =
              if (GoodreadsField.Info in fields) metadata.ratingsCount else previous?.ratingsCount,
          ))
    }
  }

  fun openGoodreads(url: String) {
    if (goodreadsBookId(url) != null) navigator.goTo(Destination.Website(url))
  }

  fun play(id: BookId) {
    scope.launch {
      player.pauseIfCurrentBookDifferentFrom(id)
      currentBook.updateData { id }
      navigator.goTo(Destination.Playback(id))
      player.play()
    }
  }

  internal suspend fun check(): LibraryHealthReport =
    withContext(Dispatchers.IO) {
      val library = books.all().filter { it.content.isActive }
      val inaccessible = folders.withoutAccess().first().values.sumOf { it.size }
      val missing = library.filter { book ->
        !book.id.isRemote &&
          book.content.isActive &&
          book.chapters.any { chapter ->
            val uri = chapter.id.value.toUri()
            runCatching {
                if (uri.scheme == "file") !File(requireNotNull(uri.path)).isFile
                else DocumentFile.fromSingleUri(application, uri)?.exists() != true
              }
              .getOrDefault(true)
          }
      }
      LibraryHealthReport(missing, possibleDuplicates(library), inaccessible)
    }
}
