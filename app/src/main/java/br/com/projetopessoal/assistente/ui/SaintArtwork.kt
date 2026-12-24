package br.com.projetopessoal.assistente.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.text.Html
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

private data class SaintArtwork(
    val bitmap: Bitmap,
    val filePage: String,
    val author: String,
    val license: String
)

private data class SaintArtworkState(
    val finished: Boolean,
    val artwork: SaintArtwork? = null
)

private val saintArtworkCache = ConcurrentHashMap<String, SaintArtwork>()

/**
 * Loads a freely licensed image from Wikimedia Commons for the selected saint.
 * The source, author and license remain visible so the artwork is not presented
 * as an uncredited VIRTUS asset. Missing matches use a neutral fallback.
 */
@Composable
internal fun SaintArtwork(
    saintName: String,
    modifier: Modifier = Modifier,
    searchTerm: String = saintName,
    artworkDescription: String = "Imagem de $saintName",
    imageHeight: Dp = 184.dp,
    showAttribution: Boolean = true,
    showUnavailableMessage: Boolean = true
) {
    val context = LocalContext.current
    val state = produceState(
        initialValue = SaintArtworkState(finished = false),
        key1 = searchTerm
    ) {
        value = SaintArtworkState(
            finished = true,
            artwork = withContext(Dispatchers.IO) {
                saintArtworkCache[searchTerm] ?: loadSaintArtwork(searchTerm)?.also {
                    saintArtworkCache[searchTerm] = it
                }
            }
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(imageHeight),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECE2D3))
    ) {
        Box(Modifier.fillMaxSize()) {
            val artwork = state.value.artwork
            if (artwork != null) {
                Image(
                    bitmap = artwork.bitmap.asImageBitmap(),
                    contentDescription = artworkDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (showAttribution) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.68f))
                            .clickable {
                                runCatching {
                                    val intent = android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(artwork.filePage)
                                    )
                                    context.startActivity(intent)
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Text(
                            "Imagem: Wikimedia Commons",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Autor: ${artwork.author} · Licença: ${artwork.license} · Toque para ver a origem",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 8.sp
                        )
                    }
                }
            } else if (showUnavailableMessage) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (state.value.finished) "Imagem ainda não disponível"
                        else "Procurando imagem sacra…",
                        color = Color(0xFF521F32),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (state.value.finished) "Não foi encontrada uma imagem livre com correspondência suficiente."
                        else "Consultando o acervo de imagens livres.",
                        color = Color(0xFF82766E),
                        fontSize = 10.sp
                    )
                }
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("✝", color = Color(0xFFC5A15B), fontSize = 40.sp)
                }
            }
        }
    }
}

private data class CommonsArtworkCandidate(
    val thumbnail: String,
    val filePage: String,
    val author: String,
    val license: String,
    val relevance: Int
)

private fun loadSaintArtwork(searchTerm: String): SaintArtwork? {
    val encodedQuery = URLEncoder.encode(searchTerm, "UTF-8")
    val apiUrl = URL(
        "https://commons.wikimedia.org/w/api.php?action=query" +
            "&generator=search&gsrsearch=$encodedQuery&gsrnamespace=6&gsrlimit=15" +
            "&prop=imageinfo&iiprop=url%7Cextmetadata&iiurlwidth=1000&format=json"
    )
    val connection = (apiUrl.openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 10_000
        readTimeout = 12_000
        setRequestProperty("User-Agent", "VIRTUS-Android/0.4.4 (Catholic devotional app)")
    }

    return try {
        val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val pages = JSONObject(response)
            .optJSONObject("query")
            ?.optJSONObject("pages")
            ?: return null

        val queryWords = searchTerm.lowercase()
            .replace(Regex("[^\\p{L}\\p{N} ]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 4 && it !in setOf("with", "from", "into", "that", "this", "jesus", "mary") }
            .toSet()
        if (queryWords.isEmpty()) return null

        val candidates = pages.keys().asSequence().mapNotNull { key ->
            val page = pages.optJSONObject(key) ?: return@mapNotNull null
            val imageInfo = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: return@mapNotNull null
            val metadata = imageInfo.optJSONObject("extmetadata") ?: return@mapNotNull null
            val license = metadata.optJSONObject("LicenseShortName")
                ?.optString("value").orEmpty()
            if (license.isBlank()) return@mapNotNull null
            if (!license.contains("CC", ignoreCase = true) &&
                !license.contains("public domain", ignoreCase = true)
            ) return@mapNotNull null

            val thumbnail = imageInfo.optString("thumburl").takeIf { it.isNotBlank() }
                ?: imageInfo.optString("url").takeIf { it.isNotBlank() }
                ?: return@mapNotNull null
            val title = page.optString("title")
            val normalizedTitle = title.lowercase()
                .replace(Regex("[^\\p{L}\\p{N} ]"), " ")
            val titleWords = normalizedTitle.split(Regex("\\s+")).toSet()
            val relevance = queryWords.count { word ->
                word in titleWords || titleWords.any { titleWord ->
                    titleWord.length >= 5 && (titleWord.startsWith(word) || word.startsWith(titleWord))
                }
            }
            // Prefer a genuinely descriptive title instead of accepting a single incidental word.
            if (relevance < 2) return@mapNotNull null

            val artistHtml = metadata.optJSONObject("Artist")?.optString("value").orEmpty()
            val artist = Html.fromHtml(artistHtml, Html.FROM_HTML_MODE_LEGACY)
                .toString().replace(Regex("\\s+"), " ").trim()
                .ifBlank { "Autor não identificado" }
            val filePage = "https://commons.wikimedia.org/wiki/" +
                URLEncoder.encode(title.replace(' ', '_'), "UTF-8")
            CommonsArtworkCandidate(thumbnail, filePage, artist, license, relevance)
        }.sortedByDescending { it.relevance }.toList()

        for (candidate in candidates.take(5)) {
            val imageConnection = (URL(candidate.thumbnail).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 12_000
                setRequestProperty("User-Agent", "VIRTUS-Android/0.4.4")
            }
            try {
                val bitmap = imageConnection.inputStream.use { BitmapFactory.decodeStream(it) }
                    ?: continue
                return SaintArtwork(
                    bitmap = bitmap,
                    filePage = candidate.filePage,
                    author = candidate.author,
                    license = candidate.license
                )
            } catch (_: Exception) {
                // Try the next relevant, freely licensed result.
            } finally {
                imageConnection.disconnect()
            }
        }
        null
    } catch (_: Exception) {
        null
    } finally {
        connection.disconnect()
    }
}
