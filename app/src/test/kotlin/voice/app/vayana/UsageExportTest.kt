package voice.app.vayana

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UsageExportTest {
  @Test
  fun `only a positive number starts an incremental export`() {
    assertEquals(1_000L, exportSince("1000"))
    assertNull(exportSince(null))
    assertNull(exportSince("0"))
    assertNull(exportSince("-5"))
    assertNull(exportSince("soon"))
  }

  @Test
  fun `counters start one day before the export time`() {
    // 2026-12-10T00:30Z is still 2026-12-09 west of UTC.
    assertEquals("2026-12-09", sinceDay(1_796_862_600_000))
    assertEquals("1969-12-31", sinceDay(0))
  }
}
