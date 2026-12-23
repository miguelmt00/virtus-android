package br.com.projetopessoal.assistente.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDateTime
import kotlinx.coroutines.delay

private val RosaryWine=Color(0xFF521F32)
private val RosaryGold=Color(0xFFC5A15B)
private val RosaryIvory=Color(0xFFF4EBDD)
private val RosaryInk=Color(0xFF30251F)
private val RosaryPaper=Color(0xFFFFFCF6)

private data class RosaryStep(val title:String,val subtitle:String,val section:String)

private fun suggestedMysteries(day:DayOfWeek):String=when(day){
 DayOfWeek.MONDAY,DayOfWeek.SATURDAY->"Gozosos"
 DayOfWeek.TUESDAY,DayOfWeek.FRIDAY->"Dolorosos"
 DayOfWeek.WEDNESDAY,DayOfWeek.SUNDAY->"Gloriosos"
 DayOfWeek.THURSDAY->"Luminosos"
}
private fun mysteryMeditations(set:String):List<String> = when(set){
 "Gozosos"->listOf("A Anunciação do Anjo a Maria","A Visitação de Maria a Isabel","O Nascimento de Jesus em Belém","A Apresentação do Menino Jesus no Templo","A Perda e o Encontro do Menino Jesus no Templo")
 "Luminosos"->listOf("O Batismo de Jesus no Jordão","A autorrevelação de Jesus nas Bodas de Caná","O Anúncio do Reino de Deus e o convite à conversão","A Transfiguração de Jesus","A Instituição da Eucaristia")
 "Dolorosos"->listOf("A Agonia de Jesus no Horto das Oliveiras","A Flagelação de Jesus","A Coroação de Espinhos","Jesus carrega a Cruz até o Calvário","A Crucifixão e Morte de Jesus")
 else->listOf("A Ressurreição de Jesus","A Ascensão de Jesus ao Céu","A Descida do Espírito Santo","A Assunção de Maria ao Céu","A Coroação de Maria como Rainha do Céu e da Terra")
}
private fun buildPrayerSteps(mode:String,set:String):List<RosaryStep> = buildList{
 add(RosaryStep("Sinal da Cruz","Inicie a oração colocando-se na presença da Santíssima Trindade.","Orações iniciais"))
 add(RosaryStep("Creio","Professe a fé da Igreja.","Orações iniciais"))
 add(RosaryStep("Pai-Nosso","Reze a oração ensinada por Jesus.","Orações iniciais"))
 add(RosaryStep("Três Ave-Marias","Reze pelas virtudes da fé, esperança e caridade.","Orações iniciais"))
 add(RosaryStep("Glória ao Pai","Dê glória à Santíssima Trindade.","Orações iniciais"))
 val groups=if(mode=="Rosário")listOf("Gozosos","Luminosos","Dolorosos","Gloriosos")else listOf(set)
 var decadeNumber=0
 groups.forEach{group->
  mysteryMeditations(group).forEach{mystery->
   decadeNumber++
   val groupLabel=if(mode=="Rosário")"$group · Dezena $decadeNumber" else "Dezena $decadeNumber"
   add(RosaryStep("Mistério $decadeNumber — $mystery","Contemple este mistério da vida de Cristo com Maria.",groupLabel))
   add(RosaryStep("Pai-Nosso","Apresente a intenção desta dezena.",groupLabel))
   add(RosaryStep("Dez Ave-Marias","Reze dez Ave-Marias enquanto contempla o mistério.",groupLabel))
   add(RosaryStep("Glória ao Pai","Conclua a dezena dando glória a Deus.",groupLabel))
   add(RosaryStep("Oração de Fátima (opcional)","Pode ser rezada ao final de cada dezena.",groupLabel))
  }
 }
 add(RosaryStep("Salve-Rainha","Encerre confiando sua oração à intercessão de Nossa Senhora.","Encerramento"))
 add(RosaryStep("Sinal da Cruz","Finalize a oração.","Encerramento"))
}

