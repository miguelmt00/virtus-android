package br.com.projetopessoal.assistente.ui

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import br.com.projetopessoal.assistente.MainActivity
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

private val ReminderWine = Color(0xFF521F32)
private val ReminderGold = Color(0xFFC5A15B)
private val ReminderIvory = Color(0xFFF4EBDD)
private val ReminderInk = Color(0xFF30251F)
private val ReminderPaper = Color(0xFFFFFCF6)
private const val REMINDER_PREFS = "virtus_reminder_settings"
private const val REMINDER_CHANNEL = "virtus_daily_reminders"

private data class ReminderOption(
    val id: String,
    val title: String,
    val description: String,
    val notificationTitle: String,
    val notificationBody: String,
    val defaultTime: String,
    val enabled: Boolean,
    val time: String
)

private fun reminderDefaults(context: Context): List<ReminderOption> {
    val prefs = context.getSharedPreferences(REMINDER_PREFS, Context.MODE_PRIVATE)
    return listOf(
        ReminderOption("liturgy", "Liturgia diária", "Um convite para acompanhar as leituras e o Evangelho do dia.", "A Palavra de hoje espera por você", "Reserve alguns minutos para a Liturgia Diária e escute o que Deus deseja falar ao seu coração.", "07:00", prefs.getBoolean("liturgy_enabled", false), prefs.getString("liturgy_time", "07:00") ?: "07:00"),
        ReminderOption("rosary", "Santo Terço", "Um horário reservado para rezar o Rosário.", "É hora de rezar o Santo Terço", "Coloque suas intenções nas mãos de Nossa Senhora e contemple os mistérios de Cristo.", "12:00", prefs.getBoolean("rosary_enabled", false), prefs.getString("rosary_time", "12:00") ?: "12:00"),
        ReminderOption("reading", "Leitura espiritual", "Lembrete para continuar o livro que você está lendo.", "Continue sua leitura", "Mesmo algumas páginas por dia ajudam a perseverar. Retome o livro de onde você parou.", "20:00", prefs.getBoolean("reading_enabled", false), prefs.getString("reading_time", "20:00") ?: "20:00"),
        ReminderOption("examen", "Revisão do dia", "Um momento breve para agradecer, examinar o dia e fazer seu propósito.", "Encerre o dia com Deus", "Agradeça pelas graças recebidas, reconheça o que precisa melhorar e entregue a Deus o dia que termina.", "21:30", prefs.getBoolean("examen_enabled", false), prefs.getString("examen_time", "21:30") ?: "21:30")
    )
}

private fun nextDelayMillis(time: LocalTime): Long {
    val now = ZonedDateTime.now()
    var next = now.withHour(time.hour).withMinute(time.minute).withSecond(0).withNano(0)
    if (!next.isAfter(now)) next = next.plusDays(1)
    return Duration.between(now, next).toMillis().coerceAtLeast(1_000L)
}

private fun scheduleReminder(context: Context, option: ReminderOption) {
    val request = PeriodicWorkRequestBuilder<VirtusReminderWorker>(24, TimeUnit.HOURS)
        .setInitialDelay(nextDelayMillis(LocalTime.parse(option.time)), TimeUnit.MILLISECONDS)
        .setInputData(workDataOf("reminder_id" to option.id))
        .build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "virtus_reminder_${option.id}",
        ExistingPeriodicWorkPolicy.UPDATE,
        request
    )
}

private fun cancelReminder(context: Context, id: String) {
    WorkManager.getInstance(context).cancelUniqueWork("virtus_reminder_$id")
}

internal class VirtusReminderWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val id = inputData.getString("reminder_id") ?: return Result.failure()
        val definition = when (id) {
            "liturgy" -> "A Palavra de hoje espera por você" to "Reserve alguns minutos para a Liturgia Diária e escute o que Deus deseja falar ao seu coração."
            "rosary" -> "É hora de rezar o Santo Terço" to "Coloque suas intenções nas mãos de Nossa Senhora e contemple os mistérios de Cristo."
            "reading" -> "Continue sua leitura" to "Mesmo algumas páginas por dia ajudam a perseverar. Retome o livro de onde você parou."
            "examen" -> "Encerre o dia com Deus" to "Agradeça pelas graças recebidas, reconheça o que precisa melhorar e entregue a Deus o dia que termina."
            else -> return Result.failure()
        }
        createReminderChannel(applicationContext)
        if (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            val intent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(applicationContext, id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val notification = NotificationCompat.Builder(applicationContext, REMINDER_CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(definition.first)
                .setContentText(definition.second)
                .setStyle(NotificationCompat.BigTextStyle().bigText(definition.second))
                .setContentIntent(pending)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            NotificationManagerCompat.from(applicationContext).notify(id.hashCode(), notification)
        }
        return Result.success()
    }
}

private fun createReminderChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(REMINDER_CHANNEL, "Lembretes do VIRTUS", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Lembretes personalizados de oração, liturgia e leitura."
        }
        manager.createNotificationChannel(channel)
    }
}

@Composable
internal fun ReminderSettingsScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val options = remember(context) { mutableStateListOf<ReminderOption>().apply { addAll(reminderDefaults(context)) } }

    fun persistAndSchedule() {
        val prefs = context.getSharedPreferences(REMINDER_PREFS, Context.MODE_PRIVATE).edit()
        options.forEach { option ->
            val validTime = runCatching { LocalTime.parse(option.time) }.isSuccess
            if (option.enabled && validTime) {
                prefs.putBoolean("${option.id}_enabled", true).putString("${option.id}_time", option.time)
                scheduleReminder(context, option)
            } else {
                prefs.putBoolean("${option.id}_enabled", false).putString("${option.id}_time", option.time)
                cancelReminder(context, option.id)
            }
        }
        prefs.apply()
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) persistAndSchedule()
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = ReminderWine) }
            Column(Modifier.weight(1f)) {
                Text("ROTINA ESPIRITUAL", color = ReminderGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Notificações", color = ReminderInk, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Text("Cada lembrete tem seu próprio horário e uma mensagem ligada à atividade correspondente.", color = ReminderInk.copy(alpha = .72f), fontSize = 13.sp)
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            options.forEachIndexed { index, option ->
                Card(colors = CardDefaults.cardColors(containerColor = ReminderPaper), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = ReminderWine)
                            Text(option.title, color = ReminderInk, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Checkbox(
                                checked = option.enabled,
                                onCheckedChange = { enabled -> options[index] = option.copy(enabled = enabled) }
                            )
                        }
                        Text(option.description, color = ReminderInk.copy(alpha = .68f), fontSize = 11.sp)
                        OutlinedTextField(
                            value = option.time,
                            onValueChange = { value -> options[index] = option.copy(time = value.filter { it.isDigit() || it == ':' }.take(5)) },
                            label = { Text("Horário (HH:MM)") },
                            placeholder = { Text(option.defaultTime) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        Button(
            onClick = {
                val valid = options.all { !it.enabled || runCatching { LocalTime.parse(it.time) }.isSuccess }
                if (valid) {
                    if (options.none { it.enabled }) {
                        persistAndSchedule()
                    } else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        persistAndSchedule()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = options.all { !it.enabled || runCatching { LocalTime.parse(it.time) }.isSuccess }
        ) { Text("Salvar lembretes") }
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.End)) { Text("Voltar") }
    }
}
