package br.com.projetopessoal.assistente.ui

import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RosaryMysteriesTest {

    @Test
    fun everyMysterySetContainsFiveOrderedMysteries() {
        RosarySet.values().forEach { set ->
            val mysteries = rosaryMysteries[set]
            assertNotNull("Missing mystery set: ${set.displayName}", mysteries)
            assertEquals("Wrong number of mysteries in ${set.displayName}", 5, mysteries!!.size)
            assertEquals(listOf(1, 2, 3, 4, 5), mysteries.map { it.number })
        }
    }

    @Test
    fun everyMysteryHasMeditationScriptureAndIllustrationDescription() {
        rosaryMysteries.values.flatten().forEach { mystery ->
            assertTrue("Missing title for mystery ${mystery.number}", mystery.title.isNotBlank())
            assertTrue("Missing meditation for ${mystery.title}", mystery.meditation.isNotBlank())
            assertTrue("Missing Scripture reference for ${mystery.title}", mystery.scripture.isNotBlank())
            assertTrue("Missing image asset key for ${mystery.title}", mystery.imageAsset.isNotBlank())
            assertTrue("Missing image description for ${mystery.title}", mystery.imageDescription.isNotBlank())
        }
    }

    @Test
    fun everyMysteryHasAnUniqueImageAssetKey() {
        val keys = rosaryMysteries.values.flatten().map { it.imageAsset }
        assertEquals("Image asset keys must be unique", keys.size, keys.toSet().size)
        assertEquals(20, keys.size)
    }

    @Test
    fun weeklyMysteryScheduleMatchesTheRosaryTradition() {
        val expected = mapOf(
            DayOfWeek.MONDAY to RosarySet.JOYFUL,
            DayOfWeek.TUESDAY to RosarySet.SORROWFUL,
            DayOfWeek.WEDNESDAY to RosarySet.GLORIOUS,
            DayOfWeek.THURSDAY to RosarySet.LUMINOUS,
            DayOfWeek.FRIDAY to RosarySet.SORROWFUL,
            DayOfWeek.SATURDAY to RosarySet.JOYFUL,
            DayOfWeek.SUNDAY to RosarySet.GLORIOUS
        )

        expected.forEach { (day, set) ->
            assertEquals("Unexpected mysteries for $day", set, suggestedRosarySet(day))
        }
    }

    @Test
    fun luminousMysteriesFollowTheFiveTraditionalEvents() {
        val titles = rosaryMysteries[RosarySet.LUMINOUS]!!.map { it.title }

        assertTrue(titles[0].contains("Batismo"))
        assertTrue(titles[1].contains("Bodas de Caná"))
        assertTrue(titles[2].contains("Reino de Deus"))
        assertTrue(titles[3].contains("Transfiguração"))
        assertTrue(titles[4].contains("Eucaristia"))
    }

    @Test
    fun allFourMysterySetsArePresent() {
        assertEquals(4, rosaryMysteries.size)
        assertFalse(rosaryMysteries.values.any { it.isEmpty() })
    }
}
