package voice.app.vayana

import android.app.Application
import androidx.core.net.toUri
import androidx.room.InvalidationTracker
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import voice.core.data.repo.internals.AppDb
import voice.core.initializer.AppInitializer
import voice.features.bookOverview.details.BookDescriptionsStore

@ContributesIntoSet(AppScope::class)
@Inject
class UsageStatsInitializer(
  private val database: AppDb,
  private val descriptions: BookDescriptionsStore,
  private val scope: CoroutineScope,
) : AppInitializer {
  @OptIn(FlowPreview::class)
  override fun onAppStart(application: Application) {
    val uri = "content://${application.packageName}.usage/snapshot".toUri()
    val changes =
      MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
      )
    database.invalidationTracker.addObserver(
      object :
        InvalidationTracker.Observer(
          "listening_session",
          "listening_event",
          "listening_tally",
          "content2",
          "customMetadata",
          "chapters2",
        ) {
        override fun onInvalidated(tables: Set<String>) {
          changes.tryEmit(Unit)
        }
      },
    )
    scope.launch {
      // Playback writes the position many times a minute, and each signal makes Vayana read a
      // snapshot.
      merge(changes, descriptions.data.drop(1).map {}).debounce(30.seconds).collect {
        application.contentResolver.notifyChange(uri, null)
      }
    }
  }
}
