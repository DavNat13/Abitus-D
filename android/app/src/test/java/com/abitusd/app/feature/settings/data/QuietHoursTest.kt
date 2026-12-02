package com.abitusd.app.feature.settings.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuietHoursTest {
    @Test
    fun windowAcrossMidnight() {
        assertTrue(QuietHours.contains(22, 7, 23))
        assertTrue(QuietHours.contains(22, 7, 3))
        assertFalse(QuietHours.contains(22, 7, 7))
        assertFalse(QuietHours.contains(22, 7, 12))
    }

    @Test
    fun windowInsideTheDayAndEmpty() {
        assertTrue(QuietHours.contains(13, 15, 14))
        assertFalse(QuietHours.contains(13, 15, 15))
        assertFalse(QuietHours.contains(8, 8, 8))
    }
}
