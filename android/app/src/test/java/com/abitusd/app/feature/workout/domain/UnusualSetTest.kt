package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UnusualSetTest {
    private fun set(
        id: String,
        kg: Double?,
        reps: Int?,
        done: Boolean = true,
    ) = SetEntity(
        id = id,
        sessionExerciseId = "e",
        performedAt = 1L,
        exerciseId = "x",
        setIndex = 0,
        reps = reps,
        loadKg = kg,
        completedAt = if (done) 1L else null,
        updatedAt = 1L,
    )

    private val earlier = listOf(set("a", 10.0, 8), set("b", 12.5, 10))

    @Test
    fun `an extra zero in the load is asked about`() {
        assertEquals(UnusualValue.Load(100.0, 12.5), UnusualSet.check(set("n", 100.0, 8, false), earlier))
    }

    @Test
    fun `normal progress is not`() {
        assertNull(UnusualSet.check(set("n", 15.0, 12, false), earlier))
        assertNull(UnusualSet.check(set("n", 20.0, 8, false), earlier))
    }

    @Test
    fun `many more repetitions than ever are asked about`() {
        assertEquals(UnusualValue.Reps(80, 10), UnusualSet.check(set("n", 10.0, 80, false), earlier))
    }

    @Test
    fun `without earlier done sets nothing is asked`() {
        assertNull(UnusualSet.check(set("n", 100.0, 50, false), listOf(set("c", 5.0, 5, false))))
    }
}
