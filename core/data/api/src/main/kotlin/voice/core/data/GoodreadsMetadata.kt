package voice.core.data

import androidx.datastore.core.DataStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import voice.core.datastore.VoiceDataStoreFactory

@Serializable
public data class GoodreadsMetadata(
  val url: String,
  val title: String? = null,
  val author: String? = null,
  val series: String? = null,
  val part: String? = null,
  val description: String? = null,
  val genres: List<String> = emptyList(),
  val year: Int? = null,
  val rating: Double? = null,
  val ratingsCount: Int? = null,
)

@SingleIn(AppScope::class)
public class GoodreadsDetailsStore(store: DataStore<Map<String, GoodreadsMetadata>>) :
  DataStore<Map<String, GoodreadsMetadata>> by store {
  @Inject
  public constructor(
    factory: VoiceDataStoreFactory,
  ) : this(
    factory.create(
      MapSerializer(String.serializer(), GoodreadsMetadata.serializer()),
      emptyMap(),
      "goodreadsDetails",
    ),
  )
}
