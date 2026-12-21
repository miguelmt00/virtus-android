package br.com.projetopessoal.assistente

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import br.com.projetopessoal.assistente.ui.AssistantApp
import br.com.projetopessoal.assistente.ui.theme.AssistantTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AssistantTheme { AssistantApp() } }
    }
}
