package br.com.projetopessoal.assistente.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

private val rosaryArtworkCache = ConcurrentHashMap<String, Bitmap>()
@Volatile private var rosaryArtworkJson: JSONObject? = null
private val rosaryArtworkLock = Any()

/**
 * Displays a bundled, original illustration for a Rosary mystery.
 * Images are packaged with the app and do not require an internet connection.
 */
@Composable
internal fun RosaryMysteryArtwork(
    mystery: RosaryMystery,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 224.dp
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val artworkState = produceState<Bitmap?>(
        initialValue = null,
        key1 = mystery.imageAsset
    ) {
        value = withContext(Dispatchers.IO) {
            rosaryArtworkCache[mystery.imageAsset]
                ?: loadBundledRosaryArtwork(context, mystery.imageAsset)?.also {
                    rosaryArtworkCache[mystery.imageAsset] = it
                }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth().height(imageHeight),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECE2D3))
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val bitmap = artworkState.value
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Imagem sacra: ${mystery.title}",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    "✝",
                    color = Color(0xFFC5A15B),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Light
                )
            }
        }
    }
}

private fun loadBundledRosaryArtwork(context: Context, imageAsset: String): Bitmap? {
    return runCatching {
        val artworkData = rosaryArtworkJson ?: synchronized(rosaryArtworkLock) {
            rosaryArtworkJson ?: JSONObject(
                context.assets.open("rosary_artwork.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
            ).also { rosaryArtworkJson = it }
        }
        val encodedImage = artworkData.optString(imageAsset)
        require(encodedImage.isNotBlank()) { "Artwork asset not found: $imageAsset" }
        val imageBytes = Base64.decode(encodedImage, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            ?: error("Unable to decode artwork asset: $imageAsset")
    }.getOrNull()
}
