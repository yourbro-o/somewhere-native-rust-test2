package app.somewhere.personal.ui

import android.content.Context
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceError
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import app.somewhere.personal.data.SomewhereViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import android.os.Handler
import android.os.Looper
import android.util.Base64

private data class LegacyBlob(val path: String, val name: String)

@Composable
fun LegacyMigrationDialog(vm: SomewhereViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Looking for data from the previous Somewhere installation…") }
    var busy by remember { mutableStateOf(true) }
    var finished by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val bridge = remember {
        LegacyMigrationBridge(context, vm, scope) { message, isFinished ->
            status = message
            busy = false
            finished = isFinished
        }
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onClose() },
        title = { Text("Move from Somewhere v8") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("This replaces the current native workspace with the old app's data from this phone. Export a native backup first if you have already added anything here. It does not access the internet or transfer data from another device.", style = MaterialTheme.typography.bodySmall)
                if (busy) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Text(status, style = MaterialTheme.typography.bodySmall)
                } else {
                    Text(status, style = MaterialTheme.typography.bodySmall)
                }
                AndroidView(
                    modifier = Modifier.size(1.dp),
                    factory = { viewContext ->
                        WebView(viewContext).apply {
                            webViewRef = this
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.allowFileAccess = false
                            settings.allowContentAccess = false
                            val loader = WebViewAssetLoader.Builder()
                                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(viewContext))
                                .build()
                            webViewClient = object : WebViewClient() {
                                override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest) =
                                    loader.shouldInterceptRequest(request.url)

                                override fun onPageFinished(view: WebView, url: String) {
                                    if (url == "https://appassets.androidplatform.net/assets/migration/index.html") {
                                        view.evaluateJavascript(LEGACY_EXPORT_SCRIPT, null)
                                    }
                                }

                                override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                                    if (request.isForMainFrame) bridge.onError("The local migration page could not be opened.")
                                }
                            }
                            addJavascriptInterface(bridge, "SomewhereLegacyMigration")
                            loadUrl("https://appassets.androidplatform.net/assets/migration/index.html")
                        }
                    }
                )
                Text("Keep this app installed until the transfer reports success. If no old data is found, use Export in v8 and Restore here instead.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(onClick = onClose, enabled = !busy) { Text(if (finished) "Done" else "Close") }
        },
        dismissButton = {
            if (!busy) OutlinedButton(onClick = onClose) { Text("Close") }
        }
    )

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                removeJavascriptInterface("SomewhereLegacyMigration")
                destroy()
            }
            bridge.close()
        }
    }
}

private class LegacyMigrationBridge(
    context: Context,
    private val vm: SomewhereViewModel,
    private val scope: CoroutineScope,
    private val onStatus: (String, Boolean) -> Unit
) {
    private val appContext = context.applicationContext
    private val json = AtomicReference<String?>(null)
    private val preferences = AtomicReference<String?>(null)
    private val streams = ConcurrentHashMap<String, FileOutputStream>()
    private val blobs = ConcurrentHashMap<String, LegacyBlob>()
    private val started = AtomicBoolean(false)
    private val handler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onJson(value: String) {
        json.set(value)
    }

    @JavascriptInterface
    fun onPreferences(value: String) {
        preferences.set(value)
    }

    @JavascriptInterface
    fun onBlobStart(key: String, fileName: String) {
        runCatching {
            val dir = File(appContext.filesDir, "legacy-attachments").apply { mkdirs() }
            val safe = key.replace(Regex("[^A-Za-z0-9._-]"), "_").take(90)
            val file = File(dir, safe.ifBlank { "attachment" } + ".bin")
            streams.put(key, FileOutputStream(file))?.close()
            blobs[key] = LegacyBlob(file.absolutePath, fileName.ifBlank { key })
        }
    }

    @JavascriptInterface
    fun onBlobChunk(key: String, base64: String) {
        val stream = streams[key] ?: return
        runCatching { synchronized(stream) { stream.write(Base64.decode(base64, Base64.DEFAULT)) } }
            .onFailure { runCatching { stream.close() }; streams.remove(key) }
    }

    @JavascriptInterface
    fun onBlobDone(key: String) {
        runCatching { streams.remove(key)?.close() }
    }

    @JavascriptInterface
    fun onError(message: String) {
        handler.post { onStatus(message.ifBlank { "No previous app data was found." }, true) }
    }

    @JavascriptInterface
    fun onComplete(blobCount: Int) {
        if (!started.compareAndSet(false, true)) return
        streams.values.forEach { runCatching { it.close() } }
        streams.clear()
        val raw = json.get()
        scope.launch {
            runCatching {
                require(!raw.isNullOrBlank()) { "The old app did not expose its organiser data." }
                val imported = withContext(Dispatchers.IO) { vm.importJson(raw) }
                for ((key, blob) in blobs) vm.attachLegacyBlob(key, blob.path, blob.name)
                preferences.get()?.let { prefJson ->
                    runCatching {
                        val pref = JSONObject(prefJson)
                        vm.setTheme(pref.optString("theme", "system"))
                        vm.setHaptics(pref.optBoolean("haptics", true))
                        vm.setReminders(pref.optBoolean("notifications", false))
                    }
                }
                "Transferred $imported records and $blobCount attachments."
            }.onSuccess { message ->
                handler.post { onStatus(message, true) }
            }.onFailure { error ->
                handler.post { onStatus("Transfer failed: ${error.message ?: "unknown error"}. Keep v8 installed and restore a JSON backup instead.", true) }
            }
        }
    }

    fun close() {
        streams.values.forEach { runCatching { it.close() } }
        streams.clear()
    }
}

