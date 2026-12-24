package br.com.projetopessoal.assistente.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * VIRTUS visual foundation.
 *
 * Primitive colors are grouped here so screens do not drift into slightly
 * different versions of the same brand color.
 */
object VirtusPalette {
    // Brand primitives
    val Wine = Color(0xFF511F31)
    val Gold = Color(0xFFC2A074)
    val Ivory = Color(0xFFF4EBDC)

    // Semantic roles
    val Ink = Color(0xFF30251F)
    val Paper = Color(0xFFFFFCF5)
    val Muted = Color(0xFF6F625F)
    val Outline = Color(0xFFD8CDBE)
    val Success = Color(0xFF315D48)
    val Error = Color(0xFF9B3A43)
}

object VirtusSpacing {
    val XSmall = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp
    val XLarge = 20.dp
    val XXLarge = 24.dp
    val Section = 32.dp
}

private val VirtusLightColors = lightColorScheme(
    primary = VirtusPalette.Wine,
    onPrimary = VirtusPalette.Ivory,
    primaryContainer = Color(0xFFE9DCE0),
    onPrimaryContainer = VirtusPalette.Wine,
    secondary = VirtusPalette.Gold,
    onSecondary = Color(0xFF241A14),
    secondaryContainer = Color(0xFFF0E1C8),
    onSecondaryContainer = Color(0xFF3B2A1C),
    tertiary = VirtusPalette.Success,
    onTertiary = Color.White,
    background = VirtusPalette.Ivory,
    onBackground = VirtusPalette.Ink,
    surface = VirtusPalette.Paper,
    onSurface = VirtusPalette.Ink,
    surfaceVariant = Color(0xFFEAE2D7),
    onSurfaceVariant = Color(0xFF514743),
    outline = VirtusPalette.Outline,
    error = VirtusPalette.Error,
    onError = Color.White
)

private val VirtusTypography = Typography().copy(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold
    ),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold)
)

private val VirtusShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VirtusLightColors,
        typography = VirtusTypography,
        shapes = VirtusShapes,
        content = content
    )
}
