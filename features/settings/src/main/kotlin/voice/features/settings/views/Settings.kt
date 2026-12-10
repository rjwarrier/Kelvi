@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package voice.features.settings.views

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import voice.core.common.rootGraphAs
import voice.core.strings.R as StringsR
import voice.core.ui.ConfettiState
import voice.core.ui.MaxContentWidth
import voice.core.ui.R as UiR
import voice.core.ui.VoiceTheme
import voice.core.ui.rememberConfettiState
import voice.features.settings.SettingsListener
import voice.features.settings.SettingsViewEffect
import voice.features.settings.SettingsViewModel
import voice.features.settings.SettingsViewState
import voice.features.settings.views.sleeptimer.AutoSleepTimerSection
import voice.navigation.Destination
import voice.navigation.NavEntryProvider

@Composable
@Preview
private fun SettingsPreview() {
  VoiceTheme {
    Settings(
      SettingsViewState.preview(),
      SettingsListener.noop(),
    )
  }
}

@Composable
internal fun Settings(
  viewState: SettingsViewState?,
  listener: SettingsListener,
  confetti: ConfettiState = rememberConfettiState(),
  snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
  var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
  var query by rememberSaveable { mutableStateOf("") }
  val focus = LocalFocusManager.current
  val selectedPage = SettingsPage.entries.firstOrNull { it.name == selectedName }
  val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
  BoxWithConstraints(Modifier.fillMaxSize()) {
    val wide = maxWidth >= 840.dp
    val detail = selectedPage ?: SettingsPage.Appearance
    BackHandler(enabled = !wide && selectedPage != null) { selectedName = null }
    Scaffold(
      modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = MaterialTheme.colorScheme.onSurface,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        SettingsTopBar(
          title =
            stringResource(
              if (wide || selectedPage == null) StringsR.string.settings_action_open
              else selectedPage.title,
            ),
          scrollBehavior = scrollBehavior,
          onClose = {
            if (!wide && selectedPage != null) selectedName = null else listener.close()
          },
        )
      },
    ) { contentPadding ->
      if (viewState == null) {
        Box(Modifier.fillMaxSize().padding(contentPadding), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      } else {
        Row(Modifier.fillMaxSize().padding(contentPadding)) {
          if (wide || selectedPage == null) {
            SettingsHome(
              query = query,
              onQueryChange = { query = it },
              selectedPage = detail.takeIf { wide },
              onPageSelected = {
                focus.clearFocus()
                selectedName = it.name
              },
              modifier =
                if (wide) Modifier.width(340.dp).fillMaxHeight() else Modifier.fillMaxSize(),
            )
          }
          if (wide) VerticalDivider(Modifier.fillMaxHeight())
          if (wide || selectedPage != null) {
            key(detail) {
              LazyColumn(
                modifier = Modifier.weight(1f).fillMaxHeight().testTag("settings_detail"),
                contentPadding =
                  PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                sections(viewState, listener, confetti, detail)
              }
            }
          }
        }
      }
    }
  }
}

