package br.com.projetopessoal.assistente.ui

import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val CANCAO_NOVA_LITURGIA = "https://liturgia.cancaonova.com/pb/liturgia/"
private const val CANCAO_NOVA_SANTOS = "https://santo.cancaonova.com/santos/"
private const val CAPELA_PLAY_STORE = "https://play.google.com/store/apps/details?id=com.capelaapp"
private const val CANCAO_NOVA_PLAY_STORE = "https://play.google.com/store/apps/details?id=com.cancaonova.liturgia"

/**
 * Displays the source page itself rather than copying copyrighted readings or saint biographies
 * into a static VIRTUS database. The URL is date-specific, so the content follows the selected day.
 */
@Composable
internal fun DailyLiturgyWebPage(
    title: String,
    selectedDate: LocalDate,
    url: String,
    isSaintPage: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val locale = Locale("pt", "BR")
    val dateLabel = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", locale))
        .replaceFirstChar { it.titlecase(locale) }

    val webView = remember(url) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            tag = url
            loadUrl(url)
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if (webView.canGoBack()) webView.goBack() else onBack()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(dateLabel, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = { openExternal(context, url) }) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Abrir no navegador")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = {
                openExternal(context, if (isSaintPage) CANCAO_NOVA_SANTOS else CANCAO_NOVA_LITURGIA)
            }) {
                Text("Canção Nova")
            }
            TextButton(onClick = {
                openAppOrStore(context, "com.capelaapp", CAPELA_PLAY_STORE)
            }) {
                Text("Capela · MBC")
            }
            TextButton(onClick = {
                openAppOrStore(context, "com.cancaonova.liturgia", CANCAO_NOVA_PLAY_STORE)
            }) {
                Text("App Canção Nova")
            }
        }

        AndroidView(
            factory = { webView },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            update = { view ->
                if (view.tag != url) {
                    view.tag = url
                    view.loadUrl(url)
                }
            }
        )
    }
}

internal fun openExternal(context: android.content.Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

internal fun openAppOrStore(context: android.content.Context, packageName: String, storeUrl: String) {
    val launchIntent = runCatching { context.packageManager.getLaunchIntentForPackage(packageName) }.getOrNull()
    if (launchIntent != null) {
        runCatching { context.startActivity(launchIntent) }
    } else {
        openExternal(context, storeUrl)
    }
}
