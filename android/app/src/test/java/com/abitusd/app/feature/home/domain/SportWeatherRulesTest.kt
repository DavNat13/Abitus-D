package com.abitusd.app.feature.home.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SportWeatherRulesTest {
    @Test
    fun uvBandsFollowWhoLimits() {
        assertEquals(UvLevel.Low, uvLevel(0.0))
        assertEquals(UvLevel.Low, uvLevel(2.9))
        assertEquals(UvLevel.Moderate, uvLevel(3.0))
        assertEquals(UvLevel.High, uvLevel(6.0))
        assertEquals(UvLevel.VeryHigh, uvLevel(8.0))
        assertEquals(UvLevel.Extreme, uvLevel(11.0))
    }

    @Test
    fun airBandsFollowEuropeanIndex() {
        assertEquals(AirLevel.Good, airLevel(20))
        assertEquals(AirLevel.Fair, airLevel(21))
        assertEquals(AirLevel.Moderate, airLevel(41))
        assertEquals(AirLevel.Poor, airLevel(61))
        assertEquals(AirLevel.VeryPoor, airLevel(81))
        assertEquals(AirLevel.ExtremelyPoor, airLevel(101))
    }

    @Test
    fun hourIndexMatchesTheCurrentLocalHour() {
        val hours = listOf("2026-12-07T00:00", "2026-12-07T01:00", "2026-12-07T14:00", "2026-12-07T15:00")
        assertEquals(2, hourIndex(hours, "2026-12-07T14:15"))
        assertEquals(0, hourIndex(hours, "2026-12-07T00:00"))
    }

    @Test
    fun hourIndexIsNullWhenTheHourIsMissing() {
        assertNull(hourIndex(listOf("2026-12-07T00:00"), "2026-12-08T09:00"))
        assertNull(hourIndex(emptyList(), "2026-12-07T09:00"))
    }
}
