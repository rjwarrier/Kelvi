package voice.core.ui

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val InterfaceFont =
  FontFamily(
    listOf(300, 400, 500, 600, 700, 800).map { weight ->
      Font(
        resId = R.font.jetbrains_mono,
        weight = FontWeight(weight),
        variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
      )
    },
  )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val VoiceTypography: Typography =
  Typography().run {
    copy(
      displayLarge = displayLarge.bookText().copy(fontWeight = FontWeight.Bold),
      displayMedium = displayMedium.bookText().copy(fontWeight = FontWeight.Bold),
      displaySmall = displaySmall.bookText().copy(fontWeight = FontWeight.SemiBold),
      headlineLarge = headlineLarge.bookText().copy(fontWeight = FontWeight.SemiBold),
      headlineMedium = headlineMedium.bookText().copy(fontWeight = FontWeight.SemiBold),
      headlineSmall = headlineSmall.bookText().copy(fontWeight = FontWeight.SemiBold),
      titleLarge = titleLarge.bookText(),
      titleMedium = titleMedium.bookText(),
      titleSmall = titleSmall.bookText(),
      bodyLarge = bodyLarge.bookText().copy(lineHeight = 26.sp),
      bodyMedium = bodyMedium.bookText().copy(lineHeight = 22.sp),
      bodySmall = bodySmall.bookText(),
      labelLarge = labelLarge.bookText(),
      labelMedium = labelMedium.bookText(),
      labelSmall = labelSmall.bookText(),
      displayLargeEmphasized = displayLargeEmphasized.bookText(),
      displayMediumEmphasized = displayMediumEmphasized.bookText(),
      displaySmallEmphasized = displaySmallEmphasized.bookText(),
      headlineLargeEmphasized = headlineLargeEmphasized.bookText(),
      headlineMediumEmphasized = headlineMediumEmphasized.bookText(),
      headlineSmallEmphasized = headlineSmallEmphasized.bookText(),
      titleLargeEmphasized = titleLargeEmphasized.bookText(),
      titleMediumEmphasized = titleMediumEmphasized.bookText(),
      titleSmallEmphasized = titleSmallEmphasized.bookText(),
      bodyLargeEmphasized = bodyLargeEmphasized.bookText(),
      bodyMediumEmphasized = bodyMediumEmphasized.bookText(),
      bodySmallEmphasized = bodySmallEmphasized.bookText(),
      labelLargeEmphasized = labelLargeEmphasized.bookText(),
      labelMediumEmphasized = labelMediumEmphasized.bookText(),
      labelSmallEmphasized = labelSmallEmphasized.bookText(),
    )
  }

fun TextStyle.bookText(): TextStyle = copy(fontFamily = InterfaceFont)
