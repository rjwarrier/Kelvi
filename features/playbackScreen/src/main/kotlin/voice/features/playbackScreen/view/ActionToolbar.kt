@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.features.playbackScreen.view

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import java.text.DecimalFormat
import kotlinx.coroutines.launch
import voice.core.strings.R
import voice.core.ui.R as UiR
import voice.core.ui.formatTime
import voice.features.playbackScreen.BookPlayViewState

@Composable
internal fun ActionToolbar(
  showChapters: Boolean,
  sleepTimerState: BookPlayViewState.SleepTimerViewState,
  playbackSpeed: Float,
  skipSilence: Boolean,
  volumeBoostActive: Boolean,
  onChaptersClick: () -> Unit,
  onSleepTimerClick: () -> Unit,
  onSpeedClick: () -> Unit,
  onBookmarkClick: () -> Unit,
  onBookmarkLongClick: () -> Unit,
  onSkipSilenceClick: () -> Unit,
  onVolumeBoostClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val speedFormat = remember { DecimalFormat("0.0#") }
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerLow,
  ) {
    Row(
      modifier = Modifier.horizontalScroll(rememberScrollState()).padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      if (showChapters) {
        ToolbarAction(
          active = false,
          icon = UiR.drawable.ic_view_list,
          contentDescription = stringResource(R.string.playback_chapters_title),
          onClick = onChaptersClick,
          selectable = false,
          modifier = Modifier.testTag("chapters"),
        )
      }
      val sleepTimerActive = sleepTimerState is BookPlayViewState.SleepTimerViewState.Enabled
      ToolbarAction(
        active = sleepTimerActive,
        // a click cancels a running timer
        icon = if (sleepTimerActive) UiR.drawable.ic_bedtime_off else UiR.drawable.ic_bedtime,
        contentDescription = stringResource(R.string.sleep_timer_action_open),
        label =
          (sleepTimerState as? BookPlayViewState.SleepTimerViewState.Enabled.WithDuration)?.let {
            formatTime(it.leftDuration.inWholeMilliseconds)
          },
        onClick = onSleepTimerClick,
        modifier = Modifier.testTag("sleep_timer"),
      )
      val speedChanged = playbackSpeed !in 0.99F..1.01F
      ToolbarAction(
        active = speedChanged,
        icon = UiR.drawable.ic_speed,
        contentDescription = stringResource(R.string.playback_speed_title),
        label = if (speedChanged) speedFormat.format(playbackSpeed) + "×" else null,
        onClick = onSpeedClick,
      )
      BookmarkAction(
        onClick = onBookmarkClick,
        onLongClick = onBookmarkLongClick,
      )
      ToolbarAction(
        active = skipSilence,
        icon = UiR.drawable.ic_content_cut,
        contentDescription = stringResource(R.string.playback_option_skip_silence),
        onClick = onSkipSilenceClick,
        toggle = true,
        // the only option that doesn't open a titled screen, and its icon alone is ambiguous
        showTooltipOnClick = true,
      )
      ToolbarAction(
        active = volumeBoostActive,
        icon = UiR.drawable.ic_volume_up,
        contentDescription = stringResource(R.string.playback_option_volume_boost),
        onClick = onVolumeBoostClick,
      )
    }
  }
}

@Composable
private fun BookmarkAction(
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  ToolbarAction(
    active = false,
    icon = UiR.drawable.ic_collections_bookmark,
    modifier = modifier,
    contentDescription = stringResource(R.string.bookmark_title),
    onClick = onClick,
    onLongClick = {
      haptics.performHapticFeedback(HapticFeedbackType.LongPress)
      onLongClick()
    },
    onLongClickLabel = stringResource(R.string.bookmark_save_moment),
    selectable = false,
  )
}

@Composable
private fun ToolbarAction(
  active: Boolean,
  @DrawableRes icon: Int,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  label: String? = null,
  onLongClick: (() -> Unit)? = null,
  onLongClickLabel: String? = null,
  selectable: Boolean = true,
  toggle: Boolean = false,
  showTooltipOnClick: Boolean = false,
) {
  val scope = rememberCoroutineScope()
  val tooltipState = rememberTooltipState()
  TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
    tooltip = { PlainTooltip { Text(contentDescription) } },
    state = tooltipState,
    // a long click of its own takes precedence over showing the tooltip
    enableUserInput = onLongClick == null,
  ) {
    ToolbarActionContent(
      active = active,
      icon = icon,
      contentDescription = contentDescription,
      label = label,
      selectable = selectable,
      toggle = toggle,
      onClick = {
        onClick()
        if (showTooltipOnClick) {
          scope.launch { tooltipState.show() }
        }
      },
      onLongClick = onLongClick,
      onLongClickLabel = onLongClickLabel,
      modifier = modifier,
    )
  }
}

@Composable
private fun ToolbarActionContent(
  active: Boolean,
  @DrawableRes icon: Int,
  contentDescription: String,
  label: String?,
  selectable: Boolean,
  toggle: Boolean,
  onClick: () -> Unit,
  onLongClick: (() -> Unit)?,
  onLongClickLabel: String?,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val colors = MaterialTheme.colorScheme
  val inactiveContent = LocalContentColor.current
  val container by
    animateColorAsState(
      targetValue = if (active) colors.secondaryContainer else Color.Transparent,
      label = "toolbarContainer",
    )
  val content by
    animateColorAsState(
      targetValue = if (active) colors.onSecondaryContainer else inactiveContent,
      label = "toolbarContent",
    )
  val scale by
    animateFloatAsState(
      targetValue = if (pressed) 0.98F else 1F,
      animationSpec = spring(dampingRatio = 1F, stiffness = Spring.StiffnessMedium),
      label = "toolbarScale",
    )
  Row(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .animateContentSize(tween(150))
        .height(48.dp)
        .widthIn(min = 48.dp)
        .clip(MaterialTheme.shapes.medium)
        .background(container)
        .combinedClickable(
          interactionSource = interactionSource,
          indication = ripple(),
          role = if (toggle) Role.Switch else Role.Button,
          onClick = onClick,
          onLongClick = onLongClick,
          onLongClickLabel = onLongClickLabel,
        )
        .semantics {
          this.contentDescription = contentDescription
          when {
            toggle -> toggleableState = ToggleableState(active)
            selectable -> selected = active
          }
        }
        .padding(horizontal = if (label != null) 10.dp else 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Icon(painter = painterResource(icon), contentDescription = null, tint = content)
    if (label != null) {
      Spacer(Modifier.width(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
        color = content,
      )
    }
  }
}
