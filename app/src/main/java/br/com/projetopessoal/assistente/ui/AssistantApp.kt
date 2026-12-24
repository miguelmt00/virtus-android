package br.com.projetopessoal.assistente.ui

import br.com.projetopessoal.assistente.ui.theme.VirtusPalette

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

private val Wine = VirtusPalette.Wine
private val Gold = VirtusPalette.Gold
private val Ivory = VirtusPalette.Ivory
private val Ink = VirtusPalette.Ink
private val Paper = VirtusPalette.Paper
private val Muted = VirtusPalette.Muted
private const val PREFS_NAME = "virtus_local_data"

private fun parseEntryDate(value: String): LocalDate? =
    value.trim().takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

private fun parseEntryTime(value: String): LocalTime? =
    value.trim().takeIf { it.isNotBlank() }?.let { runCatching { LocalTime.parse(it) }.getOrNull() }

private fun priorityOrder(priority: String): Int = when (priority) {
    "Alta" -> 0
    "Média" -> 1
    else -> 2
}


private data class VirtusProjectStep(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val done: Boolean = false
)

private data class VirtusEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val category: String = "Pessoal",
    val date: String = "",
    val time: String = "",
    val priority: String = "Média",
    val steps: List<VirtusProjectStep> = emptyList(),
    val done: Boolean = false,
    val progress: Int = 0,
    val totalPages: Int = 0,
    val currentPage: Int = 0
)

