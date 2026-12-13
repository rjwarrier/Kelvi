package voice.features.settings.views

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import voice.core.strings.R as StringsR
import voice.core.ui.R as UiR

internal enum class SettingsPage(
  @param:StringRes val title: Int,
  @param:DrawableRes val icon: Int,
  val keywords: List<Int>,
  val searchTerms: List<Int> = emptyList(),
) {
  Library(
    StringsR.string.settings_library_title,
    UiR.drawable.ic_folder,
    listOf(
      StringsR.string.settings_library_folders_summary,
      StringsR.string.settings_library_audiobookshelf_summary,
    ),
    listOf(
      StringsR.string.library_folders_title,
      StringsR.string.audiobookshelf_title,
      StringsR.string.settings_library_layout_list,
      StringsR.string.settings_library_layout_grid,
      StringsR.string.library_health_title,
    ),
  ),
  Appearance(
    StringsR.string.settings_appearance_title,
    UiR.drawable.ic_palette,
    listOf(
      StringsR.string.settings_appearance_theme_title,
      StringsR.string.settings_appearance_color_scheme_title,
      StringsR.string.settings_appearance_cover_colors_title,
    ),
    listOf(
      StringsR.string.settings_appearance_theme_follow_system,
      StringsR.string.settings_appearance_theme_light,
      StringsR.string.settings_appearance_theme_dark,
      StringsR.string.settings_appearance_pure_black_title,
      StringsR.string.settings_appearance_pure_black_summary,
      StringsR.string.settings_appearance_color_scheme_voice_blue,
      StringsR.string.settings_appearance_color_scheme_dynamic,
      StringsR.string.settings_appearance_color_scheme_dynamic_summary,
      StringsR.string.settings_appearance_color_scheme_lagoon,
      StringsR.string.settings_appearance_color_scheme_forest,
      StringsR.string.settings_appearance_color_scheme_sunset,
      StringsR.string.settings_appearance_color_scheme_berry,
      StringsR.string.settings_appearance_color_scheme_lavender,
      StringsR.string.settings_appearance_cover_colors_summary,
    ),
  ),
  Listening(
    StringsR.string.settings_listening_title,
    UiR.drawable.ic_headphones,
    listOf(
      StringsR.string.settings_playback_seek_time_title,
      StringsR.string.settings_playback_auto_rewind_title,
      StringsR.string.settings_playback_lock_screen_slider_title,
    ),
    listOf(
      StringsR.string.settings_playback_seek_time_summary,
      StringsR.string.settings_playback_auto_rewind_summary,
      StringsR.string.settings_playback_lock_screen_slider_summary,
    ),
  ),
  SleepTimer(
    StringsR.string.sleep_timer_dialog_title,
    UiR.drawable.ic_bedtime,
    listOf(
      StringsR.string.settings_auto_sleep_timer_title,
      StringsR.string.settings_auto_sleep_timer_start_label,
      StringsR.string.settings_auto_sleep_timer_end_label,
    ),
    listOf(StringsR.string.sleep_timer_dialog_shake_hint),
  ),
  Help(
    StringsR.string.settings_support_title,
    UiR.drawable.ic_help,
    listOf(
      StringsR.string.settings_support_faq_title,
      StringsR.string.settings_support_report_issue_title,
      StringsR.string.settings_support_suggest_idea_title,
    ),
    listOf(
      StringsR.string.settings_support_get_support_title,
      StringsR.string.settings_analytics_consent_title,
      StringsR.string.settings_analytics_consent_description,
    ),
  ),
  About(
    StringsR.string.settings_about_title,
    UiR.drawable.ic_play_arrow,
    listOf(
      StringsR.string.settings_about_kelvi_name,
      StringsR.string.settings_about_kelvi_original,
      StringsR.string.settings_about_kelvi_license,
    ),
    listOf(
      StringsR.string.settings_about_app_version_title,
      StringsR.string.settings_about_kelvi_source,
      StringsR.string.settings_about_kelvi_releases,
      StringsR.string.settings_about_kelvi_maker,
      StringsR.string.settings_about_kelvi_made_in,
      StringsR.string.settings_about_kelvi_original_source,
    ),
  ),
}

@Composable
internal fun SettingsHome(
  query: String,
  onQueryChange: (String) -> Unit,
  selectedPage: SettingsPage?,
  onPageSelected: (SettingsPage) -> Unit,
  modifier: Modifier = Modifier,
) {
  val resources = LocalResources.current
  val groups =
    listOf(
      listOf(SettingsPage.Library, SettingsPage.Appearance),
      listOf(SettingsPage.Listening, SettingsPage.SleepTimer),
      listOf(SettingsPage.Help, SettingsPage.About),
    )
  val labels = SettingsPage.entries.associateWith { resources.getString(it.title) }
  val summaries =
    SettingsPage.entries.associateWith { page ->
      page.keywords.joinToString(" · ") { resources.getString(it) }
    }
  val searchable =
    SettingsPage.entries.associateWith { page ->
      (listOf(page.title) + page.keywords + page.searchTerms).joinToString(" ") {
        resources.getString(it)
      }
    }
  val visibleGroups =
    groups
      .map { group ->
        group.filter { page ->
          query.isBlank() ||
            searchable
              .getValue(page)
              .contains(
                query.trim(),
                ignoreCase = true,
              )
        }
      }
      .filter { it.isNotEmpty() }
  LazyColumn(
    modifier = modifier.testTag("settings_home"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    item("search") {
      OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().testTag("settings_search"),
        placeholder = { Text(stringResource(StringsR.string.settings_search)) },
        leadingIcon = { Icon(painterResource(UiR.drawable.ic_search), contentDescription = null) },
        singleLine = true,
        shape = MaterialTheme.shapes.extraLarge,
      )
    }
    visibleGroups.forEach { group ->
      item(group.first().name) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          group.forEachIndexed { index, page ->
            val outer = MaterialTheme.shapes.extraLarge
            val inner = MaterialTheme.shapes.extraSmall
            val shape =
              outer.copy(
                topStart = if (index == 0) outer.topStart else inner.topStart,
                topEnd = if (index == 0) outer.topEnd else inner.topEnd,
                bottomStart =
                  if (index == group.lastIndex) outer.bottomStart else inner.bottomStart,
                bottomEnd = if (index == group.lastIndex) outer.bottomEnd else inner.bottomEnd,
              )
            val chosen = selectedPage == page
            Surface(
              onClick = { onPageSelected(page) },
              modifier =
                Modifier.fillMaxWidth().testTag("settings_category_${page.name}").semantics {
                  selected = chosen
                },
              shape = shape,
              color =
                if (chosen) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceContainerLow,
              tonalElevation = 0.dp,
              shadowElevation = 0.dp,
            ) {
              Row(
                modifier = Modifier.heightIn(min = 80.dp).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                Surface(
                  shape = MaterialTheme.shapes.small,
                  color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                  Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                    Icon(
                      painterResource(page.icon),
                      contentDescription = null,
                      modifier = Modifier.size(20.dp),
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Text(labels.getValue(page), style = MaterialTheme.typography.titleMedium)
                  Text(
                    summaries.getValue(page),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Chevron()
              }
            }
          }
        }
      }
    }
    if (visibleGroups.isEmpty()) {
      item("empty") {
        Text(
          stringResource(StringsR.string.settings_search_no_results),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(16.dp),
        )
      }
    }
  }
}
