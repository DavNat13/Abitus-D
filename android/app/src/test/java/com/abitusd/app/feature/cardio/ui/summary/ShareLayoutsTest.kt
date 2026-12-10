package com.abitusd.app.feature.cardio.ui.summary

import org.junit.Assert.assertEquals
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
    fun fullLayoutRouteFitsBetweenStoryBands() {
        val top = 260f
        val bottom = 1580f
        val t = ShareLayouts.routeTop(ShareLayout.Full, top, 1f)
        val b = ShareLayouts.routeBottom(ShareLayout.Full, bottom, 1f)
        assertTrue(t >= top)
        assertTrue(b <= bottom)
        assertEquals(top + 290f, t, delta)
        assertEquals(bottom - 520f, b, delta)
    }

    @Test
    fun routeOnlyUsesMarginOfOneHundredForty() {
        val top = 260f
        val bottom = 1580f
        assertEquals(top + 140f, ShareLayouts.routeTop(ShareLayout.RouteOnly, top, 1f), delta)
        assertEquals(bottom - 140f, ShareLayouts.routeBottom(ShareLayout.RouteOnly, bottom, 1f), delta)
    }

    @Test
    fun ticketLayoutLeavesRoomForTheList() {
        val bottom = 1580f
        assertTrue(ShareLayouts.routeBottom(ShareLayout.Ticket, bottom, 1f) <= bottom - (ShareLayoutTicket.BLOCK + 40f))
    }

    @Test
    fun onlyLayoutsWithRouteDrawIt() {
        assertTrue(ShareLayout.Full.drawsRoute)
        assertTrue(ShareLayout.RouteOnly.drawsRoute)
        assertTrue(ShareLayout.Column.drawsRoute)
        assertTrue(ShareLayout.Ticket.drawsRoute)
        assertTrue(!ShareLayout.FiguresOnly.drawsRoute)
        assertTrue(!ShareLayout.Grid3.drawsRoute)
        assertTrue(!ShareLayout.Grid6.drawsRoute)
    }

    @Test
    fun clearAndDarkTemplatesUseTheRightBackground() {
        assertEquals(ShareBackground.Clear, ShareTemplate.ClearFull.background)
        assertEquals(ShareBackground.Clear, ShareTemplate.Grid3.background)
        assertEquals(ShareBackground.Clear, ShareTemplate.Ticket.background)
        assertEquals(ShareBackground.Dark, ShareTemplate.Grid6.background)
    }

    @Test
    fun templatesNamedAfterALayoutUseThatLayout() {
        assertEquals(ShareLayout.RouteOnly, ShareTemplate.RouteOnly.layout)
        assertEquals(ShareLayout.FiguresOnly, ShareTemplate.FiguresOnly.layout)
        assertEquals(ShareLayout.Column, ShareTemplate.Column.layout)
        assertEquals(ShareLayout.Grid3, ShareTemplate.Grid3.layout)
        assertEquals(ShareLayout.Grid6, ShareTemplate.Grid6.layout)
        assertEquals(ShareLayout.Ticket, ShareTemplate.Ticket.layout)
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
