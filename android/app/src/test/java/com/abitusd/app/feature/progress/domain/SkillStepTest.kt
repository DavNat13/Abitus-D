package com.abitusd.app.feature.progress.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillStepTest {
    private fun set(
        session: String,
        at: Long,
        reps: Int? = null,
        seconds: Int? = null,
    ) = WorkSet(session, at, reps, null, null, seconds)

    @Test
    fun threeSetsOfTwelveInTheLastSessionAreEnough() {
        val sets = (1..3).map { set("s", it.toLong(), reps = 12) }
        assertTrue(SkillStep.of(sets, Metric.REPS).ready)
    }

    @Test
    fun onlyTheLastSessionCounts() {
        val old = (1..3).map { set("old", it.toLong(), reps = 20) }
        val step = SkillStep.of(old + set("new", 10, reps = 12), Metric.REPS)
        assertFalse(step.ready)
        assertEquals(1, step.done)
        assertEquals(20, step.best)
    }

    @Test
    fun aSetPerSideCountsOnce() {
        val sets = (1..2).flatMap { listOf(set("s", it.toLong(), reps = 12), set("s", it.toLong(), reps = 12)) }
        val sided = sets.mapIndexed { i, s -> s.copy(side = if (i % 2 == 0) "left" else "right") }
        assertEquals(2, SkillStep.of(sided, Metric.REPS).done)
    }

    @Test
    fun holdsUseSeconds() {
        val sets = (1..3).map { set("s", it.toLong(), seconds = 30) }
        assertTrue(SkillStep.of(sets, Metric.DURATION).ready)
        assertEquals(30, SkillStep.of(sets, Metric.DURATION).best)
    }
}
