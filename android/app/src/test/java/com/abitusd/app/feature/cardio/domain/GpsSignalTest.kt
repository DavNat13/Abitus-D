package com.abitusd.app.feature.cardio.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class GpsSignalTest {
    @Test
    fun readsTheAccuracyOfTheLastFix() {
        assertEquals(GpsSignal.SEARCHING, GpsSignal.of(null))
        assertEquals(GpsSignal.GOOD, GpsSignal.of(8f))
        assertEquals(GpsSignal.WEAK, GpsSignal.of(40f))
    }
}
