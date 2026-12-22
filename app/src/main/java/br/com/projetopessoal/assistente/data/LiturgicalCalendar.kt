package br.com.projetopessoal.assistente.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.temporal.TemporalAdjusters

/**
 * Base de domínio do calendário litúrgico do VIRTUS.
 *
 * Importante: este cálculo fornece contexto temporal geral do Rito Romano.
 * Não substitui o Calendário Romano Geral, o calendário próprio do Brasil,
 * nem determina precedência entre celebrações concorrentes.
 */
enum class LiturgicalSeason(val label: String, val colorName: String) {
    ADVENT("Advento", "Roxo"),
    CHRISTMAS("Natal", "Branco"),
    ORDINARY_TIME("Tempo Comum", "Verde"),
    LENT("Quaresma", "Roxo"),
    EASTER("Tempo Pascal", "Branco")
}

enum class PersonStatus(val label: String) {
    SAINT("Santo"),
    BLESSED("Beato"),
    VENERABLE("Venerável"),
    SERVANT_OF_GOD("Servo de Deus")
}

enum class CelebrationRank(val label: String) {
    SOLEMNITY("Solenidade"),
    FEAST("Festa"),
    MEMORIAL("Memória"),
    OPTIONAL_MEMORIAL("Memória facultativa"),
    FERIAL("Dia de semana")
}

data class LiturgicalDay(
    val date: LocalDate,
    val season: LiturgicalSeason,
    val seasonWeek: Int,
    val liturgicalYearCycle: String,
    val weekdayCycle: String,
    val easterDate: LocalDate
)

data class ChurchPerson(
    val id: String,
    val name: String,
    val status: PersonStatus,
    val shortBiography: String,
    val feastDay: String? = null,
    val birthDate: String? = null,
    val deathDate: String? = null,
    val countryOrRegion: String? = null,
    val causeStage: String? = null,
    val sources: List<String> = emptyList(),
    val verified: Boolean = false
)

data class LiturgicalCelebration(
    val date: LocalDate,
    val title: String,
    val rank: CelebrationRank,
    val isBrazilProper: Boolean = false,
    val source: String,
    val sourceUrl: String
)

object LiturgicalCalendarEngine {

    fun calculate(date: LocalDate): LiturgicalDay {
        val easter = easterSunday(date.year)
        val adventStart = firstSundayOfAdvent(date.year)
        val previousAdventStart = firstSundayOfAdvent(date.year - 1)
        val christmasEnd = LocalDate.of(date.year, 1, 6)
        val ashWednesday = easter.minusDays(46)
        val pentecost = easter.plusDays(49)
        val mondayAfterPentecost = pentecost.plusDays(1)
        val baptismOfLord = LocalDate.of(date.year, 1, 7)
            .with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            .let { if (it.month == Month.JANUARY && it.dayOfMonth <= 13) it else LocalDate.of(date.year, 1, 13) }

        val season: LiturgicalSeason
        val week: Int

        when {
            date >= adventStart -> {
                season = LiturgicalSeason.ADVENT
                week = ((date.toEpochDay() - adventStart.toEpochDay()) / 7).toInt() + 1
            }
            date < LocalDate.of(date.year, 1, 1) -> {
                season = LiturgicalSeason.ADVENT
                week = 1
            }
            date <= christmasEnd || (date.month == Month.JANUARY && date <= baptismOfLord) -> {
                season = LiturgicalSeason.CHRISTMAS
                week = 1
            }
            date >= ashWednesday && date < easter -> {
                season = LiturgicalSeason.LENT
                week = ((date.toEpochDay() - ashWednesday.toEpochDay()) / 7).toInt() + 1
            }
            date >= easter && date <= pentecost -> {
                season = LiturgicalSeason.EASTER
                week = ((date.toEpochDay() - easter.toEpochDay()) / 7).toInt() + 1
            }
            date >= mondayAfterPentecost -> {
                season = LiturgicalSeason.ORDINARY_TIME
                week = ((date.toEpochDay() - mondayAfterPentecost.toEpochDay()) / 7).toInt() + 1
            }
            else -> {
                season = LiturgicalSeason.ORDINARY_TIME
                week = ((date.toEpochDay() - baptismOfLord.toEpochDay()) / 7).toInt().coerceAtLeast(1)
            }
        }

        val liturgicalYearStart = if (date >= adventStart) adventStart else previousAdventStart
        val liturgicalYear = liturgicalYearStart.year + 1
        val sundayCycle = when (liturgicalYear % 3) {
            1 -> "A"
            2 -> "B"
            else -> "C"
        }
        val weekdayCycle = if (liturgicalYear % 2 == 0) "II" else "I"

        return LiturgicalDay(
            date = date,
            season = season,
            seasonWeek = week.coerceAtLeast(1),
            liturgicalYearCycle = sundayCycle,
            weekdayCycle = weekdayCycle,
            easterDate = easter
        )
    }

    /** Algoritmo gregoriano de Meeus/Jones/Butcher. */
    fun easterSunday(year: Int): LocalDate {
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

    fun firstSundayOfAdvent(year: Int): LocalDate =
        LocalDate.of(year, 11, 27).with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
}
