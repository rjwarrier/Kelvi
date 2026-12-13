package voice.features.bookOverview.details

import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONTokener
import voice.core.data.Book
import voice.core.strings.R as StringsR
import voice.core.ui.R as UiR

@Composable
internal fun GoodreadsDialog(book: Book, model: LibraryToolsViewModel, onClose: () -> Unit) {
  val scope = rememberCoroutineScope()
  var query by rememberSaveable {
    mutableStateOf(listOfNotNull(book.name, book.author).joinToString(" "))
  }
  var pageUrl by rememberSaveable { mutableStateOf(goodreadsSearchUrl(query)) }
  var view by remember { mutableStateOf<WebView?>(null) }
  var loading by remember { mutableIntStateOf(0) }
  var busy by remember { mutableStateOf(false) }
  var failed by remember { mutableStateOf(false) }
  var preview by remember { mutableStateOf<GoodreadsMetadata?>(null) }
  Dialog(
    onDismissRequest = onClose,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    BackHandler {
      if (view?.canGoBack() == true) view?.goBack() else onClose()
    }
    Surface {
      Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          TextButton(onClick = onClose) {
            Text(stringResource(StringsR.string.common_action_close))
          }
          Text(
            stringResource(StringsR.string.goodreads_fetch),
            style = MaterialTheme.typography.titleMedium,
          )
        }
        OutlinedTextField(
          value = query,
          onValueChange = { query = it },
          label = { Text(stringResource(StringsR.string.goodreads_search)) },
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
          singleLine = true,
          trailingIcon = {
            IconButton(
              onClick = {
                failed = false
                view?.loadUrl(goodreadsSearchUrl(query))
              },
              enabled = query.isNotBlank() && !busy,
            ) {
              Icon(
                painterResource(UiR.drawable.ic_search),
                stringResource(StringsR.string.goodreads_search),
              )
            }
          },
        )
        if (loading in 1..99 || busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (failed) Text(stringResource(StringsR.string.goodreads_failed), Modifier.padding(12.dp))
        AndroidView(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          factory = { context ->
            @Suppress("SetJavaScriptEnabled")
            WebView(context).apply {
              settings.javaScriptEnabled = true
              settings.domStorageEnabled = true
              settings.allowFileAccess = false
              settings.allowContentAccess = false
              settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
              settings.safeBrowsingEnabled = true
              android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
              webChromeClient =
                object : WebChromeClient() {
                  override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    loading = newProgress
                  }
                }
              webViewClient =
                object : WebViewClient() {
                  override fun onPageStarted(
                    view: WebView?,
                    url: String?,
                    favicon: android.graphics.Bitmap?,
                  ) {
                    pageUrl = url.orEmpty()
                    loading = 0
                  }

                  override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                  ): Boolean {
                    val uri = request?.url ?: return true
                    return uri.scheme != "https" ||
                      uri.host !in setOf("www.goodreads.com", "goodreads.com")
                  }

                  override fun onPageFinished(view: WebView?, url: String?) {
                    pageUrl = url.orEmpty()
                  }
                }
              view = this
              loadUrl(pageUrl)
            }
          },
          onRelease = {
            view = null
            it.stopLoading()
            it.clearCache(true)
            it.destroy()
          },
        )
        Button(
          enabled = !busy && loading == 100 && goodreadsBookId(pageUrl) != null,
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          onClick = {
            val url = pageUrl
            busy = true
            failed = false
            view?.evaluateJavascript(
              "document.getElementById('__NEXT_DATA__')?.textContent || null",
            ) { encoded ->
              scope.launch {
                try {
                  val metadata =
                    withContext(Dispatchers.Default) {
                      val json = runCatching {
                        JSONTokener(encoded).nextValue() as? String
                      }
                        .getOrNull()
                      json?.let { parseGoodreadsMetadata(it, url) }
                    }
                  if (metadata == null) failed = true else preview = metadata
                } finally {
                  busy = false
                }
              }
            }
          },
        ) {
          Text(stringResource(StringsR.string.goodreads_capture))
        }
      }
    }
  }
  preview?.let { metadata ->
    GoodreadsPreview(book, metadata, model, onDismiss = { preview = null }, onSaved = onClose)
  }
}

