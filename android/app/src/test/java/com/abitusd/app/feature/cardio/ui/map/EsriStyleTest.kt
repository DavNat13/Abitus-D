package com.abitusd.app.feature.cardio.ui.map

import org.junit.Assert.assertEquals
import org.junit.Test

class EsriStyleTest {
    @Test
    fun aSourceWithTilesLosesItsServiceUrl() {
        val style = """{"version":8,"sources":{"a":{"type":"raster","url":"u","tiles":["t"]}}}"""
        val expected = """{"version":8,"sources":{"a":{"type":"raster","tiles":["t"]}}}"""
        assertEquals(expected, EsriStyle.clean(style))
    }

    @Test
    fun aSourceWithoutTilesKeepsItsUrl() {
        val style = """{"version":8,"sources":{"a":{"type":"vector","url":"u"}}}"""
        assertEquals(style, EsriStyle.clean(style))
    }
}
