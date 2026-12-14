package com.abitusd.app.feature.workout.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoadTableTest {
    @Test
    fun `one repetition is the maximum itself and more are estimated`() {
        assertEquals(100.0, LoadTable.oneRm(100.0, 1)!!, 0.01)
        assertEquals(116.67, LoadTable.oneRm(100.0, 5)!!, 0.01)
        assertNull(LoadTable.oneRm(100.0, 15))
        assertNull(LoadTable.oneRm(0.0, 1))
    }

    @Test
    fun `loads are rounded to two and a half kilos`() {
        assertEquals(listOf(95.0, 90.0, 85.0), LoadTable.table(100.0).take(3).map { it.kg })
        assertEquals(listOf(127.5, 135.0, 142.5), LoadTable.attempts(140.0).map { it.kg })
    }
}