@Composable
private fun GoodreadsPreview(
  book: Book,
  metadata: GoodreadsMetadata,
  model: LibraryToolsViewModel,
  onDismiss: () -> Unit,
  onSaved: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  var selected by remember(metadata) { mutableStateOf(metadata.fields()) }
  var saving by remember { mutableStateOf(false) }
  var failed by remember { mutableStateOf(false) }
  val descriptions by model.descriptions.data.collectAsState(emptyMap())
  val stored by model.goodreads.data.collectAsState(emptyMap())
  val previous = stored[book.id.value]
  AlertDialog(
    onDismissRequest = { if (!saving) onDismiss() },
    title = { Text(stringResource(StringsR.string.goodreads_preview)) },
    text = {
      Column(
        Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(stringResource(StringsR.string.goodreads_hint))
        metadata.fields().forEach { field ->
          val label =
            stringResource(
              when (field) {
                GoodreadsField.Title -> StringsR.string.book_edit_title_label
                GoodreadsField.Author -> StringsR.string.book_edit_author_label
                GoodreadsField.Series -> StringsR.string.book_edit_series_label
                GoodreadsField.Description -> StringsR.string.book_details_description
                GoodreadsField.Genres -> StringsR.string.goodreads_genres
                GoodreadsField.Info -> StringsR.string.goodreads_info
              },
            )
          val before =
            when (field) {
              GoodreadsField.Title -> book.name
              GoodreadsField.Author -> book.author
              GoodreadsField.Series -> listOfNotNull(book.series, book.part).joinToString(" · ")
              GoodreadsField.Description -> descriptions[book.id.value]
              GoodreadsField.Genres ->
                previous?.genres?.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: book.genre
              GoodreadsField.Info -> previous?.infoText()
            }.orEmpty()
          val after =
            when (field) {
              GoodreadsField.Title -> metadata.title
              GoodreadsField.Author -> metadata.author
              GoodreadsField.Series ->
                listOfNotNull(metadata.series, metadata.part).joinToString(" · ")
              GoodreadsField.Description -> metadata.description
              GoodreadsField.Genres -> metadata.genres.joinToString(", ")
              GoodreadsField.Info -> metadata.infoText()
            }.orEmpty()
          Row(
            Modifier.fillMaxWidth()
              .toggleable(
                value = field in selected,
                enabled = !saving,
                role = Role.Checkbox,
                onValueChange = { selected = if (it) selected + field else selected - field },
              ),
          ) {
            Checkbox(checked = field in selected, onCheckedChange = null)
            Column(Modifier.weight(1f)) {
              Text(label, style = MaterialTheme.typography.titleSmall)
              if (before.isNotBlank())
                Text(
                  before,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 3,
                )
              Text("→ $after", style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
        if (saving) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (failed) Text(stringResource(StringsR.string.goodreads_failed))
      }
    },
    confirmButton = {
      TextButton(
        enabled = !saving && selected.isNotEmpty(),
        onClick = {
          saving = true
          failed = false
          scope.launch {
            try {
              model.importGoodreads(book.id, metadata, selected)
              onSaved()
            } catch (cancelled: CancellationException) {
              throw cancelled
            } catch (_: Exception) {
              failed = true
            } finally {
              saving = false
            }
          }
        },
      ) {
        Text(stringResource(StringsR.string.common_action_save))
      }
    },
    dismissButton = {
      TextButton(enabled = !saving, onClick = onDismiss) {
        Text(stringResource(StringsR.string.common_action_close))
      }
    },
  )
}

internal fun GoodreadsMetadata.infoText(): String =
  listOfNotNull(
      year?.toString(),
      rating?.let { "$it ★" },
      ratingsCount?.let { "($it)" },
      url.takeIf(String::isNotBlank),
    )
    .joinToString(" · ")
