package com.abitusd.app.feature.progress

import com.abitusd.app.feature.progress.domain.Balance
import com.abitusd.app.feature.progress.domain.BalanceKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BalanceTest {
    private fun pair(
        sets: Map<String, Double>,
        kind: BalanceKind,
    ) = Balance.pairs(sets).first { it.kind == kind }

    @Test
    fun sumsBothSidesWithExactFigures() {
        val sets =
            mapOf(
                "chest" to 10.0,
                "triceps" to 6.0,
                "lats" to 8.0,
                "biceps" to 4.0,
                "quadriceps" to 9.0,
                "hamstrings" to 3.0,
            )
        val pp = pair(sets, BalanceKind.PUSH_PULL)
        assertEquals(16.0, pp.left, 1e-9)
        assertEquals(12.0, pp.right, 1e-9)
        assertFalse(pp.alert) // 16 / 12 = 1.33, under 1.5
        val ul = pair(sets, BalanceKind.UPPER_LOWER)
        assertEquals(28.0, ul.left, 1e-9)
        assertEquals(12.0, ul.right, 1e-9)
        assertTrue(ul.alert) // 28 / 12 = 2.33
        assertTrue(pair(sets, BalanceKind.QUADS_HAMSTRINGS).alert) // 9 against 3
    }

    @Test
    fun aLightWeekRaisesNoAlarm() {
        val light = pair(mapOf("chest" to 4.0), BalanceKind.CHEST_BACK)
        assertEquals(4.0, light.left, 1e-9)
        assertEquals(0.0, light.right, 1e-9)
        assertFalse(light.alert) // 4 sets in total, under the 6 set minimum
        assertTrue(pair(mapOf("chest" to 6.0), BalanceKind.CHEST_BACK).alert)
    }
}
