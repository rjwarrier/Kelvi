package voice.features.cover

import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.navigation3.runtime.NavEntry
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import java.io.File
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import voice.core.common.rootGraphAs
import voice.core.data.Book
import voice.core.data.BookId
import voice.core.data.repo.BookRepository
import voice.core.strings.R as StringsR
import voice.navigation.Destination
import voice.navigation.NavEntryProvider
import voice.navigation.Navigator

@ContributesTo(AppScope::class)
interface CoverBrowserGraph {
  val browserBooks: BookRepository
  val browserFetcher: CoverImageFetcher
  val browserNavigator: Navigator
  val browserContext: android.content.Context
}

@BindingContainer
@ContributesTo(AppScope::class)
object CoverBrowserProvider {
  @Provides
  @IntoSet
  fun entry(): NavEntryProvider<*> =
    NavEntryProvider<Destination.CoverBrowser> { key ->
      NavEntry(key) { CoverBrowser(key.bookId) }
    }
}

@Composable
private fun CoverBrowser(bookId: BookId) {
  val graph = rootGraphAs<CoverBrowserGraph>()
  val loaded by
    remember(bookId) { graph.browserBooks.flow(bookId).map { BrowserBook(it) } }
      .collectAsState(null)
  val scope = rememberCoroutineScope()
  var pending by remember { mutableStateOf<CoverImageRequest?>(null) }
  var downloading by remember { mutableStateOf(false) }
  var failed by remember { mutableStateOf(false) }
  var webView by remember { mutableStateOf<WebView?>(null) }
  var currentUrl by remember { mutableStateOf("") }
  var progress by remember { mutableIntStateOf(0) }
  val current = loaded?.book
  if (current == null) {
    Surface {
      Column(Modifier.fillMaxSize().systemBarsPadding().padding(16.dp)) {
        TextButton(onClick = { graph.browserNavigator.goBack() }) {
          Text(stringResource(StringsR.string.common_action_close))
        }
        if (loaded == null) CircularProgressIndicator()
        else Text(stringResource(StringsR.string.history_empty_title))
      }
    }
    return
  }
  val query =
    if (current.author == null) {
      stringResource(StringsR.string.cover_search_query_without_author, current.name)
    } else {
      stringResource(
        StringsR.string.cover_search_query_with_author,
        current.name,
        current.author.orEmpty(),
      )
    }
  val startUrl =
    remember(query) {
      "https://www.google.com/search?tbm=isch&safe=active&q=" + URLEncoder.encode(query, "UTF-8")
    }
  BackHandler {
    if (webView?.canGoBack() == true) webView?.goBack() else graph.browserNavigator.goBack()
  }
  Surface {
    Column(Modifier.fillMaxSize().systemBarsPadding()) {
      TextButton(onClick = { graph.browserNavigator.goBack() }) {
        Text(stringResource(StringsR.string.common_action_close))
      }
      Text(stringResource(StringsR.string.cover_browser_hint), Modifier.padding(16.dp))
      if (progress in 1..99 || downloading) LinearProgressIndicator(Modifier.fillMaxWidth())
      if (failed)
        Text(stringResource(StringsR.string.cover_search_download_failed), Modifier.padding(16.dp))
      AndroidView(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        factory = { context ->
          @Suppress("SetJavaScriptEnabled")
          WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            hardenForBrowsing()
            fun select(url: String) {
              if (!downloading && (url.startsWith("https://") || url.startsWith("data:image/"))) {
                pending =
                  CoverImageRequest(
                    url,
                    settings.userAgentString,
                    if (url.startsWith("https://")) CookieManager.getInstance().getCookie(url)
                    else null,
                    currentUrl,
                  )
              }
            }
            webChromeClient =
              object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                  progress = newProgress
                }
              }
            webViewClient =
              object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                  view: WebView?,
                  request: WebResourceRequest?,
                ): Boolean = request?.url?.scheme != "https"

                override fun onPageFinished(view: WebView?, url: String?) {
                  currentUrl = url.orEmpty()
                }
              }
            setDownloadListener { url, _, _, mime, _ ->
              if (mime?.startsWith("image/") == true && url != null) select(url)
            }
            setOnLongClickListener {
              when (hitTestResult.type) {
                WebView.HitTestResult.IMAGE_TYPE -> {
                  hitTestResult.extra?.let(::select)
                  true
                }
                WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> {
                  val handler =
                    Handler(Looper.getMainLooper()) { message ->
                      message.data.getString("src")?.let(::select)
                      true
                    }
                  requestFocusNodeHref(handler.obtainMessage())
                  true
                }
                else -> false
              }
            }
            webView = this
            loadUrl(startUrl)
          }
        },
        onRelease = { view ->
          webView = null
          view.stopLoading()
          view.clearCache(true)
          view.destroy()
        },
      )
    }
  }
  pending?.let { request ->
    AlertDialog(
      onDismissRequest = { pending = null },
      title = { Text(stringResource(StringsR.string.cover_browser_confirm)) },
      confirmButton = {
        TextButton(
          onClick = {
            pending = null
            downloading = true
            failed = false
            scope.launch {
              try {
                val image = graph.browserFetcher.fetch(request)
                val file = image?.let {
                  withContext(Dispatchers.IO) {
                    val folder =
                      File(graph.browserContext.cacheDir, "coverDownload").apply { mkdirs() }
                    File.createTempFile("browser-cover-", ".${it.extension}", folder).apply {
                      writeBytes(it.bytes)
                    }
                  }
                }
                if (file == null) failed = true
                else {
                  graph.browserNavigator.goBack()
                  graph.browserNavigator.goTo(Destination.EditCover(bookId, file.toUri()))
                }
              } catch (_: java.io.IOException) {
                failed = true
              } finally {
                downloading = false
              }
            }
          },
        ) {
          Text(stringResource(StringsR.string.cover_browser_download))
        }
      },
      dismissButton = {
        TextButton(onClick = { pending = null }) {
          Text(stringResource(StringsR.string.common_action_close))
        }
      },
    )
  }
}

private data class BrowserBook(val book: Book?)
