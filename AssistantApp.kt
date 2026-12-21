package br.com.projetopessoal.assistente.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Wine = Color(0xFF521F32)
private val Gold = Color(0xFFC5A15B)
private val Ivory = Color(0xFFF4EBDD)
private val Ink = Color(0xFF30251F)

@Composable
fun AssistantApp() {
    var selected by remember { mutableIntStateOf(0) }
    val sections = listOf("Início", "Agenda", "Tarefas", "Leituras", "Projetos", "Fé")
    Scaffold(
        containerColor = Ivory,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFFFFFCF6)) {
                val items = listOf(Icons.Default.Home, Icons.Default.CalendarMonth, Icons.Default.CheckCircle, Icons.Default.MenuBook, Icons.Default.Folder, Icons.Default.Favorite)
                sections.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(items[index], contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("SEU ESPAÇO PESSOAL", color = Wine, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Spacer(Modifier.height(8.dp))
                Text("Um dia com propósito.", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                Text("Organize suas atividades e cultive sua vida interior.", color = Ink.copy(alpha = .7f), fontSize = 14.sp)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Wine), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text("SEU DIA", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Tudo começa com um passo.", color = Ivory, fontSize = 21.sp, fontWeight = FontWeight.Medium)
                        Text("Seus compromissos e prioridades aparecerão aqui.", color = Ivory.copy(alpha = .8f), fontSize = 13.sp)
                    }
                }
            }
            item { SectionHeading("Acesso rápido") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickCard("Agenda", Icons.Default.CalendarMonth, Modifier.weight(1f))
                    QuickCard("Tarefas", Icons.Default.CheckCircle, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickCard("Leituras", Icons.Default.MenuBook, Modifier.weight(1f))
                    QuickCard("Projetos", Icons.Default.Folder, Modifier.weight(1f))
                }
            }
            item { SectionHeading("Próximo compromisso") }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF6)), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Gold, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Nenhum compromisso cadastrado", color = Ink, fontWeight = FontWeight.SemiBold)
                            Text("Seus lembretes aparecerão aqui.", color = Ink.copy(alpha = .65f), fontSize = 12.sp)
                        }
                    }
                }
            }
            item {
                Text("Versão inicial · 0.1.0", color = Ink.copy(alpha = .45f), fontSize = 11.sp, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(text, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun QuickCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF6)), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = Wine, modifier = Modifier.size(25.dp))
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold)
        }
    }
}
