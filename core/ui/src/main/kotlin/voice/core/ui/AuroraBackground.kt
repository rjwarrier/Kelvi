package voice.core.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AuroraBackground(
  clock: () -> Float,
  showStars: Boolean,
  modifier: Modifier = Modifier,
  starInsets: WindowInsets = WindowInsets.statusBars,
) {
  val colors = MaterialTheme.colorScheme
  val stars = remember { generateStars() }
  val starsTop = starInsets.getTop(LocalDensity.current).toFloat()
  Spacer(
    modifier =
      modifier.drawWithCache {
        val sparkle = sparklePath()
        onDrawBehind {
          drawRect(colors.surface)
          if (showStars) {
            val time = clock()
            stars.forEach { star ->
              val twinkle = 0.25F + 0.75F * (0.5F + 0.5F * sin(time * star.speed + star.phase))
              val starSize = star.size.dp.toPx()
              withTransform({
                translate(
                  star.x * size.width,
                  starsTop + starSize + star.y * (size.height - starsTop),
                )
                scale(starSize, starSize, pivot = Offset.Zero)
              }) {
                drawPath(sparkle, colors.primary, alpha = twinkle)
              }
            }
          }
        }
      },
  )
}

private class Star(
  val x: Float,
  val y: Float,
  val size: Float,
  val phase: Float,
  val speed: Float,
)

private fun generateStars(): List<Star> {
  val random = Random(seed = 42)
  return List(36) {
    Star(
      x = random.nextFloat(),
      y = random.nextFloat() * 0.6F,
      size = 2F + random.nextFloat() * 4F,
      phase = random.nextFloat() * 2 * PI.toFloat(),
      speed = 1.2F + random.nextFloat() * 2.4F,
    )
  }
}

/** A four pointed sparkle with a radius of 1, centered at the origin. */
private fun sparklePath(): Path =
  Path().apply {
    moveTo(0F, -1F)
    quadraticTo(0F, 0F, 1F, 0F)
    quadraticTo(0F, 0F, 0F, 1F)
    quadraticTo(0F, 0F, -1F, 0F)
    quadraticTo(0F, 0F, 0F, -1F)
    close()
  }
