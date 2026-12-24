package br.com.projetopessoal.assistente.ui

internal data class RosaryGuideStep(
    val title: String,
    val section: String,
    val text: String,
    val subtitle: String = "",
    val mystery: RosaryMystery? = null,
    val beadNumber: Int? = null,
    val isOptional: Boolean = false,
    val isContemplation: Boolean = false
)

private const val SIGN_OF_CROSS =
    "Em nome do Pai, e do Filho, e do Espírito Santo. Amém."

private const val APOSTLES_CREED =
    "Creio em Deus Pai todo-poderoso, criador do céu e da terra. " +
        "E em Jesus Cristo, seu único Filho, nosso Senhor, que foi concebido pelo poder do Espírito Santo; " +
        "nasceu da Virgem Maria; padeceu sob Pôncio Pilatos, foi crucificado, morto e sepultado; " +
        "desceu à mansão dos mortos; ressuscitou ao terceiro dia; subiu aos céus; está sentado à direita " +
        "de Deus Pai todo-poderoso, donde há de vir a julgar os vivos e os mortos. " +
        "Creio no Espírito Santo, na Santa Igreja Católica, na comunhão dos santos, na remissão dos pecados, " +
        "na ressurreição da carne e na vida eterna. Amém."

private const val OUR_FATHER =
    "Pai-Nosso que estais nos céus, santificado seja o vosso nome; venha a nós o vosso reino; " +
        "seja feita a vossa vontade, assim na terra como no céu. O pão nosso de cada dia nos dai hoje; " +
        "perdoai-nos as nossas ofensas, assim como nós perdoamos a quem nos tem ofendido; " +
        "e não nos deixeis cair em tentação, mas livrai-nos do mal. Amém."

private const val HAIL_MARY =
    "Ave-Maria, cheia de graça, o Senhor é convosco; bendita sois vós entre as mulheres, " +
        "e bendito é o fruto do vosso ventre, Jesus. Santa Maria, Mãe de Deus, rogai por nós, " +
        "pecadores, agora e na hora de nossa morte. Amém."

private const val GLORY_BE =
    "Glória ao Pai, ao Filho e ao Espírito Santo. Como era no princípio, agora e sempre. Amém."

private const val FATIMA_PRAYER =
    "Ó meu Jesus, perdoai-nos, livrai-nos do fogo do inferno, levai as almas todas para o céu " +
        "e socorrei principalmente as que mais precisarem."

private const val HAIL_HOLY_QUEEN =
    "Salve, Rainha, mãe de misericórdia, vida, doçura e esperança nossa, salve! A vós bradamos, " +
        "os degredados filhos de Eva; a vós suspiramos, gemendo e chorando neste vale de lágrimas. " +
        "Eia, pois, advogada nossa, esses vossos olhos misericordiosos a nós volvei; e depois deste " +
        "desterro, mostrai-nos Jesus, bendito fruto do vosso ventre. Ó clemente, ó piedosa, ó doce " +
        "sempre Virgem Maria. Rogai por nós, Santa Mãe de Deus, para que sejamos dignos das promessas " +
        "de Cristo. Amém."

/**
 * One item represents one prayer or one individual Hail Mary.
 * The mystery remains attached to every decade step so its artwork stays visible
 * while the user prays through all ten beads.
 */
internal fun buildRosaryGuideSteps(set: RosarySet): List<RosaryGuideStep> = buildList {
    add(RosaryGuideStep("Sinal da Cruz", "Orações iniciais", SIGN_OF_CROSS))
    add(RosaryGuideStep("Creio", "Orações iniciais", APOSTLES_CREED))
    add(RosaryGuideStep("Pai-Nosso", "Orações iniciais", OUR_FATHER))
    listOf("Pela fé", "Pela esperança", "Pela caridade").forEachIndexed { index, intention ->
        add(
            RosaryGuideStep(
                title = "Ave-Maria",
                section = "Orações iniciais",
                text = HAIL_MARY,
                subtitle = "${index + 1}ª Ave-Maria · $intention",
                beadNumber = index + 1
            )
        )
    }
    add(RosaryGuideStep("Glória ao Pai", "Orações iniciais", GLORY_BE))

    val ordinals = listOf("Primeiro", "Segundo", "Terceiro", "Quarto", "Quinto")
    rosaryMysteries[set].orEmpty().forEach { mystery ->
        val section = "${ordinals[mystery.number - 1]} mistério · ${mystery.number} de 5"
        add(
            RosaryGuideStep(
                title = mystery.title,
                section = section,
                text = mystery.meditation,
                subtitle = "Contemple este momento da vida de Cristo.",
                mystery = mystery,
                isContemplation = true
            )
        )
        add(RosaryGuideStep("Pai-Nosso", section, OUR_FATHER, mystery = mystery))
        repeat(10) { index ->
            val bead = index + 1
            add(
                RosaryGuideStep(
                    title = "Ave-Maria",
                    section = section,
                    text = HAIL_MARY,
                    subtitle = "${bead}ª conta de 10",
                    mystery = mystery,
                    beadNumber = bead
                )
            )
        }
        add(RosaryGuideStep("Glória ao Pai", section, GLORY_BE, mystery = mystery))
        add(
            RosaryGuideStep(
                title = "Ó meu Jesus",
                section = section,
                text = FATIMA_PRAYER,
                subtitle = "Oração de Fátima · opcional",
                mystery = mystery,
                isOptional = true
            )
        )
    }

    add(RosaryGuideStep("Salve-Rainha", "Encerramento", HAIL_HOLY_QUEEN))
    add(RosaryGuideStep("Sinal da Cruz", "Encerramento", SIGN_OF_CROSS))
}
