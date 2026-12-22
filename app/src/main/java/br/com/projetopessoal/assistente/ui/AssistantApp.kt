package br.com.projetopessoal.assistente.ui

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Switch
import android.Manifest
import android.app.Activity
import android.os.Build
import android.widget.Toast
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Wine = Color(0xFF142238)
private val Gold = Color(0xFFC5A15B)
private val Ivory = Color(0xFFECE5D6)
private val Ink = Color(0xFF202A38)
private val Paper = Color(0xFFF8F4EA)
private const val PREFS_NAME = "virtus_local_data"

private data class RosaryMysterySet(
    val name: String,
    val mysteries: List<String>
)

private val rosaryMysterySets = listOf(
    RosaryMysterySet("Gozosos", listOf(
        "A Anunciação do Anjo a Maria",
        "A Visitação de Maria a Isabel",
        "O Nascimento de Jesus em Belém",
        "A Apresentação de Jesus no Templo",
        "A Perda e o Encontro do Menino Jesus no Templo"
    )),
    RosaryMysterySet("Luminosos", listOf(
        "O Batismo de Jesus no Jordão",
        "As Bodas de Caná",
        "O Anúncio do Reino de Deus",
        "A Transfiguração de Jesus",
        "A Instituição da Eucaristia"
    )),
    RosaryMysterySet("Dolorosos", listOf(
        "A Agonia de Jesus no Horto das Oliveiras",
        "A Flagelação de Jesus",
        "A Coroação de Espinhos",
        "Jesus Carrega a Cruz até o Calvário",
        "A Crucifixão e Morte de Jesus"
    )),
    RosaryMysterySet("Gloriosos", listOf(
        "A Ressurreição de Jesus",
        "A Ascensão de Jesus ao Céu",
        "A Descida do Espírito Santo",
        "A Assunção de Nossa Senhora",
        "A Coroação de Nossa Senhora como Rainha do Céu e da Terra"
    ))
)

private fun suggestedMysterySet(dateTime: java.time.LocalDateTime): RosaryMysterySet {
    val name = when (dateTime.dayOfWeek) {
        java.time.DayOfWeek.MONDAY, java.time.DayOfWeek.SATURDAY -> "Gozosos"
        java.time.DayOfWeek.TUESDAY, java.time.DayOfWeek.FRIDAY -> "Dolorosos"
        java.time.DayOfWeek.WEDNESDAY, java.time.DayOfWeek.SUNDAY -> "Gloriosos"
        java.time.DayOfWeek.THURSDAY -> "Luminosos"
    }
    return rosaryMysterySets.first { it.name == name }
}

private data class VirtusEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val date: String = "",
    val time: String = "",
    val done: Boolean = false,
    val progress: Int = 0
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
                        date = item.optString("date", ""),
                        time = item.optString("time", ""),
                        done = item.optBoolean("done", false),
                        progress = item.optInt("progress", 0).coerceIn(0, 100)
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
                .put("date", entry.date)
                .put("time", entry.time)
                .put("done", entry.done)
                .put("progress", entry.progress)
        )
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString("entries_$key", json.toString()).apply()
}

@Composable
fun AssistantApp() {
    val context = LocalContext.current
    var selected by remember { mutableIntStateOf(0) }
    var showLiturgicalCalendar by remember { mutableStateOf(false) }
    var showRosary by remember { mutableStateOf(false) }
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
            NavigationBar(containerColor = Paper) {
                sections.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = {
                            showLiturgicalCalendar = false
                            showRosary = false
                            selected = index
                        },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp, maxLines = 1) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selected in 1..5 && !showLiturgicalCalendar && !showRosary) {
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
        when {
            showLiturgicalCalendar -> LiturgicalCalendarScreen(
                modifier = Modifier.padding(padding),
                onBack = {
                    showLiturgicalCalendar = false
                    selected = returnSection
                }
            )
            showRosary -> RosaryScreen(
                modifier = Modifier.padding(padding),
                onBack = { showRosary = false }
            )
            selected == 0 -> HomeScreen(
                modifier = Modifier.padding(padding),
                agenda = agenda,
                tasks = tasks,
                readings = readings,
                projects = projects,
                onNavigate = { selected = it },
                onOpenCalendar = { openLiturgicalCalendar() },
                onOpenNotifications = { selected = 6 }
            )
            selected == 6 -> NotificationSettingsScreen(modifier = Modifier.padding(padding), context = context)
            else -> EntrySectionScreen(
                modifier = Modifier.padding(padding),
                section = selected,
                entries = currentList(selected),
                context = context,
                onAdd = { openEditor() },
                onEdit = { openEditor(it) },
                onDelete = { deleteEntry(it) },
                onChange = { changeEntry(it) },
                onOpenCalendar = { openLiturgicalCalendar() },
                onOpenRosary = { showRosary = true }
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
    onOpenNotifications: () -> Unit
) {
    val pendingTasks = tasks.count { !it.done }
    val completedTasks = tasks.count { it.done }
    val upcoming = agenda.sortedWith(compareBy<VirtusEntry>({ it.date.ifBlank { "9999-99-99" } }, { it.time }))
        .take(3)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("VIRTUS · ORDEM E PROPÓSITO", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
                    Spacer(Modifier.height(7.dp))
                    Text("Paz e bem.", color = Ink, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
                    Text("Que este dia seja vivido na presença de Deus.", color = Ink.copy(alpha = .72f), fontSize = 13.sp)
                }
                IconButton(onClick = onOpenNotifications) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notificações", tint = Wine, modifier = Modifier.size(25.dp))
                }
            }
        }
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
                "VIRTUS · versão 0.4.2 · organização pessoal e calendário litúrgico",
                color = Ink.copy(alpha = .45f),
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )
        }
    }
}


