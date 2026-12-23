package br.com.projetopessoal.assistente.ui

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionCallback
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionRunCallback
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionParameters
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.unit.dp
import androidx.glance.material3.Button
import androidx.glance.material3.GlanceTheme
import androidx.glance.material3.Text
import androidx.glance.color.ColorProvider
import androidx.glance.appwidget.updateAll
import br.com.projetopessoal.assistente.MainActivity
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class VirtusHomeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val progress = SpiritualProgressStore.snapshot(context)
            val hour = LocalTime.now().hour
            val greeting = when {
                hour < 12 -> "Bom dia"
                hour < 18 -> "Boa tarde"
                else -> "Boa noite"
            }
            val date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("pt", "BR"))
            ).replaceFirstChar { it.uppercase(Locale("pt", "BR")) }

            GlanceTheme {
                Column(
                    modifier = GlanceModifier.fillMaxSize()
                        .background(ColorProvider(0xFF521F32))
                        .padding(16.dp),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Text(greeting.uppercase(Locale("pt", "BR")), style = TextStyle(color = ColorProvider(0xFFC5A15B)))
                    Text("Um dia com propósito.", style = TextStyle(color = ColorProvider(0xFFF4EBDD)))
                    Text(date, style = TextStyle(color = ColorProvider(0xFFE8DCCB)))
                    Spacer(GlanceModifier.padding(4.dp))
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Vertical.CenterVertically
                    ) {
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            Text(
                                if (progress.currentStreak == 0) "Sua caminhada começa hoje"
                                else "${progress.currentStreak} ${if (progress.currentStreak == 1) "dia" else "dias"} de constância",
                                style = TextStyle(color = ColorProvider(0xFFF4EBDD))
                            )
                            Text(
                                "Nesta semana: ${progress.daysThisWeek}/7 dias",
                                style = TextStyle(color = ColorProvider(0xFFE8DCCB))
                            )
                        }
                        Button(
                            text = "Abrir",
                            onClick = actionStartActivity<MainActivity>()
                        )
                    }
                    Button(
                        text = if (progress.checkedInToday) "Momento de hoje registrado" else "Registrar oração",
                        onClick = actionRunCallback<RegisterPrayerFromWidget>(),
                        enabled = !progress.checkedInToday
                    )
                }
            }
        }
    }
}

class VirtusHomeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VirtusHomeWidget()
}

class RegisterPrayerFromWidget : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        SpiritualProgressStore.recordToday(context, "widget_checkin")
        VirtusHomeWidget().updateAll(context)
    }
}
