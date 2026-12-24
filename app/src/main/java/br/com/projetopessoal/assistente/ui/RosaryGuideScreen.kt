package br.com.projetopessoal.assistente.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDateTime
import kotlinx.coroutines.delay

private val RosaryWine = Color(0xFF521F32)
private val RosaryGold = Color(0xFFC5A15B)
private val RosaryIvory = Color(0xFFF4EBDD)
private val RosaryInk = Color(0xFF30251F)
private val RosaryPaper = Color(0xFFFFFCF6)

private data class RosaryStep(
    val title: String,
    val subtitle: String,
    val section: String
)

private fun suggestedMysteries(day: DayOfWeek): String = when (day) {
    DayOfWeek.MONDAY, DayOfWeek.SATURDAY -> "Gozosos"
    DayOfWeek.TUESDAY, DayOfWeek.FRIDAY -> "Dolorosos"
    DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY -> "Gloriosos"
    DayOfWeek.THURSDAY -> "Luminosos"
}

private fun mysteryMeditations(set: String): List<String> = when (set) {
    "Gozosos" -> listOf("A Anunciação do Anjo a Maria", "A Visitação de Maria a Isabel", "O Nascimento de Jesus em Belém", "A Apresentação do Menino Jesus no Templo", "A Perda e o Encontro do Menino Jesus no Templo")
    "Luminosos" -> listOf("O Batismo de Jesus no Jordão", "A autorrevelação de Jesus nas Bodas de Caná", "O Anúncio do Reino de Deus e o convite à conversão", "A Transfiguração de Jesus", "A Instituição da Eucaristia")
    "Dolorosos" -> listOf("A Agonia de Jesus no Horto das Oliveiras", "A Flagelação de Jesus", "A Coroação de Espinhos", "Jesus carrega a Cruz até o Calvário", "A Crucifixão e Morte de Jesus")
    else -> listOf("A Ressurreição de Jesus", "A Ascensão de Jesus ao Céu", "A Descida do Espírito Santo", "A Assunção de Maria ao Céu", "A Coroação de Maria como Rainha do Céu e da Terra")
}

private fun buildRosarySteps(set: String): List<RosaryStep> = buildList {
    add(RosaryStep("Sinal da Cruz", "Inicie a oração colocando-se na presença da Santíssima Trindade.", "Orações iniciais"))
    add(RosaryStep("Creio", "Professe a fé da Igreja.", "Orações iniciais"))
    add(RosaryStep("Pai-Nosso", "Reze a oração ensinada por Jesus.", "Orações iniciais"))
    add(RosaryStep("Três Ave-Marias", "Reze pelas virtudes da fé, esperança e caridade.", "Orações iniciais"))
    add(RosaryStep("Glória ao Pai", "Dê glória à Santíssima Trindade.", "Orações iniciais"))
    mysteryMeditations(set).forEachIndexed { index, mystery ->
        val decade = index + 1
        add(RosaryStep("Mistério $decade — $mystery", "Contemple este mistério da vida de Cristo com Maria.", "Dezena $decade"))
        add(RosaryStep("Pai-Nosso", "Apresente a intenção desta dezena.", "Dezena $decade"))
        add(RosaryStep("Dez Ave-Marias", "Reze dez Ave-Marias enquanto contempla o mistério.", "Dezena $decade"))
        add(RosaryStep("Glória ao Pai", "Conclua a dezena dando glória a Deus.", "Dezena $decade"))
        add(RosaryStep("Oração de Fátima (opcional)", "Pode ser rezada ao final de cada dezena.", "Dezena $decade"))
    }
    add(RosaryStep("Salve-Rainha", "Encerre confiando sua oração à intercessão de Nossa Senhora.", "Encerramento"))
    add(RosaryStep("Sinal da Cruz", "Finalize a oração.", "Encerramento"))
}

