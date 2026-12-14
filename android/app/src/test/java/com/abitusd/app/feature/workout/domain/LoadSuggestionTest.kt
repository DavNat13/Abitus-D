package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LoadSuggestionTest {
    private val target = ExerciseTarget(rir = 2)

    private fun set(
        id: String,
        kg: Double? = 100.0,
        rir: Int? = null,
        done: Boolean = false,
        type: String = SetType.NORMAL,
        rpe: Double? = null,
    ) = SetEntity(
        id = id,
        sessionExerciseId = "e",
        exerciseId = "x",
        performedAt = 0,
        setIndex = id.toInt(),
        setType = type,
        loadKg = kg,
        rir = rir,
        rpe = rpe,
        completedAt = if (done) id.toLong() else null,
        updatedAt = 0,
    )

    @Test
    fun moreReserveThanPlannedRaisesTheNextSet() {
        val found = LoadSuggestion.next(listOf(set("1", rir = 4, done = true), set("2")), target)
        assertEquals(Suggestion("2", 107.5, 4, 2), found)
    }

    @Test
    fun lessReserveThanPlannedLowersTheNextSet() {
        val found = LoadSuggestion.next(listOf(set("1", rir = 0, done = true), set("2")), target)
        assertEquals(Suggestion("2", 92.5, 0, 2), found)
    }

    @Test
    fun theChangeIsCappedAtTenPercent() {
        val found = LoadSuggestion.next(listOf(set("1", rir = 10, done = true), set("2")), target)
        assertEquals(110.0, found?.kg)
    }

    @Test
    fun rpeStandsForReserveWhenNoRirWasLogged() {
        val sets = listOf(set("1", rpe = 6.0, done = true), set("2"))
        assertEquals(107.5, LoadSuggestion.next(sets, ExerciseTarget(rpe = 8.0))?.kg)
    }

    @Test
    fun nothingIsSuggestedWithoutATargetOrAReserve() {
        val sets = listOf(set("1", rir = 4, done = true), set("2"))
        assertNull(LoadSuggestion.next(sets, null))
        assertNull(LoadSuggestion.next(sets, ExerciseTarget(loadKg = 100.0)))
        assertNull(LoadSuggestion.next(listOf(set("1", done = true), set("2")), target))
    }

    @Test
    fun nothingIsSuggestedWhenTheRoundedLoadDoesNotChange() {
        val sets = listOf(set("1", kg = 20.0, rir = 3, done = true), set("2", kg = 20.0))
        assertNull(LoadSuggestion.next(sets, target))
    }

    @Test
    fun nothingIsSuggestedWhenThePendingSetAlreadyHasThatLoad() {
        val sets = listOf(set("1", rir = 4, done = true), set("2", kg = 107.5))
        assertNull(LoadSuggestion.next(sets, target))
    }

    @Test
    fun warmupsDoNotCountAndNeedNoPendingSet() {
        val warmup = listOf(set("1", rir = 6, done = true, type = SetType.WARMUP), set("2"))
        assertNull(LoadSuggestion.next(warmup, target))
        assertNull(LoadSuggestion.next(listOf(set("1", rir = 4, done = true)), target))
    }

    @Test
    fun eachMissedRepLowersLikeOnePointOfReserve() {
        val sets = listOf(set("1", done = true).copy(reps = 6), set("2"))
        val found = LoadSuggestion.next(sets, ExerciseTarget(repsLow = 8))
        assertEquals(Suggestion("2", 92.5, null, null, 2), found)
    }

    @Test
    fun theProposalIsOfTheSameKindAsTheLastLoad() {
        val bar = listOf(set("1", rir = 4, done = true), set("2", kg = null))
        assertEquals(false, LoadSuggestion.next(bar, target)?.added)
        val vest = set("1", kg = null, rir = 4, done = true).copy(addedLoadKg = 20.0)
        assertEquals(true, LoadSuggestion.next(listOf(vest, set("2", kg = null)), target)?.added)
    }
}
