package voice.app.vayana

import android.app.Application
import androidx.core.net.toUri
import androidx.room.InvalidationTracker
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.drop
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
  override fun onAppStart(application: Application) {
    val uri = "content://${application.packageName}.usage/snapshot".toUri()
    scope.launch {
      descriptions.data.drop(1).collect { application.contentResolver.notifyChange(uri, null) }
    }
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
          application.contentResolver.notifyChange(uri, null)
        }
      },
    )
  }
}
