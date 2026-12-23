package br.com.projetopessoal.assistente.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.Base64
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.defaultWeight
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.unit.dp
import androidx.glance.unit.sp
import br.com.projetopessoal.assistente.MainActivity
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MASCOT_BASE64 = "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"

private fun buildMascot(): Bitmap? = runCatching {
    val bytes = Base64.decode(MASCOT_BASE64, Base64.DEFAULT)
    val sheet = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    // Recorta uma pose individual da prancha (segunda pose da primeira fileira).
    val cellW = sheet.width / 5
    val cellH = sheet.height / 3
    val left = cellW
    val top = 0
    val crop = Bitmap.createBitmap(sheet, left, top, cellW, cellH).copy(Bitmap.Config.ARGB_8888, true)
    // Remove o fundo preto da prancha para o personagem se integrar ao widget.
    for (y in 0 until crop.height) for (x in 0 until crop.width) {
        val pixel = crop.getPixel(x, y)
        val red = android.graphics.Color.red(pixel)
        val green = android.graphics.Color.green(pixel)
        val blue = android.graphics.Color.blue(pixel)
        if (red < 22 && green < 22 && blue < 22) crop.setPixel(x, y, android.graphics.Color.TRANSPARENT)
    }
    Bitmap.createScaledBitmap(crop, 180, 240, true)
}.getOrNull()

private fun buildProgressRing(percent: Int): Bitmap {
    val size = 220
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 17f; strokeCap = Paint.Cap.ROUND }
    val bounds = RectF(20f, 20f, 200f, 200f)
    paint.color = android.graphics.Color.rgb(91, 66, 69)
    canvas.drawArc(bounds, -90f, 360f, false, paint)
    paint.color = android.graphics.Color.rgb(194, 160, 116)
    canvas.drawArc(bounds, -90f, 360f * percent.coerceIn(0, 100) / 100f, false, paint)
    return bitmap
}

class VirtusHomeWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val progress = SpiritualProgressStore.snapshot(context)
        val mascotBitmap = buildMascot()
        val ring = buildProgressRing((progress.daysThisWeek * 100 / 7))
        val mascotProvider = mascotBitmap?.let { ImageProvider(it) }
        val ringProvider = ImageProvider(ring)
        provideContent {
            val hour = LocalTime.now().hour
            val greeting = when {
                hour < 12 -> "Bom dia"
                hour < 18 -> "Boa tarde"
                else -> "Boa noite"
            }
            val date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEE, d 'de' MMM", Locale("pt", "BR"))
            ).replaceFirstChar { it.uppercase(Locale("pt", "BR")) }
            Column(
                modifier = GlanceModifier.fillMaxSize()
                    .background(ColorProvider(Color(0xFF511F31)))
                    .padding(12.dp),
                verticalAlignment = Alignment.Vertical.CenterVertically
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    if (mascotProvider != null) {
                        Image(
                            provider = mascotProvider,
                            contentDescription = "Cavaleiro templário VIRTUS",
                            modifier = GlanceModifier.size(88.dp)
                        )
                    }
                    Column(modifier = GlanceModifier.defaultWeight().padding(start = 7.dp)) {
                        Text(greeting.uppercase(Locale("pt", "BR")), style = TextStyle(color = ColorProvider(Color(0xFFC2A074)), fontSize = 10.sp))
                        Text("Sua caminhada de fé", style = TextStyle(color = ColorProvider(Color(0xFFF4EBDC)), fontSize = 15.sp))
                        Text(date, style = TextStyle(color = ColorProvider(Color(0xFFE8DCCB)), fontSize = 10.sp))
                        Spacer(GlanceModifier.height(5.dp))
                        Text(
                            if (progress.currentStreak == 0) "Comece hoje, no seu ritmo"
                            else "${progress.currentStreak} dias de constância",
                            style = TextStyle(color = ColorProvider(Color(0xFFF4EBDC)), fontSize = 13.sp)
                        )
                    }
                    Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                        Image(provider = ringProvider, contentDescription = "Progresso semanal", modifier = GlanceModifier.size(58.dp))
                        Text("${progress.daysThisWeek}/7", style = TextStyle(color = ColorProvider(Color(0xFFF4EBDC)), fontSize = 12.sp))
                    }
                }
                Spacer(GlanceModifier.height(5.dp))
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                    horizontalAlignment = Alignment.Horizontal.Start
                ) {
                    Text(
                        "SEMANA",
                        style = TextStyle(color = ColorProvider(Color(0xFFC2A074)), fontSize = 9.sp)
                    )
                    Spacer(GlanceModifier.defaultWeight())
                    Text(
                        (if (progress.checkedInToday) "Hoje concluído" else "Seu próximo momento começa hoje"),
                        style = TextStyle(color = ColorProvider(Color(0xFFF4EBDC)), fontSize = 9.sp)
                    )
                }
                Row(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.Horizontal.Start) {
                    val labels = listOf("S", "T", "Q", "Q", "S", "S", "D")
                    labels.forEachIndexed { index, label ->
                        val active = progress.weekActivity.getOrElse(index) { false }
                        Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                            Text(if (active) "●" else "○", style = TextStyle(color = ColorProvider(if (active) Color(0xFFC2A074) else Color(0xFFE8DCCB)), fontSize = 11.sp))
                            Text(label, style = TextStyle(color = ColorProvider(Color(0xFFE8DCCB)), fontSize = 8.sp))
                        }
                    }
                }
                Spacer(GlanceModifier.height(7.dp))
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically,
                    horizontalAlignment = Alignment.Horizontal.Start
                ) {
                    Text("＋ ORAÇÃO", modifier = GlanceModifier.background(ColorProvider(Color(0xFFC2A074))).padding(horizontal = 8.dp, vertical = 6.dp).clickable(actionRunCallback<RegisterPrayerFromWidget>()), style = TextStyle(color = ColorProvider(Color(0xFF511F31)), fontSize = 10.sp))
                    Text("LEITURA", modifier = GlanceModifier.background(ColorProvider(Color(0xFFF4EBDC))).padding(horizontal = 8.dp, vertical = 6.dp).clickable(actionRunCallback<OpenLectioFromWidget>()), style = TextStyle(color = ColorProvider(Color(0xFF511F31)), fontSize = 10.sp))
                    Text("TERÇO", modifier = GlanceModifier.background(ColorProvider(Color(0xFFF4EBDC))).padding(horizontal = 8.dp, vertical = 6.dp).clickable(actionRunCallback<OpenRosaryFromWidget>()), style = TextStyle(color = ColorProvider(Color(0xFF511F31)), fontSize = 10.sp))
                }
            }
        }
    }
}

class VirtusHomeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VirtusHomeWidget()
}

class RegisterPrayerFromWidget : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        SpiritualProgressStore.recordToday(context, "widget_checkin")
        VirtusHomeWidget().updateAll(context)
    }
}

class OpenLectioFromWidget : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

class OpenRosaryFromWidget : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        context.startActivity(
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra("virtus_open_rosary", true)
        )
    }
}