private fun loadEntries(context: Context, key: String): List<VirtusEntry> {
    val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString("entries_$key", null) ?: return emptyList()
    return try {
        val json = JSONArray(raw)
        buildList {
            for (index in 0 until json.length()) {
                val item = json.optJSONObject(index) ?: continue
                add(
                    VirtusEntry(
                        id = item.optString("id", UUID.randomUUID().toString()),
                        title = item.optString("title", ""),
                        description = item.optString("description", ""),
                        category = item.optString("category", "Pessoal"),
                        date = item.optString("date", ""),
                        time = item.optString("time", ""),
                        priority = item.optString("priority", "Média").takeIf { it in listOf("Baixa", "Média", "Alta") } ?: "Média",
                        steps = item.optJSONArray("steps")?.let { stepsJson ->
                            buildList {
                                for (stepIndex in 0 until stepsJson.length()) {
                                    val step = stepsJson.optJSONObject(stepIndex) ?: continue
                                    val stepTitle = step.optString("title", "").trim()
                                    if (stepTitle.isNotBlank()) add(
                                        VirtusProjectStep(
                                            id = step.optString("id", UUID.randomUUID().toString()),
                                            title = stepTitle,
                                            done = step.optBoolean("done", false)
                                        )
                                    )
                                }
                            }
                        } ?: emptyList(),
                        done = item.optBoolean("done", false),
                        progress = item.optInt("progress", 0).coerceIn(0, 100),
                        totalPages = item.optInt("totalPages", 0).coerceAtLeast(0),
                        currentPage = item.optInt("currentPage", 0).coerceAtLeast(0)
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveEntries(context: Context, key: String, entries: List<VirtusEntry>) {
    val json = JSONArray()
    entries.forEach { entry ->
        json.put(
            JSONObject()
                .put("id", entry.id)
                .put("title", entry.title)
                .put("description", entry.description)
                .put("category", entry.category)
                .put("date", entry.date)
                .put("time", entry.time)
                .put("priority", entry.priority)
                .put("steps", JSONArray().apply {
                    entry.steps.forEach { step ->
                        put(
                            JSONObject()
                                .put("id", step.id)
                                .put("title", step.title)
                                .put("done", step.done)
                        )
                    }
                })
                .put("done", entry.done)
                .put("progress", entry.progress)
                .put("totalPages", entry.totalPages)
                .put("currentPage", entry.currentPage)
        )
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString("entries_$key", json.toString()).apply()
}

@Composable
fun AssistantApp(openRosaryInitially: Boolean = false) {
    val context = LocalContext.current
    var selected by remember { mutableIntStateOf(0) }
    var showLiturgicalCalendar by remember { mutableStateOf(false) }
    var showRosaryGuide by remember { mutableStateOf(openRosaryInitially) }
    var showReminderSettings by remember { mutableStateOf(false) }
    var returnSection by remember { mutableIntStateOf(0) }

    fun openLiturgicalCalendar() {
        returnSection = selected
        showLiturgicalCalendar = true
    }

    val agenda = remember(context) {
        androidx.compose.runtime.mutableStateListOf<VirtusEntry>().apply {
            addAll(loadEntries(context, "agenda"))
        }
    }
    val tasks = remember(context) {
        androidx.compose.runtime.mutableStateListOf<VirtusEntry>().apply {
            addAll(loadEntries(context, "tasks"))
        }
    }
    val readings = remember(context) {
        androidx.compose.runtime.mutableStateListOf<VirtusEntry>().apply {
            addAll(loadEntries(context, "readings"))
        }
    }
    val projects = remember(context) {
        androidx.compose.runtime.mutableStateListOf<VirtusEntry>().apply {
            addAll(loadEntries(context, "projects"))
        }
    }
    val faith = remember(context) {
        androidx.compose.runtime.mutableStateListOf<VirtusEntry>().apply {
            addAll(loadEntries(context, "faith"))
        }
    }

    var showEditor by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<VirtusEntry?>(null) }

    fun currentList(section: Int): SnapshotStateList<VirtusEntry> = when (section) {
        1 -> agenda
        2 -> tasks
        3 -> readings
        4 -> projects
        else -> faith
    }

    fun currentKey(section: Int): String = when (section) {
        1 -> "agenda"
        2 -> "tasks"
        3 -> "readings"
        4 -> "projects"
        else -> "faith"
    }

    fun openEditor(entry: VirtusEntry? = null) {
        editingEntry = entry
        showEditor = true
    }

    fun saveEntry(entry: VirtusEntry) {
        val list = currentList(selected)
        val oldIndex = list.indexOfFirst { it.id == entry.id }
        if (oldIndex >= 0) list[oldIndex] = entry else list.add(0, entry)
        saveEntries(context, currentKey(selected), list)
        showEditor = false
        editingEntry = null
    }

    fun changeEntry(entry: VirtusEntry) {
        val list = currentList(selected)
        val index = list.indexOfFirst { it.id == entry.id }
        if (index >= 0) {
            list[index] = entry
            saveEntries(context, currentKey(selected), list)
        }
    }

    fun deleteEntry(entry: VirtusEntry) {
        val list = currentList(selected)
        list.removeAll { it.id == entry.id }
        saveEntries(context, currentKey(selected), list)
    }

    val sections = listOf("Início", "Agenda", "Tarefas", "Leituras", "Projetos", "Fé")
    val icons = listOf(
        Icons.Default.Home,
        Icons.Default.CalendarMonth,
        Icons.Default.CheckCircle,
        Icons.Default.MenuBook,
        Icons.Default.Folder,
        Icons.Default.Favorite
    )

    Scaffold(
        containerColor = Ivory,
        bottomBar = {
            NavigationBar(containerColor = Paper, contentColor = Wine, tonalElevation = 10.dp) {
                sections.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = {
                            showLiturgicalCalendar = false
                            showRosaryGuide = false
                            showReminderSettings = false
                            selected = index
                        },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp, maxLines = 1, fontWeight = if (selected == index) FontWeight.SemiBold else FontWeight.Normal) },
                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            selectedIconColor = Paper,
                            selectedTextColor = Wine,
                            indicatorColor = Wine,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            if (selected != 0 && !showLiturgicalCalendar && !showRosaryGuide && !showReminderSettings) {
                FloatingActionButton(
                    onClick = { openEditor() },
                    containerColor = Wine,
                    contentColor = Ivory
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Adicionar")
                }
            }
        }
    ) { padding ->
        val density = LocalDensity.current
        val swipeThreshold = with(density) { 72.dp.toPx() }
        val tabGestureModifier = Modifier
            .padding(padding)
            .pointerInput(selected) {
                var horizontalDistance = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragAmount -> horizontalDistance += dragAmount },
                    onDragEnd = {
                        when {
                            horizontalDistance <= -swipeThreshold -> selected = (selected + 1).coerceAtMost(5)
                            horizontalDistance >= swipeThreshold -> selected = (selected - 1).coerceAtLeast(0)
                        }
                        horizontalDistance = 0f
                    },
                    onDragCancel = { horizontalDistance = 0f }
                )
            }
        when {
            showLiturgicalCalendar -> LiturgicalCalendarScreen(
                modifier = Modifier.padding(padding),
                onBack = {
                    showLiturgicalCalendar = false
                    selected = returnSection
                }
            )
            showRosaryGuide -> RosaryGuideScreen(
                modifier = Modifier.padding(padding),
                onBack = { showRosaryGuide = false },
                onPrayerCompleted = { activity -> SpiritualProgressStore.recordToday(context, activity) }
            )
            showReminderSettings -> ReminderSettingsScreen(
                modifier = Modifier.padding(padding),
                onBack = { showReminderSettings = false }
            )
            selected == 0 -> HomeScreen(
                modifier = tabGestureModifier,
                agenda = agenda,
                tasks = tasks,
                readings = readings,
                projects = projects,
                onNavigate = { selected = it },
                onOpenCalendar = { openLiturgicalCalendar() },
                context = context
            )
            else -> EntrySectionScreen(
                modifier = tabGestureModifier,
                section = selected,
                entries = currentList(selected),
                context = context,
                onAdd = { openEditor() },
                onEdit = { openEditor(it) },
                onDelete = { deleteEntry(it) },
                onChange = { changeEntry(it) },
                onOpenCalendar = { openLiturgicalCalendar() },
                onOpenRosary = { showRosaryGuide = true },
                onOpenReminders = { showReminderSettings = true }
            )
        }
    }

    if (showEditor) {
        EntryEditorDialog(
            section = selected,
            initial = editingEntry,
            onDismiss = {
                showEditor = false
                editingEntry = null
            },
            onSave = { saveEntry(it) }
        )
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier,
    agenda: List<VirtusEntry>,
    tasks: List<VirtusEntry>,
    readings: List<VirtusEntry>,
    projects: List<VirtusEntry>,
    onNavigate: (Int) -> Unit,
    onOpenCalendar: () -> Unit,
    context: Context
) {
    val pendingTasks = tasks.count { !it.done }
    val completedTasks = tasks.count { it.done }
    val today = java.time.LocalDate.now()
    val locale = java.util.Locale("pt", "BR")
    val greeting = when (java.time.LocalTime.now().hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }
    val formattedDate = today.format(
        java.time.format.DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", locale)
    ).replaceFirstChar { it.titlecase(locale) }
    val taskProgress = if (tasks.isEmpty()) 0f else completedTasks.toFloat() / tasks.size
    val upcoming = agenda
        .filter { entry -> entry.date.isBlank() || runCatching { !java.time.LocalDate.parse(entry.date).isBefore(today) }.getOrDefault(true) }
        .sortedWith(compareBy<VirtusEntry>({ it.date.ifBlank { "9999-99-99" } }, { it.time }))
        .take(3)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                greeting,
                color = Wine,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = .4.sp
            )
            Spacer(Modifier.height(3.dp))
            Text(
                "Um dia com propósito.",
                color = Ink,
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
            )
            Text(formattedDate, color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(3.dp))
            Text(
                "Organize suas atividades e cultive sua vida interior.",
                color = Ink.copy(alpha = .72f),
                fontSize = 14.sp
            )
        }
        item { HomeDailyLiturgyCard(onOpenCalendar = onOpenCalendar) }
        item { SpiritualConsistencyCard(context = context) }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCalendar),
                colors = CardDefaults.cardColors(containerColor = Paper),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Wine, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Calendário litúrgico", color = Wine, fontWeight = FontWeight.SemiBold)
                        Text("Santos, solenidades e tempos da Igreja", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = "Abrir calendário", tint = Wine)
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Wine),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("SEU DIA", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (tasks.isEmpty() && agenda.isEmpty()) "Tudo começa com um passo."
                        else "$pendingTasks tarefas pendentes.",
                        color = Ivory,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "$completedTasks tarefas concluídas · ${agenda.size} compromissos cadastrados",
                        color = Ivory.copy(alpha = .82f),
                        fontSize = 13.sp
                    )
                }
            }
        }
        item { SectionHeading("Seu progresso") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                SummaryCard("Tarefas", "$completedTasks/${tasks.size}", Modifier.weight(1f))
                SummaryCard("Leituras", readings.size.toString(), Modifier.weight(1f))
                SummaryCard("Projetos", projects.size.toString(), Modifier.weight(1f))
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Paper),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Ritmo das tarefas", color = Wine, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        Text(
                            if (tasks.isEmpty()) "—" else "${(taskProgress * 100).toInt()}%",
                            color = Wine,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { taskProgress },
                        modifier = Modifier.fillMaxWidth().height(7.dp),
                        color = Wine,
                        trackColor = Ivory
                    )
                    Text(
                        if (tasks.isEmpty()) "Adicione tarefas para acompanhar seu progresso."
                        else "$completedTasks de ${tasks.size} tarefas concluídas",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }
            }
        }
        item { SectionHeading("Acesso rápido") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickCard("Agenda", Icons.Default.CalendarMonth, agenda.size, Modifier.weight(1f)) { onNavigate(1) }
                QuickCard("Tarefas", Icons.Default.CheckCircle, pendingTasks, Modifier.weight(1f)) { onNavigate(2) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickCard("Leituras", Icons.Default.MenuBook, readings.size, Modifier.weight(1f)) { onNavigate(3) }
                QuickCard("Projetos", Icons.Default.Folder, projects.size, Modifier.weight(1f)) { onNavigate(4) }
            }
        }
        item { SectionHeading("Próximos compromissos") }
        if (upcoming.isEmpty()) {
            item { EmptyState("Nenhum compromisso cadastrado", "Abra a Agenda para adicionar seu primeiro compromisso.") }
        } else {
            items(upcoming, key = { it.id }) { item ->
                CompactAgendaCard(item)
            }
        }
        item {
            Text(
                "VIRTUS · versão 0.7.0 · oração, leitura e calendário litúrgico",
                color = Ink.copy(alpha = .45f),
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun EntrySectionScreen(
    modifier: Modifier,
    section: Int,
    entries: List<VirtusEntry>,
    context: Context,
    onAdd: () -> Unit,
    onEdit: (VirtusEntry) -> Unit,
    onDelete: (VirtusEntry) -> Unit,
    onChange: (VirtusEntry) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenRosary: () -> Unit,
    onOpenReminders: () -> Unit
) {
    var intentionFilter by remember { mutableStateOf("Todas") }
    var agendaFilter by remember { mutableStateOf("Todos") }
    var taskFilter by remember { mutableStateOf("Todas") }
    var readingFilter by remember { mutableStateOf("Todas") }
    var projectFilter by remember { mutableStateOf("Todos") }
    val today = LocalDate.now()
    val weekStart = today.with(DayOfWeek.MONDAY)
    val weekEnd = weekStart.plusDays(6)
    val periodEntries = when (section) {
        1 -> when (agendaFilter) {
            "Hoje" -> entries.filter { parseEntryDate(it.date) == today }
            "Semana" -> entries.filter { parseEntryDate(it.date)?.let { date -> !date.isBefore(weekStart) && !date.isAfter(weekEnd) } == true }
            "Mês" -> entries.filter { parseEntryDate(it.date)?.let { date -> YearMonth.from(date) == YearMonth.from(today) } == true }
            "Atrasados" -> entries.filter { parseEntryDate(it.date)?.isBefore(today) == true }
            else -> entries
        }.sortedWith(
            compareBy<VirtusEntry> { parseEntryDate(it.date) ?: LocalDate.MAX }
                .thenBy { parseEntryTime(it.time) ?: LocalTime.MAX }
                .thenBy { it.title.lowercase() }
        )
        2 -> when (taskFilter) {
            "Pendentes" -> entries.filter { !it.done }
            "Concluídas" -> entries.filter { it.done }
            "Atrasadas" -> entries.filter { !it.done && parseEntryDate(it.date)?.isBefore(today) == true }
            else -> entries
        }.sortedWith(
            compareBy<VirtusEntry> { it.done }
                .thenBy { priorityOrder(it.priority) }
                .thenBy { parseEntryDate(it.date) ?: LocalDate.MAX }
                .thenBy { it.title.lowercase() }
        )
        3 -> when (readingFilter) {
            "Em leitura" -> entries.filter { !it.done && !(it.totalPages > 0 && it.currentPage >= it.totalPages) }
            "Concluídas" -> entries.filter { it.done || (it.totalPages > 0 && it.currentPage >= it.totalPages) }
            "Meta atrasada" -> entries.filter {
                !it.done && !(it.totalPages > 0 && it.currentPage >= it.totalPages) &&
                    parseEntryDate(it.date)?.isBefore(today) == true
            }
            else -> entries
        }.sortedWith(
            compareBy<VirtusEntry> { it.done || (it.totalPages > 0 && it.currentPage >= it.totalPages) }
                .thenBy { parseEntryDate(it.date) ?: LocalDate.MAX }
                .thenBy { it.title.lowercase() }
        )
        4 -> when (projectFilter) {
            "Em andamento" -> entries.filter { !it.done }
            "Concluídos" -> entries.filter { it.done }
            else -> entries
        }.sortedWith(
            compareBy<VirtusEntry> { it.done }
                .thenBy { it.title.lowercase() }
        )
        5 -> entries.filter {
            when (intentionFilter) {
                "Ativas" -> !it.done
                "Atendidas" -> it.done
                else -> true
            }
        }
        else -> entries
    }
    val visibleEntries = periodEntries
    val title = when (section) {
        1 -> "Agenda"
        2 -> "Tarefas"
        3 -> "Leituras"
        4 -> "Projetos"
        else -> "Fé e oração"
    }
    val subtitle = when (section) {
        1 -> "Organize seus compromissos e horários."
        2 -> "Registre prioridades e acompanhe o que foi concluído."
        3 -> "Cuide das suas metas de leitura e do seu progresso."
        4 -> "Tire seus planos do papel e acompanhe cada etapa."
        else -> "Cultive sua vida espiritual todos os dias."
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("VIRTUS · ${title.uppercase()}", color = Wine, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
            Text(title, color = Ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Ink.copy(alpha = .7f), fontSize = 14.sp)
        }
        if (section == 1) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${visibleEntries.size} compromisso(s) neste período", color = Muted, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Todos", "Hoje", "Semana", "Mês", "Atrasados").forEach { option ->
                            FilterChip(
                                selected = agendaFilter == option,
                                onClick = { agendaFilter = option },
                                label = { Text(option, fontSize = 10.sp) }
                            )
                        }
                    }
                    Text(
                        when (agendaFilter) {
                            "Hoje" -> "Compromissos marcados para hoje."
                            "Semana" -> "De segunda a domingo desta semana."
                            "Mês" -> "Compromissos deste mês."
                            "Atrasados" -> "Datas anteriores a hoje; revise ou atualize seus compromissos."
                            else -> "Organizados por data e horário, com itens sem data ao final."
                        },
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }
        }
        if (section == 3) {
            item {
                val completed = entries.count { it.done || (it.totalPages > 0 && it.currentPage >= it.totalPages) }
                val inProgress = entries.size - completed
                val overdue = entries.count {
                    !it.done && !(it.totalPages > 0 && it.currentPage >= it.totalPages) &&
                        parseEntryDate(it.date)?.isBefore(today) == true
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryCard("Em leitura", inProgress.toString(), Modifier.weight(1f))
                        SummaryCard("Concluídas", completed.toString(), Modifier.weight(1f))
                        SummaryCard("Metas atrasadas", overdue.toString(), Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Todas", "Em leitura", "Concluídas", "Meta atrasada").forEach { option ->
                            FilterChip(
                                selected = readingFilter == option,
                                onClick = { readingFilter = option },
                                label = { Text(option, fontSize = 10.sp) }
                            )
                        }
                    }
                    Text("O progresso é calculado pelas páginas lidas e a meta pode ser acompanhada pela data definida.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        if (section == 2) {
            item {
                val pending = entries.count { !it.done }
                val completed = entries.count { it.done }
                val overdue = entries.count { !it.done && parseEntryDate(it.date)?.isBefore(today) == true }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryCard("Pendentes", pending.toString(), Modifier.weight(1f))
                        SummaryCard("Concluídas", completed.toString(), Modifier.weight(1f))
                        SummaryCard("Atrasadas", overdue.toString(), Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Todas", "Pendentes", "Concluídas", "Atrasadas").forEach { option ->
                            FilterChip(
                                selected = taskFilter == option,
                                onClick = { taskFilter = option },
                                label = { Text(option, fontSize = 10.sp) }
                            )
                        }
                    }
                    Text("Prioridade alta aparece primeiro entre as tarefas em aberto.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        if (section == 4) {
            item {
                val completed = entries.count { it.done }
                val inProgress = entries.size - completed
                val completedSteps = entries.sumOf { project -> project.steps.count { it.done } }
                val totalSteps = entries.sumOf { it.steps.size }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryCard("Em andamento", inProgress.toString(), Modifier.weight(1f))
                        SummaryCard("Concluídos", completed.toString(), Modifier.weight(1f))
                        SummaryCard("Etapas", "$completedSteps/$totalSteps", Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Todos", "Em andamento", "Concluídos").forEach { option ->
                            FilterChip(
                                selected = projectFilter == option,
                                onClick = { projectFilter = option },
                                label = { Text(option, fontSize = 10.sp) }
                            )
                        }
                    }
                    Text("Divida cada projeto em etapas e acompanhe a conclusão sem perder o histórico.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        if (section == 5) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Wine),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text("CAMINHO ESPIRITUAL", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Text(
                            "Permaneça perto de Deus.",
                            color = Ivory,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
                        )
                        Text(
                            "Encontre aqui um espaço para a oração, a Palavra e a vida litúrgica da Igreja.",
                            color = Ivory.copy(alpha = .84f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
            item { SectionHeading("Oração e devoção") }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCalendar),
                    colors = CardDefaults.cardColors(containerColor = Paper),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Wine, modifier = Modifier.size(27.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Calendário litúrgico", color = Wine, fontWeight = FontWeight.SemiBold)
                            Text("Santos, solenidades, festas e memórias da Igreja.", color = Ink.copy(alpha = .68f), fontSize = 11.sp)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = "Abrir calendário", tint = Wine)
                    }
                }
            }
            item { RosaryFeatureCard(onClick = onOpenRosary) }
            item { ReminderFeatureCard(onClick = onOpenReminders) }
            item { SectionHeading("Palavra e formação") }
            item { LectioDivinaCard(context) }
            item { SectionHeading("Intenções de oração") }
            item {
                val activeCount = entries.count { !it.done }
                val answeredCount = entries.count { it.done }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("$activeCount ativa(s) · $answeredCount atendida(s)", color = Muted, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Todas", "Ativas", "Atendidas").forEach { filter ->
                            FilterChip(selected = intentionFilter == filter, onClick = { intentionFilter = filter }, label = { Text(filter) })
                        }
                    }
                    Text("Registre pedidos, agradecimentos e pessoas pelas quais deseja rezar. Quando uma intenção for atendida, marque-a para mantê-la no histórico.", color = Muted, fontSize = 12.sp)
                }
            }
        }
        item {
            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(when (section) {
                    1 -> "Novo compromisso"
                    2 -> "Nova tarefa"
                    3 -> "Adicionar leitura"
                    4 -> "Novo projeto"
                    else -> "Nova intenção de oração"
                })
            }
        }
        if (visibleEntries.isEmpty()) {
            item {
                EmptyState(
                    when (section) {
                        1 -> "Sua agenda está vazia"
                        2 -> "Nenhuma tarefa por enquanto"
                        3 -> "Sua lista de leituras está vazia"
                        4 -> "Você ainda não cadastrou projetos"
                        else -> "Nenhuma intenção cadastrada"
                    },
                    when {
                        section == 5 && entries.isNotEmpty() -> "Não há intenções nesta categoria de visualização."
                        section == 3 && entries.isNotEmpty() -> "Nenhuma leitura corresponde a este filtro."
                        section == 4 && entries.isNotEmpty() -> "Nenhum projeto corresponde a este filtro."
                        else -> "Toque no botão acima para adicionar seu primeiro registro."
                    }
                )
            }
        } else {
            items(visibleEntries, key = { it.id }) { entry ->
                EntryCard(
                    entry = entry,
                    section = section,
                    onEdit = { onEdit(entry) },
                    onDelete = { onDelete(entry) },
                    onChange = onChange
                )
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun EntryCard(
    entry: VirtusEntry,
    section: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onChange: (VirtusEntry) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Paper),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (section == 2 || section == 5 || (section == 4 && entry.steps.isEmpty())) {
                Checkbox(
                    checked = entry.done,
                    onCheckedChange = { onChange(entry.copy(done = it)) }
                )
            } else {
                Icon(
                    imageVector = when (section) {
                        1 -> Icons.Default.CalendarMonth
                        3 -> Icons.Default.MenuBook
                        4 -> Icons.Default.Folder
                        else -> Icons.Default.Favorite
                    },
                    contentDescription = null,
                    tint = Wine,
                    modifier = Modifier.padding(horizontal = 10.dp).size(25.dp)
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    entry.title,
                    color = Ink,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (entry.done) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (section == 1) {
                    val dateTime = listOf(entry.date, entry.time).filter { it.isNotBlank() }.joinToString(" · ")
                    if (dateTime.isNotBlank()) Text(dateTime, color = Wine, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                } else if (section == 2) {
                    if (entry.date.isNotBlank()) {
                        val dueDate = parseEntryDate(entry.date)
                        Text(
                            if (!entry.done && dueDate?.isBefore(LocalDate.now()) == true) "Atrasada · prazo: ${entry.date}"
                            else "Prazo: ${entry.date}",
                            color = if (!entry.done && dueDate?.isBefore(LocalDate.now()) == true) Wine else Ink.copy(alpha = .72f),
                            fontSize = 12.sp,
                            fontWeight = if (!entry.done && dueDate?.isBefore(LocalDate.now()) == true) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                    Text("Prioridade: ${entry.priority}", color = Wine, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                } else if (section == 3) {
                    val total = entry.totalPages
                    val current = entry.currentPage.coerceIn(0, total.coerceAtLeast(0))
                    val completed = entry.done || (total > 0 && current >= total)
                    if (total > 0) Text("Página $current de $total", color = Wine, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(if (completed) "Leitura concluída" else if (entry.date.isNotBlank() && parseEntryDate(entry.date)?.isBefore(LocalDate.now()) == true) "Meta de leitura atrasada" else "Em leitura", color = if (completed) Wine else Muted, fontSize = 11.sp)
                    if (entry.date.isNotBlank()) Text("Meta: ${entry.date}", color = Ink.copy(alpha = .62f), fontSize = 11.sp)
                } else if (section == 4) {
                    Text(if (entry.done) "Concluído" else "Em andamento", color = Wine, fontSize = 12.sp)
                } else if (section == 5) {
                    Text(entry.category, color = Wine, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (entry.done) "Intenção atendida · no histórico" else "Intenção ativa · em oração", color = Muted, fontSize = 11.sp)
                }
                if (entry.description.isNotBlank()) {
                    Text(entry.description, color = Ink.copy(alpha = .68f), fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
                if (section == 3) {
                    val calculatedProgress = if (entry.done) 100 else if (entry.totalPages > 0) ((entry.currentPage.coerceIn(0, entry.totalPages) * 100f) / entry.totalPages).toInt() else entry.progress
                    Spacer(Modifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = calculatedProgress / 100f,
                        modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                        color = Wine,
                        trackColor = Ivory
                    )
                    Text("$calculatedProgress% lido", color = Ink.copy(alpha = .65f), fontSize = 11.sp)
                }
                if (section == 4 && entry.steps.isNotEmpty()) {
                    val doneSteps = entry.steps.count { it.done }
                    Text("$doneSteps de ${entry.steps.size} etapas concluídas", color = Wine, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    LinearProgressIndicator(
                        progress = doneSteps.toFloat() / entry.steps.size.toFloat(),
                        modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                        color = Wine,
                        trackColor = Ivory
                    )
                    entry.steps.forEach { step ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = step.done,
                                onCheckedChange = { checked ->
                                    val updatedSteps = entry.steps.map { currentStep ->
                                        if (currentStep.id == step.id) currentStep.copy(done = checked) else currentStep
                                    }
                                    onChange(entry.copy(steps = updatedSteps, done = updatedSteps.isNotEmpty() && updatedSteps.all { it.done }))
                                }
                            )
                            Text(
                                step.title,
                                modifier = Modifier.weight(1f),
                                color = if (step.done) Muted else Ink,
                                textDecoration = if (step.done) TextDecoration.LineThrough else null,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            if (section == 3) {
                val total = entry.totalPages
                val isCompleted = entry.done || (total > 0 && entry.currentPage >= total)
                Checkbox(
                    checked = isCompleted,
                    onCheckedChange = { checked ->
                        val nextPage = when {
                            checked && total > 0 -> total
                            !checked && total > 0 && entry.currentPage >= total -> (total - 1).coerceAtLeast(0)
                            else -> entry.currentPage
                        }
                        val nextProgress = if (total > 0) ((nextPage.coerceIn(0, total) * 100f) / total).toInt() else entry.progress
                        onChange(entry.copy(done = checked, currentPage = nextPage, progress = nextProgress))
                    }
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Wine)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = Ink.copy(alpha = .6f))
            }
        }
    }
}

@Composable
private fun EntryEditorDialog(
    section: Int,
    initial: VirtusEntry?,
    onDismiss: () -> Unit,
    onSave: (VirtusEntry) -> Unit
) {
    var title by remember(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember(initial?.id) { mutableStateOf(initial?.description.orEmpty()) }
    var category by remember(initial?.id) { mutableStateOf(initial?.category ?: "Pessoal") }
    var date by remember(initial?.id) { mutableStateOf(initial?.date.orEmpty()) }
    var time by remember(initial?.id) { mutableStateOf(initial?.time.orEmpty()) }
    var priority by remember(initial?.id) { mutableStateOf(initial?.priority ?: "Média") }
    var projectStepsText by remember(initial?.id) { mutableStateOf(initial?.steps?.joinToString("\n") { it.title }.orEmpty()) }
    val existingSteps = initial?.steps.orEmpty()
    val projectSteps = projectStepsText.lines()
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinctBy { it.lowercase() }
        .map { stepTitle -> existingSteps.firstOrNull { it.title.equals(stepTitle, ignoreCase = true) }?.copy(title = stepTitle) ?: VirtusProjectStep(title = stepTitle) }
    var totalPages by remember(initial?.id) { mutableStateOf(initial?.totalPages?.takeIf { it > 0 }?.toString().orEmpty()) }
    var currentPage by remember(initial?.id) { mutableStateOf(initial?.currentPage?.toString() ?: "0") }
    val total = totalPages.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val current = currentPage.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val calculatedProgress = if (total > 0) ((current.coerceAtMost(total) * 100f) / total).toInt() else 0

    val titleLabel = when (section) {
        1 -> "Nome do compromisso"
        2 -> "Nome da tarefa"
        3 -> "Título do livro"
        4 -> "Nome do projeto"
        else -> "Intenção de oração"
    }
    val detailLabel = when (section) {
        1 -> "Local ou observações"
        2 -> "Detalhes da tarefa"
        3 -> "Autor ou anotações"
        4 -> "Descrição do projeto"
        else -> "Detalhes da intenção (opcional)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Adicionar registro" else "Editar registro", color = Wine, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(titleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (section == 1 || section == 2 || section == 3) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = {
                            Text(when (section) {
                                1 -> "Data (AAAA-MM-DD)"
                                2 -> "Prazo (AAAA-MM-DD)"
                                else -> "Meta de leitura (AAAA-MM-DD)"
                            })
                        },
                        placeholder = { Text("2026-12-31") },
                        supportingText = {
                            if (date.isNotBlank() && parseEntryDate(date) == null) Text("Use uma data válida no formato AAAA-MM-DD.")
                        },
                        isError = date.isNotBlank() && parseEntryDate(date) == null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (section == 1) {
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it.filter { char -> char.isDigit() || char == ':' }.take(5) },
                        label = { Text("Horário (HH:MM)") },
                        placeholder = { Text("14:30") },
                        supportingText = {
                            if (time.isNotBlank() && parseEntryTime(time) == null) Text("Use um horário válido no formato HH:MM.")
                        },
                        isError = time.isNotBlank() && parseEntryTime(time) == null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (section == 2) {
                    Text("Prioridade da tarefa", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf("Baixa", "Média", "Alta").forEach { option ->
                            FilterChip(
                                selected = priority == option,
                                onClick = { priority = option },
                                label = { Text(option) }
                            )
                        }
                    }
                }
                if (section == 4) {
                    OutlinedTextField(
                        value = projectStepsText,
                        onValueChange = { projectStepsText = it },
                        label = { Text("Etapas do projeto") },
                        supportingText = { Text("Escreva uma etapa por linha. Depois você poderá marcar cada uma como concluída.") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (section == 3) {
                    OutlinedTextField(
                        value = totalPages,
                        onValueChange = { totalPages = it.filter(Char::isDigit).take(6) },
                        label = { Text("Total de páginas") },
                        placeholder = { Text("Ex.: 320") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = currentPage,
                        onValueChange = { currentPage = it.filter(Char::isDigit).take(6) },
                        label = { Text("Última página lida") },
                        placeholder = { Text("Ex.: 45") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (total > 0 && current <= total) {
                        Text("$calculatedProgress% lido · página $current de $total", color = Wine, fontWeight = FontWeight.SemiBold)
                        LinearProgressIndicator(progress = calculatedProgress / 100f, modifier = Modifier.fillMaxWidth(), color = Wine, trackColor = Ivory)
                    } else if (total > 0 && current > total) {
                        Text("A página lida não pode ser maior que o total do livro.", color = Wine, fontSize = 12.sp)
                    } else {
                        Text("Informe o total de páginas para calcular seu progresso automaticamente.", color = Ink.copy(alpha = .65f), fontSize = 11.sp)
                    }
                }
                if (section == 5) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Categoria") },
                        supportingText = { Text("Ex.: Família, Saúde, Igreja, Pessoal, Agradecimento") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(detailLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        VirtusEntry(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            title = title.trim(),
                            description = description.trim(),
                            category = if (section == 5) category.trim().ifBlank { "Pessoal" } else initial?.category ?: "Pessoal",
                            date = date.trim(),
                            time = time.trim(),
                            priority = if (section == 2) priority else initial?.priority ?: "Média",
                            steps = if (section == 4) projectSteps else existingSteps,
                            done = when {
                                section == 3 -> total > 0 && current >= total
                                section == 4 && projectSteps.isNotEmpty() -> projectSteps.all { it.done }
                                else -> initial?.done ?: false
                            },
                            progress = if (section == 3) calculatedProgress else initial?.progress ?: 0,
                            totalPages = if (section == 3) total else initial?.totalPages ?: 0,
                            currentPage = if (section == 3) current.coerceAtMost(total) else initial?.currentPage ?: 0
                        )
                    )
                },
                enabled = title.isNotBlank() && (date.isBlank() || parseEntryDate(date) != null) && (section != 1 || time.isBlank() || parseEntryTime(time) != null) && (section != 3 || (total > 0 && current in 0..total))
            ) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun HomeDailyLiturgyCard(onOpenCalendar: () -> Unit) {
    val today = java.time.LocalDate.now()
    val locale = java.util.Locale("pt", "BR")
    val date = today.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", locale))
        .replaceFirstChar { it.titlecase(locale) }
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCalendar),
        colors = CardDefaults.cardColors(containerColor = Wine),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp, pressedElevation = 2.dp),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("LITURGIA DIÁRIA", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(date, color = Ivory.copy(alpha = .85f), fontSize = 12.sp)
            Text("A Palavra de Deus para hoje", color = Ivory, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text("Leituras da Missa, Evangelho, cor litúrgica e santo do dia.", color = Ivory.copy(alpha = .82f), fontSize = 12.sp)
            Text("Abrir liturgia e calendário  ›", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SpiritualConsistencyCard(context: Context) {
    var snapshot by remember(context) { mutableStateOf(SpiritualProgressStore.snapshot(context)) }
    Card(
        colors = CardDefaults.cardColors(containerColor = Paper),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("ACOMPANHAMENTO INTELIGENTE", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(
                when {
                    snapshot.currentStreak == 0 -> "Comece sua caminhada de oração."
                    snapshot.checkedInToday -> "${snapshot.currentStreak} ${if (snapshot.currentStreak == 1) "dia" else "dias"} de constância"
                    else -> "${snapshot.currentStreak} ${if (snapshot.currentStreak == 1) "dia" else "dias"} em sequência"
                },
                color = Wine, fontSize = 20.sp, fontWeight = FontWeight.SemiBold
            )
            Text(
                "Últimos 7 dias: ${snapshot.daysLast7Days}/7 · Melhor sequência: ${snapshot.longestStreak} dias",
                color = Ink.copy(alpha = .68f), fontSize = 12.sp
            )
            Text(
                when {
                    snapshot.checkedInToday -> "Seu momento de oração de hoje já foi registrado. Siga com tranquilidade."
                    snapshot.daysLast7Days == 0 -> "Comece com alguns minutos hoje. Sua caminhada não precisa ser perfeita."
                    snapshot.daysLast7Days <= 2 -> "Você esteve presente em ${snapshot.daysLast7Days} dos últimos 7 dias. Retome no seu ritmo."
                    snapshot.daysLast7Days <= 4 -> "Sua frequência está crescendo. Pequenos momentos ajudam a cultivar uma rotina possível."
                    else -> "Você esteve presente em ${snapshot.daysLast7Days} dos últimos 7 dias. Continue perseverando, sem cobrança."
                },
                color = Ink.copy(alpha = .72f), fontSize = 12.sp
            )
            Button(
                onClick = { snapshot = SpiritualProgressStore.recordToday(context, "checkin") },
                enabled = !snapshot.checkedInToday,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (snapshot.checkedInToday) "Dia registrado" else "Registrar meu momento de oração")
            }
        }
    }
}

@Composable
private fun RosaryFeatureCard(onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Wine), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Favorite, contentDescription = null, tint = Gold, modifier = Modifier.size(27.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Terço e Rosário guiados", color = Ivory, fontWeight = FontWeight.SemiBold)
                Text("Escolha entre cinco dezenas ou o Rosário completo.", color = Ivory.copy(alpha = .82f), fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Gold)
        }
    }
}

@Composable
private fun ReminderFeatureCard(onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Wine, modifier = Modifier.size(27.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Lembretes espirituais", color = Wine, fontWeight = FontWeight.SemiBold)
                Text("Configure horários e mensagens para cada momento.", color = Ink.copy(alpha = .72f), fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Wine)
        }
    }
}

@Composable
private fun LectioDivinaCard(context: Context) {
    val prefs = remember(context) { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    var reading by remember(prefs) { mutableStateOf(prefs.getString("lectio_reading", "").orEmpty()) }
    var meditation by remember(prefs) { mutableStateOf(prefs.getString("lectio_meditation", "").orEmpty()) }
    var prayer by remember(prefs) { mutableStateOf(prefs.getString("lectio_prayer", "").orEmpty()) }
    var action by remember(prefs) { mutableStateOf(prefs.getString("lectio_action", "").orEmpty()) }

    val completedSteps = listOf(reading, meditation, prayer, action).count { it.isNotBlank() }
    val lectioProgress = completedSteps / 4f

    Card(colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(20.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("LECTIO DIVINA", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Um encontro diário com a Palavra", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text("Reserve um momento de silêncio e percorra cada etapa no seu ritmo.", color = Ink.copy(alpha = .65f), fontSize = 12.sp)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Seu caminho de hoje", color = Wine, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    Text("$completedSteps de 4 etapas", color = Wine, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                LinearProgressIndicator(
                    progress = { lectioProgress },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Wine,
                    trackColor = Ivory
                )
            }
            LectioField("1. Leitura — o que o texto diz?", reading, {
                reading = it
                prefs.edit().putString("lectio_reading", it).apply()
            })
            LectioField("2. Meditação — o que Deus me fala?", meditation, {
                meditation = it
                prefs.edit().putString("lectio_meditation", it).apply()
            })
            LectioField("3. Oração — o que respondo a Deus?", prayer, {
                prayer = it
                prefs.edit().putString("lectio_prayer", it).apply()
            })
            LectioField("4. Contemplação e propósito", action, {
                action = it
                prefs.edit().putString("lectio_action", it).apply()
            })
            Text(
                if (completedSteps == 4) "As quatro etapas foram preenchidas. Leve seu propósito para a vida cotidiana."
                else "O progresso é atualizado conforme você escreve. Suas anotações continuam salvas neste celular.",
                color = Muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun LectioField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        minLines = 2
    )
}

@Composable
private fun CompactAgendaCard(entry: VirtusEntry) {
    Card(colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Gold, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(entry.title, color = Ink, fontWeight = FontWeight.SemiBold)
                val dateTime = listOf(entry.date, entry.time).filter { it.isNotBlank() }.joinToString(" · ")
                if (dateTime.isNotBlank()) Text(dateTime, color = Ink.copy(alpha = .65f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SectionHeading(text: String) {
    Text(text, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, color = Wine, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Ink.copy(alpha = .72f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun QuickCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Paper),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Wine, modifier = Modifier.size(25.dp))
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold)
            Text("$count registro(s)", color = Ink.copy(alpha = .58f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Ink, fontWeight = FontWeight.SemiBold)
            Text(message, color = Ink.copy(alpha = .65f), fontSize = 13.sp)
        }
    }
}
