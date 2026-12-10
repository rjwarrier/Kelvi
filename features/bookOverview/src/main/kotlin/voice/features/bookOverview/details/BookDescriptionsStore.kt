package voice.features.bookOverview.details

import androidx.datastore.core.DataStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import voice.core.datastore.VoiceDataStoreFactory

@SingleIn(AppScope::class)
class BookDescriptionsStore(store: DataStore<Map<String, String>>) :
  DataStore<Map<String, String>> by store {
  @Inject
  constructor(
    factory: VoiceDataStoreFactory,
  ) : this(
    factory.create(
      MapSerializer(String.serializer(), String.serializer()),
      emptyMap(),
      "bookDescriptions",
    ),
  )
}