private fun LazyListScope.sections(
  viewState: SettingsViewState,
  listener: SettingsListener,
  confetti: ConfettiState,
  page: SettingsPage,
) {
  fun section(
    key: String,
    content: @Composable (Modifier) -> Unit,
  ) {
    item(key = key) {
      content(
        Modifier.widthIn(max = MaxContentWidth).fillMaxWidth(),
      )
    }
  }
  if (page == SettingsPage.Library)
    section("library") { modifier ->
      LibrarySection(
        modifier = modifier,
        folderNames = viewState.folderNames,
        foldersWithoutAccess = viewState.foldersWithoutAccess,
        audiobookshelfServer = viewState.audiobookshelfServer,
        useGrid = viewState.useGrid,
        onFoldersClick = listener::openFolderPicker,
        onAudiobookshelfClick = listener::openAudiobookshelf,
        onUseGridChange = listener::setUseGrid,
        onHealthClick = listener::openLibraryHealth,
      )
    }
  if (page == SettingsPage.Help)
    section("support") { modifier ->
      SupportCard(
        modifier = modifier,
        badge = viewState.supporterBadge,
        supporterSince = viewState.supporterSince,
        onClick = listener::openSupportVoice,
      )
    }
  if (page == SettingsPage.Appearance)
    section("appearance") { modifier ->
      AppearanceSection(
        modifier = modifier,
        themeMode = viewState.themeMode,
        themeColorScheme = viewState.themeColorScheme,
        pureBlack = viewState.pureBlack,
        coverColors = viewState.coverColors,
        dynamicColorAvailable = viewState.dynamicColorAvailable,
        onThemeModeSelect = listener::setThemeMode,
        onThemeColorSchemeSelect = listener::setThemeColorScheme,
        onPureBlackToggle = listener::togglePureBlack,
        onCoverColorsToggle = listener::toggleCoverColors,
      )
    }
  if (page == SettingsPage.Listening)
    section("listening") { modifier ->
      ListeningSection(
        modifier = modifier,
        seekTime = viewState.seekTime,
        autoRewind = viewState.autoRewind,
        onSeekTimeChange = listener::seekAmountChanged,
        onSeekTimeStep = listener::seekAmountStepped,
        onAutoRewindChange = listener::autoRewindAmountChanged,
        onAutoRewindStep = listener::autoRewindAmountStepped,
        lockScreenSlider = viewState.lockScreenSlider,
        onLockScreenSliderToggle = listener::toggleLockScreenSlider,
      )
    }
  if (page == SettingsPage.SleepTimer)
    section("sleepTimer") { modifier ->
      AutoSleepTimerSection(
        modifier = modifier,
        viewState = viewState.autoSleepTimer,
        onEnabledChange = listener::setAutoSleepTimer,
        onStartChange = listener::setAutoSleepTimerStart,
        onEndChange = listener::setAutoSleepTimerEnd,
      )
    }
  if (page == SettingsPage.Help)
    section("help") { modifier ->
      HelpSection(
        modifier = modifier,
        showAnalytics = viewState.showAnalyticSetting,
        analyticsEnabled = viewState.analyticsEnabled,
        onFaqClick = listener::openFaq,
        onGetHelpClick = listener::getSupport,
        onReportClick = listener::openBugReport,
        onSuggestClick = listener::suggestIdea,
        onAnalyticsToggle = listener::toggleAnalytics,
      )
    }
  if (page == SettingsPage.About)
    section("about") { modifier ->
      AboutFooter(
        modifier = modifier,
        appVersion = viewState.appVersion,
        confetti = confetti,
        onClick = listener::onAppVersionClick,
      )
    }
  if (page == SettingsPage.About && viewState.showDeveloperMenu) {
    section("developerMenu") { modifier ->
      DeveloperMenuItem(
        modifier = modifier,
        onClick = listener::openDeveloperMenu,
      )
    }
  }
}

@Composable
private fun SettingsTopBar(
  title: String,
  scrollBehavior: TopAppBarScrollBehavior,
  onClose: () -> Unit,
) {
  LargeFlexibleTopAppBar(
    title = {
      Text(title)
    },
    subtitle = {
      Text(stringResource(StringsR.string.settings_about_kelvi_name))
    },
    navigationIcon = {
      IconButton(onClick = onClose) {
        Icon(
          painter = painterResource(UiR.drawable.ic_arrow_back),
          contentDescription = stringResource(StringsR.string.common_action_back),
        )
      }
    },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
      ),
    scrollBehavior = scrollBehavior,
  )
}

@ContributesTo(AppScope::class)
interface SettingsGraph {
  val settingsViewModel: SettingsViewModel
}

@BindingContainer
@ContributesTo(AppScope::class)
object SettingsProvider {

  @Provides
  @IntoSet
  fun settingsNavEntryProvider(): NavEntryProvider<*> =
    NavEntryProvider<Destination.Settings> { key ->
      NavEntry(key) {
        Settings()
      }
    }
}

@Composable
fun Settings() {
  val viewModel = retain<SettingsViewModel> { rootGraphAs<SettingsGraph>().settingsViewModel }
  val snackbarHostState = remember { SnackbarHostState() }
  val confetti = rememberConfettiState()
  val viewState = viewModel.viewState()
  val currentDeveloperMenuUnlockedMessage = rememberUpdatedState("Developer Menu unlocked")
  LaunchedEffect(viewModel) {
    viewModel.viewEffects.collect { viewEffect ->
      when (viewEffect) {
        SettingsViewEffect.DeveloperMenuUnlocked -> {
          confetti.burst()
          snackbarHostState.showSnackbar(currentDeveloperMenuUnlockedMessage.value)
        }
      }
    }
  }
  Settings(viewState, viewModel, confetti, snackbarHostState)
}
