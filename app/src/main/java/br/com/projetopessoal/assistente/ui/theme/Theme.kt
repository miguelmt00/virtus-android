package br.com.projetopessoal.assistente.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Wine = Color(0xFF142238)
private val Gold = Color(0xFFC5A15B)
private val Ivory = Color(0xFFECE5D6)
private val Ink = Color(0xFF202A38)

private val LightColors = lightColorScheme(
    primary = Wine, onPrimary = Ivory,
    secondary = Gold, onSecondary = Ink,
    background = Ivory, onBackground = Ink,
    surface = Color(0xFFF8F4EA), onSurface = Ink
)

@Composable
fun AssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
