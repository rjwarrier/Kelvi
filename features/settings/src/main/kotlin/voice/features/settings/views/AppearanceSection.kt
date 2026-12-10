@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.features.settings.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import voice.core.strings.R as StringsR
import voice.core.ui.R as UiR
import voice.core.ui.ThemeColorScheme
import voice.core.ui.ThemeMode
import voice.core.ui.rememberThemeColorScheme

@Composable
internal fun AppearanceSection(
  themeMode: ThemeMode,
  themeColorScheme: ThemeColorScheme,
  pureBlack: Boolean,
  coverColors: Boolean,
  dynamicColorAvailable: Boolean,
  onThemeModeSelect: (ThemeMode) -> Unit,
  onThemeColorSchemeSelect: (ThemeColorScheme) -> Unit,
  onPureBlackToggle: () -> Unit,
  onCoverColorsToggle: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedScheme =
    if (themeColorScheme == ThemeColorScheme.Dynamic && !dynamicColorAvailable)
      ThemeColorScheme.VoiceBlue
    else themeColorScheme
  val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5F
  SettingsIsland(
    title = stringResource(StringsR.string.settings_appearance_title),
    modifier = modifier,
  ) {
    IslandLabel(stringResource(StringsR.string.settings_appearance_theme_title))
    FlowRow(
      modifier =
        Modifier.padding(horizontal = IslandContentPadding, vertical = 8.dp).selectableGroup(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ThemeMode.entries.forEach { mode ->
        SettingsChoiceChip(
          selected = themeMode == mode,
          onClick = { onThemeModeSelect(mode) },
          text = mode.label(),
        )
      }
    }
    if (themeMode != ThemeMode.Light) {
      IslandSwitchRow(
        title = stringResource(StringsR.string.settings_appearance_pure_black_title),
        checked = pureBlack,
        onCheckedChange = { onPureBlackToggle() },
        leading = { SettingsIcon(UiR.drawable.ic_contrast) },
        summary = { Text(stringResource(StringsR.string.settings_appearance_pure_black_summary)) },
      )
    }
    Spacer(Modifier.height(16.dp))
    IslandLabel(stringResource(StringsR.string.settings_appearance_color_scheme_title))
    FlowRow(
      modifier =
        Modifier.padding(horizontal = IslandContentPadding, vertical = 8.dp).selectableGroup(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ThemeColorScheme.entries
        .filter { it != ThemeColorScheme.Dynamic || dynamicColorAvailable }
        .forEach { scheme ->
          val colors = rememberThemeColorScheme(scheme, dark)
          SettingsChoiceChip(
            selected = selectedScheme == scheme,
            onClick = { onThemeColorSchemeSelect(scheme) },
            text = scheme.label(),
            leadingIcon = { Box(Modifier.size(16.dp).background(colors.primary, CircleShape)) },
          )
        }
    }
    if (selectedScheme == ThemeColorScheme.Dynamic) {
      Text(
        stringResource(StringsR.string.settings_appearance_color_scheme_dynamic_summary),
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(horizontal = IslandContentPadding),
      )
    }
    IslandSwitchRow(
      title = stringResource(StringsR.string.settings_appearance_cover_colors_title),
      checked = coverColors,
      onCheckedChange = { onCoverColorsToggle() },
      leading = { SettingsIcon(UiR.drawable.ic_palette) },
      summary = { Text(stringResource(StringsR.string.settings_appearance_cover_colors_summary)) },
    )
  }
}

@Composable
private fun ThemeMode.label(): String =
  stringResource(
    when (this) {
      ThemeMode.FollowSystem -> StringsR.string.settings_appearance_theme_follow_system
      ThemeMode.Light -> StringsR.string.settings_appearance_theme_light
      ThemeMode.Dark -> StringsR.string.settings_appearance_theme_dark
    },
  )

@Composable
private fun ThemeColorScheme.label(): String =
  stringResource(
    when (this) {
      ThemeColorScheme.VoiceBlue -> StringsR.string.settings_appearance_color_scheme_voice_blue
      ThemeColorScheme.Dynamic -> StringsR.string.settings_appearance_color_scheme_dynamic
      ThemeColorScheme.Lagoon -> StringsR.string.settings_appearance_color_scheme_lagoon
      ThemeColorScheme.Forest -> StringsR.string.settings_appearance_color_scheme_forest
      ThemeColorScheme.Sunset -> StringsR.string.settings_appearance_color_scheme_sunset
      ThemeColorScheme.Berry -> StringsR.string.settings_appearance_color_scheme_berry
      ThemeColorScheme.Lavender -> StringsR.string.settings_appearance_color_scheme_lavender
    },
  )
