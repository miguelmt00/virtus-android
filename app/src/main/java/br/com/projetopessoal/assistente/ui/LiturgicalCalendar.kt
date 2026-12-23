package br.com.projetopessoal.assistente.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val CalendarWine = Color(0xFF521F32)
private val CalendarGold = Color(0xFFC5A15B)
private val CalendarIvory = Color(0xFFF4EBDD)
private val CalendarInk = Color(0xFF30251F)
private val CalendarPaper = Color(0xFFFFFCF6)
private val CalendarMuted = Color(0xFF82766E)

private data class LiturgicalEvent(
    val date: LocalDate,
    val title: String,
    val rank: String,
    val scope: String,
    val description: String,
    val source: String
)

private data class FixedCelebration(
    val month: Int,
    val day: Int,
    val title: String,
    val rank: String,
    val scope: String,
    val description: String,
    val source: String
)

private data class CanonizationWitness(
    val name: String,
    val status: String,
    val referenceDate: String,
    val description: String,
    val source: String,
    val sourceUrl: String
)

/**
 * Verified examples for devotional and educational reference.
 * Cause status is kept separate from liturgical rank: a person listed here
 * does not automatically have a universal or local liturgical celebration.
 */
private val canonizationWitnesses = listOf(
    CanonizationWitness(
        "Bem-aventurada Lindalva Justo de Oliveira",
        "Beata",
        "Memória litúrgica local · 7 de janeiro",
        "Filha da Caridade, serviu idosos em situação de pobreza no Abrigo Dom Pedro II, em Salvador. Foi beatificada como mártir em 2 de dezembro de 2007.",
        "CNBB",
        "https://www.cnbb.org.br/lindalva-martir-baiana/"
    ),
    CanonizationWitness(
        "Bem-aventurada Nhá Chica (Francisca de Paula de Jesus)",
        "Beata",
        "Recordação hagiográfica · 14 de junho",
        "Leiga mineira de Baependi, viveu na simplicidade, na oração e no acolhimento de quem a procurava. Foi beatificada em 4 de maio de 2013.",
        "CNBB",
        "https://www.cnbb.org.br/nota-oficial-da-cnbb-sobre-a-beatificacao-de-nha-chica/"
    ),
    CanonizationWitness(
        "Bem-aventurada Albertina Berkenbrock",
        "Beata",
        "Recordação hagiográfica · 15 de junho",
        "Jovem leiga de Imaruí, em Santa Catarina, lembrada por sua fé, simplicidade e coragem. Foi beatificada em 20 de outubro de 2007.",
        "Arquidiocese de Belo Horizonte",
        "https://arquidiocesebh.org.br/para-sua-fe/o-santo-do-dia/beata-albertina-berkenbrock/"
    ),
    CanonizationWitness(
        "Bem-aventurada Maria Romero Meneses",
        "Beata",
        "Recordação hagiográfica · 7 de julho",
        "Religiosa salesiana, dedicou sua vida à educação cristã e a iniciativas de assistência aos pobres, especialmente mulheres e famílias.",
        "Arquidiocese de Belo Horizonte",
        "https://arquidiocesebh.org.br/para-sua-fe/o-santo-do-dia/"
    ),
    CanonizationWitness(
        "Bem-aventurado Pedro Vigne",
        "Beato",
        "Recordação hagiográfica · 8 de julho",
        "Sacerdote francês e missionário, dedicou-se à pregação, à catequese e à devoção eucarística; fundou a Congregação das Irmãs do Santíssimo Sacramento.",
        "Arquidiocese de Belo Horizonte",
        "https://arquidiocesebh.org.br/para-sua-fe/o-santo-do-dia/"
    ),
    CanonizationWitness(
        "Bem-aventurado Inácio de Azevedo e 39 companheiros mártires",
        "Beatos",
        "Próprio do Brasil · 17 de julho",
        "Jesuítas mortos durante a viagem missionária rumo ao Brasil em 1570. Foram beatificados em 1854; sua celebração integra o Próprio do Brasil.",
        "CNBB · Calendário Próprio do Brasil",
        "https://www.cnbb.org.br/missal-romano-calendario-proprio-dos-santos-brasil/"
    ),
    CanonizationWitness(
        "Bem-aventurada Ingrid da Suécia",
        "Beata",
        "Recordação hagiográfica · 2 de setembro",
        "Religiosa dominicana sueca do século XIII, lembrada pela vida de oração e pela fundação de uma comunidade contemplativa em Skänninge.",
        "Arquidiocese de Belo Horizonte",
        "https://arquidiocesebh.org.br/para-sua-fe/o-santo-do-dia/"
    ),
    CanonizationWitness(
        "Bem-aventurado Frederico Ozanam",
        "Beato",
        "Recordação hagiográfica · 8 de setembro",
        "Leigo, professor e pai de família francês, foi um dos fundadores da Sociedade de São Vicente de Paulo e dedicou-se ao serviço dos pobres. Foi beatificado em 1997.",
        "Santa Sé · Vatican.va",
        "https://www.vatican.va/content/john-paul-ii/en/homilies/1997/documents/hf_jp-ii_hom_19970822_paris-ozanam.html"
    ),
    CanonizationWitness(
        "Bem-aventurada Alexandrina Maria da Costa",
        "Beata",
        "Recordação hagiográfica · 13 de outubro",
        "Leiga portuguesa ligada à União dos Cooperadores Salesianos, ofereceu sua vida de oração e sofrimento pela Igreja. Foi beatificada em 25 de abril de 2004.",
        "Santa Sé · Vatican.va",
        "https://www.vatican.va/news_services/liturgy/saints/ns_lit_doc_20040425_da-costa_po.html"
    ),
    CanonizationWitness(
        "Venerável José Antônio Maria Ibiapina",
        "Venerável",
        "Virtudes heroicas reconhecidas · 28 de março de 2025",
        "Sacerdote cearense conhecido como peregrino da caridade. Deixou a carreira jurídica para servir comunidades pobres do Nordeste, promovendo assistência, educação e formação cristã.",
        "Dicastério para as Causas dos Santos",
        "https://www.causesanti.va/it/venerabili/jose-antonio-maria-ibiapina.html"
    ),
    CanonizationWitness(
        "Venerável Irmã Maria Imaculada da Santíssima Trindade (Mãezinha)",
        "Venerável",
        "Virtudes heroicas reconhecidas · 22 de janeiro de 2026",
        "Religiosa carmelita mineira, nascida em Maria da Fé, fundou o Carmelo da Sagrada Família em Pouso Alegre. Sua vida foi marcada pela oração e fidelidade ao carisma carmelitano.",
        "CNBB",
        "https://www.cnbb.org.br/papa-leao-xiv-autoriza-a-promulgacao-de-novos-descretos-e-reconhece-virtudes-heroicas-de-religiosa-brasileira/"
    ),
    CanonizationWitness(
        "Venerável Dom Antônio de Almeida Lustosa",
        "Venerável",
        "Virtudes heroicas reconhecidas · 22 de junho de 2023",
        "Salesiano e arcebispo de Fortaleza, destacou-se pela humildade, caridade pastoral, formação dos leigos e atenção às pessoas mais pobres.",
        "Dicastério para as Causas dos Santos",
        "https://www.causesanti.va/it/venerabili/antonio-de-almeida-lustosa.html"
    ),
    CanonizationWitness(
        "Venerável Padre Aloísio Sebastião Boeing",
        "Venerável",
        "Virtudes heroicas reconhecidas · 23 de fevereiro de 2023",
        "Sacerdote dehoniano catarinense, fundador da Fraternidade Mariana do Coração de Jesus, dedicou-se à formação espiritual e à vida de oração.",
        "CNBB",
        "https://www.cnbb.org.br/reconhecidas-virtudes-heroicas-servo-de-deus-aloisio-sebastiao-boeing/"
    ),
    CanonizationWitness(
        "Venerável Irmã Lúcia de Jesus e do Coração Imaculado",
        "Venerável",
        "Venerabilidade reconhecida · 22 de junho de 2023",
        "Carmelita descalça portuguesa, uma das videntes de Fátima, viveu sua vocação no Carmelo de Santa Teresa, em Coimbra.",
        "Dicastério para as Causas dos Santos",
        "https://www.causesanti.va/it/venerabili/lucia-de-jesus-e-do-coracao-immacolato-al-secolo-lucia-dos-santo.html"
    ),
    CanonizationWitness(
        "Venerável Giulia Gabrieli",
        "Venerável",
        "Virtudes heroicas reconhecidas · 21 de novembro de 2026",
        "Jovem leiga italiana de Bergamo, viveu a fé com maturidade e deixou um testemunho de esperança e confiança em Deus durante a juventude.",
        "Dicastério para as Causas dos Santos",
        "https://www.causesanti.va/it/venerabili/giulia-gabrieli.html"
    ),
    CanonizationWitness(
        "Venerável Angelo Lolli",
        "Venerável",
        "Virtudes heroicas reconhecidas · 21 de novembro de 2026",
        "Sacerdote diocesano italiano, fundou obras de assistência aos pobres e enfermos, guiado pelo cuidado integral da pessoa.",
        "Dicastério para as Causas dos Santos",
        "https://www.causesanti.va/it/celebrazioni/venerabili/2026/11/21.html"
    ),
    CanonizationWitness(
        "Venerável Abundio García Román",
        "Venerável",
        "Virtudes heroicas reconhecidas · 21 de novembro de 2026",
        "Sacerdote espanhol, fundou as Hermandades del Trabajo e iniciativas de formação cristã e promoção dos trabalhadores.",
        "Dicastério para as Causas dos Santos",
        "https://www.causesanti.va/it/celebrazioni/venerabili/2026/11/21.html"
    ),
    CanonizationWitness(
        "Venerável Rosa Staltari",
        "Venerável",
        "Milagre reconhecido para a causa · 21 de novembro de 2026",
        "Religiosa italiana da Congregação das Filhas de Maria Santíssima Corredentora. O reconhecimento de um milagre atribuído à sua intercessão foi autorizado; ela ainda não é beata.",
        "Santa Sé · Promulgação dos decretos de 21/11/2026",
        "https://press.vatican.va/content/salastampa/en/bollettino/pubblico/2026/11/21/261121c.html"
    ),
    CanonizationWitness(
        "Venerável Luigi Pedrollo",
        "Venerável",
        "Virtudes heroicas reconhecidas · 19 de dezembro de 2026",
        "Religioso italiano, foi Superior Geral dos Pobres Servos da Divina Providência e promoveu a vida de oração, a adoração e a missão da congregação.",
        "Dicastério para as Causas dos Santos",
        "https://www.causesanti.va/it/celebrazioni/venerabili/2026/12/19.html"
    ),
    CanonizationWitness(
        "Venerável Ferdinando Negri",
        "Venerável",
        "Virtudes heroicas reconhecidas · 19 de dezembro de 2026",
        "Sacerdote diocesano italiano, dedicou seu ministério ao cuidado de crianças e jovens em situação de vulnerabilidade, órfãos e pessoas com deficiência.",
        "Dicastério para as Causas dos Santos",
        "https://www.causesanti.va/it/celebrazioni/venerabili/2026/12/19.html"
    ),
    CanonizationWitness(
        "Venerável Petra Dinadasi Mönnigmann",
        "Venerável",
        "Virtudes heroicas reconhecidas · 19 de dezembro de 2026",
        "Religiosa alemã que fundou na Índia a Congregação das Servas dos Pobres (Dinasevanasabha), dedicada ao serviço dos mais necessitados.",
        "Dicastério para as Causas dos Santos",
        "https://www.causesanti.va/it/celebrazioni/venerabili/2026/12/19.html"
    ),
    CanonizationWitness(
        "Venerável Úrsula Micaela Morata",
        "Venerável",
        "Virtudes heroicas reconhecidas · 19 de dezembro de 2026",
        "Religiosa capuchinha espanhola dos séculos XVII e XVIII, conhecida por sua vida contemplativa, devoção eucarística e experiência mística.",
        "Dicastério para as Causas dos Santos",
        "https://www.causesanti.va/it/celebrazioni/venerabili/2026/12/19.html"
    ),
    CanonizationWitness(
        "Servo de Deus José Gómez Llor e 54 companheiros",
        "Servo de Deus",
        "Martírio reconhecido · 21 de novembro de 2026",
        "Grupo formado por sacerdotes, seminaristas, religiosos e fiéis leigos da Espanha, cujo martírio por ódio à fé foi reconhecido pela Santa Sé.",
        "Santa Sé · Promulgação dos decretos de 21/11/2026",
        "https://press.vatican.va/content/salastampa/en/bollettino/pubblico/2026/11/21/261121c.html"
    ),
    CanonizationWitness(
        "Servo de Deus Alfonsas Lipniūnas",
        "Servo de Deus",
        "Martírio reconhecido · 19 de dezembro de 2026",
        "Sacerdote diocesano lituano, perseguido durante o regime nazista. A Santa Sé reconheceu seu martírio; a celebração da beatificação aguarda definição.",
        "Santa Sé · Promulgação dos decretos de 19/12/2026",
        "https://press.vatican.va/content/salastampa/en/bollettino/pubblico/2026/12/19/261219c.html"
    ),
    CanonizationWitness(
        "Servo de Deus Rodolfo Lunkenbein",
        "Servo de Deus",
        "Martírio reconhecido · 19 de dezembro de 2026",
        "Sacerdote salesiano alemão, missionário em Meruri (MT), acompanhou a comunidade Boe-Bororo e dedicou seu ministério à evangelização e à promoção humana. O martírio foi reconhecido; a celebração da beatificação aguarda data.",
        "CNBB · Santa Sé",
        "https://www.cnbb.org.br/futuros-beatos-martirio-rodolfo-lunkenbein-simao-bororo/"
    ),
    CanonizationWitness(
        "Servo de Deus Simão Cristino Kodu Ekudugodu (Simão Bororo)",
        "Servo de Deus",
        "Martírio reconhecido · 19 de dezembro de 2026",
        "Leigo indígena do povo Boe-Bororo, colaborador da missão de Meruri e testemunha de fé em sua comunidade. O martírio foi reconhecido; a celebração da beatificação aguarda data.",
        "CNBB · Santa Sé",
        "https://www.cnbb.org.br/futuros-beatos-martirio-rodolfo-lunkenbein-simao-bororo/"
    )
)

/**
 * Curated calendar for Brazil. Official liturgical celebrations are kept distinct
 * from additional martyrology/devotional commemorations so that a lesser-known
 * saint is not accidentally presented as an obligatory liturgical memorial.
 */
