package com.abitusd.app.feature.cardio.ui.summary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rules of the Fase 2 templates: transparent except the banner, and no route drawn by the shared painter. */
class ShareTemplateRulesTest {
    private val fase2 = ShareTemplate.entries.filter { it.layout.custom }

    @Test
    fun everyFase2TemplateIsTransparentExceptTheBanner() {
        val solid = fase2.filter { it.background != ShareBackground.Clear }
        assertEquals(listOf(ShareTemplate.Banner), solid)
    }

    @Test
    fun customLayoutsDoNotUseTheSharedRoutePainter() {
        assertTrue(fase2.none { it.layout.drawsRoute })
    }

    @Test
    fun builtInLayoutsKeepTheirRouteRules() {
        assertTrue(ShareLayout.Full.drawsRoute)
        assertTrue(ShareLayout.Ticket.drawsRoute)
        assertFalse(ShareLayout.Grid6.drawsRoute)
        assertFalse(ShareLayout.Grid6.custom)
    }

    @Test
    fun everyFase2LayoutHasATemplate() {
        val used = ShareTemplate.entries.map { it.layout }.toSet()
        assertTrue(ShareLayout.entries.filter { it.custom }.all { it in used })
    }
}