@Composable
internal fun RosaryGuideScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var currentDateTime by remember { mutableStateOf(LocalDateTime.now()) }
    var manuallySelected by remember { mutableStateOf(false) }
    val suggested = suggestedMysteries(currentDateTime.dayOfWeek)
    val selectedSet = RosarySet.values().first { it.displayName == mysterySet }
    val selectedMysteries = rosaryMysteries[selectedSet].orEmpty()
    var mysterySet by remember { mutableStateOf(suggestedMysteries(LocalDateTime.now().dayOfWeek)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            currentDateTime = LocalDateTime.now()
        }
    }
    LaunchedEffect(suggested, manuallySelected) {
        if (!manuallySelected) mysterySet = suggested
    }
    val greeting = when (currentDateTime.hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }
    var stepIndex by remember { mutableStateOf(0) }
    val steps = remember(mysterySet) { buildRosarySteps(mysterySet) }
    val current = steps[stepIndex]
    val progress = (stepIndex + 1).toFloat() / steps.size.toFloat()

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = RosaryWine) }
            Column(Modifier.weight(1f)) {
                Text("ORAÇÃO GUIADA", color = RosaryGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Santo Terço", color = RosaryInk, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = RosaryPaper), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Mistérios do dia", color = RosaryWine, fontWeight = FontWeight.SemiBold)
                Text("$greeting · sugestão para hoje: $suggested", color = RosaryInk.copy(alpha = .72f), fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("Gozosos", "Luminosos", "Dolorosos", "Gloriosos").forEach { option ->
                        FilterChip(
                            selected = mysterySet == option,
                            onClick = { mysterySet = option; manuallySelected = true; stepIndex = 0 },
                            label = { Text(option, fontSize = 10.sp) }
                        )
                    }
                }
                TextButton(onClick = { manuallySelected = false; mysterySet = suggested; stepIndex = 0 }) {
                    Text("Voltar aos mistérios sugeridos")
                }
            }
        }
        Text("Contemple os cinco mistérios", color = RosaryInk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        selectedMysteries.forEach { mystery ->
            Card(colors = CardDefaults.cardColors(containerColor = RosaryPaper), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("MISTÉRIO ${mystery.number}", color = RosaryGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                    Text(mystery.title, color = RosaryWine, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(mystery.meditation, color = RosaryInk.copy(alpha = .78f), fontSize = 13.sp)
                    Text("Sagrada Escritura · ${mystery.scripture}", color = RosaryWine, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Text("Cena a ilustrar: ${mystery.imageDescription}", color = RosaryInk.copy(alpha = .58f), fontSize = 11.sp)
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = RosaryWine), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(current.section.uppercase(), color = RosaryGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text(current.title, color = RosaryIvory, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text(current.subtitle, color = RosaryIvory.copy(alpha = .88f), fontSize = 14.sp)
                Text("Etapa ${stepIndex + 1} de ${steps.size}", color = RosaryIvory.copy(alpha = .72f), fontSize = 11.sp)
                LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth(), color = RosaryGold, trackColor = RosaryIvory.copy(alpha = .2f))
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = RosaryPaper), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Texto da oração", color = RosaryWine, fontWeight = FontWeight.SemiBold)
                Text(
                    "A estrutura e a sequência da oração já estão organizadas. O texto integral de cada oração será inserido conforme a versão que você escolher para o VIRTUS, preservando sua redação.",
                    color = RosaryInk.copy(alpha = .72f),
                    fontSize = 12.sp
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { if (stepIndex > 0) stepIndex-- }, enabled = stepIndex > 0) {
                Icon(Icons.Default.ChevronLeft, contentDescription = null)
                Text("Anterior")
            }
            Button(onClick = { if (stepIndex < steps.lastIndex) stepIndex++ else stepIndex = 0 }, modifier = Modifier.weight(1f)) {
                Text(if (stepIndex == steps.lastIndex) "Recomeçar" else "Próxima etapa")
                Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}
