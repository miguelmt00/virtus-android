package br.com.projetopessoal.assistente.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import br.com.projetopessoal.assistente.MainActivity
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

internal const val REMINDER_PREFS = "virtus_reminder_settings"
private const val CHANNEL = "virtus_daily_reminders"
private const val ACTION_REMINDER = "br.com.virtus.app.ACTION_REMINDER"
private const val ACTION_COMPLETE = "br.com.virtus.app.ACTION_REMINDER_COMPLETE"
private const val ACTION_SNOOZE = "br.com.virtus.app.ACTION_REMINDER_SNOOZE"
private val Wine = Color(0xFF521F32)
private val Gold = Color(0xFFC5A15B)
private val Ivory = Color(0xFFF4EBDD)
private val Ink = Color(0xFF30251F)
private val Paper = Color(0xFFFFFCF6)

private data class ReminderOption(val id:String,val title:String,val description:String,val defaultTime:String,val enabled:Boolean,val time:String)
private fun reminderDefaults(context:Context):List<ReminderOption> {
 val p=context.getSharedPreferences(REMINDER_PREFS,Context.MODE_PRIVATE)
 return listOf(
  ReminderOption("liturgy","Liturgia diária","Acompanhe as leituras e o Evangelho do dia.","07:00",p.getBoolean("liturgy_enabled",false),p.getString("liturgy_time","07:00")?:"07:00"),
  ReminderOption("rosary","Santo Terço","Reserve um horário para rezar o Terço ou o Rosário.","12:00",p.getBoolean("rosary_enabled",false),p.getString("rosary_time","12:00")?:"12:00"),
  ReminderOption("reading","Leitura espiritual","Continue o livro que você está lendo.","20:00",p.getBoolean("reading_enabled",false),p.getString("reading_time","20:00")?:"20:00"),
  ReminderOption("examen","Revisão do dia","Agradeça, examine o dia e faça seu propósito.","21:30",p.getBoolean("examen_enabled",false),p.getString("examen_time","21:30")?:"21:30")
 )
}
private fun definition(id:String):Pair<String,String>?=when(id){
 "liturgy"->"A Palavra de hoje espera por você" to "Reserve alguns minutos para a Liturgia Diária e escute o que Deus deseja falar ao seu coração."
 "rosary"->"É hora de rezar" to "Coloque suas intenções nas mãos de Nossa Senhora e contemple os mistérios de Cristo."
 "reading"->"Continue sua leitura" to "Mesmo algumas páginas por dia ajudam a perseverar. Retome o livro de onde você parou."
 "examen"->"Encerre o dia com Deus" to "Agradeça pelas graças recebidas e entregue a Deus o dia que termina."
 "test"->"Notificações do VIRTUS ativadas" to "Este é um teste. Confira a central de notificações do aparelho."
 else->null
}
private fun alarmPendingIntent(context:Context,id:String):PendingIntent {
 val i=Intent(context,VirtusReminderReceiver::class.java).apply{action=ACTION_REMINDER;data=Uri.parse("virtus://reminder/$id");putExtra("reminder_id",id)}
 return PendingIntent.getBroadcast(context,id.hashCode(),i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
}
private fun nextAlarm(time:LocalTime):Long {
 val zone=ZoneId.systemDefault();val now=ZonedDateTime.now(zone)
 var next=LocalDate.now(zone).atTime(time).atZone(zone)
 if(!next.isAfter(now)) next=next.plusDays(1)
 return next.toInstant().toEpochMilli()
}
@SuppressLint("ScheduleExactAlarm")
internal fun scheduleVirtusReminder(context:Context,id:String,time:String) {
 val parsed=runCatching{LocalTime.parse(time)}.getOrNull()?:return
 val manager=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
 val pi=alarmPendingIntent(context,id);manager.cancel(pi);val at=nextAlarm(parsed)
 if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.S && manager.canScheduleExactAlarms()) manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi)
 else manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi)
}
internal fun cancelVirtusReminder(context:Context,id:String) {
 (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(alarmPendingIntent(context,id))
}
internal fun rescheduleEnabledVirtusReminders(context:Context) {
 val p=context.getSharedPreferences(REMINDER_PREFS,Context.MODE_PRIVATE)
 listOf("liturgy","rosary","reading","examen").forEach{id->if(p.getBoolean("${id}_enabled",false))p.getString("${id}_time",null)?.let{t->scheduleVirtusReminder(context,id,t)}}
}
private fun ensureChannel(context:Context) {
 if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.O){
  val m=context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
  m.createNotificationChannel(NotificationChannel(CHANNEL,"Lembretes do VIRTUS",NotificationManager.IMPORTANCE_DEFAULT).apply{description="Lembretes personalizados de oração, liturgia e leitura."})
 }
}
private fun reminderActionPendingIntent(context: Context, id: String, action: String, requestOffset: Int): PendingIntent {
 val intent = Intent(context, VirtusReminderReceiver::class.java).apply {
  this.action = action
  data = Uri.parse("virtus://reminder-action/$action/$id")
  putExtra("reminder_id", id)
 }
 return PendingIntent.getBroadcast(context, id.hashCode() + requestOffset, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
}
internal fun showVirtusReminderNotification(context:Context,id:String): Boolean {
 val base=definition(id)?:return false
 ensureChannel(context)
 val progress = SpiritualProgressStore.snapshot(context)
 val contextual = when {
  progress.checkedInToday -> " Seu momento de oração de hoje já foi registrado. Siga com tranquilidade."
  progress.currentStreak > 0 -> " Você vem cultivando sua constância há ${progress.currentStreak} dias. Continue no seu ritmo."
  else -> " Um pequeno momento, vivido com atenção, já pode fazer diferença."
 }
 val d = base.first to (base.second + contextual)
 if(Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return false
 if(!NotificationManagerCompat.from(context).areNotificationsEnabled())return false
 if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.O) {
  val channel=(context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).getNotificationChannel(CHANNEL)
  if(channel?.importance==NotificationManager.IMPORTANCE_NONE)return false
 }
 val open=Intent(context,MainActivity::class.java).apply{flags=Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP}
 val pi=PendingIntent.getActivity(context,id.hashCode()+100,open,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
 val builder=NotificationCompat.Builder(context,CHANNEL)
  .setSmallIcon(android.R.drawable.ic_dialog_info)
  .setContentTitle(d.first)
  .setContentText(d.second)
  .setStyle(NotificationCompat.BigTextStyle().bigText(d.second))
  .setContentIntent(pi)
 if(id!="test") {
  val complete = reminderActionPendingIntent(context, id, ACTION_COMPLETE, 200)
  val snooze = reminderActionPendingIntent(context, id, ACTION_SNOOZE, 300)
  builder.addAction(android.R.drawable.ic_menu_my_calendar, "Registrar", complete)
   .addAction(android.R.drawable.ic_lock_idle_alarm, "Adiar 10 min", snooze)
 }
 val notification=builder.setAutoCancel(true)
  .setPriority(NotificationCompat.PRIORITY_DEFAULT)
  .build()
 return runCatching {
  NotificationManagerCompat.from(context).notify(id.hashCode(),notification)
  true
 }.getOrDefault(false)
}

internal class VirtusReminderReceiver:BroadcastReceiver(){
 override fun onReceive(context:Context,intent:Intent?){
  when(intent?.action){
   ACTION_REMINDER->{val id=intent.getStringExtra("reminder_id")?:return;val p=context.getSharedPreferences(REMINDER_PREFS,Context.MODE_PRIVATE);if(p.getBoolean("${id}_enabled",false)){showVirtusReminderNotification(context,id);p.getString("${id}_time",null)?.let{scheduleVirtusReminder(context,id,it)}}}
   ACTION_COMPLETE->{val id=intent.getStringExtra("reminder_id")?:return;SpiritualProgressStore.recordToday(context,id);NotificationManagerCompat.from(context).cancel(id.hashCode())}
   ACTION_SNOOZE->{val id=intent.getStringExtra("reminder_id")?:return;val manager=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager;manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,System.currentTimeMillis()+10*60*1000L,alarmPendingIntent(context,id))}
   Intent.ACTION_BOOT_COMPLETED,Intent.ACTION_TIME_CHANGED,Intent.ACTION_TIMEZONE_CHANGED,Intent.ACTION_MY_PACKAGE_REPLACED,"android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"->rescheduleEnabledVirtusReminders(context)
  }
 }
}

@Composable
internal fun ReminderSettingsScreen(modifier:Modifier=Modifier,onBack:()->Unit){
 val context= LocalContext.current
 val options=remember(context){mutableStateListOf<ReminderOption>().apply{addAll(reminderDefaults(context))}}
 var message by remember{mutableStateOf("")}
 fun save(){
  val edit=context.getSharedPreferences(REMINDER_PREFS,Context.MODE_PRIVATE).edit()
  options.forEach{o->edit.putBoolean("${o.id}_enabled",o.enabled).putString("${o.id}_time",o.time)}
  if(!edit.commit()){
   message="Não foi possível salvar as preferências. Tente novamente."
   return
  }
  options.forEach{o->if(o.enabled)scheduleVirtusReminder(context,o.id,o.time)else cancelVirtusReminder(context,o.id)}
  val exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
   (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
  message = if(exactAllowed) "Lembretes salvos e programados nos horários escolhidos."
   else "Lembretes salvos. Para maior pontualidade, permita alarmes exatos nas configurações do Android."
 }
 val savePermission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->
  if(granted)save() else message="Sem permissão de notificações, o Android não poderá exibir os lembretes."
 }
 val testPermission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){granted->
  message = if(granted && showVirtusReminderNotification(context,"test")) "Notificação de teste exibida. Confira a central de notificações."
   else "A notificação não foi exibida. Verifique a permissão e as configurações de notificações do VIRTUS."
 }
 Column(modifier.fillMaxSize().padding(horizontal=20.dp,vertical=18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick=onBack){Icon(Icons.Default.ArrowBack,contentDescription="Voltar",tint=Wine)};Column(Modifier.weight(1f)){Text("ROTINA ESPIRITUAL",color=Gold,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp);Text("Notificações",color=Ink,fontSize=25.sp,fontWeight=FontWeight.SemiBold)}}
  Text("Cada lembrete é programado pelo relógio do celular e recalculado após disparar, reiniciar o aparelho ou mudar o fuso.",color=Ink.copy(alpha=.72f),fontSize=13.sp)
  Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(10.dp)){
   options.forEachIndexed{index,o->Card(colors=CardDefaults.cardColors(containerColor=Paper),shape=RoundedCornerShape(18.dp)){Column(Modifier.fillMaxWidth().padding(13.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
    Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.NotificationsActive,contentDescription=null,tint=Wine);Text(o.title,color=Ink,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f));Checkbox(checked=o.enabled,onCheckedChange={options[index]=o.copy(enabled=it)})}
    Text(o.description,color=Ink.copy(alpha=.68f),fontSize=11.sp)
    OutlinedTextField(value=o.time,onValueChange={v->options[index]=o.copy(time=v.filter{it.isDigit()||it==':'}.take(5))},label={Text("Horário (HH:MM)")},placeholder={Text(o.defaultTime)},singleLine=true,modifier=Modifier.fillMaxWidth())
   }}}
  }
  if(message.isNotBlank())Text(message,color=Wine,fontSize=12.sp)
  Text("Para maior pontualidade, permita alarmes exatos. Sem essa autorização, o Android pode atrasar lembretes durante a economia de bateria.",color=Ink.copy(alpha=.62f),fontSize=11.sp)
  TextButton(onClick={if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.S){val i=Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply{data=Uri.parse("package:${context.packageName}")};runCatching{context.startActivity(i)}.onFailure{message="Não foi possível abrir as configurações de alarmes."}}else message="Este Android não exige essa autorização."},modifier=Modifier.align(Alignment.Start)){Text("Permitir horários mais precisos")}
  Button(onClick={val valid=options.all{!it.enabled||runCatching{LocalTime.parse(it.time)}.isSuccess};if(valid){if(options.any{it.enabled}&&Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)savePermission.launch(Manifest.permission.POST_NOTIFICATIONS)else save()}},modifier=Modifier.fillMaxWidth(),enabled=options.all{!it.enabled||runCatching{LocalTime.parse(it.time)}.isSuccess}){Text("Salvar lembretes")}
  TextButton(onClick={
   if(Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)testPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
   else message=if(showVirtusReminderNotification(context,"test")) "Notificação de teste exibida. Confira a central de notificações."
   else "A notificação não foi exibida. Verifique a permissão e as configurações de notificações do VIRTUS."
  },modifier=Modifier.align(Alignment.End)){Text("Testar notificação")}
 }
}
