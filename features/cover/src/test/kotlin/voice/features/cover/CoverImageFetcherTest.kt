package voice.features.cover

import java.net.InetAddress
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CoverImageFetcherTest {
  @Test
  fun `refuses unsafe image locations`() {
    val public = { _: String -> arrayOf(InetAddress.getByName("8.8.8.8")) }
    assertNotNull("https://images.example/cover.jpg".toSafeHttpsUri(public))
    listOf(
        "http://images.example/cover.jpg",
        "file:///cover.jpg",
        "https://user:secret@images.example/a",
        "https://images.example:8443/a",
      )
      .forEach { assertNull(it.toSafeHttpsUri(public)) }
    listOf("127.0.0.1", "192.168.0.1", "10.0.0.1", "169.254.169.254", "::1").forEach { address ->
      assertNull(
        "https://images.example/a".toSafeHttpsUri { arrayOf(InetAddress.getByName(address)) },
      )
    }
  }

  @Test
  fun `rejects malformed and oversized inline images`() {
    assertNull(decodeDataImage("data:image/svg+xml;base64,PHN2Zz4="))
    assertNull(decodeDataImage("data:image/png,not-base64"))
    assertNull(decodeDataImage("data:image/png;base64,!!!!"))
    assertNull(decodeDataImage("data:image/png;base64," + "A".repeat(15 * 1024 * 1024)))
  }
}
