package com.abitusd.app.feature.workout.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GymModeTest {
    private val order = listOf("a", "b", "c")

    @Test
    fun theSupersetPartnerGoesFirstThenTheSameExerciseThenTheOrder() {
        assertEquals("c", GymMode.focus(order, setOf("a", "b", "c"), last = "b", superset = "c"))
        assertEquals("b", GymMode.focus(order, setOf("a", "b"), last = "b", superset = null))
        assertEquals("a", GymMode.focus(order, setOf("a", "c"), last = "b", superset = null))
    }

    @Test
    fun nothingPendingMeansNoFocus() {
        assertNull(GymMode.focus(order, emptySet(), last = "a", superset = "b"))
    }

    @Test
    fun aTapMovesRepsByOneAndNeverBelowZero() {
        assertEquals(9, GymMode.reps(8, 1))
        assertEquals(1, GymMode.reps(null, 1))
        assertEquals(0, GymMode.reps(0, -1))
    }

    @Test
    fun aTapMovesTheLoadOnePlateStepAndStaysInRange() {
        assertEquals(62.5, GymMode.load(60.0, 1), 0.0)
        assertEquals(0.0, GymMode.load(1.0, -1), 0.0)
        assertEquals(2.5, GymMode.load(null, 1), 0.0)
        assertEquals(1000.0, GymMode.load(1000.0, 1), 0.0)
    }

    @Test
    fun secondsMoveByFive() {
        assertEquals(35, GymMode.seconds(30, 1))
        assertEquals(0, GymMode.seconds(3, -1))
    }
}
