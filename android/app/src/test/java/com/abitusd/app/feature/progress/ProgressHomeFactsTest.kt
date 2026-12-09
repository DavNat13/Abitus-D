package com.abitusd.app.feature.progress

import com.abitusd.app.core.database.progress.RangeTotals
import com.abitusd.app.feature.progress.data.ExerciseAnalysis
import com.abitusd.app.feature.progress.domain.Records
import com.abitusd.app.feature.progress.domain.Verdict
import com.abitusd.app.feature.progress.domain.VerdictKind
import com.abitusd.app.feature.progress.ui.body.MuscleLoad
import com.abitusd.app.feature.progress.ui.home.ProgressHero
import com.abitusd.app.feature.progress.ui.home.ProgressHomeFacts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressHomeFactsTest {
    private fun analysis(
        id: String,
        kind: VerdictKind,
        pct: Double = 0.0,
        e1rm: Double? = null,
    ) = ExerciseAnalysis(
        id,
        id,
        "weight_reps",
        emptyList(),
        Verdict(kind, changePct4w = pct),
        Records(null, e1rm, null, null),
        emptyList(),
        null,
    )

    private val week = RangeTotals(sessions = 2, minutes = 90, volumeKg = 3000.0, sets = 20)
    private val none = RangeTotals(sessions = 0, minutes = 0, volumeKg = 0.0, sets = 0)

    @Test
    fun bestIsTheBiggestRiseAmongImprovingExercises() {
        val list =
            listOf(
                analysis("a", VerdictKind.PROGRESS, 2.0),
                analysis("b", VerdictKind.PROGRESS, 5.5),
                analysis("c", VerdictKind.REGRESS, 9.0),
            )
        assertEquals("b", ProgressHomeFacts.best(list)?.exerciseId)
        assertEquals(2, ProgressHomeFacts.improving(list))
    }

    @Test
    fun heroPrefersImprovingThenWeekThenInvitation() {
        val up = listOf(analysis("a", VerdictKind.PROGRESS, 1.0))
        val flat = listOf(analysis("a", VerdictKind.STABLE))
        assertEquals(ProgressHero.IMPROVING, ProgressHomeFacts.hero(up, none, 1))
        assertEquals(ProgressHero.WEEK, ProgressHomeFacts.hero(flat, week, 1))
        assertEquals(ProgressHero.WEEK, ProgressHomeFacts.hero(emptyList(), week, 0))
        assertEquals(ProgressHero.EMPTY, ProgressHomeFacts.hero(emptyList(), none, 0))
        assertEquals(ProgressHero.EMPTY, ProgressHomeFacts.hero(emptyList(), null, 0))
    }

    @Test
    fun stagnantCountUsesTheGivenRule() {
        val list = listOf(analysis("a", VerdictKind.STABLE), analysis("b", VerdictKind.REGRESS))
        assertEquals(1, ProgressHomeFacts.stagnant(list) { it.exerciseId == "b" })
    }

    @Test
    fun bestRecordIsTheHighestEstimatedOneRepMax() {
        val list =
            listOf(
                analysis("a", VerdictKind.STABLE, e1rm = 80.0),
                analysis("b", VerdictKind.STABLE, e1rm = 120.0),
                analysis("c", VerdictKind.STABLE),
            )
        assertEquals("b", ProgressHomeFacts.bestRecord(list)?.exerciseId)
        assertNull(ProgressHomeFacts.bestRecord(listOf(analysis("c", VerdictKind.STABLE))))
    }

    @Test
    fun lowMusclesIgnoresUntrainedOnesAndCountsOnlyUnderTheMinimum() {
        val byKey =
            mapOf(
                "svg_chest" to MuscleLoad("Chest", 4.0, 0.0),
                "svg_lats" to MuscleLoad("Lats", 12.0, 0.0),
                "svg_calves" to MuscleLoad("Calves", 0.0, 0.0),
            )
        assertEquals(1, ProgressHomeFacts.lowMuscles(byKey, 10))
        assertEquals(2, ProgressHomeFacts.trainedMuscles(byKey))
        assertEquals(0, ProgressHomeFacts.trainedMuscles(emptyMap()))
    }

    @Test
    fun balanceAlertsCountPairsFlaggedAsUnbalanced() {
        val byKey =
            mapOf(
                "svg_chest" to MuscleLoad("Chest", 14.0, 0.0),
                "svg_triceps" to MuscleLoad("Triceps", 6.0, 0.0),
                "svg_lats" to MuscleLoad("Lats", 4.0, 0.0),
            )
        assertEquals(true, ProgressHomeFacts.balanceAlerts(byKey) >= 1)
        assertEquals(0, ProgressHomeFacts.balanceAlerts(emptyMap()))
    }
}