@Composable
internal fun RosaryGuideScreen(modifier:Modifier=Modifier,onBack:()->Unit,onPrayerCompleted:(String)->Unit){
 var dateTime by remember{mutableStateOf(LocalDateTime.now())}
 var manual by remember{mutableStateOf(false)}
 val suggested=suggestedMysteries(dateTime.dayOfWeek)
 var mysterySet by remember{mutableStateOf(suggestedMysteries(LocalDateTime.now().dayOfWeek))}
 var mode by remember{mutableStateOf("Terço")}
 var stepIndex by remember{mutableIntStateOf(0)}
 var completed by remember{mutableStateOf(false)}
 LaunchedEffect(Unit){while(true){delay(60_000L);dateTime=LocalDateTime.now()}}
 LaunchedEffect(suggested,manual){if(!manual)mysterySet=suggested}
 val greeting=when(dateTime.hour){in 5..11->"Bom dia";in 12..17->"Boa tarde";else->"Boa noite"}
 val steps=remember(mode,mysterySet){buildPrayerSteps(mode,mysterySet)}
 val safeIndex=stepIndex.coerceIn(0,steps.lastIndex)
 val current=steps[safeIndex]
 val progress=(safeIndex+1).toFloat()/steps.size.toFloat()
 val completedMysteries=steps.take(safeIndex+1).count{it.title=="Glória ao Pai" && it.section.contains("Dezena")}
 val totalMysteries=if(mode=="Rosário")20 else 5

 Column(modifier.fillMaxSize().padding(horizontal=20.dp,vertical=18.dp)){
  Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){
   IconButton(onClick=onBack){Icon(Icons.Default.ArrowBack,contentDescription="Voltar",tint=RosaryWine)}
   Column(Modifier.weight(1f)){
    Text("ORAÇÃO GUIADA",color=RosaryGold,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
    Text(if(mode=="Terço")"Santo Terço" else "Santo Rosário",color=RosaryInk,fontSize=25.sp,fontWeight=FontWeight.SemiBold)
   }
  }
  Card(colors=CardDefaults.cardColors(containerColor=RosaryPaper),shape=RoundedCornerShape(18.dp)){
   Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("Escolha sua oração",color=RosaryWine,fontWeight=FontWeight.SemiBold)
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
     FilterChip(selected=mode=="Terço",onClick={mode="Terço";stepIndex=0;completed=false},label={Text("Terço")})
     FilterChip(selected=mode=="Rosário",onClick={mode="Rosário";stepIndex=0;completed=false},label={Text("Rosário")})
    }
    Text(if(mode=="Terço")"Uma sequência de cinco dezenas, com os mistérios próprios do dia." else "A oração completa: os quatro conjuntos de mistérios, totalizando vinte dezenas.",color=RosaryInk.copy(alpha=.72f),fontSize=12.sp)
    if(mode=="Terço"){
     Text("Mistérios do dia",color=RosaryWine,fontWeight=FontWeight.SemiBold)
     Text("$greeting · sugestão para hoje: $suggested",color=RosaryInk.copy(alpha=.72f),fontSize=12.sp)
     Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){
      listOf("Gozosos","Luminosos","Dolorosos","Gloriosos").forEach{option->FilterChip(selected=mysterySet==option,onClick={mysterySet=option;manual=true;stepIndex=0;completed=false},label={Text(option,fontSize=10.sp)})}
     }
     TextButton(onClick={manual=false;mysterySet=suggested;stepIndex=0;completed=false}){Text("Voltar aos mistérios sugeridos")}
    }else{
     Text("Sequência: Gozosos · Luminosos · Dolorosos · Gloriosos",color=RosaryWine,fontSize=12.sp,fontWeight=FontWeight.Medium)
    }
   }
  }
  Card(colors=CardDefaults.cardColors(containerColor=RosaryWine),shape=RoundedCornerShape(22.dp)){
   Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
    Text(current.section.uppercase(),color=RosaryGold,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
    Text(current.title,color=RosaryIvory,fontSize=21.sp,fontWeight=FontWeight.SemiBold)
    Text(current.subtitle,color=RosaryIvory.copy(alpha=.88f),fontSize=14.sp)
    Text("Etapa ${safeIndex+1} de ${steps.size}",color=RosaryIvory.copy(alpha=.72f),fontSize=11.sp)
    LinearProgressIndicator(progress=progress,modifier=Modifier.fillMaxWidth(),color=RosaryGold,trackColor=RosaryIvory.copy(alpha=.2f))
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
     Text("Dezenas concluídas",color=RosaryIvory.copy(alpha=.78f),fontSize=11.sp)
     Text("$completedMysteries de $totalMysteries",color=RosaryGold,fontSize=11.sp,fontWeight=FontWeight.SemiBold)
    }
   }
  }
  Card(colors=CardDefaults.cardColors(containerColor=RosaryPaper),shape=RoundedCornerShape(18.dp)){
   Column(Modifier.fillMaxWidth().padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
    Text("Texto da oração",color=RosaryWine,fontWeight=FontWeight.SemiBold)
    Text("A estrutura e a sequência estão organizadas. O texto integral será inserido conforme a versão que você escolher para o VIRTUS, preservando sua redação.",color=RosaryInk.copy(alpha=.72f),fontSize=12.sp)
   }
  }
  if(completed)Card(colors=CardDefaults.cardColors(containerColor=RosaryPaper),shape=RoundedCornerShape(16.dp)){
   Text("Momento de oração concluído e registrado na sua jornada espiritual. Que Deus fortaleça sua perseverança.",modifier=Modifier.padding(14.dp),color=RosaryWine,fontSize=13.sp,fontWeight=FontWeight.Medium)
  }
  }
  Spacer(Modifier.height(12.dp))
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
   TextButton(onClick={if(stepIndex>0){stepIndex--;completed=false}},enabled=stepIndex>0){Icon(Icons.Default.ChevronLeft,contentDescription=null);Text("Anterior")}
   Button(onClick={
    if(completed){stepIndex=0;completed=false}
    else if(stepIndex<steps.lastIndex)stepIndex++
    else{onPrayerCompleted(if(mode=="Terço")"terco" else "rosario");completed=true}
   },modifier=Modifier.weight(1f)){
    Text(when{completed->"Recomeçar";stepIndex==steps.lastIndex->"Concluir oração";else->"Próxima etapa"})
    if(!completed&&stepIndex<steps.lastIndex)Icon(Icons.Default.ChevronRight,contentDescription=null,modifier=Modifier.size(18.dp))
   }
  }
 }
}
