package br.com.projetopessoal.assistente.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Wine = Color(0xFF511F31)
private val Gold = Color(0xFFC2A074)
private val Ivory = Color(0xFFF4EBDC)
private val Ink = Color(0xFF30251F)

private val LightColors = lightColorScheme(
    primary = Wine, onPrimary = Ivory,
    secondary = Gold, onSecondary = Ink,
    background = Ivory, onBackground = Ink,
    surface = Color(0xFFFFFCF5), onSurface = Ink
)

@Composable
fun AssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
