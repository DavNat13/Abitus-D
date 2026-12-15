package com.abitusd.app.feature.cardio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MapPositionTest {
    private val rough = GeoPoint(1000, -38.7, -72.6, accuracyM = 900f)
    private val gps = GeoPoint(2000, -38.8, -72.7, accuracyM = 8f)

    @Test
    fun theGpsFixWinsAndTheRoughOneOnlyFillsTheWait() {
        assertEquals(gps, MapPosition.of(gps, rough))
        assertEquals(rough, MapPosition.of(null, rough))
        assertNull(MapPosition.of(null, null))
    }

    @Test
    fun onlyKnownCountdownsAreAccepted() {
        assertEquals(10, CountdownChoice.of(10))
        assertEquals(0, CountdownChoice.of(0))
        assertEquals(3, CountdownChoice.of(7))
    }
}
