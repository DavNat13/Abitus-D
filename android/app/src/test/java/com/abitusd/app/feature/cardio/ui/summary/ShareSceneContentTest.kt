package com.abitusd.app.feature.cardio.ui.summary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Section 20 checks 4 and 5: figure order, the shared header and the fallbacks for missing data. */
class ShareSceneContentTest {
    private val story = ShareFormat.Story

    private fun List<Placed.Text>.valuesTopToBottom(): List<String> = filter { it.numeric }.sortedBy { it.y }.map { it.value }

    @Test
    fun figuresKeepTheOrderDistancePaceDurationThenExtras() {
        val values = placed(ShareLayout.StackPlain, testCard(n = 6)).texts().valuesTopToBottom()
        assertEquals(listOf("5.00", "5:30", "27:30", "42 m", "812 m", "28:10"), values)
    }

    @Test
    fun headerPlacesTheLockupAboveTheDateAndTheDateAboveTheCity() {
        val layouts =
            listOf(
                ShareLayout.FiguresOnly, ShareLayout.Full, ShareLayout.StackPlain, ShareLayout.StackRoute,
                ShareLayout.Ticket, ShareLayout.Grid3, ShareLayout.Grid6, ShareLayout.Pills,
            )
        for (layout in layouts) {
            val items = placed(layout, testCard(n = 3, place = "Madrid"))
            val logo = items.filterIsInstance<Placed.Logo>().first()
            val date = items.texts().first { it.value == "10 DIC 2026" }
            val city = items.texts().first { it.value == "MADRID" }
            assertTrue("$layout: lockup above date", logo.box.bottom <= date.box.top)
            assertTrue("$layout: date above city", date.box.bottom <= city.box.top)
        }
    }

    @Test
    fun withoutCityNothingIsPrintedAndTheBodyRisesFortyFourPixels() {
        val f = frameOf(story)
        assertEquals(44f, ShareHeader.bodyTop(f, true) - ShareHeader.bodyTop(f, false), 0.01f)
        val items = placed(ShareLayout.FiguresOnly, testCard(n = 3, place = ""))
        assertFalse(items.texts().any { it.value == "MADRID" })
    }

    @Test
    fun figuresOnlyMakesTheDistanceTheHero() {
        val hero = placed(ShareLayout.FiguresOnly, testCard(n = 3)).texts().filter { it.numeric }.minBy { it.y }
        assertEquals("5.00", hero.value)
        assertEquals(192f, hero.size, 0.01f)
    }

    @Test
    fun gridSixPutsTheSecondRowInItsOwnSize() {
        val rows = placed(ShareLayout.Grid6, testCard(n = 6)).texts().filter { it.numeric }.sortedBy { it.y }
        assertTrue(rows.take(3).all { it.size <= 88f + 0.01f })
        assertTrue(rows.drop(3).all { it.size <= 72f + 0.01f && it.size > 70f })
        assertEquals(1, rows.take(3).map { it.size }.distinct().size)
    }

    @Test
    fun locationWithoutCityFallsBackToTheDateWithoutDisc() {
        val items = placed(ShareLayout.Location, testCard(place = ""))
        assertFalse(items.any { it is Placed.Fill })
        assertTrue(items.texts().any { it.value == "10 DIC 2026" && it.bold })
    }

    @Test
    fun startTimeWithoutTimeShowsTheDateAsHeadlineAndKeepsTheCity() {
        val items = placed(ShareLayout.StartTime, testCard().copy(startTime = ""))
        assertTrue(items.texts().any { it.value == "10 DIC 2026" && it.bold })
        assertTrue(items.texts().any { it.value == "MADRID" })
    }
}
