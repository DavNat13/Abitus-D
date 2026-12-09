package com.abitusd.app.feature.progress.ui.home

import com.abitusd.app.core.database.progress.RangeTotals
import com.abitusd.app.feature.progress.data.ExerciseAnalysis
import com.abitusd.app.feature.progress.domain.Balance
import com.abitusd.app.feature.progress.domain.VerdictKind
import com.abitusd.app.feature.progress.ui.body.MuscleLoad

/** What the main card of Progreso shows: the best verdict, this week, or an invitation to train. */
enum class ProgressHero { IMPROVING, WEEK, EMPTY }

/** Choices and live figures of the Progreso front page, kept apart so they can be tested. */
internal object ProgressHomeFacts {
    /** The exercise with the biggest rise in the window, or null when none is improving. */
    fun best(analyses: List<ExerciseAnalysis>): ExerciseAnalysis? =
        analyses.filter { it.verdict.kind == VerdictKind.PROGRESS }.maxByOrNull { it.verdict.changePct4w }

    fun hero(
        analyses: List<ExerciseAnalysis>,
        week: RangeTotals?,
        trained: Int,
    ): ProgressHero =
        when {
            best(analyses) != null -> ProgressHero.IMPROVING
            trained > 0 || (week?.sessions ?: 0) > 0 -> ProgressHero.WEEK
            else -> ProgressHero.EMPTY
        }

    fun improving(analyses: List<ExerciseAnalysis>): Int = analyses.count { it.verdict.kind == VerdictKind.PROGRESS }

    fun stagnant(
        analyses: List<ExerciseAnalysis>,
        isStagnant: (ExerciseAnalysis) -> Boolean,
    ): Int = analyses.count(isStagnant)

    /** The exercise with the highest estimated 1RM, or null without any. */
    fun bestRecord(analyses: List<ExerciseAnalysis>): ExerciseAnalysis? =
        analyses.filter { it.records.bestE1rm != null }.maxByOrNull { it.records.bestE1rm ?: 0.0 }

    /** Muscles trained in the period that stay under the weekly minimum. */
    fun lowMuscles(
        byKey: Map<String, MuscleLoad>,
        minSets: Int,
    ): Int = byKey.values.count { it.perWeek > 0.0 && it.perWeek < minSets }

    /** Muscles with sets in the period; zero means there is nothing to read on the map. */
    fun trainedMuscles(byKey: Map<String, MuscleLoad>): Int = byKey.values.count { it.perWeek > 0.0 }

    /** Pairs flagged as unbalanced (same slugs as the balance card: the map keys without svg_). */
    fun balanceAlerts(byKey: Map<String, MuscleLoad>): Int =
        Balance
            .pairs(byKey.mapKeys { it.key.removePrefix("svg_") }.mapValues { it.value.perWeek })
            .count { it.alert }
}
