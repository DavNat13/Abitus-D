package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionGuardsTest {
    private val set =
        SetEntity(id = "s", sessionExerciseId = "e", exerciseId = "x", performedAt = 0, setIndex = 0, updatedAt = 0)
    private val done = set.copy(completedAt = 1)

    @Test
    fun swapKeepsLoadOfTheSameKindAndClearsTheOther() {
        val weighted = set.copy(loadKg = 60.0)
        val bodyweight = set.copy(addedLoadKg = 10.0)
        assertEquals(60.0, SessionGuards.swapped(weighted, "y", false, 1).loadKg)
        assertEquals(null, SessionGuards.swapped(weighted, "y", true, 1).addedLoadKg)
        assertEquals(null, SessionGuards.swapped(weighted, "y", true, 1).loadKg)
        assertEquals(10.0, SessionGuards.swapped(bodyweight, "y", true, 1).addedLoadKg)
        val toWeighted = SessionGuards.swapped(bodyweight, "y", false, 1)
        assertEquals(null, toWeighted.addedLoadKg)
        assertEquals("y", toWeighted.exerciseId)
    }

    @Test
    fun finishCountsPendingAndDoneIgnoringRemoved() {
        val check = SessionGuards.finishCheck(listOf(done, set, set, set.copy(deletedAt = 5)))
        assertEquals(FinishCheck(done = 1, pending = 2), check)
        assertTrue(check.incomplete)
        assertFalse(SessionGuards.finishCheck(listOf(done, done)).incomplete)
    }

    @Test
    fun discardIsOfferedOnlyWithoutSetsDone() {
        assertTrue(SessionGuards.canOfferDiscard(listOf(set)))
        assertTrue(SessionGuards.canOfferDiscard(emptyList()))
        assertFalse(SessionGuards.canOfferDiscard(listOf(set, done)))
    }

    @Test
    fun removingAsksOnlyForDoneSetsOrSetsWithValues() {
        assertFalse(SessionGuards.removeSetNeedsConfirm(set))
        assertFalse(SessionGuards.removeSetNeedsConfirm(set.copy(loadKg = 0.0)))
        assertTrue(SessionGuards.removeSetNeedsConfirm(done))
        assertTrue(SessionGuards.removeSetNeedsConfirm(set.copy(reps = 8)))
        assertTrue(SessionGuards.removeSetNeedsConfirm(set.copy(rir = 0)))
        assertTrue(SessionGuards.removeSetNeedsConfirm(set.copy(notes = "grip")))
    }

    @Test
    fun swapAsksOnlyWithSetsDone() {
        assertFalse(SessionGuards.swapNeedsConfirm(listOf(set)))
        assertTrue(SessionGuards.swapNeedsConfirm(listOf(set, done)))
    }

    @Test
    fun restFallsBackToExerciseDefaultThenNinety() {
        assertEquals(120, SessionGuards.restSeconds(120, 60))
        assertEquals(0, SessionGuards.restSeconds(0, 60))
        assertEquals(180, SessionGuards.restSeconds(null, 180))
        assertEquals(90, SessionGuards.restSeconds(null, 0))
        assertEquals(90, SessionGuards.restSeconds(null, null))
    }

    @Test
    fun visibleExerciseIsFollowedWhenReordering() {
        assertEquals(3, SessionGuards.followIndex(current = 1, from = 1, to = 3))
        assertEquals(1, SessionGuards.followIndex(current = 2, from = 0, to = 3))
        assertEquals(3, SessionGuards.followIndex(current = 2, from = 4, to = 1))
        assertEquals(0, SessionGuards.followIndex(current = 0, from = 2, to = 3))
    }

    @Test
    fun indexAfterRemovalStaysInRange() {
        assertEquals(1, SessionGuards.indexAfterRemoval(current = 2, removed = 0, size = 4))
        assertEquals(1, SessionGuards.indexAfterRemoval(current = 1, removed = 3, size = 4))
        assertEquals(2, SessionGuards.indexAfterRemoval(current = 3, removed = 3, size = 4))
        assertEquals(0, SessionGuards.indexAfterRemoval(current = 0, removed = 0, size = 1))
    }

    @Test
    fun warmupSaysWhyNothingWasAdded() {
        assertEquals(WarmupOutcome.NeedsLoad, WarmupPlan.outcome(listOf(set)))
        assertEquals(WarmupOutcome.AlreadyThere, WarmupPlan.outcome(listOf(set.copy(setType = SetType.WARMUP))))
        val bar = WarmupPlan.outcome(listOf(set.copy(loadKg = 100.0))) as WarmupOutcome.Add
        assertEquals(listOf(50.0 to 8, 70.0 to 5), bar.plan)
        assertFalse(bar.added)
        val lastre = WarmupPlan.outcome(listOf(set.copy(addedLoadKg = 20.0))) as WarmupOutcome.Add
        assertTrue(lastre.added)
    }
}
