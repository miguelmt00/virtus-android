package br.com.projetopessoal.assistente.ui

import java.time.DayOfWeek

internal enum class RosarySet(val displayName: String) {
    JOYFUL("Gozosos"),
    LUMINOUS("Luminosos"),
    SORROWFUL("Dolorosos"),
    GLORIOUS("Gloriosos")
}

internal data class RosaryMystery(
    val number: Int,
    val title: String,
    val meditation: String,
    val scripture: String,
    val imageAsset: String,
    val imageDescription: String
)

internal fun suggestedRosarySet(day: DayOfWeek): RosarySet = when (day) {
    DayOfWeek.MONDAY, DayOfWeek.SATURDAY -> RosarySet.JOYFUL
    DayOfWeek.TUESDAY, DayOfWeek.FRIDAY -> RosarySet.SORROWFUL
    DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY -> RosarySet.GLORIOUS
    DayOfWeek.THURSDAY -> RosarySet.LUMINOUS
}

internal val rosaryMysteries: Map<RosarySet, List<RosaryMystery>> = mapOf(
    RosarySet.JOYFUL to listOf(
        RosaryMystery(1, "A Anunciação do Anjo a Maria", "Contemple o sim livre e confiante de Maria ao chamado de Deus.", "Lucas 1, 26-38", "mystery_joyful_1", "The Annunciation: Archangel Gabriel appears to the Virgin Mary."),
        RosaryMystery(2, "A Visitação de Maria a Isabel", "Maria leva Jesus consigo e serve Isabel com alegria e humildade.", "Lucas 1, 39-56", "mystery_joyful_2", "The Visitation: Virgin Mary visits Elizabeth."),
        RosaryMystery(3, "O Nascimento de Jesus em Belém", "Adore o Filho de Deus que se faz pequeno e nasce por amor a nós.", "Lucas 2, 1-20", "mystery_joyful_3", "The Nativity of Jesus: baby Jesus in the manger with Mary and Joseph."),
        RosaryMystery(4, "A Apresentação de Jesus no Templo", "Com Maria e José, ofereça a Deus sua vida e acolha Jesus, luz das nações.", "Lucas 2, 22-40", "mystery_joyful_4", "The Presentation of Jesus at the Temple before Simeon."),
        RosaryMystery(5, "O Encontro do Menino Jesus no Templo", "Procure Jesus com perseverança e coloque a vontade do Pai no centro da vida.", "Lucas 2, 41-52", "mystery_joyful_5", "The Finding of Jesus in the Temple speaking with the teachers.")
    ),
    RosarySet.LUMINOUS to listOf(
        RosaryMystery(1, "O Batismo de Jesus no Jordão", "Recorde seu próprio Batismo e renove a disposição de viver como filho amado do Pai.", "Mateus 3, 13-17", "mystery_luminous_1", "The Baptism of Christ by John the Baptist in the Jordan River."),
        RosaryMystery(2, "A autorrevelação de Jesus nas Bodas de Caná", "Peça a Maria que o ajude a fazer tudo o que Jesus disser.", "João 2, 1-12", "mystery_luminous_2", "The Wedding at Cana: Jesus turns water into wine."),
        RosaryMystery(3, "O Anúncio do Reino de Deus e o convite à conversão", "Escute o chamado de Cristo à conversão e procure sinais concretos do Reino.", "Marcos 1, 14-15; Mateus 5, 1-12", "mystery_luminous_3", "Jesus preaching the Kingdom of God and teaching the crowds."),
        RosaryMystery(4, "A Transfiguração de Jesus", "Contemple a glória de Cristo e deixe que sua luz fortaleça sua fé nas provações.", "Lucas 9, 28-36", "mystery_luminous_4", "The Transfiguration of Christ before Peter James and John."),
        RosaryMystery(5, "A Instituição da Eucaristia", "Adore Jesus presente na Eucaristia e aprenda a oferecer a própria vida por amor.", "Lucas 22, 14-20; 1 Coríntios 11, 23-26", "mystery_luminous_5", "The Last Supper: Jesus institutes the Eucharist.")
    ),
    RosarySet.SORROWFUL to listOf(
        RosaryMystery(1, "A Agonia de Jesus no Horto das Oliveiras", "Una suas angústias à oração de Jesus: que prevaleça a vontade do Pai.", "Lucas 22, 39-46", "mystery_sorrowful_1", "The Agony in the Garden: Jesus praying in Gethsemane."),
        RosaryMystery(2, "A Flagelação de Jesus", "Contemple o amor de Cristo que suporta a violência sem deixar de amar.", "João 19, 1; Mateus 27, 26", "mystery_sorrowful_2", "The Flagellation of Christ before the crucifixion."),
        RosaryMystery(3, "A Coroação de Espinhos", "Peça a graça da humildade e permaneça fiel a Cristo, Rei cujo Reino não é deste mundo.", "Mateus 27, 27-31", "mystery_sorrowful_3", "The Crowning with Thorns: Jesus mocked and crowned with thorns."),
        RosaryMystery(4, "Jesus carrega a Cruz até o Calvário", "Caminhe com Jesus e ofereça a Ele suas cruzes, sem perder a esperança.", "Lucas 23, 26-32; João 19, 16-17", "mystery_sorrowful_4", "Christ carrying the cross on the way to Calvary."),
        RosaryMystery(5, "A Crucifixão e Morte de Jesus", "Permaneça aos pés da Cruz e acolha o amor que se entrega até o fim.", "João 19, 25-30; Lucas 23, 44-46", "mystery_sorrowful_5", "The Crucifixion of Jesus Christ at Calvary.")
    ),
    RosarySet.GLORIOUS to listOf(
        RosaryMystery(1, "A Ressurreição de Jesus", "Renove sua esperança: Cristo venceu a morte e abre para nós a vida nova.", "Lucas 24, 1-12; João 20, 1-18", "mystery_glorious_1", "The Resurrection of Jesus Christ emerging from the tomb."),
        RosaryMystery(2, "A Ascensão de Jesus ao Céu", "Viva com o coração voltado para o Céu e seja testemunha de Cristo no mundo.", "Atos 1, 6-11; Lucas 24, 50-53", "mystery_glorious_2", "The Ascension of Jesus Christ before the disciples."),
        RosaryMystery(3, "A Descida do Espírito Santo", "Peça os dons do Espírito Santo para anunciar o Evangelho com coragem e caridade.", "Atos 2, 1-13", "mystery_glorious_3", "Pentecost: the Holy Spirit descends upon Mary and the Apostles."),
        RosaryMystery(4, "A Assunção de Maria ao Céu", "Contemple em Maria a esperança da Igreja: chamada por Deus à plenitude da vida.", "Apocalipse 12, 1; Lucas 1, 46-55 (meditação tipológica)", "mystery_glorious_4", "The Assumption of the Virgin Mary into Heaven."),
        RosaryMystery(5, "A Coroação de Maria como Rainha do Céu e da Terra", "Confie à intercessão de Maria sua caminhada e contemple a vitória da graça.", "Apocalipse 12, 1; Salmo 45, 10-15 (meditação tipológica)", "mystery_glorious_5", "The Coronation of the Virgin Mary as Queen of Heaven.")
    )
)
