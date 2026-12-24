package br.com.projetopessoal.assistente.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Displays one of the twenty original illustrations bundled in the Android app.
 * No network request or attribution overlay is needed in the prayer experience.
 */
@Composable
internal fun RosaryMysteryArtwork(
    mystery: RosaryMystery,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 224.dp
) {
    val context = LocalContext.current
    val resourceId = remember(mystery.imageAsset) {
        context.resources.getIdentifier(mystery.imageAsset, "drawable", context.packageName)
    }

    Card(
        modifier = modifier.fillMaxWidth().height(imageHeight),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECE2D3))
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (resourceId != 0) {
                Image(
                    painter = painterResource(resourceId),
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
