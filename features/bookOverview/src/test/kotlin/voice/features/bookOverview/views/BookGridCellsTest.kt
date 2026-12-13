package voice.features.bookOverview.views

import androidx.compose.ui.unit.Density
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BookGridCellsTest {
  @Test
  fun `large text gives books more space`() {
    assertEquals(2, cells(380, 1F).size)
    assertEquals(1, cells(380, 2F).size)
  }

  @Test
  fun `narrow panes retain one column and tablet cells fit their space`() {
    assertEquals(listOf(120), cells(120, 1F))
    val widths = cells(1000, 1F)
    assertTrue(widths.all { it >= 144 })
    assertEquals(1000, widths.sum() + (widths.size - 1) * 16)
  }

  private fun cells(width: Int, fontScale: Float): List<Int> =
    with(BookGridCells) {
      Density(1F, fontScale).calculateCrossAxisCellSizes(width, 16)
    }
}
