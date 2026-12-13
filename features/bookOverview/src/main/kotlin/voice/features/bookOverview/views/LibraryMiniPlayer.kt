package voice.features.bookOverview.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import voice.core.strings.R as StringsR
import voice.core.ui.PlayPauseIcon
import voice.features.bookOverview.overview.BookOverviewItemViewState

@Composable
internal fun LibraryMiniPlayer(
  book: BookOverviewItemViewState,
  playing: Boolean,
  onOpen: () -> Unit,
  onPlay: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onOpen,
    modifier = modifier.testTag("library_mini_player"),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
  ) {
    Column {
      Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        BookCover(bookId = book.id, cover = book.cover, modifier = Modifier.size(48.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
          Text(
            book.name,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            stringResource(StringsR.string.playback_book_progress_remaining, book.remainingTime),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onPlay, modifier = Modifier.testTag("mini_player_toggle")) {
          PlayPauseIcon(
            playing = playing,
            contentDescription =
              stringResource(
                if (playing) StringsR.string.playback_action_pause
                else StringsR.string.playback_action_play,
              ),
          )
        }
      }
      LinearProgressIndicator(
        progress = { book.progress },
        modifier = Modifier.fillMaxWidth(),
        gapSize = 0.dp,
        drawStopIndicator = {},
      )
    }
  }
}
