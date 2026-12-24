package br.com.projetopessoal.assistente.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

private val RosaryWine = Color(0xFF521F32)
private val RosaryGold = Color(0xFFC5A15B)
private val RosaryIvory = Color(0xFFF4EBDD)
private val RosaryInk = Color(0xFF30251F)
private val RosaryPaper = Color(0xFFFFFCF6)
private val RosaryMuted = Color(0xFF81766D)
private val RosarySoftGold = Color(0xFFECE2D3)

@Composable
internal fun RosaryGuideScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val today = LocalDate.now()
    val suggestedSet = remember(today) { suggestedRosarySet(today.dayOfWeek) }
    var selectedSet by remember { mutableStateOf(suggestedSet) }
    val previewMystery = remember(selectedSet) { rosaryMysteries[selectedSet]?.firstOrNull() }
    var hasStarted by remember { mutableStateOf(false) }
    var hasCompleted by remember { mutableStateOf(false) }
    var stepIndex by remember { mutableStateOf(0) }

    val steps = remember(selectedSet) { buildRosaryGuideSteps(selectedSet) }
    val safeStepIndex = stepIndex.coerceIn(0, steps.lastIndex)
    val current = steps[safeStepIndex]
    val progress = (safeStepIndex + 1).toFloat() / steps.size.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = {
                    if (hasStarted) {
                        hasStarted = false
                    } else {
                        onBack()
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = RosaryWine)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    "ORAÇÃO",
                    color = RosaryGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    "Santo Terço",
                    color = RosaryInk,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (!hasStarted) {
            Card(
                colors = CardDefaults.cardColors(containerColor = RosaryPaper),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Text(
                        "MISTÉRIOS DO DIA",
                        color = RosaryGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp
                    )
                    Text(
                        selectedSet.displayName,
                        color = RosaryWine,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (selectedSet == suggestedSet) {
                            "Conjunto sugerido para hoje."
                        } else {
                            "Conjunto escolhido manualmente."
                        },
                        color = RosaryMuted,
                        fontSize = 12.sp
                    )
                    Text(
                        "Escolha os mistérios",
                        color = RosaryInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MysterySetChip(RosarySet.JOYFUL, selectedSet, Modifier.weight(1f)) {
                                selectedSet = it; stepIndex = 0; hasCompleted = false
                            }
                            MysterySetChip(RosarySet.LUMINOUS, selectedSet, Modifier.weight(1f)) {
                                selectedSet = it; stepIndex = 0; hasCompleted = false
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MysterySetChip(RosarySet.SORROWFUL, selectedSet, Modifier.weight(1f)) {
                                selectedSet = it; stepIndex = 0; hasCompleted = false
                            }
                            MysterySetChip(RosarySet.GLORIOUS, selectedSet, Modifier.weight(1f)) {
                                selectedSet = it; stepIndex = 0; hasCompleted = false
                            }
                        }
                    }
                    previewMystery?.let { mystery ->
                        Box(
                            Modifier.fillMaxWidth()
                                .height(1.dp)
                                .background(RosarySoftGold)
                        )
                        Text(
                            "PRIMEIRO MISTÉRIO",
                            color = RosaryGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            mystery.title,
                            color = RosaryWine,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        RosaryMysteryArtwork(
                            mystery = mystery,
                            imageHeight = 208.dp
                        )
                        Text(
                            mystery.meditation,
                            color = RosaryInk.copy(alpha = .82f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                        Text(
                            "Sagrada Escritura · ${mystery.scripture}",
                            color = RosaryWine,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (hasCompleted) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RosarySoftGold),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "Terço concluído. Que este momento de oração acompanhe seu dia.",
                        color = RosaryWine,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth().padding(15.dp)
                    )
                }
            }

            Button(
                onClick = {
                    if (hasCompleted) {
                        stepIndex = 0
                        hasCompleted = false
                    }
                    hasStarted = true
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RosaryWine,
                    contentColor = RosaryIvory
                )
            ) {
                Text(
                    when {
                        hasCompleted -> "Rezar novamente"
                        stepIndex > 0 -> "Continuar oração"
                        else -> "Iniciar oração"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        selectedSet.displayName.uppercase(),
                        color = RosaryGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.3.sp
                    )
                    Text(
                        "Etapa ${safeStepIndex + 1} de ${steps.size}",
                        color = RosaryMuted,
                        fontSize = 11.sp
                    )
                }
                Text(
                    "${(progress * 100).toInt()}%",
                    color = RosaryWine,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                color = RosaryGold,
                trackColor = RosarySoftGold
            )

            if (current.isContemplation) {
                current.mystery?.let { mystery ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        RosaryMysteryArtwork(
                            mystery = mystery,
                            imageHeight = 264.dp
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RosaryPaper),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Text(
                                    "CONTEMPLAÇÃO · MISTÉRIO ${mystery.number} DE 5",
                                    color = RosaryGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                                Text(
                                    current.title,
                                    color = RosaryWine,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    current.text,
                                    color = RosaryInk,
                                    fontSize = 15.sp,
                                    lineHeight = 23.sp
                                )
                                Text(
                                    "Sagrada Escritura · ${mystery.scripture}",
                                    color = RosaryWine,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RosaryPaper),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            current.mystery?.let { "MISTÉRIO ${it.number} DE 5" }
                                ?: current.section.uppercase(),
                            color = RosaryGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            current.title,
                            color = RosaryWine,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (current.subtitle.isNotBlank()) {
                            Text(
                                current.subtitle,
                                color = RosaryMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            current.text,
                            color = RosaryInk,
                            fontSize = 16.sp,
                            lineHeight = 25.sp
                        )
                    }
                }

                val displayedMystery = current.mystery
                    ?: previewMystery.takeIf { current.section == "Orações iniciais" }

                displayedMystery?.let { mystery ->
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        RosaryMysteryArtwork(
                            mystery = mystery,
                            imageHeight = if (current.mystery == null) 220.dp else 252.dp
                        )
                        if (current.mystery == null) {
                            Text(
                                "PRIMEIRO MISTÉRIO · PREPARE SUA CONTEMPLAÇÃO",
                                color = RosaryGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                mystery.title,
                                color = RosaryWine,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                mystery.meditation,
                                color = RosaryInk.copy(alpha = .78f),
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        } else {
                            Text(
                                mystery.title,
                                color = RosaryWine,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            "Sagrada Escritura · ${mystery.scripture}",
                            color = RosaryWine,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (current.mystery != null && !current.isContemplation) {
                            DecadeProgress(
                                mysteryNumber = mystery.number,
                                beadNumber = when {
                                    current.title == "Ave-Maria" -> current.beadNumber ?: 0
                                    current.title == "Glória ao Pai" || current.title == "Ó meu Jesus" -> 10
                                    else -> 0
                                },
                                detailLabel = when (current.title) {
                                    "Ave-Maria" -> "${current.beadNumber ?: 0} de 10 Ave-Marias"
                                    "Pai-Nosso" -> "Pai-Nosso da dezena"
                                    "Glória ao Pai" -> "Dezena concluída"
                                    else -> "Oração de Fátima"
                                }
                            )
                        }
                    }
                }
            }

            if (!hasCompleted) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = { if (stepIndex > 0) stepIndex-- },
                        enabled = stepIndex > 0
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = null)
                        Text("Anterior")
                    }
                    Button(
                        onClick = {
                            if (stepIndex < steps.lastIndex) {
                                stepIndex++
                            } else {
                                hasCompleted = true
                            }
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RosaryWine,
                            contentColor = RosaryIvory
                        )
                    ) {
                        Text(
                            if (stepIndex == steps.lastIndex) "Concluir oração" else "Próxima oração",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (current.isOptional) {
                    TextButton(
                        onClick = { if (stepIndex < steps.lastIndex) stepIndex++ },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Pular oração opcional", color = RosaryMuted, fontSize = 11.sp)
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RosaryWine),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            "Terço concluído",
                            color = RosaryIvory,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Que Nossa Senhora acompanhe sua caminhada.",
                            color = RosaryIvory.copy(alpha = .84f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Button(
                    onClick = {
                        stepIndex = 0
                        hasCompleted = false
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RosaryWine,
                        contentColor = RosaryIvory
                    )
                ) {
                    Text("Rezar novamente")
                }
            }
        }
    }
}

@Composable
private fun MysterySetChip(
    set: RosarySet,
    selectedSet: RosarySet,
    modifier: Modifier = Modifier,
    onSelect: (RosarySet) -> Unit
) {
    FilterChip(
        selected = selectedSet == set,
        onClick = { onSelect(set) },
        label = { Text(set.displayName, fontSize = 11.sp) },
        modifier = modifier
    )
}

@Composable
private fun DecadeProgress(
    mysteryNumber: Int,
    beadNumber: Int,
    detailLabel: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RosaryPaper),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "DEZENA ${mysteryNumber}",
                    color = RosaryWine,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.weight(1f))
                Text(
                    detailLabel,
                    color = RosaryMuted,
                    fontSize = 10.sp
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(10) { index ->
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(
                                if (index < beadNumber) RosaryGold else RosarySoftGold
                            )
                    )
                }
            }
        }
    }
}
