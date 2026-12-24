package br.com.projetopessoal.assistente.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Displays only a curated, locally bundled image for the exact mystery.
 * No live search is used in the Rosary: it could return unrelated collages
 * or different results on each device. Missing artwork gets a neutral marker
 * until a matching, rights-cleared work is curated.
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
        if (resourceId != 0) {
            Image(
                painter = painterResource(resourceId),
                contentDescription = "Imagem sacra: ${mystery.title}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFECE2D3))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
            ) {
                Text(
                    "✝",
                    color = Color(0xFFC5A15B),
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    "Imagem sacra em curadoria",
                    color = Color(0xFF521F32),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    mystery.title,
                    color = Color(0xFF81766D),
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
