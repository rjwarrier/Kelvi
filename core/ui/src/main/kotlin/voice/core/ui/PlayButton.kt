@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.core.ui

import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import voice.core.strings.R as StringsR

/**
 * The icon scales with the button's measured size, so it stays proportional while a shared element
 * transition animates the button between screens.
 */
@Composable
fun PlayButton(
  playing: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 104.dp,
) {
  val haptics = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val containerColor = MaterialTheme.colorScheme.primary
  val contentColor = MaterialTheme.colorScheme.onPrimary
  Box(
    modifier =
      modifier
        .size(size)
        .clip(MaterialTheme.shapes.extraLarge)
        .background(containerColor)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(color = contentColor),
          role = Role.Button,
        ) {
          haptics.performHapticFeedback(
            if (playing) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn,
          )
          onClick()
        }
        .testTag(if (playing) "pause" else "play"),
    contentAlignment = Alignment.Center,
  ) {
    PlayPauseIcon(
      playing = playing,
      contentDescription =
        stringResource(
          id =
            if (playing) StringsR.string.playback_action_pause
            else StringsR.string.playback_action_play,
        ),
      modifier = Modifier.fillMaxSize(0.4F),
      tint = contentColor,
    )
  }
}

@Composable
fun PlayPauseIcon(
  playing: Boolean,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  tint: Color = LocalContentColor.current,
) {
  // animated vectors always mirror in right to left layouts, but a play arrow never points left
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Icon(
      painter = rememberPlayPausePainter(playing),
      contentDescription = contentDescription,
      modifier = modifier,
      tint = tint,
    )
  }
}

@Composable
private fun rememberPlayPausePainter(playing: Boolean): Painter {
  return rememberAnimatedVectorPainter(
    animatedImageVector =
      AnimatedImageVector.animatedVectorResource(id = R.drawable.avd_pause_to_play),
    atEnd = !playing,
  )
}
