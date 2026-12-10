package voice.app.vayana

import android.app.Application
import androidx.core.net.toUri
import androidx.room.InvalidationTracker
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import voice.core.data.repo.internals.AppDb
import voice.core.initializer.AppInitializer

@ContributesIntoSet(AppScope::class)
@Inject
class UsageStatsInitializer(private val database: AppDb) : AppInitializer {
  override fun onAppStart(application: Application) {
    val uri = "content://${application.packageName}.usage/snapshot".toUri()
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
