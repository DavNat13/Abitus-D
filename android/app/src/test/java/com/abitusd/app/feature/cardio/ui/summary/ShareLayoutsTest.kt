package com.abitusd.app.feature.cardio.ui.summary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareLayoutsTest {
    private val delta = 0.001f

    @Test
    fun storyKeepsSafeBandsAndOtherFormatsDoNot() {
        assertEquals(260, ShareFormat.Story.safeTop)
        assertEquals(340, ShareFormat.Story.safeBottom)
        listOf(ShareFormat.Portrait, ShareFormat.Square, ShareFormat.Landscape).forEach {
            assertEquals(0, it.safeTop)
            assertEquals(0, it.safeBottom)
        }
    }

    @Test
    fun storyContentZoneIsTheSpecBand() {
        val f = frameOf(ShareFormat.Story)
        assertEquals(260f, f.z0, delta)
        assertEquals(1580f, f.z1, delta)
        assertEquals(1f, f.v, delta)
    }

    @Test
    fun shorterFormatsShrinkVerticalSizesOnly() {
        val square = frameOf(ShareFormat.Square)
        assertEquals(0.71f, square.v, 0.01f)
        assertEquals(936f, square.cw, delta)
        assertEquals(22f, square.size(10f), delta)
    }

    @Test
    fun routeOnlyUsesMarginOfOneHundredForty() {
        val top = 260f
        val bottom = 1580f
        assertEquals(top + 140f, ShareLayouts.routeTop(ShareLayout.RouteOnly, top, 1f), delta)
        assertEquals(bottom - 140f, ShareLayouts.routeBottom(ShareLayout.RouteOnly, bottom, 1f), delta)
    }

    @Test
    fun routeZoneNeverTakesMoreThanSixtyTwoPercentOfTheCard() {
        val f = frameOf(ShareFormat.Story)
        val box = f.routeBox(f.left, f.right, f.y(192f), f.z1)
        assertEquals(0.62f * f.height, box.height, delta)
        assertEquals((f.y(192f) + f.z1) / 2, box.centerY, delta)
    }

    @Test
    fun mapFramingUsesTheRouteZoneOnlyForFull() {
        assertNull(ShareLayoutPlan.mapZone(ShareLayout.Column, ShareFormat.Story, place = true))
        val zone = ShareLayoutPlan.mapZone(ShareLayout.Full, ShareFormat.Story, place = true)
        assertNotNull(zone)
        assertEquals(72f, zone!!.left, delta)
        assertEquals(1008f, zone.right, delta)
        assertTrue(zone.top >= 260f + 192f - delta)
        assertTrue(zone.bottom <= 1532f + delta)
    }

    @Test
    fun onlyLayoutsWithRouteDrawIt() {
        assertTrue(ShareLayout.Full.drawsRoute)
        assertTrue(ShareLayout.RouteOnly.drawsRoute)
        assertTrue(ShareLayout.Column.drawsRoute)
        assertTrue(ShareLayout.Ticket.drawsRoute)
        assertTrue(ShareLayout.StackRoute.drawsRoute)
        assertTrue(ShareLayout.RotatedRoute.drawsRoute)
        assertTrue(!ShareLayout.FiguresOnly.drawsRoute)
        assertTrue(!ShareLayout.Grid3.drawsRoute)
        assertTrue(!ShareLayout.Grid6.drawsRoute)
    }

    @Test
    fun clearAndDarkTemplatesUseTheRightBackground() {
        assertEquals(ShareBackground.Clear, ShareTemplate.ClearFull.background)
        assertEquals(ShareBackground.Clear, ShareTemplate.Grid3.background)
        assertEquals(ShareBackground.Clear, ShareTemplate.Ticket.background)
        assertEquals(ShareBackground.Clear, ShareTemplate.TicketData.background)
        assertEquals(ShareBackground.Clear, ShareTemplate.Grid6.background)
    }

    @Test
    fun templatesNamedAfterALayoutUseThatLayout() {
        assertEquals(ShareLayout.RouteOnly, ShareTemplate.RouteOnly.layout)
        assertEquals(ShareLayout.Grid3, ShareTemplate.Grid3.layout)
        assertEquals(ShareLayout.Grid6, ShareTemplate.Grid6.layout)
        assertEquals(ShareLayout.Ticket, ShareTemplate.Ticket.layout)
        assertEquals(ShareLayout.TicketData, ShareTemplate.TicketData.layout)
        assertEquals(ShareTemplate.Ticket.ordinal + 1, ShareTemplate.TicketData.ordinal)
    }

    @Test
    fun linkBuildsTheActivityDeepLink() {
        assertEquals("abitusd://activity/abc", ShareActions.link("abc"))
    }

    @Test
    fun actionsPointToTheirPackages() {
        assertEquals("com.instagram.android", ShareAction.Instagram.pkg)
        assertEquals("com.whatsapp", ShareAction.WhatsApp.pkg)
        assertNull(ShareAction.Save.pkg)
    }
}