private val LEGACY_EXPORT_SCRIPT = """
(async function(){
  const bridge = window.SomewhereLegacyMigration;
  try {
    const raw = localStorage.getItem('somewhere.organiser.v3');
    if (!raw) { bridge.onError('No previous Somewhere organiser data was found in this app profile.'); return; }
    bridge.onJson(raw);
    bridge.onPreferences(JSON.stringify({
      theme: localStorage.getItem('somewhere.themeMode') || 'system',
      haptics: localStorage.getItem('somewhere.haptics') === 'true',
      notifications: localStorage.getItem('somewhere.notifications.enabled') === 'true'
    }));
    let blobCount = 0;
    try {
      const db = await new Promise((resolve, reject) => {
        const req = indexedDB.open('somewhere-files-v1');
        req.onsuccess = () => resolve(req.result);
        req.onerror = () => reject(req.error);
      });
      if (db.objectStoreNames.contains('blobs')) {
        const tx = db.transaction('blobs', 'readonly');
        const store = tx.objectStore('blobs');
        const keysReq = store.getAllKeys();
        const valuesReq = store.getAll();
        const pair = await Promise.all([
          new Promise((resolve, reject) => { keysReq.onsuccess = () => resolve(keysReq.result); keysReq.onerror = () => reject(keysReq.error); }),
          new Promise((resolve, reject) => { valuesReq.onsuccess = () => resolve(valuesReq.result); valuesReq.onerror = () => reject(valuesReq.error); })
        ]);
        const keys = pair[0], values = pair[1];
        for (let i = 0; i < keys.length; i++) {
          const value = values[i];
          if (!(value instanceof Blob)) continue;
          const key = String(keys[i]);
          bridge.onBlobStart(key, value.name || key);
          const dataUrl = await new Promise((resolve, reject) => {
            const reader = new FileReader();
            reader.onload = () => resolve(String(reader.result || ''));
            reader.onerror = () => reject(reader.error);
            reader.readAsDataURL(value);
          });
          const encoded = dataUrl.split(',')[1] || '';
          const chunkSize = 49152;
          for (let offset = 0; offset < encoded.length; offset += chunkSize) {
            bridge.onBlobChunk(key, encoded.slice(offset, offset + chunkSize));
          }
          bridge.onBlobDone(key);
          blobCount++;
        }
      }
      db.close();
    } catch (blobError) {
      // Text records can still be transferred if IndexedDB is unavailable.
    }
    bridge.onComplete(blobCount);
  } catch (error) {
    bridge.onError('Could not read the previous app storage: ' + (error && error.message ? error.message : 'unknown error'));
  }
})();
""".trimIndent()
