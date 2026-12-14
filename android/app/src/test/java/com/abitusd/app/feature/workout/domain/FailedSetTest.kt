package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.feature.progress.domain.ExerciseProgress
import com.abitusd.app.feature.progress.domain.OneRmFormula
import com.abitusd.app.feature.progress.domain.WorkSet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** A completed set with zero reps was tried and missed: its load is not an achievement. */
class FailedSetTest {
    private fun set(
        id: String,
        kg: Double,
        reps: Int,
        done: Boolean = true,
    ) = SetEntity(
        id = id,
        sessionExerciseId = "e",
        exerciseId = "x",
        performedAt = 0,
        setIndex = id.toInt(),
        loadKg = kg,
        reps = reps,
        completedAt = if (done) id.toLong() else null,
        updatedAt = 0,
    )

    @Test
    fun aMissedLoadIsNotARecord() {
        val sets =
            listOf(
                WorkSet("s", 0, 5, 100.0, null, null),
                WorkSet("s", 1, 0, 140.0, null, null),
            )
        val records = ExerciseProgress.records(sets, "weight_reps", null, OneRmFormula.EPLEY)
        assertEquals(100.0, records.maxLoadKg)
    }

    @Test
    fun aMissedLoadIsNotTheBaselineForUnusualValues() {
        val earlier = listOf(set("1", 100.0, 5), set("2", 200.0, 0))
        val found = UnusualSet.check(set("3", 160.0, 5, done = false), earlier)
        assertEquals(UnusualValue.Load(160.0, 100.0), found)
    }

    @Test
    fun aMissedSetLowersTheNextOneEvenWithoutARepTarget() {
        val sets = listOf(set("1", 100.0, 0), set("2", 100.0, 5, done = false))
        assertEquals(95.0, LoadSuggestion.next(sets, ExerciseTarget(loadKg = 100.0))?.kg)
    }

    @Test
    fun aMissedSetHasNoEstimatedMaximum() {
        assertNull(SessionStats.estimatedMax(set("1", 100.0, 0)))
    }
}