@Composable
private fun NotificationSettingsScreen(modifier: Modifier, context: Context) {
    val prefs = remember(context) { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    var gospel by remember { mutableStateOf(prefs.getBoolean("notify_gospel", false)) }
    var prayer by remember { mutableStateOf(prefs.getBoolean("notify_prayer", false)) }
    var saint by remember { mutableStateOf(prefs.getBoolean("notify_saint", false)) }

    fun configure(key: String, enabled: Boolean, title: String, message: String, hour: Int) {
        prefs.edit().putBoolean(key, enabled).apply()
        if (enabled && Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) (context as? Activity)?.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7301)
        val manager = WorkManager.getInstance(context)
        val name = "virtus_reminder_$key"
        if (!enabled) {
            manager.cancelUniqueWork(name)
            return
        }
        val now = java.time.LocalDateTime.now()
        var next = java.time.LocalDate.now().atTime(hour, 0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val delay = java.time.Duration.between(now, next).toMinutes().coerceAtLeast(1)
        val request = PeriodicWorkRequestBuilder<VirtusReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .setInputData(androidx.work.workDataOf("title" to title, "message" to message, "notification_id" to key.hashCode()))
            .build()
        manager.enqueueUniquePeriodicWork(name, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("VIRTUS · VIDA ESPIRITUAL", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
            Text("Lembretes", color = Ink, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
            Text("Pequenos convites para manter o coração voltado a Deus.", color = Ink.copy(alpha = .7f), fontSize = 14.sp)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Wine), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ORA ET LABORA", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("A constância também é uma forma de oração.", color = Ivory, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text("Ative apenas os avisos que ajudam sua rotina. Você pode alterá-los quando quiser.", color = Ivory.copy(alpha = .82f), fontSize = 13.sp)
                }
            }
        }
        item {
            ReminderPreferenceCard("Evangelho do dia", "Uma pausa para acolher a Palavra.", "Horário previsto · 08:00", gospel) {
                gospel = it
                configure("notify_gospel", it, "Evangelho do dia", "Reserve um momento para ler e acolher a Palavra de Deus.", 8)
            }
        }
        item {
            ReminderPreferenceCard("Momento de oração", "Um convite ao silêncio e à presença de Cristo.", "Horário previsto · 12:00", prayer) {
                prayer = it
                configure("notify_prayer", it, "Momento de oração", "Faça uma pausa. Deus também o espera no silêncio.", 12)
            }
        }
        item {
            ReminderPreferenceCard("Santo do dia", "Conheça e peça a intercessão dos santos.", "Horário previsto · 18:00", saint) {
                saint = it
                configure("notify_saint", it, "Santo do dia", "Conheça o santo celebrado hoje e sua caminhada de fé.", 18)
            }
        }
        item {
            if (Build.VERSION.SDK_INT >= 33) {
                Button(
                    onClick = {
                        val activity = context as? Activity
                        if (activity != null) activity.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7301)
                        else Toast.makeText(context, "Permita as notificações nas configurações do Android.", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Permitir notificações no aparelho") }
            }
            Text("Os lembretes são programados neste aparelho. Autorize as notificações quando o Android solicitar. O sistema pode variar alguns minutos o horário de entrega para economizar bateria.", color = Ink.copy(alpha = .58f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun ReminderPreferenceCard(
    title: String,
    description: String,
    time: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Ink, fontWeight = FontWeight.SemiBold)
                Text(description, color = Ink.copy(alpha = .7f), fontSize = 12.sp)
                Text(time, color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}


@Composable
private fun RosaryEntryCard(onClick: () -> Unit) {
    val now = rememberRosaryClock()
    val todaySet = suggestedMysterySet(now)
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Wine),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("SANTO TERÇO · SANTO ROSÁRIO", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            Text("Reze os mistérios de hoje", color = Ivory, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Text("Hoje: ${todaySet.name}", color = Ivory, fontSize = 15.sp)
            Text("O VIRTUS identifica automaticamente o dia e o horário do seu dispositivo.", color = Ivory.copy(alpha = .78f), fontSize = 12.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text("ABRIR ORAÇÃO  ›", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun rememberRosaryClock(): java.time.LocalDateTime {
    var now by remember { mutableStateOf(java.time.LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = java.time.LocalDateTime.now()
            delay(60_000)
        }
    }
    return now
}

@Composable
private fun RosaryScreen(modifier: Modifier, onBack: () -> Unit) {
    val now = rememberRosaryClock()
    val todaySet = suggestedMysterySet(now)
    var manualMystery by remember { mutableStateOf<String?>(null) }
    var prayerStarted by remember { mutableStateOf(false) }
    val activeSet = rosaryMysterySets.first { it.name == (manualMystery ?: todaySet.name) }
    val greeting = when (now.hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        else -> "Boa noite"
    }
    val dateLabel = now.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", java.util.Locale("pt", "BR")))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale("pt", "BR")) else it.toString() }
    val timeLabel = now.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) { Text("‹  Voltar para Fé e oração", color = Wine) }
            Text("VIRTUS · VIDA ESPIRITUAL", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Santo Terço", color = Ink, fontSize = 29.sp, fontWeight = FontWeight.SemiBold)
            Text("Santo Rosário", color = Wine, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Wine), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(greeting, color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(dateLabel, color = Ivory, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text(timeLabel, color = Ivory, fontSize = 27.sp, fontWeight = FontWeight.Light)
                    Text(if (manualMystery == null) "Mistérios indicados para hoje" else "Você escolheu outro conjunto de mistérios", color = Ivory.copy(alpha = .78f), fontSize = 12.sp)
                    Text(todaySet.name, color = Gold, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item {
            SectionHeading("Escolha os mistérios")
            Text("O VIRTUS sugere os mistérios conforme o dia da semana. Você também pode escolher outro conjunto.", color = Ink.copy(alpha = .68f), fontSize = 12.sp)
        }
        items(rosaryMysterySets) { set ->
            val selectedSet = set.name == activeSet.name
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    manualMystery = if (set.name == todaySet.name) null else set.name
                    prayerStarted = false
                },
                colors = CardDefaults.cardColors(containerColor = if (selectedSet) Wine else Paper),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Mistérios ${set.name}", color = if (selectedSet) Ivory else Ink, fontWeight = FontWeight.SemiBold)
                        Text(
                            when (set.name) {
                                "Gozosos" -> "Segunda-feira e sábado"
                                "Dolorosos" -> "Terça-feira e sexta-feira"
                                "Gloriosos" -> "Quarta-feira e domingo"
                                else -> "Quinta-feira"
                            },
                            color = if (selectedSet) Ivory.copy(alpha = .75f) else Ink.copy(alpha = .62f),
                            fontSize = 11.sp
                        )
                    }
                    if (selectedSet) Text("SELECIONADO", color = Gold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            if (manualMystery != null) {
                TextButton(onClick = { manualMystery = null; prayerStarted = false }) {
                    Text("Usar os mistérios de hoje", color = Wine)
                }
            }
            SectionHeading("Os cinco mistérios ${activeSet.name}")
            activeSet.mysteries.forEachIndexed { index, mystery ->
                Card(colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.Top) {
                        Text("${index + 1}.", color = Gold, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(9.dp))
                        Text(mystery, color = Ink, fontSize = 13.sp)
                    }
                }
            }
            Button(onClick = { prayerStarted = !prayerStarted }, modifier = Modifier.fillMaxWidth()) {
                Text(if (prayerStarted) "Ocultar roteiro de oração" else "Iniciar roteiro do Terço")
            }
        }
        if (prayerStarted) {
            item {
                SectionHeading("Roteiro de oração")
                Text("Estrutura de recitação do Santo Terço. Os textos integrais das orações e meditações serão adicionados conforme o material de referência que estamos reunindo.", color = Ink.copy(alpha = .68f), fontSize = 12.sp)
            }
            item { RosaryStepCard("Orações iniciais", "Sinal da Cruz · Creio · Pai-Nosso · três Ave-Marias · Glória ao Pai") }
            items(activeSet.mysteries) { mystery ->
                RosaryStepCard("Contemplação", mystery + " — Pai-Nosso, dez Ave-Marias e Glória ao Pai.")
            }
            item { RosaryStepCard("Encerramento", "Salve-Rainha · Sinal da Cruz") }
        }
        item {
            Text("Referências de organização: Canção Nova — Formação; Vatican News — Orações. Os textos integrais serão vinculados às fontes correspondentes.", color = Ink.copy(alpha = .52f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun RosaryStepCard(title: String, detail: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Wine, fontWeight = FontWeight.SemiBold)
            Text(detail, color = Ink.copy(alpha = .72f), fontSize = 12.sp)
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
    onOpenRosary: () -> Unit
) {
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
        if (section == 5) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCalendar),
                    colors = CardDefaults.cardColors(containerColor = Wine),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Gold, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Calendário litúrgico", color = Ivory, fontWeight = FontWeight.SemiBold)
                            Text("Conheça os santos, festas e solenidades de cada dia.", color = Ivory.copy(alpha = .82f), fontSize = 11.sp)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = "Abrir calendário", tint = Gold)
                    }
                }
            }
            item { RosaryEntryCard(onClick = onOpenRosary) }
            item { LectioDivinaCard(context) }
            item { SectionHeading("Intenções de oração") }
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
        if (entries.isEmpty()) {
            item {
                EmptyState(
                    when (section) {
                        1 -> "Sua agenda está vazia"
                        2 -> "Nenhuma tarefa por enquanto"
                        3 -> "Sua lista de leituras está vazia"
                        4 -> "Você ainda não cadastrou projetos"
                        else -> "Nenhuma intenção cadastrada"
                    },
                    "Toque no botão acima para adicionar seu primeiro registro."
                )
            }
        } else {
            items(entries, key = { it.id }) { entry ->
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
            if (section == 2 || section == 4) {
                Checkbox(
                    checked = entry.done,
                    onCheckedChange = { onChange(entry.copy(done = it)) }
                )
            } else {
                Icon(
                    imageVector = when (section) {
                        1 -> Icons.Default.CalendarMonth
                        3 -> Icons.Default.MenuBook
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
                } else if (section == 2 && entry.date.isNotBlank()) {
                    Text("Prazo: ${entry.date}", color = Wine, fontSize = 12.sp)
                } else if (section == 3 && entry.date.isNotBlank()) {
                    Text("Meta: ${entry.date}", color = Wine, fontSize = 12.sp)
                } else if (section == 4) {
                    Text(if (entry.done) "Concluído" else "Em andamento", color = Wine, fontSize = 12.sp)
                }
                if (entry.description.isNotBlank()) {
                    Text(entry.description, color = Ink.copy(alpha = .68f), fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
                if (section == 3) {
                    Spacer(Modifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = entry.progress / 100f,
                        modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                        color = Wine,
                        trackColor = Ivory
                    )
                    Text("${entry.progress}% concluído", color = Ink.copy(alpha = .65f), fontSize = 11.sp)
                }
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
    var date by remember(initial?.id) { mutableStateOf(initial?.date.orEmpty()) }
    var time by remember(initial?.id) { mutableStateOf(initial?.time.orEmpty()) }
    var progress by remember(initial?.id) { mutableIntStateOf(initial?.progress ?: 0) }

    val titleLabel = when (section) {
        1 -> "Nome do compromisso"
        2 -> "Nome da tarefa"
        3 -> "Livro ou material"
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
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (section == 1) {
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Horário (HH:MM)") },
                        placeholder = { Text("14:30") },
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
                if (section == 3) {
                    Text("Progresso da leitura: $progress%", color = Wine, fontWeight = FontWeight.Medium)
                    Slider(
                        value = progress.toFloat(),
                        onValueChange = { progress = it.toInt().coerceIn(0, 100) },
                        valueRange = 0f..100f
                    )
                }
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
                            date = date.trim(),
                            time = time.trim(),
                            done = initial?.done ?: false,
                            progress = progress
                        )
                    )
                },
                enabled = title.isNotBlank()
            ) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun LectioDivinaCard(context: Context) {
    val prefs = remember(context) { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    var reading by remember(prefs) { mutableStateOf(prefs.getString("lectio_reading", "").orEmpty()) }
    var meditation by remember(prefs) { mutableStateOf(prefs.getString("lectio_meditation", "").orEmpty()) }
    var prayer by remember(prefs) { mutableStateOf(prefs.getString("lectio_prayer", "").orEmpty()) }
    var action by remember(prefs) { mutableStateOf(prefs.getString("lectio_action", "").orEmpty()) }

    Card(colors = CardDefaults.cardColors(containerColor = Paper), shape = RoundedCornerShape(20.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("LECTIO DIVINA", color = Gold, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Um encontro diário com a Palavra", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text("Suas anotações são salvas automaticamente neste celular.", color = Ink.copy(alpha = .65f), fontSize = 12.sp)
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
