@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package voice.features.bookOverview.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation3.runtime.NavEntry
import coil3.compose.AsyncImage
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import voice.core.common.rootGraphAs
import voice.core.data.Book
import voice.core.data.BookId
import voice.core.data.isRemote
import voice.core.strings.R as StringsR
import voice.core.ui.MaxContentWidth
import voice.core.ui.R as UiR
import voice.core.ui.formatTime
import voice.core.ui.rememberFullSizeCoverRequest
import voice.features.bookOverview.di.BookOverviewGraph
import voice.navigation.Destination
import voice.navigation.NavEntryProvider

@BindingContainer
@ContributesTo(AppScope::class)
object LibraryToolsProvider {
  @Provides
  @IntoSet
  fun health(): NavEntryProvider<*> =
    NavEntryProvider<Destination.LibraryHealth> { key ->
      NavEntry(key) { LibraryHealthScreen(tools()) }
    }

  @Provides
  @IntoSet
  fun details(): NavEntryProvider<*> =
    NavEntryProvider<Destination.BookDetails> { key ->
      NavEntry(key) { BookDetailsScreen(key.bookId, tools()) }
    }
}

@Composable
private fun tools(): LibraryToolsViewModel =
  retain<BookOverviewGraph> {
      rootGraphAs<BookOverviewGraph.Factory.Provider>().bookOverviewGraphProviderFactory.create()
    }
    .libraryToolsViewModel

@Composable
private fun ToolsScaffold(
  title: String,
  onClose: () -> Unit,
  content: @Composable (PaddingValues) -> Unit,
) {
  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(title) },
        navigationIcon = {
          IconButton(onClick = onClose) {
            Icon(
              painterResource(UiR.drawable.ic_arrow_back),
              stringResource(StringsR.string.common_action_back),
            )
          }
        },
      )
    },
    content = { padding ->
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) { content(padding) }
    },
  )
}

@Composable
private fun LibraryHealthScreen(model: LibraryToolsViewModel) {
  var check by remember { mutableIntStateOf(0) }
  val report by
    produceState<LibraryHealthReport?>(null, check) {
      value = null
      value = model.check()
    }
  ToolsScaffold(stringResource(StringsR.string.library_health_title), model::close) { padding ->
    LazyColumn(
      Modifier.padding(padding).widthIn(max = MaxContentWidth).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      item {
        Button(
          onClick = {
            model.scan()
            check++
          },
        ) {
          Text(stringResource(StringsR.string.library_health_scan))
        }
        TextButton(onClick = model::showFolders) {
          Text(stringResource(StringsR.string.library_folders_title))
        }
      }
      val result = report
      if (result == null) item { CircularProgressIndicator() }
      else {
        item {
          Text(
            "${stringResource(StringsR.string.library_folders_no_access)}: ${result.inaccessibleFolders}",
          )
        }
        item {
          Text(
            "${stringResource(StringsR.string.library_health_missing)}: ${result.missing.size}",
            style = MaterialTheme.typography.titleMedium,
          )
        }
        items(result.missing, key = { "missing-${it.id.value}" }) { book ->
          TextButton(onClick = { model.details(book.id) }) { Text(book.name) }
        }
        item {
          Text(
            "${stringResource(StringsR.string.library_health_duplicates)}: ${result.duplicateGroups.size}",
            style = MaterialTheme.typography.titleMedium,
          )
        }
        result.duplicateGroups.forEach { group ->
          item {
            Column {
              group.forEachIndexed { index, book ->
                TextButton(onClick = { model.details(book.id) }) {
                  Text("${book.name} · ${index + 1}")
                }
              }
            }
          }
        }
        if (
          result.missing.isEmpty() &&
            result.duplicateGroups.isEmpty() &&
            result.inaccessibleFolders == 0
        ) {
          item { Text(stringResource(StringsR.string.library_health_clear)) }
        }
      }
    }
  }
}

