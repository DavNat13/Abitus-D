package com.abitusd.app.feature.cardio.ui.summary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Section 20 checks 10 and 11, and the composition of sections 3, 9, 12, 16, 17 and 18. */
class ShareSceneComposeTest {
    private val story = ShareFormat.Story

    @Test
    fun splitBarsFollowTheSpeedOnAFaintTrack() {
        val items = placed(ShareLayout.Splits, testCard(splits = 6))
        val track = items.filterIsInstance<Placed.Bar>().first { it.tone == Tone.FAINT }.box.width
        val widths = items.filterIsInstance<Placed.Bar>().filter { it.tone == Tone.ROUTE }.map { it.box.width }
        // testCard lists the fastest split first, so the bars shrink down the list.
        assertEquals(track, widths.first(), 0.5f)
        assertTrue(widths.zipWithNext().all { (a, b) -> a >= b })
        assertTrue(widths.all { it >= 0.25f * track - 0.5f })
    }

    @Test
    fun longRidesDrawAtMostTwelveGroupedRows() {
        fun rows(n: Int): Int = placed(ShareLayout.Splits, testCard(splits = n)).count { it is Placed.Bar && it.tone == Tone.ROUTE }
        assertEquals(6, rows(6))
        assertEquals(12, rows(14))
        assertEquals(12, rows(100))
    }

    @Test
    fun oneSplitHidesTheSplitsTemplate() {
        assertFalse(ShareTemplate.Splits.available(testCard(splits = 1)))
        assertTrue(ShareTemplate.Splits.available(testCard(splits = 2)))
    }

    @Test
    fun ticketHasOneLeaderRowPerFigureAndTheCityOnTheLastLine() {
        val items = placed(ShareLayout.Ticket, testCard(n = 6, place = "Madrid"))
        assertEquals(6, items.texts().count { it.value.startsWith(".") })
        assertTrue(items.texts().all { it.tone == Tone.INK })
        assertTrue(items.texts().any { it.value.endsWith("· Madrid") })
    }

    @Test
    fun bannerWithoutTitleMakesTheDistanceTheHero() {
        val hero = placed(ShareLayout.Banner, testCard(title = "")).texts().first { it.bold && it.numeric }
        assertEquals("5.00", hero.value)
        assertEquals(224f, hero.size, 0.5f)
    }

    @Test
    fun pillsSitInEqualColumnsWithAFullWidthHero() {
        val fills = placed(ShareLayout.Pills, testCard(n = 6)).filterIsInstance<Placed.Fill>()
        assertEquals(6, fills.size)
        assertEquals(936f, fills.first().box.width, 0.5f)
        assertEquals(456f, fills[1].box.width, 0.5f)
        assertEquals(fills[1].box.left + 480f, fills[2].box.left, 0.5f)
        assertEquals(936f, fills.last().box.width, 0.5f)
    }

    @Test
    fun rotatedRouteStaysLeftOfItsColumns() {
        val items = placed(ShareLayout.RotatedRoute, testCard(n = 6))
        val route = items.filterIsInstance<Placed.Route>().single()
        val columnsLeft = items.texts().filter { it.rotated }.minOf { it.box.left }
        assertTrue(route.box.right <= columnsLeft)
    }

    @Test
    fun routelessTemplatesDrawNoRoute() {
        val card = testCard(routed = false)
        listOf(ShareLayout.Full, ShareLayout.StackRoute, ShareLayout.RotatedRoute, ShareLayout.Ticket).forEach { layout ->
            assertTrue("$layout drew a route", placed(layout, card).none { it is Placed.Route })
        }
    }

    @Test
    fun dateTicketIsCentredAtFortySixPercentOfTheHeightAtFullSize() {
        val f = frameOf(story)
        val frame = placed(ShareLayout.DateTicket, testCard()).filterIsInstance<Placed.Badge>().single()
        assertEquals(f.z0 + 0.46f * f.height, frame.box.centerY, 0.5f)
        assertEquals(600f, frame.box.width, 0.5f)
        assertEquals(800f, frame.box.height, 0.5f)
    }

    @Test
    fun fullDrawsItsFigureBandWithAFiletAtTheBottomEdge() {
        val f = frameOf(story)
        val rules = placed(ShareLayout.Full, testCard()).filterIsInstance<Placed.Rule>()
        assertTrue(rules.any { Math.abs(it.box.bottom - f.z1) < 1.5f })
    }
}
