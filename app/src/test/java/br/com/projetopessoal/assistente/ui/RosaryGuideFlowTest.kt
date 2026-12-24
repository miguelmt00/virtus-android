package br.com.projetopessoal.assistente.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RosaryGuideFlowTest {

    @Test
    fun everySetBuildsACompleteGuidedRosarySequence() {
        RosarySet.values().forEach { set ->
            val steps = buildRosaryGuideSteps(set)
            assertEquals("Unexpected step count for ${set.displayName}", 79, steps.size)
            assertEquals("Sinal da Cruz", steps.first().title)
            assertEquals("Salve-Rainha", steps[steps.lastIndex - 1].title)
            assertEquals("Sinal da Cruz", steps.last().title)
        }
    }

    @Test
    fun eachOfTheFiftyDecadeHailMarysIsAnIndividualStep() {
        RosarySet.values().forEach { set ->
            val steps = buildRosaryGuideSteps(set)
            val decadeAves = steps.filter { it.mystery != null && it.title == "Ave-Maria" }
            assertEquals(50, decadeAves.size)
            decadeAves.groupBy { it.mystery!!.number }.forEach { (mysteryNumber, beads) ->
                assertEquals("Wrong bead count in mystery $mysteryNumber", 10, beads.size)
                assertEquals((1..10).toList(), beads.map { it.beadNumber })
            }
        }
    }

    @Test
    fun threeOpeningHailMarysKeepTheirTraditionalIntentions() {
        val openingAves = buildRosaryGuideSteps(RosarySet.JOYFUL)
            .filter { it.mystery == null && it.title == "Ave-Maria" }

        assertEquals(3, openingAves.size)
        assertTrue(openingAves[0].subtitle.contains("fé"))
        assertTrue(openingAves[1].subtitle.contains("esperança"))
        assertTrue(openingAves[2].subtitle.contains("caridade"))
    }

    @Test
    fun mysteryArtworkAndScriptureStayAttachedThroughoutItsDecade() {
        val steps = buildRosaryGuideSteps(RosarySet.LUMINOUS)
        val secondMysterySteps = steps.filter { it.mystery?.number == 2 }

        assertTrue(secondMysterySteps.size >= 14)
        secondMysterySteps.forEach { step ->
            assertNotNull(step.mystery)
            assertTrue(step.mystery!!.title.contains("Caná"))
            assertTrue(step.mystery!!.scripture.isNotBlank())
        }
    }

    @Test
    fun optionalFatimaPrayerCanBeSkippedAsAnExplicitStep() {
        val optionalSteps = buildRosaryGuideSteps(RosarySet.GLORIOUS)
            .filter { it.isOptional }

        assertEquals(5, optionalSteps.size)
        optionalSteps.forEach {
            assertEquals("Ó meu Jesus", it.title)
            assertFalse(it.text.isBlank())
            assertNotNull(it.mystery)
        }
    }

    @Test
    fun everyPrayerStepContainsItsPrayerOrMeditationText() {
        RosarySet.values().forEach { set ->
            buildRosaryGuideSteps(set).forEach { step ->
                assertTrue(
                    "Missing prayer text in ${step.title} for ${set.displayName}",
                    step.text.isNotBlank()
                )
            }
        }
    }
}