@Composable
private fun BookDetailsScreen(id: BookId, model: LibraryToolsViewModel) {
  val loaded by remember(id) { model.books.flow(id).map { LoadedBook(it) } }.collectAsState(null)
  val book = loaded?.book
  val sessions by remember { model.stats.sessions() }.collectAsState(emptyList())
  val descriptions by model.descriptions.data.collectAsState(emptyMap())
  val description = descriptions[id.value].orEmpty()
  val imported by model.goodreads.data.collectAsState(emptyMap())
  val metadata = imported[id.value]
  var fetching by rememberSaveable(id.value) { mutableStateOf(false) }
  var removing by rememberSaveable(id.value) { mutableStateOf(false) }
  var savingRemoval by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()
  var editing by rememberSaveable(id.value) { mutableStateOf(false) }
  var draft by rememberSaveable(id.value, description) { mutableStateOf(description) }
  ToolsScaffold(stringResource(StringsR.string.book_details_title), model::close) { padding ->
    val current = book
    if (current == null) {
      if (loaded == null) CircularProgressIndicator(Modifier.padding(padding))
      else
        Text(
          stringResource(StringsR.string.history_empty_title),
          Modifier.padding(padding).padding(16.dp),
        )
      return@ToolsScaffold
    }
    val history = sessions.filter { it.bookId == id }.sortedByDescending { it.startedAtMillis }
    LazyColumn(
      Modifier.padding(padding).widthIn(max = MaxContentWidth).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          shape = MaterialTheme.shapes.large,
        ) {
          Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BookDetailsHeader(current)
            if (metadata?.genres.isNullOrEmpty()) current.genre?.let { Text(it) }
            if (!id.isRemote)
              Text(
                id.value.toUri().lastPathSegment.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            Text(formatTime(current.duration))
            LinearProgressIndicator(
              progress = {
                if (current.duration > 0)
                  (current.position.toFloat() / current.duration).coerceIn(0f, 1f)
                else 0f
              },
              modifier = Modifier.fillMaxWidth(),
              gapSize = 0.dp,
              drawStopIndicator = {},
            )
            OutlinedButton(onClick = { model.play(id) }, shape = MaterialTheme.shapes.small) {
              Text(stringResource(StringsR.string.playback_action_play))
            }
            val chipColors =
              AssistChipDefaults.assistChipColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                leadingIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              AssistChip(
                onClick = { fetching = true },
                label = { Text(stringResource(StringsR.string.goodreads_fetch)) },
                leadingIcon = {
                  Icon(
                    painterResource(UiR.drawable.ic_library_books),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                },
                colors = chipColors,
                border = null,
                shape = MaterialTheme.shapes.small,
              )
              AssistChip(
                onClick = { model.findCover(id) },
                label = { Text(stringResource(StringsR.string.cover_search_hint)) },
                leadingIcon = {
                  Icon(
                    painterResource(UiR.drawable.ic_image_search),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                },
                colors = chipColors,
                border = null,
                shape = MaterialTheme.shapes.small,
              )
            }
            metadata
              ?.genres
              ?.takeIf { it.isNotEmpty() }
              ?.let {
                Text(
                  stringResource(StringsR.string.goodreads_genres),
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(it.joinToString(", "))
              }
            metadata
              ?.takeIf { it.url.isNotBlank() }
              ?.let {
                Text(
                  stringResource(StringsR.string.goodreads_info),
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(it.infoText())
                TextButton(onClick = { model.openGoodreads(it.url) }) { Text("Goodreads") }
              }
          }
        }
      }
      item {
        Text(
          stringResource(StringsR.string.book_details_description),
          style = MaterialTheme.typography.titleMedium,
        )
        if (editing) {
          OutlinedTextField(
            value = draft,
            onValueChange = { draft = it.take(10_000) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(StringsR.string.book_details_description)) },
            minLines = 3,
            maxLines = 8,
          )
          TextButton(
            onClick = {
              model.saveDescription(id, draft)
              editing = false
            },
          ) {
            Text(stringResource(StringsR.string.common_action_save))
          }
        } else {
          Text(
            description.ifBlank { stringResource(StringsR.string.history_empty_title) },
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          TextButton(onClick = { editing = true }) {
            Text(stringResource(StringsR.string.common_action_edit))
          }
        }
      }
      item {
        Text(
          stringResource(StringsR.string.playback_chapters_title),
          style = MaterialTheme.typography.titleMedium,
        )
      }
      items(current.chapters.size) { index ->
        val chapter = current.chapters[index]
        Column(Modifier.fillMaxWidth()) {
          Row(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              chapter.name ?: stringResource(StringsR.string.bookmark_chapter, index + 1),
              modifier = Modifier.weight(1f),
              style = MaterialTheme.typography.bodyMedium,
            )
            Text(
              formatTime(chapter.duration),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          if (index < current.chapters.lastIndex)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
      }
      item {
        Text(
          stringResource(StringsR.string.bookmark_tab_history),
          style = MaterialTheme.typography.titleMedium,
        )
        Text(formatTime(history.sumOf { it.listenedMillis }))
      }
      items(history.take(20), key = { it.id }) { session ->
        Text(
          "${DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(session.startedAtMillis))} · ${formatTime(session.listenedMillis)}",
        )
      }
      item {
        HorizontalDivider()
        TextButton(
          onClick = {
            if (current.custom.hidden) scope.launch { model.restoreToLibrary(id) }
            else removing = true
          },
        ) {
          Text(
            stringResource(
              if (current.custom.hidden) StringsR.string.book_show
              else StringsR.string.book_remove_library,
            ),
          )
        }
        if (!current.custom.hidden)
          Text(
            stringResource(StringsR.string.book_remove_keep_files),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
      }
    }
  }
  if (fetching && book != null) GoodreadsDialog(book, model, onClose = { fetching = false })
  if (removing)
    AlertDialog(
      onDismissRequest = { if (!savingRemoval) removing = false },
      title = { Text(stringResource(StringsR.string.book_remove_library)) },
      text = { Text(stringResource(StringsR.string.book_remove_keep_files)) },
      confirmButton = {
        TextButton(
          enabled = !savingRemoval,
          onClick = {
            savingRemoval = true
            scope.launch {
              try {
                model.removeFromLibrary(id)
                removing = false
              } finally {
                savingRemoval = false
              }
            }
          },
        ) {
          Text(stringResource(StringsR.string.book_remove_library))
        }
      },
      dismissButton = {
        TextButton(enabled = !savingRemoval, onClick = { removing = false }) {
          Text(stringResource(StringsR.string.common_dialog_cancel))
        }
      },
    )
}

private data class LoadedBook(val book: Book?)

@Composable
private fun BookDetailsHeader(book: Book) {
  val fontScale = LocalDensity.current.fontScale
  BoxWithConstraints(Modifier.fillMaxWidth()) {
    val stacked = maxWidth < 320.dp || fontScale >= 1.5F
    val cover: @Composable () -> Unit = {
      AsyncImage(
        model = rememberFullSizeCoverRequest(book.coverUrl),
        contentDescription = stringResource(StringsR.string.cover_title),
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(if (stacked) 96.dp else 108.dp).clip(MaterialTheme.shapes.small),
      )
    }
    if (stacked) {
      Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        cover()
        BookDetailsHeading(book)
      }
    } else {
      Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        cover()
        BookDetailsHeading(book, Modifier.weight(1F))
      }
    }
  }
}

@Composable
private fun BookDetailsHeading(book: Book, modifier: Modifier = Modifier) {
  Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(book.name, style = MaterialTheme.typography.titleLarge)
    book.author?.let {
      Text(
        it,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    book.series?.let {
      Text(
        listOfNotNull(it, book.part).joinToString(" · "),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    book.narrator?.let {
      Text(
        it,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
