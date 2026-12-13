package voice.core.scanner

import androidx.core.net.toUri
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import voice.core.data.BookId
import voice.core.data.Chapter
import voice.core.data.ChapterId
import voice.core.data.CustomMetadata
import voice.core.data.GoodreadsDetailsStore
import voice.core.data.GoodreadsMetadata
import voice.core.data.repo.BookContentRepo
import voice.core.data.repo.CustomMetadataRepo
import voice.core.documentfile.FileBasedDocumentFile

@RunWith(AndroidJUnit4::class)
class BookParserTest {

  @get:Rule val testFolder = TemporaryFolder()

  private val parser =
    BookParser(
      contentRepo = mockk(),
      customMetadataRepo = mockk(),
      mediaAnalyzer = mockk(),
      fileFactory = mockk(),
      goodreads = mockk(),
    )

  @Test
  fun `rescanning imported books preserves manual details even when source names match`() =
    runTest {
      val folder = testFolder.newFolder("Manual title")
      val found = FoundBook(FileBasedDocumentFile(folder))
      val chapters = listOf(chapter(File(folder, "track.mp3").apply { createNewFile() }))
      val analyzed = metadata(album = "Manual title", title = "Chapter")
      val original = parser.parse(chapters, BookId(folder.toUri()), analyzed, found)
      val contentRepo = mockk<BookContentRepo>(relaxUnitFun = true)
      val customs = mockk<CustomMetadataRepo>(relaxUnitFun = true)
      coEvery { contentRepo.get(original.id) } returns original
      coEvery { customs.get(original.id) } returns
        CustomMetadata(original.id, name = "Manual title")
      val details =
        GoodreadsDetailsStore(
          MemoryDataStore(
            mapOf(
              original.id.value to GoodreadsMetadata(url = "", title = "Goodreads title"),
            ),
          ),
        )
      val scanning = BookParser(contentRepo, customs, mockk(), mockk(), details)
      val rescanned = scanning.parseAndStore(chapters, found, analyzed)
      assertEquals(original.id, rescanned.id)
      coVerify(exactly = 0) { customs.put(any()) }
    }

  @Test
  fun folderBookUsesFolderNameWhenAlbumMissing() {
    val bookFolder = testFolder.newFolder("My Audiobook")
    val chapters =
      listOf(
        chapter(File(bookFolder, "1.mp3").apply { createNewFile() }),
        chapter(File(bookFolder, "2.mp3").apply { createNewFile() }),
      )

    val content =
      parser.parse(
        chapters = chapters,
        id = BookId(bookFolder.toUri()),
        analyzed = metadata(album = null, title = "First Chapter Title"),
        book = FoundBook(FileBasedDocumentFile(bookFolder)),
      )

    assertEquals(expected = "My Audiobook", actual = content.metadata.name)
  }

  @Test
  fun folderBookWithSingleChapterStillUsesFolderName() {
    val bookFolder = testFolder.newFolder("Harry Potter 3")
    val chapters = listOf(chapter(File(bookFolder, "track01.mp3").apply { createNewFile() }))

    val content =
      parser.parse(
        chapters = chapters,
        id = BookId(bookFolder.toUri()),
        analyzed = metadata(album = null, title = "Track Title"),
        book = FoundBook(FileBasedDocumentFile(bookFolder)),
      )

    assertEquals(expected = "Harry Potter 3", actual = content.metadata.name)
  }

  @Test
  fun singleFileBookUsesTitleWhenAlbumMissing() {
    val bookFile = testFolder.newFile("book.mp3")
    val chapters = listOf(chapter(bookFile))

    val content =
      parser.parse(
        chapters = chapters,
        id = BookId(bookFile.toUri()),
        analyzed = metadata(album = null, title = "The Title"),
        book = FoundBook(FileBasedDocumentFile(bookFile)),
      )

    assertEquals(expected = "The Title", actual = content.metadata.name)
  }

  @Test
  fun albumAlwaysWinsOverTitleAndFolderName() {
    val bookFolder = testFolder.newFolder("Folder Name")
    val chapters =
      listOf(
        chapter(File(bookFolder, "1.mp3").apply { createNewFile() }),
        chapter(File(bookFolder, "2.mp3").apply { createNewFile() }),
      )

    val content =
      parser.parse(
        chapters = chapters,
        id = BookId(bookFolder.toUri()),
        analyzed = metadata(album = "Album Name", title = "First Chapter Title"),
        book = FoundBook(FileBasedDocumentFile(bookFolder)),
      )

    assertEquals(expected = "Album Name", actual = content.metadata.name)
  }

  @Test
  fun missingMetadataFallsBackToFolderName() {
    val bookFolder = testFolder.newFolder("Fallback Folder")
    val chapters =
      listOf(
        chapter(File(bookFolder, "1.mp3").apply { createNewFile() }),
        chapter(File(bookFolder, "2.mp3").apply { createNewFile() }),
      )

    val content =
      parser.parse(
        chapters = chapters,
        id = BookId(bookFolder.toUri()),
        analyzed = null,
        book = FoundBook(FileBasedDocumentFile(bookFolder)),
      )

    assertEquals(expected = "Fallback Folder", actual = content.metadata.name)
  }

  private fun chapter(file: File): Chapter =
    Chapter(
      id = ChapterId(file.toUri()),
      name = "Chapter",
      duration = 1000L,
      fileLastModified = Instant.fromEpochMilliseconds(0),
      markData = emptyList(),
      fileSize = 0,
    )

  private fun metadata(
    album: String?,
    title: String?,
  ): Metadata =
    Metadata(
      duration = 1000L,
      artist = null,
      album = album,
      title = title,
      fileName = "file",
      chapters = emptyList(),
      genre = null,
      narrator = null,
      series = null,
      part = null,
    )
}
