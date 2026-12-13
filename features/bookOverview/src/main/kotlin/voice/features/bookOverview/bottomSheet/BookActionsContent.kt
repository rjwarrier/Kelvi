@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.features.bookOverview.bottomSheet

import android.text.format.Formatter
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import coil3.compose.AsyncImage
import java.text.NumberFormat
import voice.core.audiobookshelf.download.BookDownloadState
import voice.core.audiobookshelf.download.WaitingFor
import voice.core.data.BookCategory
import voice.core.strings.R as StringsR
import voice.core.ui.R as UiR
import voice.core.ui.ShapedIcon
import voice.core.ui.bookText
import voice.core.ui.rememberCoverThumbnailRequest
import voice.features.bookOverview.overview.BookOverviewItemViewState
import voice.features.bookOverview.overview.nameRes

private val EditItems =
  listOf(
    BottomSheetItem.Download,
    BottomSheetItem.StopDownload,
    BottomSheetItem.RetryDownload,
    BottomSheetItem.RemoveDownload,
    BottomSheetItem.Select,
    BottomSheetItem.Edit,
    BottomSheetItem.InternetCover,
    BottomSheetItem.FileCover,
    BottomSheetItem.SplitOrJoin,
  )

/** The order a book moves through, so the picker reads like a timeline. */
private val StatusOrder =
  listOf(
    BookCategory.NOT_STARTED,
    BookCategory.CURRENT,
    BookCategory.FINISHED,
  )

@Composable
internal fun BookActionsContent(
  book: BookOverviewItemViewState,
  source: BookSource?,
  download: BookDownloadState?,
  bookSize: Long,
  category: BookCategory,
  items: List<BottomSheetItem>,
  onItemClick: (BottomSheetItem) -> Unit,
  onStatusChange: (BookCategory) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp)
        .padding(bottom = 24.dp),
  ) {
    BookHeader(
      book = book,
      source = source,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
    Spacer(Modifier.height(20.dp))
    ActionRow(
      item = BottomSheetItem.Details,
      style = BottomSheetItem.Details.style(),
      shape = MaterialTheme.shapes.large,
      onClick = { onItemClick(BottomSheetItem.Details) },
      quiet = true,
      modifier = Modifier.testTag("book_details_action"),
    )
    Spacer(Modifier.height(16.dp))
    StatusPicker(
      current = category,
      onSelect = onStatusChange,
    )
    val edits = EditItems.filter { it in items }
    if (edits.isNotEmpty()) {
      Spacer(Modifier.height(20.dp))
      Column(
        Modifier.clip(MaterialTheme.shapes.medium)
          .background(MaterialTheme.colorScheme.surfaceContainerLow),
      ) {
        edits.forEachIndexed { index, item ->
          ActionRow(
            item = item,
            style = item.style(),
            shape = RectangleShape,
            onClick = { onItemClick(item) },
            quiet = true,
            supportingText = item.supportingText(download, bookSize),
            progress =
              (download as? BookDownloadState.Downloading)?.progress?.takeIf {
                item == BottomSheetItem.StopDownload
              },
          )
          if (index < edits.lastIndex)
            HorizontalDivider(
              modifier = Modifier.padding(start = 52.dp, end = 12.dp),
              color = MaterialTheme.colorScheme.outlineVariant,
            )
        }
      }
    }
    val visibility = listOf(BottomSheetItem.Hide, BottomSheetItem.Show).firstOrNull { it in items }
    if (visibility != null) {
      Spacer(Modifier.height(16.dp))
      ActionRow(
        item = visibility,
        style = visibility.style(),
        shape = MaterialTheme.shapes.medium,
        onClick = { onItemClick(visibility) },
        supportingText = visibility.supportingText(download, bookSize),
        quiet = true,
      )
    }
    if (BottomSheetItem.DeleteBook in items) {
      Spacer(Modifier.height(12.dp))
      ActionRow(
        item = BottomSheetItem.DeleteBook,
        style = BottomSheetItem.DeleteBook.style(),
        shape = MaterialTheme.shapes.largeIncreased,
        onClick = { onItemClick(BottomSheetItem.DeleteBook) },
        quiet = true,
        titleColor = MaterialTheme.colorScheme.error,
      )
    }
  }
}

