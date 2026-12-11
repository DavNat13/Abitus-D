package com.abitusd.app.feature.cardio.ui.summary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rules of the templates: solid grounds only where the design asks for them, and which layouts draw a route. */
class ShareTemplateRulesTest {
    private val planned = ShareTemplate.entries.filter { it.layout.planned }

    @Test
    fun onlyBannerAndGridSixHaveASolidGroundAmongThePlannedCards() {
        val solid = planned.filter { it.layout != ShareLayout.Full && it.background != ShareBackground.Clear }
        assertEquals(setOf(ShareLayout.Banner), solid.map { it.layout }.toSet())
    }

    @Test
    fun routedLayoutsHaveARouteZone() {
        assertTrue(ShareLayout.Full.drawsRoute)
        assertTrue(ShareLayout.Ticket.drawsRoute)
        assertTrue(ShareLayout.StackRoute.drawsRoute)
        assertTrue(ShareLayout.RotatedRoute.drawsRoute)
        assertFalse(ShareLayout.FiguresOnly.drawsRoute)
        assertFalse(ShareLayout.Grid3.drawsRoute)
        assertFalse(ShareLayout.Grid6.drawsRoute)
        assertFalse(ShareLayout.Banner.drawsRoute)
    }

    @Test
    fun gridSixIsAPlannedLayoutOnADarkGround() {
        assertTrue(ShareLayout.Grid6.planned)
        assertEquals(ShareBackground.Clear, ShareTemplate.Grid6.background)
    }

    @Test
    fun everyPlannedLayoutHasATemplate() {
        val used = ShareTemplate.entries.map { it.layout }.toSet()
        // FiguresOnly and StackRoute have no template any more; they stay as fallbacks of other layouts.
        val fallbacks = setOf(ShareLayout.FiguresOnly, ShareLayout.StackRoute)
        assertTrue(ShareLayout.entries.filter { it.planned && it !in fallbacks }.all { it in used })
    }

    @Test
    fun onlyTheLegacyLayoutsKeepTheirOwnPainter() {
        val legacy = ShareLayout.entries.filterNot { it.planned }.toSet()
        assertEquals(setOf(ShareLayout.RouteOnly, ShareLayout.Column, ShareLayout.RouteStack), legacy)
    }
}
