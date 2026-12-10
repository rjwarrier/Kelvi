package voice.core.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal object VayanaColors {
  val Light: ColorScheme =
    lightColorScheme(
      primary = Color(0xFF006A60),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFF9EF2E5),
      onPrimaryContainer = Color(0xFF00201C),
      secondary = Color(0xFF4A635F),
      onSecondary = Color(0xFFFFFFFF),
      secondaryContainer = Color(0xFFCCE8E1),
      onSecondaryContainer = Color(0xFF05201C),
      tertiary = Color(0xFF456179),
      onTertiary = Color(0xFFFFFFFF),
      tertiaryContainer = Color(0xFFCCE5FF),
      onTertiaryContainer = Color(0xFF001E31),
      background = Color(0xFFF4FBF8),
      onBackground = Color(0xFF161D1B),
      surface = Color(0xFFF4FBF8),
      onSurface = Color(0xFF161D1B),
      surfaceVariant = Color(0xFFDAE5E1),
      onSurfaceVariant = Color(0xFF3F4946),
      surfaceContainerLowest = Color(0xFFFFFFFF),
      surfaceContainerLow = Color(0xFFEFF5F2),
      surfaceContainer = Color(0xFFE9EFEC),
      surfaceContainerHigh = Color(0xFFE3EAE7),
      surfaceContainerHighest = Color(0xFFDDE4E1),
      outline = Color(0xFF6F7976),
      outlineVariant = Color(0xFFBEC9C5),
      error = Color(0xFFB3261E),
      onError = Color(0xFFFFFFFF),
      errorContainer = Color(0xFFF9DEDC),
      onErrorContainer = Color(0xFF410E0B),
    )

  val Dark: ColorScheme =
    darkColorScheme(
      primary = Color(0xFF82D5C9),
      onPrimary = Color(0xFF003730),
      primaryContainer = Color(0xFF005047),
      onPrimaryContainer = Color(0xFF9EF2E5),
      secondary = Color(0xFFB1CCC5),
      onSecondary = Color(0xFF1C3531),
      secondaryContainer = Color(0xFF334B47),
      onSecondaryContainer = Color(0xFFCCE8E1),
      tertiary = Color(0xFFADCAE6),
      onTertiary = Color(0xFF143349),
      tertiaryContainer = Color(0xFF2C4A61),
      onTertiaryContainer = Color(0xFFCCE5FF),
      background = Color(0xFF0E1513),
      onBackground = Color(0xFFDDE4E1),
      surface = Color(0xFF0E1513),
      onSurface = Color(0xFFDDE4E1),
      surfaceVariant = Color(0xFF3F4946),
      onSurfaceVariant = Color(0xFFBEC9C5),
      surfaceContainerLowest = Color(0xFF090F0E),
      surfaceContainerLow = Color(0xFF161D1B),
      surfaceContainer = Color(0xFF1A211F),
      surfaceContainerHigh = Color(0xFF252B2A),
      surfaceContainerHighest = Color(0xFF303635),
      outline = Color(0xFF899390),
      outlineVariant = Color(0xFF3F4946),
      error = Color(0xFFF2B8B5),
      onError = Color(0xFF601410),
      errorContainer = Color(0xFF8C1D18),
      onErrorContainer = Color(0xFFF9DEDC),
    )
}