private val fixedCelebrations = listOf(
    // JANUARY — Roman calendar and additional witnesses
    FixedCelebration(1, 5, "São João Nepomuceno Neumann", "Recordação hagiográfica", "Recordação ampliada", "Bispo missionário nos Estados Unidos, trabalhou pela organização das escolas católicas e pela formação das comunidades imigrantes.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(1, 6, "Santa Rafaela Maria do Sagrado Coração", "Recordação hagiográfica", "Recordação ampliada", "Religiosa espanhola, fundadora das Escravas do Sagrado Coração de Jesus, dedicou-se à adoração e à educação cristã.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(1, 9, "Santo Adriano de Cantuária", "Recordação hagiográfica", "Recordação ampliada", "Monge enviado à Inglaterra no século VII, colaborou na formação intelectual e cristã da Igreja inglesa.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(1, 10, "Santo Aldo", "Recordação hagiográfica", "Recordação ampliada", "Eremita de vida escondida, lembrado pela busca do silêncio, da oração e da simplicidade.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(1, 11, "São Teodósio, o Cenobiarca", "Recordação hagiográfica", "Recordação ampliada", "Abade da Palestina, reuniu monges em vida comunitária e se destacou pela hospitalidade e cuidado dos pobres.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(1, 12, "Santo Antônio Maria Pucci", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote dos Servos de Maria, foi pároco por muitos anos e se dedicou especialmente aos enfermos e às famílias.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(1, 13, "Santo Hilário de Poitiers", "Recordação hagiográfica", "Recordação ampliada", "Bispo e doutor da Igreja, defendeu a fé na divindade de Cristo durante as controvérsias arianas.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(1, 14, "São Félix de Nola", "Recordação hagiográfica", "Recordação ampliada", "Presbítero venerado na antiga Igreja de Nola, lembrado pela fidelidade cristã em tempos de perseguição.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(1, 1, "Santa Maria, Mãe de Deus", "Solenidade", "Calendário Romano Geral", "A Igreja contempla Maria como Mãe de Deus e celebra o mistério da Encarnação.", "CNBB · Calendário 2026"),
    FixedCelebration(1, 2, "São Basílio Magno e São Gregório Nazianzeno", "Memória", "Calendário Romano Geral", "Bispos e doutores da Igreja no Oriente, unidos pela amizade, pela defesa da fé e pela reflexão sobre a Santíssima Trindade.", "Calendário Romano Geral"),
    FixedCelebration(1, 3, "Santíssimo Nome de Jesus", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "A devoção ao Nome de Jesus recorda a missão salvadora daquele cujo nome significa: Deus salva.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(1, 3, "Santa Genoveva", "Recordação hagiográfica", "Recordação ampliada", "Leiga consagrada de Paris, lembrada por sua oração, caridade e coragem durante tempos de grande insegurança.", "Tradição hagiográfica"),
    FixedCelebration(1, 4, "Santa Ângela de Foligno", "Recordação hagiográfica", "Recordação ampliada", "Mística franciscana italiana que, depois de uma profunda conversão, dedicou a vida à penitência, à oração e ao serviço dos pobres.", "Tradição franciscana"),
    FixedCelebration(1, 5, "São Simeão Estilita", "Recordação hagiográfica", "Recordação ampliada", "Monge sírio conhecido por sua vida ascética e oração, que inspirou outros a buscar uma vida inteiramente voltada para Deus.", "Tradição hagiográfica"),
    FixedCelebration(1, 7, "São Raimundo de Penaforte", "Memória", "Calendário Romano Geral", "Dominicano e grande canonista, contribuiu para a organização do direito da Igreja e para a formação dos confessores.", "Calendário Romano Geral"),
    FixedCelebration(1, 7, "Bem-aventurada Lindalva Justo de Oliveira", "Memória litúrgica local", "Calendário local · Arquidiocese de São Salvador da Bahia", "Filha da Caridade brasileira, assassinada enquanto servia idosos no Abrigo Dom Pedro II, em Salvador. Seu testemunho une martírio e caridade cotidiana.", "Arquidiocese de São Salvador da Bahia · 7 de janeiro"),
    FixedCelebration(1, 8, "São Severino do Nórico", "Recordação hagiográfica", "Recordação ampliada", "Missionário e monge que amparou comunidades ameaçadas no fim do Império Romano, unindo oração e caridade concreta.", "Tradição hagiográfica"),
    FixedCelebration(1, 9, "Santo André Corsini", "Recordação hagiográfica", "Recordação ampliada", "Bispo carmelita de Fiesole, recordado pela vida penitente, pela reconciliação e pelo cuidado pastoral.", "Tradição carmelita"),
    FixedCelebration(1, 14, "Santa Elisabete Ana Seton", "Recordação hagiográfica", "Recordação ampliada", "Viúva e mãe de família que fundou a primeira comunidade feminina religiosa nascida nos Estados Unidos.", "Tradição hagiográfica"),
    FixedCelebration(1, 15, "Santo Amaro", "Recordação hagiográfica", "Recordação ampliada", "Discípulo de São Bento, lembrado pela obediência, pela humildade e pela fidelidade à vida monástica.", "Tradição beneditina"),
    FixedCelebration(1, 16, "São Berardo e companheiros mártires", "Recordação hagiográfica", "Recordação ampliada", "Primeiros franciscanos enviados ao Marrocos, mortos por anunciarem o Evangelho; seu testemunho marcou a história franciscana.", "Tradição franciscana"),
    FixedCelebration(1, 17, "Santo Antão, abade", "Memória", "Calendário Romano Geral", "Pai do monaquismo no deserto, deixou o exemplo de combate espiritual, oração e busca radical de Deus.", "Calendário Romano Geral"),
    FixedCelebration(1, 18, "Santa Margarida da Hungria", "Recordação hagiográfica", "Recordação ampliada", "Princesa que escolheu a vida dominicana e se dedicou à oração, à penitência e ao serviço dos necessitados.", "Tradição dominicana"),
    FixedCelebration(1, 20, "São Sebastião", "Memória facultativa", "Calendário Romano Geral", "Mártir de Roma venerado como testemunha de fidelidade a Cristo em meio à perseguição.", "Calendário Romano Geral"),
    FixedCelebration(1, 21, "Santa Inês", "Memória", "Calendário Romano Geral", "Virgem e mártir romana, venerada desde a Igreja antiga como exemplo de coragem e fidelidade a Cristo.", "Calendário Romano Geral"),
    FixedCelebration(1, 23, "Santa Emerenciana", "Recordação hagiográfica", "Recordação ampliada", "Jovem mártir da tradição romana, associada à comunidade cristã que venerava Santa Inês.", "Tradição hagiográfica"),
    FixedCelebration(1, 24, "São Francisco de Sales", "Memória", "Calendário Romano Geral", "Bispo e doutor da Igreja, conhecido pela mansidão e por ensinar que a santidade é possível em todos os estados de vida.", "Calendário Romano Geral"),
    FixedCelebration(1, 25, "Conversão de São Paulo", "Festa", "Calendário Romano Geral", "A experiência de Cristo ressuscitado transformou o perseguidor Saulo em apóstolo missionário dos povos.", "Calendário Romano Geral"),
    FixedCelebration(1, 26, "São Timóteo e São Tito", "Memória", "Calendário Romano Geral", "Discípulos e colaboradores de São Paulo, bispos da Igreja nascente e destinatários de cartas apostólicas.", "Calendário Romano Geral"),
    FixedCelebration(1, 27, "Santa Ângela Mérici", "Memória", "Calendário Romano Geral", "Fundadora das Ursulinas, dedicou sua missão à educação cristã e à formação das jovens.", "Calendário Romano Geral"),
    FixedCelebration(1, 28, "São Tomás de Aquino", "Memória", "Calendário Romano Geral", "Dominicano e doutor da Igreja, uniu fé e razão em uma das grandes sínteses da teologia cristã.", "Calendário Romano Geral"),
    FixedCelebration(1, 31, "São João Bosco", "Memória", "Calendário Romano Geral", "Sacerdote educador, fundador dos Salesianos, dedicou-se à juventude com confiança, alegria e razão.", "Calendário Romano Geral"),

    // FEBRUARY
    FixedCelebration(2, 1, "Santa Brígida da Irlanda", "Recordação hagiográfica", "Recordação ampliada", "Abadessa irlandesa do século V, associada à fundação de mosteiros e à acolhida dos pobres.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(2, 4, "São João de Brito", "Recordação hagiográfica", "Recordação ampliada", "Jesu­íta português, missionário na Índia, adotou costumes locais para anunciar o Evangelho e morreu mártir.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(2, 7, "São Ricardo, rei", "Recordação hagiográfica", "Recordação ampliada", "Rei anglo-saxão lembrado pela peregrinação e pela tradição de auxílio aos pobres e peregrinos.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(2, 13, "Santa Catarina de Ricci", "Recordação hagiográfica", "Recordação ampliada", "Religiosa dominicana italiana, mística e mestra espiritual, dedicou-se à oração e à orientação de muitas pessoas.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(2, 15, "Santos Faustino e Jovita", "Recordação hagiográfica", "Recordação ampliada", "Irmãos mártires venerados em Bréscia, testemunhas antigas da fé cristã na Itália.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(2, 18, "São Simeão, bispo e mártir", "Recordação hagiográfica", "Recordação ampliada", "Bispo da tradição antiga, recordado por sua fidelidade a Cristo e por sofrer perseguição.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(2, 21, "São Pedro Damião", "Recordação hagiográfica", "Recordação ampliada", "Monge, cardeal e doutor da Igreja, promoveu a renovação espiritual e a reforma do clero no século XI.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(2, 22, "Santa Margarida de Cortona", "Recordação hagiográfica", "Recordação ampliada", "Penitente franciscana italiana, após uma conversão profunda viveu na oração e no cuidado dos pobres.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(2, 2, "Apresentação do Senhor", "Festa", "Calendário Romano Geral", "Maria e José apresentam Jesus no Templo; Simeão reconhece nele a luz para iluminar as nações.", "Calendário Romano Geral"),
    FixedCelebration(2, 3, "São Brás", "Memória facultativa", "Calendário Romano Geral", "Bispo e mártir venerado desde a Antiguidade; a tradição o associa à intercessão pelos males da garganta.", "Calendário Romano Geral"),
    FixedCelebration(2, 5, "Santa Águeda", "Memória", "Calendário Romano Geral", "Virgem e mártir de Catânia, símbolo de constância na fé durante a perseguição.", "Calendário Romano Geral"),
    FixedCelebration(2, 6, "São Paulo Miki e companheiros mártires", "Memória", "Calendário Romano Geral", "Jesuítas e leigos martirizados no Japão, testemunhas da fé cristã na Ásia.", "Calendário Romano Geral"),
    FixedCelebration(2, 8, "Santa Josefina Bakhita", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Religiosa sudanesa que, depois de sofrer a escravidão, encontrou na fé cristã um caminho de liberdade e perdão.", "CNBB · Calendário Universal"),
    FixedCelebration(2, 9, "Santa Apolônia", "Recordação hagiográfica", "Recordação ampliada", "Virgem de Alexandria venerada como mártir; sua memória aparece em antigos testemunhos da Igreja.", "Tradição hagiográfica"),
    FixedCelebration(2, 10, "Santa Escolástica", "Memória", "Calendário Romano Geral", "Irmã de São Bento, é lembrada pela vida contemplativa e pela profunda união com Deus.", "Calendário Romano Geral"),
    FixedCelebration(2, 11, "Nossa Senhora de Lourdes", "Memória facultativa", "Calendário Romano Geral", "Recorda as aparições de Maria a Bernadette Soubirous em Lourdes, em 1858, e o convite à oração e à conversão.", "Calendário Romano Geral"),
    FixedCelebration(2, 12, "Santa Eulália de Barcelona", "Recordação hagiográfica", "Recordação ampliada", "Jovem mártir da tradição hispânica, venerada por sua firmeza na fé.", "Tradição hagiográfica"),
    FixedCelebration(2, 14, "São Cirilo e São Metódio", "Memória", "Calendário Romano Geral", "Irmãos missionários que evangelizaram os povos eslavos e contribuíram para sua língua e cultura cristãs.", "Calendário Romano Geral"),
    FixedCelebration(2, 15, "São Onésimo", "Recordação hagiográfica", "Recordação ampliada", "Discípulo mencionado na Carta a Filêmon, acolhido por São Paulo como irmão em Cristo.", "Tradição bíblica e hagiográfica"),
    FixedCelebration(2, 17, "Sete Santos Fundadores dos Servitas", "Memória facultativa", "Calendário Romano Geral", "Grupo de leigos florentinos que se retirou para a vida de oração e deu origem à Ordem dos Servos de Maria.", "Calendário Romano Geral"),
    FixedCelebration(2, 22, "Cátedra de São Pedro", "Festa", "Calendário Romano Geral", "Celebra o ministério de unidade confiado a Pedro e continuado pelos seus sucessores.", "Calendário Romano Geral"),
    FixedCelebration(2, 23, "São Policarpo", "Memória", "Calendário Romano Geral", "Bispo de Esmirna e discípulo da geração apostólica, morreu mártir no século II.", "Calendário Romano Geral"),
    FixedCelebration(2, 27, "São Gregório de Narek", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Monge, poeta e teólogo armênio, cuja obra espiritual expressa profunda confiança na misericórdia de Deus.", "CNBB · Calendário Universal (3ª edição do Missal)"),

    // MARCH
    FixedCelebration(3, 1, "Santo Albino de Angers", "Recordação hagiográfica", "Recordação ampliada", "Bispo francês do século VI, conhecido pela defesa dos vulneráveis e pela solicitude pastoral.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(3, 2, "Santa Inês da Boêmia", "Recordação hagiográfica", "Recordação ampliada", "Princesa que renunciou à vida da corte e fundou uma comunidade franciscana dedicada à oração e à caridade.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(3, 3, "São Marino", "Recordação hagiográfica", "Recordação ampliada", "Mártir da tradição antiga, venerado por sua firmeza na fé diante da perseguição.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(3, 5, "São José da Cruz", "Recordação hagiográfica", "Recordação ampliada", "Religioso franciscano italiano, viveu como eremita e se destacou pela humildade e pela vida de oração.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(3, 6, "Santa Rosa de Viterbo", "Recordação hagiográfica", "Recordação ampliada", "Jovem terciária franciscana, pregou com coragem e simplicidade em sua cidade durante conflitos políticos.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(3, 9, "São Domingos Sávio", "Recordação hagiográfica", "Recordação ampliada", "Jovem aluno de Dom Bosco, tornou-se exemplo de alegria, amizade com Cristo e santidade na vida cotidiana.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(3, 12, "São Luís Orione", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote italiano, fundou a Pequena Obra da Divina Providência e serviu pessoas pobres e abandonadas.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(3, 14, "Santa Matilde", "Recordação hagiográfica", "Recordação ampliada", "Rainha germânica, apoiou mosteiros, obras de caridade e a formação cristã de seu povo.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(3, 4, "São Casimiro", "Recordação hagiográfica", "Recordação ampliada", "Príncipe polonês que procurou viver a justiça, a oração e a sobriedade no exercício de suas responsabilidades.", "Tradição hagiográfica"),
    FixedCelebration(3, 7, "Santas Perpétua e Felicidade", "Memória", "Calendário Romano Geral", "Mártires de Cartago no início do século III; seu testemunho chegou até nós em um dos relatos mais antigos do cristianismo.", "Calendário Romano Geral"),
    FixedCelebration(3, 8, "São João de Deus", "Memória facultativa", "Calendário Romano Geral", "Fundador dos Irmãos Hospitaleiros, tornou o cuidado dos doentes e pobres o centro de sua missão.", "Calendário Romano Geral"),
    FixedCelebration(3, 9, "Santa Francisca Romana", "Memória facultativa", "Calendário Romano Geral", "Esposa, mãe e religiosa, organizou obras de caridade e viveu intensa espiritualidade no cotidiano.", "Calendário Romano Geral"),
    FixedCelebration(3, 15, "Santa Luísa de Marillac", "Memória facultativa", "Calendário Romano Geral", "Co-fundadora das Filhas da Caridade com São Vicente de Paulo, serviu os pobres com organização e ternura.", "Calendário Romano Geral"),
    FixedCelebration(3, 17, "São Patrício", "Recordação hagiográfica", "Recordação ampliada", "Missionário e bispo, associado à evangelização da Irlanda e à formação das primeiras comunidades cristãs da ilha.", "Tradição hagiográfica"),
    FixedCelebration(3, 18, "São Cirilo de Jerusalém", "Memória facultativa", "Calendário Romano Geral", "Bispo e doutor da Igreja, conhecido por suas catequeses mistagógicas sobre o Batismo e a Eucaristia.", "Calendário Romano Geral"),
    FixedCelebration(3, 19, "São José, esposo da Bem-aventurada Virgem Maria", "Solenidade", "Calendário Romano Geral", "Guardião da Sagrada Família, homem justo que acolheu em silêncio e fidelidade a missão confiada por Deus.", "Calendário Romano Geral"),
    FixedCelebration(3, 23, "São Turíbio de Mogrovejo", "Memória facultativa", "Calendário Romano Geral", "Arcebispo de Lima, percorreu extensamente sua diocese e defendeu a dignidade dos povos indígenas.", "Calendário Romano Geral"),
    FixedCelebration(3, 25, "Anunciação do Senhor", "Solenidade", "Calendário Romano Geral", "O anjo anuncia a Maria que ela será a Mãe do Salvador; o Verbo assume nossa humanidade.", "Calendário Romano Geral"),

    // APRIL
    FixedCelebration(4, 1, "São Ludovico Pavoni", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote italiano, educador e fundador, dedicou-se à formação profissional e cristã de jovens pobres.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(4, 2, "São Francisco de Paula", "Recordação hagiográfica", "Recordação ampliada", "Eremita italiano, fundador da Ordem dos Mínimos, ensinou uma vida de penitência, humildade e caridade.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(4, 3, "Santas Irene, Quiônia e Ágape", "Recordação hagiográfica", "Recordação ampliada", "Irmãs cristãs martirizadas na Tessalônica durante a perseguição de Diocleciano.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(4, 5, "São Vicente Ferrer", "Recordação hagiográfica", "Recordação ampliada", "Dominicano valenciano, pregador itinerante que percorreu a Europa anunciando a conversão e a esperança cristã.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(4, 8, "Santa Júlia Billiart", "Recordação hagiográfica", "Recordação ampliada", "Fundadora das Irmãs de Nossa Senhora de Namur, dedicou-se à educação cristã mesmo em meio a enfermidades.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(4, 10, "Santa Madalena de Canossa", "Recordação hagiográfica", "Recordação ampliada", "Fundadora das Filhas e Filhos da Caridade, dedicou sua vida à educação e ao cuidado dos pobres.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(4, 11, "Santa Gemma Galgani", "Recordação hagiográfica", "Recordação ampliada", "Leiga italiana de profunda vida mística, destacou-se pelo amor à Paixão de Cristo e pela oração.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(4, 16, "Santa Bernadette Soubirous", "Recordação hagiográfica", "Recordação ampliada", "Jovem de Lourdes que relatou as aparições de Nossa Senhora em 1858 e depois viveu humildemente como religiosa.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(4, 4, "Santo Isidoro de Sevilha", "Memória facultativa", "Calendário Romano Geral", "Bispo e doutor da Igreja, promoveu a formação cristã e reuniu o saber de sua época.", "Calendário Romano Geral"),
    FixedCelebration(4, 7, "São João Batista de La Salle", "Memória", "Calendário Romano Geral", "Sacerdote e educador, dedicou-se à formação dos professores e à educação cristã dos jovens.", "Calendário Romano Geral"),
    FixedCelebration(4, 11, "Santo Estanislau", "Memória", "Calendário Romano Geral", "Bispo de Cracóvia e mártir, lembrado por sua coragem diante do poder político.", "Calendário Romano Geral"),
    FixedCelebration(4, 21, "Santo Anselmo", "Memória facultativa", "Calendário Romano Geral", "Monge, arcebispo de Cantuária e doutor da Igreja, conhecido por buscar compreender a fé com a inteligência.", "Calendário Romano Geral"),
    FixedCelebration(4, 23, "São Jorge", "Recordação hagiográfica", "Recordação ampliada", "Mártir antigo venerado no Oriente e no Ocidente; sua história tornou-se símbolo de coragem cristã.", "Tradição hagiográfica"),
    FixedCelebration(4, 24, "São Fidélis de Sigmaringa", "Memória facultativa", "Calendário Romano Geral", "Frade capuchinho e pregador, morreu mártir durante sua missão de reconciliação e anúncio do Evangelho.", "Calendário Romano Geral"),
    FixedCelebration(4, 25, "São Marcos Evangelista", "Festa", "Calendário Romano Geral", "Evangelista associado ao segundo Evangelho e à pregação apostólica de São Pedro.", "Calendário Romano Geral"),
    FixedCelebration(4, 28, "São Luís Maria Grignion de Montfort", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote missionário que difundiu a espiritualidade mariana e a consagração a Jesus por Maria.", "Tradição montfortina"),
    FixedCelebration(4, 29, "Santa Catarina de Sena", "Memória", "Calendário Romano Geral", "Virgem, doutora da Igreja e copadroeira da Europa, trabalhou pela paz e pela unidade da Igreja.", "Calendário Romano Geral"),
    FixedCelebration(4, 30, "São Pio V", "Memória facultativa", "Calendário Romano Geral", "Papa dominicano que promoveu a reforma da Igreja no período posterior ao Concílio de Trento.", "Calendário Romano Geral"),

    // MAY
    FixedCelebration(5, 2, "Santo Atanásio", "Recordação hagiográfica", "Recordação ampliada", "Bispo de Alexandria e doutor da Igreja, defendeu a fé na divindade de Cristo durante a controvérsia ariana.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(5, 3, "São Filipe e São Tiago, apóstolos", "Festa", "Calendário Romano Geral", "Dois dos apóstolos de Jesus, testemunhas da missão da Igreja nascente.", "Calendário Romano Geral"),
    FixedCelebration(5, 4, "São Floriano", "Recordação hagiográfica", "Recordação ampliada", "Mártir romano venerado na Europa Central, tradicionalmente invocado como protetor em situações de incêndio.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(5, 5, "Santo Ângelo da Sicília", "Recordação hagiográfica", "Recordação ampliada", "Carmelita e pregador, venerado como mártir por seu testemunho e anúncio do Evangelho.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(5, 6, "Santa Benedita de Roma", "Recordação hagiográfica", "Recordação ampliada", "Religiosa romana venerada pela vida consagrada e pela fidelidade à oração.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(5, 7, "Santa Flávia Domitila", "Recordação hagiográfica", "Recordação ampliada", "Cristã romana da antiga tradição, lembrada por sua fidelidade à fé em tempos de perseguição.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(5, 9, "São Pacômio", "Recordação hagiográfica", "Recordação ampliada", "Monge egípcio, um dos grandes organizadores da vida cenobítica, reuniu monges em comunidades de oração e trabalho.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(5, 15, "Santa Dionísia", "Recordação hagiográfica", "Recordação ampliada", "Mártir cristã da antiga Igreja, venerada por sua fidelidade durante a perseguição de Décio.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(5, 1, "São José Operário", "Memória facultativa", "Calendário Romano Geral", "A Igreja apresenta São José como modelo de dignidade do trabalho e de santificação da vida cotidiana.", "Calendário Romano Geral"),
    FixedCelebration(5, 10, "São João de Ávila", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Sacerdote espanhol, pregador e mestre espiritual, chamado de apóstolo da Andaluzia.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(5, 13, "Bem-aventurada Virgem Maria de Fátima", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Recorda as aparições de Nossa Senhora aos três pastorinhos em Fátima, em 1917.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(5, 14, "São Matias, apóstolo", "Festa", "Calendário Romano Geral", "Escolhido para integrar o grupo dos Doze após a morte de Judas, testemunhou a Ressurreição.", "Calendário Romano Geral"),
    FixedCelebration(5, 18, "São João I", "Memória facultativa", "Calendário Romano Geral", "Papa e mártir, sofreu por sua fidelidade à Igreja em um contexto de conflito político e religioso.", "Calendário Romano Geral"),
    FixedCelebration(5, 20, "São Bernardino de Sena", "Memória facultativa", "Calendário Romano Geral", "Franciscano e grande pregador, difundiu a devoção ao Santíssimo Nome de Jesus.", "Calendário Romano Geral"),
    FixedCelebration(5, 21, "São Cristóvão Magalhães e companheiros mártires", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Sacerdotes e leigos mexicanos martirizados durante a perseguição religiosa no México, no século XX.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(5, 22, "Santa Rita de Cássia", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Religiosa agostiniana, lembrada pela perseverança na oração e pela reconciliação em situações familiares difíceis.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(5, 25, "São Beda, o Venerável", "Recordação hagiográfica", "Recordação ampliada", "Monge e doutor da Igreja, dedicou-se ao estudo da Escritura e à transmissão da história cristã.", "Tradição beneditina"),
    FixedCelebration(5, 26, "São Filipe Néri", "Memória", "Calendário Romano Geral", "Sacerdote conhecido pela alegria, simplicidade e apostolado entre os jovens de Roma.", "Calendário Romano Geral"),
    FixedCelebration(5, 29, "São Paulo VI", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Papa que conduziu a etapa final do Concílio Vaticano II e promoveu a renovação missionária da Igreja.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(5, 30, "Santa Joana d’Arc", "Recordação hagiográfica", "Recordação ampliada", "Jovem francesa que, movida por sua fé, participou da história de seu país e morreu condenada como herege; foi reabilitada e canonizada.", "Tradição hagiográfica"),

    // JUNE
    FixedCelebration(6, 14, "Bem-aventurada Nhá Chica", "Recordação hagiográfica", "Recordação ampliada · Brasil", "Francisca de Paula de Jesus, leiga mineira de Baependi, viveu de modo simples, acolhia os pobres e era conhecida pela confiança em Nossa Senhora da Conceição.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(6, 15, "Bem-aventurada Albertina Berkenbrock", "Recordação hagiográfica", "Recordação ampliada · Brasil", "Jovem catarinense assassinada em 1931, lembrada por sua fé, pureza de coração e coragem diante da violência.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(6, 16, "Santos Julita e Ciro", "Recordação hagiográfica", "Recordação ampliada", "Mãe e filho venerados como mártires da Igreja antiga, testemunhas da fé cristã em Icônio.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(6, 17, "São Ranieri de Pisa", "Recordação hagiográfica", "Recordação ampliada", "Leigo italiano que, após uma conversão, viveu como peregrino e dedicou-se à oração e à caridade.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(6, 18, "São Gregório João Barbarigo", "Recordação hagiográfica", "Recordação ampliada", "Bispo de Bérgamo e Pádua, promoveu a formação do clero, a catequese e a assistência aos pobres.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(6, 19, "Santa Juliana Falconieri", "Recordação hagiográfica", "Recordação ampliada", "Fundadora das Servas de Maria, dedicou-se à vida contemplativa e ao serviço fraterno.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(6, 20, "Santa Florentina", "Recordação hagiográfica", "Recordação ampliada", "Religiosa da tradição hispânica, irmã de santos bispos, foi abadessa e promoveu a vida monástica.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(6, 30, "Primeiros Mártires da Igreja de Roma", "Recordação hagiográfica", "Recordação ampliada", "Cristãos de Roma mortos durante a perseguição de Nero, cuja memória recorda a fidelidade da primeira comunidade cristã.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(6, 3, "São Carlos Lwanga e companheiros mártires", "Memória", "Calendário Romano Geral", "Jovens mártires de Uganda que permaneceram fiéis a Cristo diante da perseguição no século XIX.", "Calendário Romano Geral"),
    FixedCelebration(6, 5, "São Bonifácio", "Memória", "Calendário Romano Geral", "Bispo e missionário, evangelizou regiões germânicas e organizou comunidades eclesiais.", "Calendário Romano Geral"),
    FixedCelebration(6, 9, "São José de Anchieta", "Próprio do Brasil", "Calendário do Brasil", "Jesuíta missionário, escritor e evangelizador, teve papel importante nos primeiros tempos da Igreja no Brasil.", "CNBB · Próprio dos Santos do Brasil"),
    FixedCelebration(6, 11, "São Barnabé, apóstolo", "Memória", "Calendário Romano Geral", "Colaborador de Paulo e missionário da Igreja nascente, conhecido como homem de consolação.", "Calendário Romano Geral"),
    FixedCelebration(6, 13, "Santo Antônio de Pádua", "Memória", "Calendário Romano Geral", "Franciscano e doutor da Igreja, célebre pela pregação bíblica e pelo cuidado dos pobres.", "Calendário Romano Geral"),
    FixedCelebration(6, 19, "São Romualdo", "Memória facultativa", "Calendário Romano Geral", "Abade e reformador monástico, fundador dos Camaldulenses, buscou unir solidão contemplativa e vida comunitária.", "Calendário Romano Geral"),
    FixedCelebration(6, 21, "São Luís Gonzaga", "Memória", "Calendário Romano Geral", "Jovem jesuíta que renunciou a privilégios e morreu servindo os doentes durante uma epidemia.", "Calendário Romano Geral"),
    FixedCelebration(6, 22, "Santos João Fisher e Tomás More", "Memória facultativa", "Calendário Romano Geral", "Bispo e leigo, respectivamente, morreram mártires por sua fidelidade à consciência e à unidade da Igreja.", "Calendário Romano Geral"),
    FixedCelebration(6, 23, "São José Cafasso", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote italiano, dedicado à formação do clero e ao acompanhamento espiritual dos encarcerados.", "Tradição salesiana"),
    FixedCelebration(6, 24, "Natividade de São João Batista", "Solenidade", "Calendário Romano Geral", "A Igreja celebra o nascimento daquele que preparou o caminho do Senhor e apontou Jesus como o Cordeiro de Deus.", "Calendário Romano Geral"),
    FixedCelebration(6, 26, "São Josemaria Escrivá", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote fundador do Opus Dei, difundiu o chamado à santidade no trabalho e nas circunstâncias comuns da vida.", "Tradição hagiográfica"),
    FixedCelebration(6, 28, "Santo Irineu de Lião", "Memória", "Calendário Romano Geral", "Bispo e doutor da Igreja, combateu as heresias e testemunhou a continuidade da fé apostólica.", "Calendário Romano Geral"),
    FixedCelebration(6, 30, "Primeiros Santos Mártires da Igreja de Roma", "Memória facultativa", "Calendário Romano Geral", "Cristãos de Roma mortos durante a perseguição de Nero, recordados como testemunhas da Igreja primitiva.", "Calendário Romano Geral"),

    // JULY
    FixedCelebration(7, 2, "São Bernardino Realino", "Recordação hagiográfica", "Recordação ampliada", "Jesu­íta italiano, foi missionário e confessor, conhecido pelo cuidado pastoral e pela atenção aos presos.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(7, 4, "Santa Isabel de Portugal", "Recordação hagiográfica", "Recordação ampliada", "Rainha que se dedicou à paz, à reconciliação e à assistência dos pobres e doentes.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(7, 5, "Santo Antônio Maria Zaccaria", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote italiano, fundador dos Barnabitas, promoveu a renovação espiritual e a devoção eucarística.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(7, 7, "Bem-aventurada Maria Romero Meneses", "Recordação hagiográfica", "Recordação ampliada", "Religiosa salesiana nascida na Nicarágua, desenvolveu obras de educação, assistência e promoção dos pobres na Costa Rica.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(7, 8, "Bem-aventurado Pedro Vigne", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote francês, missionário e fundador das Irmãs do Santíssimo Sacramento, dedicou-se à Eucaristia e à catequese.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(7, 12, "São João Gualberto", "Recordação hagiográfica", "Recordação ampliada", "Abade beneditino e fundador dos Vallombrosanos, promoveu a reforma monástica e o perdão cristão.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(7, 13, "Santa Teresa de Jesus dos Andes", "Recordação hagiográfica", "Recordação ampliada", "Carmelita chilena, viveu uma intensa vida espiritual e deixou escritos sobre a amizade com Cristo.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(7, 14, "São Camilo de Léllis", "Recordação hagiográfica", "Recordação ampliada", "Fundador dos Camilianos, dedicou a vida ao cuidado dos doentes e à dignidade dos enfermos.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(7, 3, "São Tomé, apóstolo", "Festa", "Calendário Romano Geral", "Apóstolo que professou sua fé no Ressuscitado com a expressão: Meu Senhor e meu Deus.", "Calendário Romano Geral"),
    FixedCelebration(7, 6, "Santa Maria Goretti", "Memória facultativa", "Calendário Romano Geral", "Jovem mártir italiana, lembrada pela fé, pelo perdão e pela dignidade humana.", "Calendário Romano Geral"),
    FixedCelebration(7, 8, "Santo Agostinho Zhao Rong e companheiros mártires", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Bispos, sacerdotes, religiosos e leigos que testemunharam a fé cristã na China ao longo de vários séculos.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(7, 9, "Santa Paulina do Coração Agonizante de Jesus", "Próprio do Brasil", "Calendário do Brasil", "Primeira santa canonizada do Brasil, fundadora das Irmãzinhas da Imaculada Conceição e servidora dos pobres e enfermos.", "CNBB · Próprio dos Santos do Brasil"),
    FixedCelebration(7, 11, "São Bento, abade", "Memória", "Calendário Romano Geral", "Pai do monaquismo ocidental, sua Regra ensina equilíbrio entre oração, trabalho, acolhida e vida fraterna.", "Calendário Romano Geral"),
    FixedCelebration(7, 14, "Santa Catarina Tekakwitha", "Memória facultativa", "Calendário Romano Geral", "Leiga indígena canonizada, conhecida por sua fé e devoção em meio a grandes dificuldades.", "Calendário Romano Geral"),
    FixedCelebration(7, 15, "São Boaventura", "Memória", "Calendário Romano Geral", "Franciscano, bispo e doutor da Igreja, uniu teologia, contemplação e espiritualidade de São Francisco.", "Calendário Romano Geral"),
    FixedCelebration(7, 16, "Bem-aventurada Virgem Maria do Monte Carmelo", "Festa", "Calendário Universal (atualização publicada pela CNBB)", "Celebra Maria como Mãe e modelo espiritual da família carmelitana, ligada à tradição do Carmelo.", "CNBB · atualização do Próprio dos Santos"),
    FixedCelebration(7, 17, "Bem-aventurado Inácio de Azevedo e companheiros mártires", "Próprio do Brasil", "Calendário do Brasil", "Jesuítas mortos durante a viagem missionária ao Brasil, testemunhas da fé e do impulso evangelizador.", "CNBB · Próprio dos Santos do Brasil"),
    FixedCelebration(7, 20, "Santo Apolinário", "Memória facultativa", "Calendário Romano Geral", "Bispo e mártir venerado desde a Igreja antiga, associado à evangelização de Ravena.", "Calendário Romano Geral"),
    FixedCelebration(7, 21, "São Lourenço de Brindes", "Memória facultativa", "Calendário Romano Geral", "Capuchinho, pregador e doutor da Igreja, conhecido por seu conhecimento bíblico e trabalho pela paz.", "Calendário Romano Geral"),
    FixedCelebration(7, 22, "Santa Maria Madalena", "Festa", "Calendário Universal (atualização publicada pela CNBB)", "Discípula de Jesus e primeira testemunha da Ressurreição enviada a anunciar aos apóstolos.", "CNBB · atualização do Calendário Universal"),
    FixedCelebration(7, 24, "São Charbel Makhluf", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Monge maronita libanês, viveu na oração e na austeridade; sua intercessão é muito difundida.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(7, 25, "São Tiago, apóstolo", "Festa", "Calendário Romano Geral", "Um dos Doze, irmão de João, testemunhou a missão apostólica e é venerado especialmente em Compostela.", "Calendário Romano Geral"),
    FixedCelebration(7, 26, "São Joaquim e Santa Ana", "Memória", "Calendário Romano Geral", "Pais da Virgem Maria segundo a tradição cristã, venerados como exemplo de transmissão da fé entre gerações.", "Calendário Romano Geral"),
    FixedCelebration(7, 29, "Santos Marta, Maria e Lázaro", "Memória", "Calendário Universal (atualização publicada pela CNBB)", "Amigos de Jesus em Betânia, representam a hospitalidade, a escuta da Palavra e a fé na Ressurreição.", "CNBB · atualização do Calendário Universal"),
    FixedCelebration(7, 31, "Santo Inácio de Loyola", "Memória", "Calendário Romano Geral", "Fundador da Companhia de Jesus, ensinou o discernimento espiritual e a busca de Deus em todas as coisas.", "Calendário Romano Geral"),

    // AUGUST
    FixedCelebration(8, 5, "Santo Osvaldo de Nortúmbria", "Recordação hagiográfica", "Recordação ampliada", "Rei cristão da Inglaterra, promoveu a evangelização e a assistência aos pobres.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(8, 6, "Santa Maria Francesca de Jesus Rubatto", "Recordação hagiográfica", "Recordação ampliada", "Fundadora das Irmãs Capuchinhas de Madre Rubatto, serviu os pobres e doentes na Itália e na América do Sul.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(8, 7, "São Caetano", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote italiano, cofundador dos Teatinos, buscou renovar a vida do clero e a confiança na Providência.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(8, 15, "São Tarcísio", "Recordação hagiográfica", "Recordação ampliada", "Jovem mártir romano, tradicionalmente lembrado por proteger a Eucaristia durante uma perseguição.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(8, 16, "São Roque", "Recordação hagiográfica", "Recordação ampliada", "Peregrino francês, venerado por sua dedicação aos doentes durante epidemias.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(8, 17, "São Jacinto da Polônia", "Recordação hagiográfica", "Recordação ampliada", "Dominicano missionário, levou a pregação e a vida religiosa a diversas regiões da Europa Oriental.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(8, 18, "Santa Helena", "Recordação hagiográfica", "Recordação ampliada", "Mãe do imperador Constantino, lembrada por sua fé cristã e pelo apoio às primeiras basílicas da Terra Santa.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(8, 19, "São João Eudes", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote francês, promoveu a formação do clero e a devoção aos Corações de Jesus e Maria.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(8, 1, "Santo Afonso Maria de Ligório", "Memória", "Calendário Romano Geral", "Bispo, doutor da Igreja e fundador dos Redentoristas, dedicou-se à evangelização e à teologia moral.", "Calendário Romano Geral"),
    FixedCelebration(8, 4, "São João Maria Vianney", "Memória", "Calendário Romano Geral", "Cura d’Ars, sacerdote conhecido pela dedicação ao confessionário e pelo cuidado pastoral.", "Calendário Romano Geral"),
    FixedCelebration(8, 5, "Dedicação da Basílica de Santa Maria Maior", "Memória facultativa", "Calendário Romano Geral", "Recorda uma das mais antigas basílicas marianas de Roma e a fé da Igreja na maternidade divina de Maria.", "Calendário Romano Geral"),
    FixedCelebration(8, 6, "Transfiguração do Senhor", "Festa", "Calendário Romano Geral", "Jesus manifesta sua glória aos discípulos no monte e os prepara para o caminho da cruz.", "Calendário Romano Geral"),
    FixedCelebration(8, 7, "São Sisto II e companheiros mártires", "Memória facultativa", "Calendário Romano Geral", "Papa e diáconos martirizados em Roma, testemunhas do serviço e da fidelidade na Igreja perseguida.", "Calendário Romano Geral"),
    FixedCelebration(8, 8, "São Domingos de Gusmão", "Memória", "Calendário Romano Geral", "Fundador dos Pregadores, promoveu o anúncio do Evangelho unido ao estudo e à vida comunitária.", "Calendário Romano Geral"),
    FixedCelebration(8, 9, "Santa Teresa Benedita da Cruz (Edith Stein)", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Filósofa, carmelita e mártir em Auschwitz, uniu a busca da verdade à entrega total a Cristo.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(8, 10, "São Lourenço", "Festa", "Calendário Romano Geral", "Diácono e mártir de Roma, recordado por seu serviço aos pobres e sua coragem diante da perseguição.", "Calendário Romano Geral"),
    FixedCelebration(8, 11, "Santa Clara de Assis", "Memória", "Calendário Romano Geral", "Fundadora das Clarissas, viveu a pobreza evangélica e uma profunda devoção à Eucaristia.", "Calendário Romano Geral"),
    FixedCelebration(8, 12, "São Ponciano e Santo Hipólito", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Papa e presbítero, sofreram perseguição e exílio; sua memória recorda também a reconciliação na Igreja.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(8, 13, "Santa Dulce dos Pobres", "Próprio do Brasil", "Calendário do Brasil", "Religiosa baiana que dedicou sua vida aos pobres, enfermos e pessoas sem assistência, conhecida como Anjo Bom da Bahia.", "CNBB · Próprio dos Santos do Brasil"),
    FixedCelebration(8, 14, "São Maximiliano Maria Kolbe", "Memória", "Calendário Romano Geral", "Franciscano conventual e mártir em Auschwitz, ofereceu a vida para salvar outro prisioneiro.", "Calendário Romano Geral"),
    FixedCelebration(8, 20, "São Bernardo de Claraval", "Memória", "Calendário Romano Geral", "Abade cisterciense e doutor da Igreja, mestre da vida monástica e da devoção a Cristo e Maria.", "Calendário Romano Geral"),
    FixedCelebration(8, 21, "São Pio X", "Memória", "Calendário Romano Geral", "Papa que promoveu a participação na Eucaristia, a formação catequética e a renovação da vida litúrgica.", "Calendário Romano Geral"),
    FixedCelebration(8, 22, "Bem-aventurada Virgem Maria, Rainha", "Memória facultativa", "Calendário Romano Geral", "Contempla Maria glorificada junto de Cristo, Rei do Universo, como sinal de esperança para a Igreja.", "Calendário Romano Geral"),
    FixedCelebration(8, 24, "São Bartolomeu, apóstolo", "Festa", "Calendário Romano Geral", "Um dos Doze, tradicionalmente identificado com Natanael, chamado por Jesus para ser seu discípulo.", "Calendário Romano Geral"),
    FixedCelebration(8, 27, "Santa Mônica", "Memória", "Calendário Romano Geral", "Mãe de Santo Agostinho, perseverou na oração e acompanhou a conversão do filho.", "Calendário Romano Geral"),
    FixedCelebration(8, 28, "Santo Agostinho", "Memória", "Calendário Romano Geral", "Bispo e doutor da Igreja, sua busca da verdade e sua conversão marcaram profundamente a teologia cristã.", "Calendário Romano Geral"),
    FixedCelebration(8, 29, "Martírio de São João Batista", "Memória", "Calendário Romano Geral", "Recorda o testemunho profético de João Batista, que permaneceu fiel à verdade até a morte.", "Calendário Romano Geral"),

    // SEPTEMBER
    FixedCelebration(9, 1, "Santa Beatriz da Silva", "Recordação hagiográfica", "Recordação ampliada", "Religiosa portuguesa, fundadora da Ordem da Imaculada Conceição, dedicou-se à contemplação mariana.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(9, 2, "Bem-aventurada Ingrid da Suécia", "Recordação hagiográfica", "Recordação ampliada", "Nobre sueca que abraçou a vida religiosa e fundou uma comunidade dominicana em seu país.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(9, 4, "Santa Rosália", "Recordação hagiográfica", "Recordação ampliada", "Anacoreta siciliana, venerada como padroeira de Palermo e lembrada por sua vida de oração.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(9, 6, "São Liberato de Loro", "Recordação hagiográfica", "Recordação ampliada", "Religioso franciscano italiano, viveu na simplicidade e na oração em comunidade eremítica.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(9, 7, "Santa Regina", "Recordação hagiográfica", "Recordação ampliada", "Virgem mártir da tradição francesa, venerada por sua firmeza na fé durante a perseguição.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(9, 8, "Bem-aventurado Frederico Ozanam", "Recordação hagiográfica", "Recordação ampliada", "Leigo francês, professor e fundador da Sociedade de São Vicente de Paulo, promoveu a caridade organizada.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(9, 11, "São João Gabriel Perboyre", "Recordação hagiográfica", "Recordação ampliada", "Missionário lazarista francês, morreu mártir na China após anunciar o Evangelho.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(9, 18, "São José de Cupertino", "Recordação hagiográfica", "Recordação ampliada", "Franciscano italiano, conhecido pela humildade, pela oração e pela confiança em Deus diante das dificuldades.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(9, 3, "São Gregório Magno", "Memória", "Calendário Romano Geral", "Papa e doutor da Igreja, pastor, reformador e promotor da missão e da liturgia.", "Calendário Romano Geral"),
    FixedCelebration(9, 5, "Santa Teresa de Calcutá", "Memória facultativa", "Calendário Romano Geral", "Fundadora das Missionárias da Caridade, serviu os mais pobres entre os pobres.", "Calendário Romano Geral"),
    FixedCelebration(9, 8, "Natividade da Bem-aventurada Virgem Maria", "Festa", "Calendário Romano Geral", "A Igreja celebra o nascimento de Maria, aurora da salvação e mãe de Jesus Cristo.", "Calendário Romano Geral"),
    FixedCelebration(9, 9, "São Pedro Claver", "Memória facultativa", "Calendário Romano Geral", "Jesuítas missionário que dedicou décadas ao cuidado e à defesa das pessoas escravizadas em Cartagena.", "Calendário Romano Geral"),
    FixedCelebration(9, 10, "São Nicolau de Tolentino", "Recordação hagiográfica", "Recordação ampliada", "Religioso agostiniano conhecido pela vida de oração, penitência e proximidade com os pobres.", "Tradição agostiniana"),
    FixedCelebration(9, 12, "Santíssimo Nome de Maria", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "A Igreja contempla o nome de Maria como sinal de sua missão materna e de sua união com Cristo.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(9, 13, "São João Crisóstomo", "Memória", "Calendário Romano Geral", "Bispo e doutor da Igreja, grande pregador conhecido por sua interpretação da Escritura e defesa dos pobres.", "Calendário Romano Geral"),
    FixedCelebration(9, 14, "Exaltação da Santa Cruz", "Festa", "Calendário Romano Geral", "A Igreja contempla a Cruz como sinal do amor de Cristo e da vitória pascal.", "Calendário Romano Geral"),
    FixedCelebration(9, 15, "Nossa Senhora das Dores", "Memória", "Calendário Romano Geral", "Recorda a união de Maria à paixão de seu Filho e sua presença fiel junto à Cruz.", "Calendário Romano Geral"),
    FixedCelebration(9, 16, "São Cornélio e São Cipriano", "Memória facultativa", "Calendário Romano Geral", "Papa e bispo de Cartago, respectivamente, testemunharam a unidade da Igreja e sofreram o martírio.", "Calendário Romano Geral"),
    FixedCelebration(9, 17, "Santa Hildegarda de Bingen", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Monja beneditina, mística, escritora e compositora, reconhecida como doutora da Igreja.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(9, 20, "Santos André Kim Taegon e companheiros mártires", "Memória", "Calendário Romano Geral", "Sacerdotes e leigos coreanos que entregaram a vida pela fé cristã no século XIX.", "Calendário Romano Geral"),
    FixedCelebration(9, 21, "São Mateus, apóstolo e evangelista", "Festa", "Calendário Romano Geral", "Cobrador de impostos chamado por Jesus, tornou-se apóstolo e é tradicionalmente associado ao primeiro Evangelho.", "Calendário Romano Geral"),
    FixedCelebration(9, 23, "São Pio de Pietrelcina", "Memória", "Calendário Universal (atualização publicada pela CNBB)", "Sacerdote capuchinho conhecido pelo ministério da confissão, direção espiritual e devoção à Eucaristia.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(9, 27, "São Vicente de Paulo", "Memória", "Calendário Romano Geral", "Sacerdote que organizou numerosas obras de caridade e inspirou congregações dedicadas aos pobres.", "Calendário Romano Geral"),
    FixedCelebration(9, 29, "São Miguel, São Gabriel e São Rafael, arcanjos", "Festa", "Calendário Romano Geral", "A Igreja celebra os três arcanjos mencionados na Sagrada Escritura e sua missão a serviço de Deus.", "Calendário Romano Geral"),
    FixedCelebration(9, 30, "São Jerônimo", "Memória", "Calendário Romano Geral", "Presbítero e doutor da Igreja, traduziu a Bíblia para o latim na obra conhecida como Vulgata.", "Calendário Romano Geral"),

    // OCTOBER
    FixedCelebration(10, 8, "São João Calábria", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote italiano, fundador dos Pobres Servos e das Pobres Servas da Divina Providência, acolheu crianças e pessoas abandonadas.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(10, 9, "São João Leonardi", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote italiano e fundador dos Clérigos Regulares da Mãe de Deus, promoveu a catequese e a formação.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(10, 10, "São Daniel Comboni", "Recordação hagiográfica", "Recordação ampliada", "Missionário e bispo, fundou os Missionários Combonianos e dedicou-se à evangelização da África.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(10, 13, "Bem-aventurada Alexandrina Maria da Costa", "Recordação hagiográfica", "Recordação ampliada", "Leiga portuguesa, viveu longos anos enferma e ofereceu sua vida em oração pela conversão e pela Eucaristia.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(10, 14, "São Calisto I", "Recordação hagiográfica", "Recordação ampliada", "Papa do século III, trabalhou pela reconciliação dos pecadores e pela unidade da comunidade cristã de Roma.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(10, 16, "São Geraldo Majella", "Recordação hagiográfica", "Recordação ampliada", "Irmão redentorista italiano, conhecido pela humildade, pelo serviço aos pobres e pela confiança na Providência.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(10, 19, "São Paulo da Cruz", "Recordação hagiográfica", "Recordação ampliada", "Fundador dos Passionistas, pregou a Paixão de Cristo e promoveu retiros e missões populares.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(10, 21, "Santa Úrsula", "Recordação hagiográfica", "Recordação ampliada", "Virgem mártir da tradição cristã antiga, cuja devoção se difundiu amplamente na Europa medieval.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(10, 1, "Santa Teresinha do Menino Jesus", "Memória", "Calendário Romano Geral", "Carmelita e doutora da Igreja, ensinou o caminho da infância espiritual e da confiança no amor de Deus.", "Calendário Romano Geral"),
    FixedCelebration(10, 2, "Santos Anjos da Guarda", "Memória", "Calendário Romano Geral", "A Igreja recorda o cuidado providente de Deus e a missão dos anjos na vida humana.", "Calendário Romano Geral"),
    FixedCelebration(10, 3, "Santos André de Soveral, Ambrósio Francisco Ferro, Mateus Moreira e companheiros mártires", "Próprio do Brasil", "Calendário Próprio do Brasil", "Protomártires do Brasil, mortos por ódio à fé no Rio Grande do Norte em 1645. Mateus Moreira é lembrado por sua profissão de fé na Eucaristia.", "CNBB · Próprio dos Santos do Brasil"),
    FixedCelebration(10, 5, "São Benedito, o Negro", "Próprio do Brasil", "Calendário Próprio do Brasil", "Irmão franciscano nascido na Sicília, conhecido pela humildade, pela caridade e pelo serviço fraterno.", "CNBB · Próprio dos Santos do Brasil"),
    FixedCelebration(10, 4, "São Francisco de Assis", "Memória", "Calendário Romano Geral", "Fundador dos Franciscanos, viveu a pobreza evangélica, a fraternidade e o amor pela criação.", "Calendário Romano Geral"),
    FixedCelebration(10, 6, "Santa Faustina Kowalska", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Religiosa polonesa que difundiu a mensagem da Divina Misericórdia recebida em sua experiência espiritual.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(10, 7, "Nossa Senhora do Rosário", "Memória", "Calendário Romano Geral", "Celebra a oração do Rosário como contemplação dos mistérios da vida de Cristo com Maria.", "Calendário Romano Geral"),
    FixedCelebration(10, 11, "São João XXIII", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Papa que convocou o Concílio Vaticano II e ficou conhecido pela simplicidade, bondade pastoral e diálogo.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(10, 12, "Nossa Senhora da Conceição Aparecida", "Solenidade", "Calendário Próprio do Brasil", "Padroeira do Brasil, cuja imagem foi encontrada no rio Paraíba do Sul em 1717 e se tornou sinal de devoção e esperança para o povo brasileiro.", "CNBB · Próprio dos Santos do Brasil"),
    FixedCelebration(10, 15, "Santa Teresa de Jesus (d’Ávila)", "Memória", "Calendário Romano Geral", "Carmelita, reformadora e doutora da Igreja, mestra da oração e da vida interior.", "Calendário Romano Geral"),
    FixedCelebration(10, 17, "Santo Inácio de Antioquia", "Memória", "Calendário Romano Geral", "Bispo e mártir do início do século II, suas cartas testemunham a fé e a organização da Igreja antiga.", "Calendário Romano Geral"),
    FixedCelebration(10, 18, "São Lucas, evangelista", "Festa", "Calendário Romano Geral", "Companheiro de Paulo e autor do terceiro Evangelho e dos Atos dos Apóstolos.", "Calendário Romano Geral"),
    FixedCelebration(10, 19, "São Pedro de Alcântara", "Próprio do Brasil", "Calendário do Brasil", "Franciscano espanhol, reformador e mestre espiritual, teve grande influência na espiritualidade de Santa Teresa de Jesus.", "CNBB · Próprio dos Santos do Brasil"),
    FixedCelebration(10, 22, "São João Paulo II", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Papa que promoveu a evangelização, a devoção à Divina Misericórdia e o encontro da Igreja com o mundo contemporâneo.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(10, 24, "Santo Antônio Maria Claret", "Memória facultativa", "Calendário Romano Geral", "Bispo missionário e fundador dos Claretianos, dedicou-se à pregação e à difusão da Palavra.", "Calendário Romano Geral"),
    FixedCelebration(10, 25, "Santo Antônio de Sant’Ana Galvão", "Próprio do Brasil", "Calendário do Brasil", "Franciscano brasileiro, conhecido pela vida de oração, atendimento aos pobres e construção do Mosteiro da Luz.", "CNBB · Próprio dos Santos do Brasil"),
    FixedCelebration(10, 28, "São Simão e São Judas Tadeu, apóstolos", "Festa", "Calendário Romano Geral", "Dois dos Doze apóstolos, venerados como testemunhas da missão evangelizadora da Igreja.", "Calendário Romano Geral"),
    FixedCelebration(10, 31, "Santo Afonso Rodrigues", "Recordação hagiográfica", "Recordação ampliada", "Irmão jesuíta, exerceu por décadas o serviço humilde de porteiro e tornou-se exemplo de santidade no cotidiano.", "Tradição jesuíta"),

    // NOVEMBER
    FixedCelebration(11, 7, "São Vilibrardo", "Recordação hagiográfica", "Recordação ampliada", "Missionário anglo-saxão e bispo, evangelizou regiões da Frísia e dos Países Baixos.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(11, 8, "São Godofredo de Amiens", "Recordação hagiográfica", "Recordação ampliada", "Bispo francês conhecido pela vida austera, pela oração e pelo cuidado pastoral dos pobres.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(11, 13, "São Diogo de Alcalá", "Recordação hagiográfica", "Recordação ampliada", "Irmão franciscano espanhol, serviu os pobres e enfermos com humildade e simplicidade.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(11, 14, "São Serapião", "Recordação hagiográfica", "Recordação ampliada", "Religioso mercedário, ofereceu a vida pela libertação de cristãos mantidos em cativeiro.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(11, 18, "São Frediano de Lucca", "Recordação hagiográfica", "Recordação ampliada", "Bispo irlandês venerado na Itália, lembrado pela evangelização e pelo cuidado de sua comunidade.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(11, 20, "Santo Edmundo, mártir", "Recordação hagiográfica", "Recordação ampliada", "Rei anglo-saxão que, segundo a tradição, morreu mártir por permanecer fiel à fé cristã.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(11, 21, "São Gelásio I", "Recordação hagiográfica", "Recordação ampliada", "Papa do século V, contribuiu para a organização da vida litúrgica e para a defesa da liberdade da Igreja.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(11, 23, "São Clemente I, papa", "Recordação hagiográfica", "Recordação ampliada", "Um dos primeiros sucessores de Pedro, sua carta à comunidade de Corinto é testemunho muito antigo da Igreja.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(11, 2, "Comemoração de Todos os Fiéis Defuntos", "Comemoração", "Calendário Romano Geral", "A Igreja reza por todos os fiéis falecidos e confia os mortos à misericórdia de Deus.", "Calendário Romano Geral"),
    FixedCelebration(11, 3, "São Martinho de Lima (de Porres)", "Memória facultativa", "Calendário Romano Geral", "Religioso dominicano peruano, conhecido pela humildade, pelo cuidado dos enfermos e pela caridade sem distinções.", "Calendário Romano Geral"),
    FixedCelebration(11, 4, "São Carlos Borromeu", "Memória", "Calendário Romano Geral", "Arcebispo de Milão, promoveu a reforma pastoral e a formação do clero após o Concílio de Trento.", "Calendário Romano Geral"),
    FixedCelebration(11, 6, "São Leonardo de Noblac", "Recordação hagiográfica", "Recordação ampliada", "Abade venerado na tradição medieval, associado à oração e à libertação dos prisioneiros.", "Tradição hagiográfica"),
    FixedCelebration(11, 9, "Dedicação da Basílica de Latrão", "Festa", "Calendário Romano Geral", "Celebra a catedral do Bispo de Roma, chamada mãe e cabeça de todas as igrejas da cidade e do mundo.", "Calendário Romano Geral"),
    FixedCelebration(11, 10, "São Leão Magno", "Memória", "Calendário Romano Geral", "Papa e doutor da Igreja, defendeu a fé cristológica e fortaleceu a unidade da Igreja.", "Calendário Romano Geral"),
    FixedCelebration(11, 11, "São Martinho de Tours", "Memória", "Calendário Romano Geral", "Bispo que partilhou seu manto com um pobre e se tornou símbolo de caridade e simplicidade.", "Calendário Romano Geral"),
    FixedCelebration(11, 12, "São Josafá", "Memória", "Calendário Romano Geral", "Bispo e mártir, trabalhou pela unidade dos cristãos e morreu por causa de seu ministério.", "Calendário Romano Geral"),
    FixedCelebration(11, 13, "Santa Francisca Xavier Cabrini", "Recordação hagiográfica", "Recordação ampliada", "Missionária italiana que organizou obras de acolhida e educação para migrantes, especialmente nas Américas.", "Tradição hagiográfica"),
    FixedCelebration(11, 15, "Santo Alberto Magno", "Memória facultativa", "Calendário Romano Geral", "Dominicano, bispo e doutor da Igreja, mestre de São Tomás de Aquino e estudioso da criação.", "Calendário Romano Geral"),
    FixedCelebration(11, 16, "Santa Gertrudes, a Grande", "Memória facultativa", "Calendário Romano Geral", "Monja beneditina e mística, conhecida por sua profunda devoção ao Coração de Jesus.", "Calendário Romano Geral"),
    FixedCelebration(11, 17, "Santa Isabel da Hungria", "Memória", "Calendário Romano Geral", "Rainha e terciária franciscana, renunciou ao conforto da corte para servir os pobres e enfermos.", "Calendário Romano Geral"),
    FixedCelebration(11, 19, "Santos Roque González, Afonso Rodríguez e João del Castillo", "Próprio do Brasil", "Calendário do Brasil", "Jesuítas missionários e mártires das reduções, anunciaram o Evangelho entre povos indígenas na região do Rio da Prata.", "CNBB · Próprio dos Santos do Brasil"),
    FixedCelebration(11, 21, "Apresentação da Bem-aventurada Virgem Maria", "Memória", "Calendário Romano Geral", "A tradição contempla Maria apresentada a Deus desde a infância e inteiramente disponível à sua vontade.", "Calendário Romano Geral"),
    FixedCelebration(11, 22, "Santa Cecília", "Memória", "Calendário Romano Geral", "Virgem e mártir romana, venerada como padroeira da música e dos músicos.", "Calendário Romano Geral"),
    FixedCelebration(11, 24, "Santo André Dung-Lac e companheiros mártires", "Memória", "Calendário Romano Geral", "Sacerdotes e leigos vietnamitas que testemunharam a fé cristã durante perseguições.", "Calendário Romano Geral"),
    FixedCelebration(11, 25, "Santa Catarina de Alexandria", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Virgem e mártir venerada desde a Antiguidade, associada à sabedoria e à defesa da fé.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(11, 27, "Nossa Senhora das Graças", "Recordação devocional", "Devoção mariana", "Recorda as aparições de Nossa Senhora a Santa Catarina Labouré em 1830 e a difusão da Medalha Milagrosa.", "Tradição devocional mariana"),
    FixedCelebration(11, 30, "Santo André, apóstolo", "Festa", "Calendário Romano Geral", "Irmão de Pedro e primeiro chamado por Jesus segundo o Evangelho de João; anunciou o Messias ao irmão.", "Calendário Romano Geral"),

    // DECEMBER
    FixedCelebration(12, 1, "Santo Elói", "Recordação hagiográfica", "Recordação ampliada", "Bispo e artesão franco, conhecido pela honestidade profissional, pela caridade e pela atenção aos pobres.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(12, 2, "Santa Bibiana", "Recordação hagiográfica", "Recordação ampliada", "Virgem e mártir romana, venerada desde a Antiguidade por sua fidelidade a Cristo.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(12, 4, "Santa Bárbara", "Recordação hagiográfica", "Recordação ampliada", "Virgem mártir venerada na tradição cristã oriental e ocidental, símbolo de firmeza na fé.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(12, 5, "São Sabas", "Recordação hagiográfica", "Recordação ampliada", "Abade da Palestina, organizou comunidades monásticas e se tornou referência para o monaquismo oriental.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(12, 11, "São Dâmaso I", "Recordação hagiográfica", "Recordação ampliada", "Papa do século IV, promoveu a veneração dos mártires e incentivou São Jerônimo na tradução da Bíblia.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(12, 15, "Santa Nina", "Recordação hagiográfica", "Recordação ampliada", "Missionária venerada na Geórgia, associada à evangelização do povo georgiano no século IV.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(12, 16, "Santa Adelaide", "Recordação hagiográfica", "Recordação ampliada", "Imperatriz do Sacro Império, usou sua influência para apoiar mosteiros, obras de caridade e a missão da Igreja.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(12, 17, "Santa Olímpia", "Recordação hagiográfica", "Recordação ampliada", "Diaconisa de Constantinopla, amiga de São João Crisóstomo, apoiou os pobres e a vida da Igreja.", "Arquidiocese de Belo Horizonte · Santo do Dia"),
    FixedCelebration(12, 1, "São Charles de Foucauld", "Memória facultativa", "Calendário Romano Geral", "Sacerdote e eremita, escolheu viver entre os pobres do Saara como irmão universal.", "Calendário Romano Geral"),
    FixedCelebration(12, 3, "São Francisco Xavier", "Memória", "Calendário Romano Geral", "Jesuíta missionário, anunciou o Evangelho na Índia, no Sudeste Asiático e no Japão.", "Calendário Romano Geral"),
    FixedCelebration(12, 4, "São João Damasceno", "Memória facultativa", "Calendário Romano Geral", "Monge e doutor da Igreja, defendeu a veneração das imagens sagradas e transmitiu a teologia oriental.", "Calendário Romano Geral"),
    FixedCelebration(12, 6, "São Nicolau", "Recordação hagiográfica", "Recordação ampliada", "Bispo de Mira venerado pela caridade e pela proteção aos necessitados; sua figura inspirou tradições populares.", "Tradição hagiográfica"),
    FixedCelebration(12, 7, "Santo Ambrósio", "Memória", "Calendário Romano Geral", "Bispo e doutor da Igreja, pastor de Milão e mestre de Santo Agostinho.", "Calendário Romano Geral"),
    FixedCelebration(12, 8, "Imaculada Conceição da Bem-aventurada Virgem Maria", "Solenidade", "Calendário Romano Geral", "Celebra que Maria, por singular graça de Deus, foi preservada do pecado original desde sua concepção.", "Calendário Romano Geral"),
    FixedCelebration(12, 9, "São Juan Diego", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Leigo indígena ligado às aparições de Nossa Senhora de Guadalupe no México, em 1531.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(12, 10, "Bem-aventurada Virgem Maria de Loreto", "Memória facultativa", "Calendário Universal (atualização publicada pela CNBB)", "Recorda a tradição da Santa Casa de Loreto, ligada à vida de Jesus, Maria e José.", "CNBB · Calendário Universal (3ª edição do Missal)"),
    FixedCelebration(12, 12, "Nossa Senhora de Guadalupe", "Recordação devocional", "Devoção mariana", "Padroeira da América, recorda as aparições a São Juan Diego e a mensagem de proximidade de Maria aos povos.", "Tradição devocional mariana"),
    FixedCelebration(12, 13, "Santa Luzia", "Memória", "Calendário Romano Geral", "Virgem e mártir de Siracusa, venerada desde a Antiguidade como testemunha de Cristo.", "Calendário Romano Geral"),
    FixedCelebration(12, 14, "São João da Cruz", "Memória", "Calendário Romano Geral", "Carmelita, doutor da Igreja e mestre da vida espiritual, escreveu sobre a purificação e a união com Deus.", "Calendário Romano Geral"),
    FixedCelebration(12, 21, "São Pedro Canísio", "Recordação hagiográfica", "Recordação ampliada", "Jesu­íta e doutor da Igreja, dedicou-se à catequese e à renovação da fé católica na Europa.", "Tradição jesuíta"),
    FixedCelebration(12, 22, "Santa Francisca Xavier Cabrini", "Recordação hagiográfica", "Martirológio Romano · santo do dia", "Missionária italiana, fundadora das Missionárias do Sagrado Coração de Jesus e padroeira dos migrantes. Sua memória hagiográfica não altera o grau litúrgico da féria do Advento.", "Vatican News · Canção Nova · Arquidioceses do Brasil"),
    FixedCelebration(12, 23, "São João Câncio", "Recordação hagiográfica", "Recordação ampliada", "Sacerdote polonês, professor e exemplo de humildade, caridade e vida acadêmica.", "Tradição hagiográfica"),
    FixedCelebration(12, 25, "Natal do Senhor", "Solenidade", "Calendário Romano Geral", "A Igreja celebra o nascimento de Jesus Cristo, o Verbo eterno que se fez homem para nossa salvação.", "CNBB · Calendário 2026"),
    FixedCelebration(12, 26, "Santo Estêvão, primeiro mártir", "Festa", "Calendário Romano Geral", "Diácono da Igreja de Jerusalém, testemunhou Cristo até a morte e perdoou seus perseguidores.", "Calendário Romano Geral"),
    FixedCelebration(12, 27, "São João, apóstolo e evangelista", "Festa", "Calendário Romano Geral", "Discípulo amado, testemunha da vida de Jesus e autor do quarto Evangelho segundo a tradição.", "Calendário Romano Geral"),
    FixedCelebration(12, 28, "Santos Inocentes", "Festa", "Calendário Romano Geral", "Crianças mortas por ordem de Herodes, veneradas como mártires por Cristo.", "Calendário Romano Geral"),
    FixedCelebration(12, 29, "Santo Tomás Becket", "Recordação hagiográfica", "Recordação ampliada", "Arcebispo de Cantuária e mártir, morto por defender a liberdade da Igreja diante do poder régio.", "Tradição hagiográfica"),
    FixedCelebration(12, 31, "São Silvestre I", "Recordação hagiográfica", "Recordação ampliada", "Papa do século IV, seu pontificado coincidiu com a paz concedida aos cristãos no Império Romano.", "Tradição hagiográfica")
)

private fun easterSunday(year: Int): LocalDate {
    // Meeus/Jones/Butcher Gregorian computus.
    val a = year % 19
    val b = year / 100
    val c = year % 100
    val d = b / 4
    val e = b % 4
    val f = (b + 8) / 25
    val g = (b - f + 1) / 3
    val h = (19 * a + b - d - g + 15) % 30
    val i = c / 4
    val k = c % 4
    val l = (32 + 2 * e + 2 * i - h - k) % 7
    val m = (a + 11 * h + 22 * l) / 451
    val month = (h + l - 7 * m + 114) / 31
    val day = ((h + l - 7 * m + 114) % 31) + 1
    return LocalDate.of(year, month, day)
}

private fun nextSundayOrSame(date: LocalDate): LocalDate = date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

private fun movableCelebrations(year: Int): List<LiturgicalEvent> {
    val easter = easterSunday(year)
    val ashWednesday = easter.minusDays(46)
    val palmSunday = easter.minusDays(7)
    val holyThursday = easter.minusDays(3)
    val goodFriday = easter.minusDays(2)
    val holySaturday = easter.minusDays(1)
    val epiphany = nextSundayOrSame(LocalDate.of(year, 1, 2))
    val baptism = if (epiphany.dayOfMonth >= 7) epiphany.plusDays(1) else epiphany.plusDays(7)
    val ascension = easter.plusDays(42) // transferred to Sunday in Brazil
    val pentecost = easter.plusDays(49)
    val motherOfChurch = pentecost.plusDays(1)
    val trinity = easter.plusDays(56)
    val corpusChristi = easter.plusDays(60)
    val sacredHeart = easter.plusDays(68)
    val advent = nextSundayOrSame(LocalDate.of(year, 11, 27))
    val christKing = advent.minusDays(7)
    val peterPaul = nextSundayOrSame(LocalDate.of(year, 6, 29))
    val assumption = nextSundayOrSame(LocalDate.of(year, 8, 15))
    // In Brazil, All Saints is normally transferred to the following Sunday.
    // If 2 November falls on Sunday, it remains on 1 November to avoid
    // colliding with the Commemoration of All the Faithful Departed.
    val allSaints = if (LocalDate.of(year, 11, 2).dayOfWeek == DayOfWeek.SUNDAY) {
        LocalDate.of(year, 11, 1)
    } else {
        nextSundayOrSame(LocalDate.of(year, 11, 1))
    }
    val holyFamily = (26..31).map { LocalDate.of(year, 12, it) }
        .firstOrNull { it.dayOfWeek == DayOfWeek.SUNDAY } ?: LocalDate.of(year, 12, 30)

    fun event(date: LocalDate, title: String, rank: String, description: String) =
        LiturgicalEvent(date, title, rank, "Ciclo litúrgico", description, "Cômputo litúrgico · Páscoa gregoriana")

    return listOf(
        event(epiphany, "Epifania do Senhor", "Solenidade", "Jesus manifesta-se a todos os povos, representados pelos Magos do Oriente. No Brasil, a celebração é transferida para o domingo entre 2 e 8 de janeiro."),
        event(baptism, "Batismo do Senhor", "Festa", "No Jordão, Jesus é manifestado como Filho amado do Pai e inicia publicamente sua missão."),
        event(ashWednesday, "Quarta-feira de Cinzas", "Dia litúrgico especial", "Início da Quaresma: a Igreja convida à conversão, à oração, ao jejum e à caridade."),
        event(palmSunday, "Domingo de Ramos e da Paixão do Senhor", "Domingo da Quaresma", "A Igreja recorda a entrada de Jesus em Jerusalém e proclama a Paixão do Senhor."),
        event(holyThursday, "Quinta-feira Santa — Ceia do Senhor", "Tríduo Pascal", "Na Missa da Ceia do Senhor, recordam-se a instituição da Eucaristia e do sacerdócio ministerial e o mandamento do amor."),
        event(goodFriday, "Sexta-feira da Paixão do Senhor", "Tríduo Pascal", "A Igreja contempla a entrega de Cristo na Cruz; não se celebra a Eucaristia neste dia."),
        event(holySaturday, "Sábado Santo", "Tríduo Pascal", "A Igreja permanece junto ao sepulcro, em silêncio e esperança, aguardando a Vigília Pascal."),
        event(easter, "Domingo da Páscoa da Ressurreição do Senhor", "Solenidade das solenidades", "Cristo ressuscitou! A Ressurreição é o centro da fé cristã e de todo o Ano Litúrgico."),
        event(easter.plusDays(7), "Domingo da Divina Misericórdia", "Domingo do Tempo Pascal", "Segundo Domingo da Páscoa, dedicado à contemplação da misericórdia de Cristo ressuscitado."),
        event(ascension, "Ascensão do Senhor", "Solenidade", "Jesus ressuscitado sobe ao Céu e envia os discípulos a testemunhar o Evangelho. No Brasil, celebra-se no domingo seguinte ao sexto domingo da Páscoa."),
        event(pentecost, "Pentecostes", "Solenidade", "O Espírito Santo desce sobre os apóstolos e manifesta a Igreja ao mundo."),
        event(motherOfChurch, "Bem-aventurada Virgem Maria, Mãe da Igreja", "Memória", "Na segunda-feira depois de Pentecostes, a Igreja contempla a maternidade espiritual de Maria sobre os discípulos de Cristo."),
        event(trinity, "Santíssima Trindade", "Solenidade", "A Igreja adora o único Deus, Pai, Filho e Espírito Santo."),
        event(corpusChristi, "Santíssimo Corpo e Sangue de Cristo — Corpus Christi", "Solenidade", "A Igreja celebra a presença real de Cristo na Eucaristia e o acompanha em procissão pública."),
        event(sacredHeart, "Sagrado Coração de Jesus", "Solenidade", "Contempla o amor de Cristo, cujo Coração aberto na Cruz é fonte de vida e misericórdia."),
        event(christKing, "Nosso Senhor Jesus Cristo, Rei do Universo", "Solenidade", "Último domingo do Ano Litúrgico: Cristo é celebrado como Senhor da história e Rei de toda a criação."),
        event(advent, "1º Domingo do Advento", "Domingo do Advento", "Início de um novo Ano Litúrgico e tempo de vigilância e preparação para a vinda do Senhor."),
        event(peterPaul, "São Pedro e São Paulo, apóstolos", "Solenidade", "Dois pilares da Igreja: Pedro, testemunha da fé e princípio de unidade; Paulo, apóstolo enviado aos povos. No Brasil, a solenidade é transferida para o domingo."),
        event(assumption, "Assunção da Bem-aventurada Virgem Maria", "Solenidade", "Maria, preservada por Deus e unida plenamente à vitória de Cristo, é elevada em corpo e alma à glória celeste; no Brasil, a celebração é transferida para o domingo."),
        event(allSaints, "Todos os Santos", "Solenidade", "A Igreja celebra a multidão dos santos conhecidos e desconhecidos, sinal da vocação universal à santidade."),
        event(LocalDate.of(year, 11, 2), "Comemoração de Todos os Fiéis Defuntos", "Comemoração litúrgica", "A Igreja reza pelos fiéis falecidos e confia-os à misericórdia de Deus; esta comemoração não é uma celebração de santos, mas integra o calendário litúrgico."),
        event(holyFamily, "Sagrada Família de Jesus, Maria e José", "Festa", "A família de Nazaré é apresentada como escola de amor, fidelidade, trabalho e confiança em Deus."),
        LiturgicalEvent(
            LocalDate.of(year, 11, 9),
            "Recordação dos santos e testemunhos de santidade do próprio território",
            "Recordação pastoral",
            "Recordação pastoral local",
            "Proposta pastoral para que dioceses recordem santos, beatos, veneráveis e servos de Deus ligados à sua história, inclusive aqueles que não possuem memória litúrgica própria. Esta recordação não cria uma celebração litúrgica universal nem altera o grau do dia.",
            "CNBB · Orientações de 5 de setembro de 2025; carta do Papa Francisco de novembro de 2024"
        )
    )
}

private fun buildLiturgicalEvents(year: Int): List<LiturgicalEvent> {
    val fixed = fixedCelebrations.mapNotNull { celebration ->
        runCatching {
            LiturgicalEvent(
                LocalDate.of(year, celebration.month, celebration.day),
                celebration.title,
                celebration.rank,
                celebration.scope,
                celebration.description,
                celebration.source
            )
        }.getOrNull()
    }
    return (fixed + movableCelebrations(year))
        .distinctBy { "${it.date}|${it.title}" }
        .sortedWith(compareBy<LiturgicalEvent>({ it.date }, { rankOrder(it.rank) }, { it.title }))
}

private fun rankOrder(rank: String): Int = when {
    rank.contains("Solenidade") -> 0
    rank == "Festa" -> 1
    rank.contains("Tríduo") -> 2
    rank.contains("Domingo") -> 3
    rank == "Memória" || rank == "Memória litúrgica local" -> 4
    rank.contains("Memória facultativa") -> 5
    rank.contains("Próprio") -> 6
    else -> 7
}

private fun matchesLiturgicalFilter(event: LiturgicalEvent, filter: String): Boolean = when (filter) {
    "Solenidades" -> event.rank.contains("Solenidade")
    "Festas" -> event.rank == "Festa"
    "Memórias" -> event.rank.contains("Memória")
    "Recordações" -> event.scope.contains("Recordação") || event.rank.contains("Recordação")
    "Brasil" -> event.scope.contains("Brasil") || event.scope.contains("Calendário local")
    else -> true
}

private fun adventStart(year: Int): LocalDate =
    nextSundayOrSame(LocalDate.of(year, 11, 27))

private fun epiphanyDate(year: Int): LocalDate =
    nextSundayOrSame(LocalDate.of(year, 1, 2))

private fun baptismOfLord(year: Int): LocalDate {
    val epiphany = epiphanyDate(year)
    return if (epiphany.dayOfMonth >= 7) epiphany.plusDays(1) else epiphany.plusDays(7)
}

private fun ashWednesday(year: Int): LocalDate = easterSunday(year).minusDays(46)

private fun liturgicalSeason(date: LocalDate): String {
    val year = date.year
    val easter = easterSunday(year)
    val holyThursday = easter.minusDays(3)
    val advent = adventStart(year)
    return when {
        date.monthValue == 12 && date.dayOfMonth >= 25 -> "Tempo do Natal"
        date.monthValue == 1 && date <= baptismOfLord(year) -> "Tempo do Natal"
        date >= advent && date < LocalDate.of(year, 12, 25) -> "Advento"
        date >= holyThursday && date < easter -> "Tríduo Pascal"
        date >= easter && date <= easter.plusDays(49) -> "Tempo Pascal"
        date >= ashWednesday(year) && date < holyThursday -> "Quaresma"
        else -> "Tempo Comum"
    }
}

/** The liturgical year begins with the First Sunday of Advent, not on 1 January. */
private fun liturgicalYearStart(date: LocalDate): Int =
    if (date >= adventStart(date.year)) date.year else date.year - 1

/**
 * Sunday readings follow the A/B/C cycle. The 2025-26 liturgical year is A;
 * 2026-27 is B; 2027-28 is C. Weekday readings alternate I/II.
 */
private fun liturgicalCycleLabel(date: LocalDate): String {
    val startYear = liturgicalYearStart(date)
    val sundayCycle = when (Math.floorMod(startYear - 2025, 3)) {
        0 -> "A"
        1 -> "B"
        else -> "C"
    }
    val weekdayCycle = if (date.year % 2 == 0) "II" else "I"
    return "Domingos: Ano $sundayCycle · Dias de semana: Ano $weekdayCycle"
}

private fun ordinalWeek(number: Int): String = "${number}ª"

private fun ordinaryTimeWeek(date: LocalDate): Int {
    val baptism = baptismOfLord(date.year)
    val ash = ashWednesday(date.year)
    if (date < ash) {
        val firstWeekday = baptism.plusDays(1)
        val elapsed = ChronoUnit.DAYS.between(firstWeekday, date).toInt().coerceAtLeast(0)
        val week = elapsed / 7 + 1
        return (week + if (date.dayOfWeek == DayOfWeek.SUNDAY) 1 else 0).coerceIn(1, 34)
    }

    val christTheKing = adventStart(date.year).minusDays(7)
    val currentSunday = date.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
    val weeksRemaining = (ChronoUnit.DAYS.between(currentSunday, christTheKing).toInt() / 7).coerceAtLeast(0)
    return (34 - weeksRemaining).coerceIn(1, 34)
}

private fun liturgicalWeekLabel(date: LocalDate): String {
    val season = liturgicalSeason(date)
    val year = date.year
    return when (season) {
        "Advento" -> {
            val week = (ChronoUnit.DAYS.between(adventStart(year), date).toInt() / 7 + 1).coerceIn(1, 4)
            "${ordinalWeek(week)} semana do Advento"
        }
        "Quaresma" -> {
            val week = (ChronoUnit.DAYS.between(ashWednesday(year), date).toInt() / 7 + 1).coerceIn(1, 6)
            "${ordinalWeek(week)} semana da Quaresma"
        }
        "Tríduo Pascal" -> "Tríduo Pascal"
        "Tempo Pascal" -> {
            val week = (ChronoUnit.DAYS.between(easterSunday(year), date).toInt() / 7 + 1).coerceIn(1, 7)
            "${ordinalWeek(week)} semana do Tempo Pascal"
        }
        "Tempo do Natal" -> {
            val isOctave = (date.monthValue == 12 && date.dayOfMonth >= 25) ||
                (date.monthValue == 1 && date.dayOfMonth == 1)
            if (isOctave) "Oitava do Natal" else "Tempo do Natal"
        }
        else -> "${ordinalWeek(ordinaryTimeWeek(date))} semana do Tempo Comum"
    }
}

private fun liturgicalColorInfo(date: LocalDate): Pair<String, Color> {
    val year = date.year
    val easter = easterSunday(year)
    val palmSunday = easter.minusDays(7)
    val holyThursday = easter.minusDays(3)
    val goodFriday = easter.minusDays(2)
    val pentecost = easter.plusDays(49)
    val advent = adventStart(year)
    val thirdSundayAdvent = advent.plusDays(14)
    val fourthSundayLent = easter.minusDays(21)
    val season = liturgicalSeason(date)

    if (date == palmSunday || date == goodFriday || date == pentecost) {
        return "Vermelho" to Color(0xFFB3261E)
    }
    if (date == thirdSundayAdvent || date == fourthSundayLent) {
        return "Rosa (facultativo)" to Color(0xFFD79AA8)
    }

    val principalCelebration = buildLiturgicalEvents(year).firstOrNull {
        it.date == date && (it.rank.contains("Solenidade") || it.rank == "Festa" || it.rank == "Memória")
    }
    if (principalCelebration != null) {
        val isMartyr = principalCelebration.title.contains("mártir", ignoreCase = true) ||
            principalCelebration.description.contains("mártir", ignoreCase = true)
        return if (isMartyr) {
            "Vermelho" to Color(0xFFB3261E)
        } else {
            "Branco" to Color(0xFFF7F1E3)
        }
    }

    return when (season) {
        "Advento", "Quaresma" -> "Roxo" to Color(0xFF76518C)
        "Tríduo Pascal" -> when (date) {
            holyThursday -> "Branco (Missa da Ceia)" to Color(0xFFF7F1E3)
            goodFriday -> "Vermelho" to Color(0xFFB3261E)
            else -> "Branco (Vigília Pascal)" to Color(0xFFF7F1E3)
        }
        "Tempo do Natal", "Tempo Pascal" -> "Branco" to Color(0xFFF7F1E3)
        else -> "Verde" to Color(0xFF477A52)
    }
}

@Composable
internal fun LiturgicalCalendarScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Tudo") }
    var activePage by remember { mutableStateOf<String?>(null) }
    val events = remember(month.year) { buildLiturgicalEvents(month.year) }
    val eventsByDate = remember(events) { events.groupBy { it.date } }
    val monthEvents = remember(events, month) { events.filter { YearMonth.from(it.date) == month } }
    val searchResults = remember(events, search, filter) {
        events.filter { event ->
            (search.isBlank() || event.title.contains(search.trim(), ignoreCase = true) || event.description.contains(search.trim(), ignoreCase = true)) &&
                matchesLiturgicalFilter(event, filter)
        }
    }
    val monthGrid = remember(month) {
        val first = month.atDay(1)
        val leading = first.dayOfWeek.value % 7 // Sunday = 0
        val total = ((leading + month.lengthOfMonth() + 6) / 7) * 7
        (0 until total).map { index ->
            val day = index - leading + 1
            if (day in 1..month.lengthOfMonth()) month.atDay(day) else null
        }
    }
    val locale = Locale("pt", "BR")
    val monthTitle = month.atDay(1).month.getDisplayName(java.time.format.TextStyle.FULL, locale)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
    val selectedEvents = eventsByDate[selectedDate].orEmpty().filter { matchesLiturgicalFilter(it, filter) }
    val filteredMonthEvents = monthEvents.filter { matchesLiturgicalFilter(it, filter) }

    if (activePage == "causes") {
        SaintsAndCausesScreen(modifier = modifier, onBack = { activePage = null })
    } else if (activePage != null) {
        val saintPage = activePage == "saint"
        val sourceUrl = if (saintPage) {
            "https://www.vaticannews.va/pt/santo-do-dia/${selectedDate.monthValue.toString().padStart(2, '0')}/${selectedDate.dayOfMonth.toString().padStart(2, '0')}.html"
        } else {
            "https://a12.com/deusconosco/$selectedDate/"
        }
        DailyLiturgyWebPage(
            title = if (saintPage) "Santo do dia" else "Liturgia diária",
            selectedDate = selectedDate,
            url = sourceUrl,
            isSaintPage = saintPage,
            onBack = { activePage = null }
        )
    } else {
        Scaffold(containerColor = CalendarIvory) { scaffoldPadding ->
        LazyColumn(
            modifier = modifier.fillMaxSize().padding(scaffoldPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = CalendarWine)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("VIRTUS · VIDA LITÚRGICA", color = CalendarWine, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Text("Calendário litúrgico", color = CalendarInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("Solenidades, festas, memórias e testemunhos de santos ao longo do ano.", color = CalendarMuted, fontSize = 13.sp)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = CalendarWine), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("TEMPO LITÚRGICO DESTA DATA", color = CalendarGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Text(liturgicalWeekLabel(selectedDate), color = CalendarIvory, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        val colourInfo = liturgicalColorInfo(selectedDate)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(colourInfo.second))
                            Text("Cor litúrgica: ${colourInfo.first}", color = CalendarIvory.copy(alpha = .9f), fontSize = 12.sp)
                        }
                        Text(liturgicalCycleLabel(selectedDate), color = CalendarIvory.copy(alpha = .82f), fontSize = 11.sp)
                        Text("O Ano Litúrgico começa no Advento e organiza a celebração do mistério de Cristo.", color = CalendarIvory.copy(alpha = .82f), fontSize = 12.sp)
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = CalendarPaper), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            IconButton(onClick = {
                                month = month.minusMonths(1)
                                selectedDate = month.atDay(1)
                            }) { Icon(Icons.Default.ChevronLeft, contentDescription = "Mês anterior", tint = CalendarWine) }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(monthTitle, color = CalendarInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                                Text(month.year.toString(), color = CalendarMuted, fontSize = 12.sp)
                            }
                            IconButton(onClick = {
                                month = month.plusMonths(1)
                                selectedDate = month.atDay(1)
                            }) { Icon(Icons.Default.ChevronRight, contentDescription = "Próximo mês", tint = CalendarWine) }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            listOf("D", "S", "T", "Q", "Q", "S", "S").forEach { label ->
                                Text(label, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = CalendarMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        monthGrid.chunked(7).forEach { week ->
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                week.forEach { date ->
                                    if (date == null) {
                                        Box(Modifier.weight(1f).aspectRatio(1f))
                                    } else {
                                        val dayEvents = eventsByDate[date].orEmpty()
                                        val isSelected = date == selectedDate
                                        val isToday = date == LocalDate.now()
                                        Column(
                                            modifier = Modifier.weight(1f).aspectRatio(1f)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(if (isSelected) CalendarWine else Color.Transparent)
                                                .clickable {
                                                    selectedDate = date
                                                    search = ""
                                                    if (month != YearMonth.from(date)) month = YearMonth.from(date)
                                                }
                                                .padding(vertical = 5.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                date.dayOfMonth.toString(),
                                                color = if (isSelected) CalendarIvory else if (isToday) CalendarWine else CalendarInk,
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                            )
                                            if (dayEvents.isNotEmpty()) {
                                                Spacer(Modifier.height(3.dp))
                                                Box(Modifier.size(5.dp).background(if (isSelected) CalendarGold else CalendarWine, CircleShape))
                                            } else {
                                                Spacer(Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        TextButton(onClick = {
                            selectedDate = LocalDate.now()
                            month = YearMonth.now()
                            search = ""
                        }, modifier = Modifier.align(Alignment.End)) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Ir para hoje")
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(selectedDate.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", locale)).replaceFirstChar { it.titlecase(locale) }, color = CalendarInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("${selectedEvents.size} celebração(ões) ou recordação(ões) cadastrada(s)", color = CalendarMuted, fontSize = 11.sp)
                }
            }
            item {
                SaintOfDayCard(
                    date = selectedDate,
                    onOpen = { activePage = "saint" }
                )
            }
            item {
                DailyLiturgyGuideCard(
                    date = selectedDate,
                    onOpenCompleteLiturgy = { activePage = "liturgy" }
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { activePage = "causes" },
                    colors = CardDefaults.cardColors(containerColor = CalendarWine),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(15.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("BEATOS, VENERÁVEIS E CAUSAS", color = CalendarGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Text("Conheça testemunhos de santidade", color = CalendarIvory, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text("Consulte beatos, veneráveis e causas em andamento, com o estado reconhecido pela Igreja e fontes de referência.", color = CalendarIvory.copy(alpha = .84f), fontSize = 12.sp)
                    }
                }
            }
            item {
                Text("Encontre uma solenidade, festa, memória ou santo", color = CalendarInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Buscar no calendário litúrgico") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Tudo", "Solenidades", "Festas", "Memórias", "Brasil", "Recordações").forEach { option ->
                        FilterChip(selected = filter == option, onClick = { filter = option }, label = { Text(option, fontSize = 11.sp) })
                    }
                }
            }
            if (search.isNotBlank()) {
                item {
                    Text("Resultados da busca (${searchResults.size})", color = CalendarInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
                if (searchResults.isEmpty()) {
                    item { CalendarEmptyCard("Nenhum resultado encontrado", "Tente outro nome ou remova o filtro selecionado.") }
                } else {
                    items(searchResults, key = { "search-${it.date}-${it.title}" }) { event ->
                        LiturgicalEventCard(event = event, onClick = {
                            selectedDate = event.date
                            month = YearMonth.from(event.date)
                            search = ""
                        })
                    }
                }
            } else {
                if (selectedEvents.isEmpty()) {
                    item { CalendarEmptyCard("Nenhuma celebração oficial ou recordação local cadastrada nesta data para esta base", "Consulte também o Santo do Dia: a página traz a memória hagiográfica, imagem e breve vida do santo, sem confundir essa recordação com o grau litúrgico da Missa.") }
                } else {
                    items(selectedEvents, key = { "selected-${it.date}-${it.title}" }) { event ->
                        LiturgicalEventCard(event = event)
                    }
                }
                if (filteredMonthEvents.any { it.date != selectedDate }) {
                    item {
                        Text("Outras celebrações de $monthTitle", color = CalendarInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    }
                    items(filteredMonthEvents.filter { it.date != selectedDate }.take(12), key = { "month-${it.date}-${it.title}" }) { event ->
                        LiturgicalEventCard(event = event, compact = true, onClick = {
                            selectedDate = event.date
                        })
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFECE2D3)), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Como interpretar o calendário", color = CalendarWine, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Solenidade, festa e memória indicam graus litúrgicos. 'Próprio do Brasil' identifica uma inscrição no calendário próprio nacional, mas não substitui a classificação oficial do Missal. 'Recordação hagiográfica' reúne outros santos para devoção e estudo; não significa uma celebração obrigatória na Missa.", color = CalendarInk, fontSize = 11.sp)
                        Text("Calendário-base: Brasil. O calendário local de uma diocese, ordem ou congregação pode acrescentar celebrações próprias. Registros pastorais e do Martirológio não devem ser confundidos com memórias obrigatórias na Missa.", color = CalendarMuted, fontSize = 11.sp)
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
    }
}

@Composable
private fun SaintOfDayCard(
    date: LocalDate,
    onOpen: () -> Unit
) {
    val context = LocalContext.current
    val locale = Locale("pt", "BR")
    val dateLabel = date.format(java.time.format.DateTimeFormatter.ofPattern("d 'de' MMMM", locale))
    Card(colors = CardDefaults.cardColors(containerColor = CalendarPaper), shape = RoundedCornerShape(18.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("SANTO DO DIA", color = CalendarGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text("Santos e testemunhos de santidade · $dateLabel", color = CalendarInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Consulte a imagem, a biografia breve e a memória hagiográfica correspondente a esta data. O santo do dia é apresentado separadamente do grau litúrgico celebrado na Missa.",
                color = CalendarInk.copy(alpha = .76f),
                fontSize = 12.sp
            )
            Button(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
                Text("Ver imagem e história do santo")
            }
            TextButton(
                onClick = { openExternal(context, "https://santo.cancaonova.com/santos/") },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Consultar também a Canção Nova")
            }
        }
    }
}

@Composable
private fun DailyLiturgyGuideCard(
    date: LocalDate,
    onOpenCompleteLiturgy: () -> Unit
) {
    val context = LocalContext.current
    val steps = listOf(
        "Preparar o coração: faça o sinal da Cruz e peça a luz do Espírito Santo.",
        "Primeira leitura: leia com atenção e perceba o que Deus comunica ao seu povo.",
        "Salmo responsorial: reze a resposta e transforme-a em oração.",
        "Segunda leitura: acompanhe-a quando estiver prevista para a celebração do dia.",
        "Evangelho: leia devagar, reconheça a presença de Cristo e acolha sua Palavra.",
        "Silêncio e resposta: medite, converse com Deus e escolha um propósito concreto."
    )
    var completed by remember(date) { mutableStateOf(emptySet<Int>()) }
    val progress = completed.size.toFloat() / steps.size.toFloat()

    Card(colors = CardDefaults.cardColors(containerColor = CalendarPaper), shape = RoundedCornerShape(18.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("LITURGIA DIÁRIA", color = CalendarGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text("Reze com a Igreja neste dia", color = CalendarInk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Acompanhe a primeira leitura, o salmo, a segunda leitura quando houver e o Evangelho. A página diária também informa a cor e a celebração do dia.",
                color = CalendarInk.copy(alpha = .76f),
                fontSize = 12.sp
            )
            Text("${completed.size} de ${steps.size} etapas concluídas", color = CalendarWine, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
            steps.forEachIndexed { index, step ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = index in completed,
                        onCheckedChange = { checked ->
                            completed = if (checked) completed + index else completed - index
                        }
                    )
                    Text(step, color = CalendarInk, fontSize = 12.sp, modifier = Modifier.weight(1f))
                }
            }
            Button(onClick = onOpenCompleteLiturgy, modifier = Modifier.fillMaxWidth()) {
                Text("Abrir leituras completas de $date")
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextButton(onClick = {
                    openExternal(context, "https://liturgia.cancaonova.com/pb/liturgia/")
                }) { Text("Canção Nova") }
                TextButton(onClick = {
                    openAppOrStore(context, "com.capelaapp", "https://play.google.com/store/apps/details?id=com.capelaapp")
                }) { Text("Capela · MBC") }
                TextButton(onClick = {
                    openAppOrStore(context, "com.cancaonova.liturgia", "https://play.google.com/store/apps/details?id=com.cancaonova.liturgia")
                }) { Text("App Canção Nova") }
            }
            Text(
                "As leituras completas são abertas nas fontes. O VIRTUS não copia versões bíblicas protegidas para uma base fixa; assim o conteúdo pode acompanhar a atualização diária dos editores.",
                color = CalendarMuted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun LiturgicalEventCard(
    event: LiturgicalEvent,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val accent = when {
        event.rank.contains("Solenidade") -> CalendarWine
        event.rank == "Festa" -> CalendarGold
        event.rank.contains("Tríduo") -> CalendarWine
        else -> Color(0xFF8A7668)
    }
    Card(
        modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        colors = CardDefaults.cardColors(containerColor = CalendarPaper),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(if (compact) 12.dp else 15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(Modifier.size(7.dp).background(accent, CircleShape))
                Text(event.rank.uppercase(), color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .6.sp)
                Spacer(Modifier.weight(1f))
                Text(event.date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")), color = CalendarMuted, fontSize = 10.sp)
            }
            Text(event.title, color = CalendarInk, fontSize = if (compact) 13.sp else 16.sp, fontWeight = FontWeight.SemiBold)
            if (!compact) {
                Text(event.description, color = CalendarInk.copy(alpha = .78f), fontSize = 12.sp)
                Text("${event.scope} · Fonte: ${event.source}", color = CalendarMuted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun CalendarEmptyCard(title: String, description: String) {
    Card(colors = CardDefaults.cardColors(containerColor = CalendarPaper), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = CalendarInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(description, color = CalendarMuted, fontSize = 11.sp)
        }
    }
}


@Composable
private fun SaintsAndCausesScreen(modifier: Modifier = Modifier, onBack: () -> Unit) {
    val context = LocalContext.current
    var filter by remember { mutableStateOf("Todos") }
    var search by remember { mutableStateOf("") }
    val filters = listOf("Todos", "Beatos", "Veneráveis", "Servos de Deus")
    val visible = remember(filter, search) {
        canonizationWitnesses.filter { entry ->
            val matchesStatus = when (filter) {
                "Beatos" -> entry.status == "Beata" || entry.status == "Beato" || entry.status == "Beatos"
                "Veneráveis" -> entry.status == "Venerável"
                "Servos de Deus" -> entry.status == "Servo de Deus"
                else -> true
            }
            matchesStatus && (
                search.isBlank() ||
                    entry.name.contains(search.trim(), ignoreCase = true) ||
                    entry.description.contains(search.trim(), ignoreCase = true)
                )
        }
    }

    Column(
        modifier = modifier.fillMaxSize().background(CalendarIvory)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 18.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = CalendarWine)
            }
            Column(Modifier.weight(1f)) {
                Text("VIRTUS · TESTEMUNHOS DE SANTIDADE", color = CalendarWine, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Beatos e causas", color = CalendarInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = CalendarWine), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("CAMINHOS DE SANTIDADE", color = CalendarGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Text("Testemunhos reconhecidos pela Igreja", color = CalendarIvory, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Beatos, veneráveis e servos de Deus são apresentados conforme a etapa reconhecida de cada causa. A venerabilidade reconhece virtudes heroicas; não equivale à beatificação ou à canonização.",
                            color = CalendarIvory.copy(alpha = .86f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Buscar por nome ou testemunho") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    filters.forEach { option ->
                        FilterChip(
                            selected = filter == option,
                            onClick = { filter = option },
                            label = { Text(option, fontSize = 11.sp) }
                        )
                    }
                }
            }
            item {
                Text("${visible.size} registro(s)", color = CalendarMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            if (visible.isEmpty()) {
                item {
                    CalendarEmptyCard("Nenhum registro encontrado", "Tente outro nome ou escolha outro filtro.")
                }
            } else {
                items(visible, key = { it.name }) { entry ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CalendarPaper),
                        shape = RoundedCornerShape(17.dp)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(entry.status.uppercase(), color = CalendarGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text(entry.name, color = CalendarInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(entry.referenceDate, color = CalendarWine, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text(entry.description, color = CalendarInk.copy(alpha = .78f), fontSize = 12.sp)
                            TextButton(
                                onClick = { openExternal(context, entry.sourceUrl) },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Fonte: ${entry.source}")
                            }
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFECE2D3)), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Uma distinção importante", color = CalendarWine, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "A presença nesta lista tem finalidade de formação e devoção. Ela não cria uma memória litúrgica nem altera o calendário da Missa. As celebrações próprias de dioceses, países e famílias religiosas devem seguir seus calendários aprovados.",
                            color = CalendarInk,
                            fontSize = 11.sp
                        )
                        Text(
                            "A lista é uma seleção inicial documentada e pode receber novas causas após conferência de seu estado oficial.",
                            color = CalendarMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

