@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.features.settings.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import voice.core.strings.R as StringsR
import voice.core.ui.AttentionBadge
import voice.core.ui.R as UiR

@Composable
internal fun LibrarySection(
  folderNames: List<String>,
  foldersWithoutAccess: Boolean,
  audiobookshelfServer: String?,
  useGrid: Boolean,
  onFoldersClick: () -> Unit,
  onAudiobookshelfClick: () -> Unit,
  onUseGridChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  onHealthClick: () -> Unit = {},
) {
  SettingsIsland(
    title = stringResource(StringsR.string.settings_library_title),
    modifier = modifier,
  ) {
    IslandRow(
      title = stringResource(StringsR.string.library_folders_title),
      onClick = onFoldersClick,
      leading = {
        BadgedBox(
          badge = {
            if (foldersWithoutAccess)
              AttentionBadge(stringResource(StringsR.string.library_folders_no_access_badge))
          },
        ) {
          SettingsIcon(UiR.drawable.ic_folder)
        }
      },
      summary = {
        Text(
          if (folderNames.isEmpty())
            stringResource(StringsR.string.settings_library_folders_summary)
          else folderNames.joinToString(", "),
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
      },
    )
    IslandRow(
      title = stringResource(StringsR.string.audiobookshelf_title),
      onClick = onAudiobookshelfClick,
      leading = { SettingsIcon(UiR.drawable.ic_dns) },
      summary = {
        Text(
          audiobookshelfServer
            ?: stringResource(StringsR.string.settings_library_audiobookshelf_summary),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      },
    )
    Spacer(Modifier.height(12.dp))
    IslandRow(
      title = stringResource(StringsR.string.library_health_title),
      onClick = onHealthClick,
      leading = { SettingsIcon(UiR.drawable.ic_done) },
    )
    FlowRow(
      modifier = Modifier.padding(horizontal = IslandContentPadding).selectableGroup(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SettingsChoiceChip(
        selected = !useGrid,
        onClick = { onUseGridChange(false) },
        text = stringResource(StringsR.string.settings_library_layout_list),
      )
      SettingsChoiceChip(
        selected = useGrid,
        onClick = { onUseGridChange(true) },
        text = stringResource(StringsR.string.settings_library_layout_grid),
      )
    }
  }
}