@Composable
private fun BookHeader(
  book: BookOverviewItemViewState,
  source: BookSource?,
  modifier: Modifier = Modifier,
) {
  val largeText = LocalDensity.current.fontScale >= 1.5F
  BoxWithConstraints(modifier.fillMaxWidth()) {
    if (largeText || maxWidth < 320.dp) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HeaderCover(book)
        BookHeaderWords(book, source)
      }
    } else {
      Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        HeaderCover(book)
        BookHeaderWords(book, source, Modifier.weight(1F))
      }
    }
  }
}

@Composable
private fun HeaderCover(book: BookOverviewItemViewState) {
  AsyncImage(
    modifier = Modifier.size(72.dp).clip(MaterialTheme.shapes.small),
    model = rememberCoverThumbnailRequest(book.cover),
    placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceContainerHighest),
    error = painterResource(UiR.drawable.album_art),
    contentScale = ContentScale.Crop,
    contentDescription = null,
  )
}

@Composable
private fun BookHeaderWords(
  book: BookOverviewItemViewState,
  source: BookSource?,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val percentFormat = remember { NumberFormat.getPercentInstance() }
  Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      book.name,
      style = MaterialTheme.typography.titleLarge.bookText(),
      maxLines = 3,
      overflow = TextOverflow.Ellipsis,
    )
    book.author?.let {
      Text(
        it,
        style = MaterialTheme.typography.bodyMedium.bookText(),
        color = colors.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    book.series?.let {
      Text(
        it,
        style = MaterialTheme.typography.bodySmall.bookText(),
        color = colors.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (source != null) SourceLine(source)
    LinearProgressIndicator(
      progress = { book.progress.coerceIn(0F, 1F) },
      modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp),
      color = colors.primary,
      trackColor = colors.outlineVariant,
    )
    FlowRow(
      Modifier.fillMaxWidth().testTag("book_action_progress"),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        stringResource(
          StringsR.string.playback_book_progress_read,
          percentFormat.format(book.progress.toDouble()),
        ),
        style = MaterialTheme.typography.labelMedium,
        color = colors.onSurfaceVariant,
      )
      Text(
        stringResource(StringsR.string.playback_book_progress_remaining, book.remainingTime),
        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
        color = colors.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SourceLine(source: BookSource) {
  val (icon, text) =
    when (source) {
      BookSource.Device ->
        UiR.drawable.ic_smartphone to stringResource(StringsR.string.book_source_device)
      is BookSource.Server ->
        UiR.drawable.ic_dns to
          when (source.download) {
            BookSource.Download.None -> source.name
            BookSource.Download.Done ->
              stringResource(StringsR.string.book_source_server_downloaded, source.name)
          }
    }
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(
      painter = painterResource(icon),
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(16.dp),
    )
    Spacer(Modifier.width(6.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun StatusPicker(
  current: BookCategory,
  onSelect: (BookCategory) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selected by remember(current) { mutableStateOf(current) }
  val haptics = LocalHapticFeedback.current
  val largeText = LocalDensity.current.fontScale >= 1.3F
  BoxWithConstraints(modifier.fillMaxWidth().testTag("book_status_picker")) {
    val stacked = largeText || maxWidth < 340.dp
    val choose: (BookCategory) -> Unit = { category ->
      if (category != selected) {
        selected = category
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        onSelect(category)
      }
    }
    if (stacked) {
      Column(
        Modifier.fillMaxWidth().selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatusOrder.forEach { category ->
          StatusTile(category, category == selected, { choose(category) }, horizontal = true)
        }
      }
    } else {
      Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatusOrder.forEach { category ->
          StatusTile(
            category,
            category == selected,
            { choose(category) },
            modifier = Modifier.weight(1F).fillMaxHeight(),
          )
        }
      }
    }
  }
}

@Composable
private fun StatusTile(
  category: BookCategory,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  horizontal: Boolean = false,
) {
  val colors = MaterialTheme.colorScheme
  val shape = MaterialTheme.shapes.small
  val icon =
    when (category) {
      BookCategory.NOT_STARTED -> UiR.drawable.ic_hourglass_empty
      BookCategory.CURRENT -> UiR.drawable.ic_headphones
      BookCategory.FINISHED -> UiR.drawable.ic_check
    }
  val container = if (selected) colors.secondaryContainer else colors.surfaceContainerLow
  val content = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant
  val frame =
    modifier
      .clip(shape)
      .background(container)
      .border(
        if (selected) 2.dp else 1.dp,
        if (selected) colors.primary else colors.outlineVariant,
        shape,
      )
      .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
      .testTag("book_status_${category.name}")
  val iconContent: @Composable () -> Unit = {
    Icon(
      painterResource(icon),
      contentDescription = null,
      tint = content,
      modifier = Modifier.size(22.dp),
    )
  }
  if (horizontal) {
    Row(
      frame.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      iconContent()
      Text(
        stringResource(category.nameRes),
        color = content,
        style = MaterialTheme.typography.bodyMedium,
      )
    }
  } else {
    Column(
      frame.padding(horizontal = 8.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      iconContent()
      Text(
        stringResource(category.nameRes),
        color = content,
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
      )
    }
  }
}

internal class ActionStyle(
  val shape: RoundedPolygon,
  val container: Color,
  val content: Color,
)

@Composable
internal fun BottomSheetItem.style(): ActionStyle {
  val colors = MaterialTheme.colorScheme
  return when (this) {
    BottomSheetItem.Details,
    BottomSheetItem.Edit ->
      ActionStyle(MaterialShapes.Pentagon, colors.secondaryContainer, colors.onSecondaryContainer)
    BottomSheetItem.InternetCover ->
      ActionStyle(MaterialShapes.Clover4Leaf, colors.tertiaryContainer, colors.onTertiaryContainer)
    BottomSheetItem.FileCover ->
      ActionStyle(MaterialShapes.Cookie4Sided, colors.primaryContainer, colors.onPrimaryContainer)
    BottomSheetItem.Hide,
    BottomSheetItem.Show ->
      ActionStyle(MaterialShapes.Ghostish, colors.secondaryContainer, colors.onSecondaryContainer)
    BottomSheetItem.Select ->
      ActionStyle(MaterialShapes.Clover8Leaf, colors.primaryContainer, colors.onPrimaryContainer)
    BottomSheetItem.SplitOrJoin ->
      ActionStyle(MaterialShapes.Flower, colors.tertiaryContainer, colors.onTertiaryContainer)
    BottomSheetItem.DeleteBook ->
      ActionStyle(MaterialShapes.Cookie9Sided, colors.errorContainer, colors.onErrorContainer)
    BottomSheetItem.Download,
    BottomSheetItem.StopDownload,
    BottomSheetItem.RetryDownload ->
      ActionStyle(MaterialShapes.Sunny, colors.primaryContainer, colors.onPrimaryContainer)
    BottomSheetItem.RemoveDownload ->
      ActionStyle(MaterialShapes.Sunny, colors.surfaceContainerHighest, colors.onSurfaceVariant)
    // the shapes and colors of the status picker
    BottomSheetItem.BookCategoryMarkAsNotStarted ->
      ActionStyle(
        MaterialShapes.Cookie6Sided,
        colors.secondaryContainer,
        colors.onSecondaryContainer,
      )
    BottomSheetItem.BookCategoryMarkAsCurrent ->
      ActionStyle(MaterialShapes.Sunny, colors.primaryContainer, colors.onPrimaryContainer)
    BottomSheetItem.BookCategoryMarkAsCompleted ->
      ActionStyle(MaterialShapes.SoftBurst, colors.tertiaryContainer, colors.onTertiaryContainer)
  }
}

@Composable
internal fun ActionRow(
  item: BottomSheetItem,
  style: ActionStyle,
  shape: Shape,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  title: String = stringResource(item.titleRes),
  titleColor: Color = MaterialTheme.colorScheme.onSurface,
  supportingText: String? = null,
  progress: Float? = null,
  quiet: Boolean = false,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val rotation by
    animateFloatAsState(
      targetValue = if (pressed && !quiet) 45F else 0F,
      animationSpec = spring(dampingRatio = 0.4F, stiffness = Spring.StiffnessMediumLow),
      label = "actionIconRotation",
    )
  Surface(
    onClick = onClick,
    modifier = modifier.fillMaxWidth(),
    shape = shape,
    color =
      if (quiet) MaterialTheme.colorScheme.surfaceContainerLow
      else MaterialTheme.colorScheme.surfaceContainerHigh,
    interactionSource = interactionSource,
  ) {
    Row(
      modifier =
        Modifier.heightIn(min = if (quiet) 56.dp else 68.dp)
          .padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(contentAlignment = Alignment.Center) {
        if (quiet)
          Icon(
            painterResource(item.icon),
            contentDescription = null,
            tint =
              if (item == BottomSheetItem.DeleteBook) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
          )
        else
          ShapedIcon(
            icon = item.icon,
            shape = style.shape,
            containerColor = style.container,
            contentColor = style.content,
            size = if (progress != null) 36.dp else 44.dp,
            shapeRotation = rotation,
          )
        if (progress != null) {
          val animatedProgress by animateFloatAsState(progress, label = "downloadProgress")
          CircularProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.size(48.dp),
            strokeWidth = 3.dp,
          )
        }
      }
      Spacer(Modifier.width(16.dp))
      Column(Modifier.weight(1F), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = title,
          style =
            (if (quiet) MaterialTheme.typography.bodyLarge
              else MaterialTheme.typography.titleMedium)
              .copy(hyphens = Hyphens.Auto),
          color = titleColor,
        )
        if (supportingText != null) {
          Text(
            text = supportingText,
            style =
              (if (quiet) MaterialTheme.typography.bodySmall
                else MaterialTheme.typography.bodyMedium)
                .copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      if (
        !quiet ||
          item in
            listOf(
              BottomSheetItem.Details,
              BottomSheetItem.Edit,
              BottomSheetItem.InternetCover,
              BottomSheetItem.FileCover,
              BottomSheetItem.SplitOrJoin,
            )
      ) {
        Spacer(Modifier.width(8.dp))
        Icon(
          painter = painterResource(UiR.drawable.ic_chevron_right),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun BottomSheetItem.supportingText(
  download: BookDownloadState?,
  bookSize: Long,
): String? {
  val context = LocalContext.current
  return when (this) {
    BottomSheetItem.Download ->
      bookSize.takeIf { it > 0 }?.let { Formatter.formatShortFileSize(context, it) }
    BottomSheetItem.StopDownload -> {
      val downloading = download as? BookDownloadState.Downloading ?: return null
      when (downloading.waitingFor) {
        WaitingFor.Wifi -> stringResource(StringsR.string.book_download_waiting_for_wifi)
        WaitingFor.Connection ->
          stringResource(StringsR.string.book_download_waiting_for_connection)
        null ->
          if (downloading.totalBytes > 0) {
            stringResource(
              StringsR.string.book_download_progress,
              Formatter.formatShortFileSize(context, downloading.downloadedBytes),
              Formatter.formatShortFileSize(context, downloading.totalBytes),
            )
          } else {
            NumberFormat.getPercentInstance().format(downloading.progress)
          }
      }
    }
    BottomSheetItem.Hide -> stringResource(StringsR.string.book_remove_keep_files)
    BottomSheetItem.RetryDownload -> stringResource(StringsR.string.book_download_failed)
    BottomSheetItem.RemoveDownload ->
      (download as? BookDownloadState.Downloaded)?.let {
        stringResource(
          StringsR.string.audiobookshelf_settings_downloads_used,
          Formatter.formatShortFileSize(context, it.bytes),
        )
      }
    else -> null
  }
}
