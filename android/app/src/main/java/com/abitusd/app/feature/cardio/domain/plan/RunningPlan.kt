package com.abitusd.app.feature.cardio.domain.plan

import com.abitusd.app.feature.cardio.domain.CardioWorkout
import kotlin.math.ceil

/**
 * Plans from 1 km to the marathon, pure and deterministic. Own progression informed by public
 * guidance, not copied from it: run and walk first (NHS Couch to 5K); most running easy and at
 * most one hard session a week (Seiler 2010); the long run grows slowly with a lighter week
 * every fourth; less volume before the race (Bosquet 2007). Not medical advice.
 */
object RunningPlan {
    const val EASE_S = 5 * 60

    private val STAGES =
        listOf(
            Stage(60, 90, 8),
            Stage(90, 90, 7),
            Stage(150, 120, 5),
            Stage(240, 120, 4),
            Stage(360, 120, 3),
            Stage(480, 120, 3),
            Stage(720, 120, 2),
            Stage(1200, 0, 1),
            Stage(1500, 0, 1),
            Stage(1800, 0, 1),
        )

    fun weeks(spec: PlanSpec): List<List<PlanSession>> {
        val paces = PlanPaces(spec.pace)
        val baseMin = ceil(PlanSpec.meters(spec.distance) / 1000 * paces.easy / 60).toInt().coerceIn(MIN_BASE, MAX_BASE)
        val base = base(spec, baseMin)
        val from = if (base.isNotEmpty()) baseMin else spec.continuousMin
        val peak = PlanShape.peak(spec, paces.long)
        val longs = build(spec, from * 60.0 / paces.long, peak, base.size)
        val taper = PlanShape.taper(spec.distance).map { peak * it }
        return base + longs.mapIndexed { i, km -> week(spec, i, km) } + taper.map { week(spec, 0, it) } +
            listOf(raceWeek(spec))
    }

    /** The workout of a session key, or null when the key is not of a plan. */
    fun workout(key: String): CardioWorkout? {
        val (spec, week, session) = PlanSpec.parse(key) ?: return null
        val found = weeks(spec).getOrNull(week)?.getOrNull(session) ?: return null
        return CardioWorkout(key, found.steps)
    }

    private fun base(
        spec: PlanSpec,
        target: Int,
    ): List<List<PlanSession>> {
        if (spec.continuousMin >= target) return emptyList()
        val first = STAGES.indexOfLast { it.runS <= spec.continuousMin * 60 }.coerceAtLeast(0)
        val last = STAGES.indexOfFirst { it.runS >= target * 60 }
        return STAGES.subList(first, maxOf(first, last) + 1).flatMapIndexed { i, stage ->
            val week = List(spec.days) { PlanSteps.runWalk(stage) }
            // Gentle plans stay one more week on every third stage.
            if (spec.gentle && i % GENTLE_EVERY == GENTLE_EVERY - 1) listOf(week, week) else listOf(week)
        }
    }

    /** Long run of every building week, up to the peak and at least as long as the goal asks. */
    private fun build(
        spec: PlanSpec,
        startKm: Double,
        peak: Double,
        done: Int,
    ): List<Double> {
        val least = PlanShape.minWeeks(spec.distance) - done - PlanShape.taper(spec.distance).size - 1
        val floor = maxOf(least, if (spec.improve) IMPROVE_WEEKS else 1)
        var long = startKm.coerceIn(minOf(1.0, peak), maxOf(minOf(1.0, peak), peak * START_SHARE))
        val longs = mutableListOf<Double>()
        while ((long < peak || longs.size < floor) && longs.size < MAX_BUILD) {
            val climbing = long < peak && longs.size % CUT_EVERY == CUT_EVERY - 1
            // A week that rounds to the peak counts as the peak: the next one is lighter.
            if (climbing || (longs.lastOrNull() ?: 0.0) > peak - ROUNDING) {
                longs += long * CUT
            } else {
                val step = (long * GROWTH).coerceIn(MIN_STEP, MAX_STEP) * (if (spec.gentle) GENTLE else 1.0)
                long = minOf(peak, long + step)
                longs += long
            }
        }
        return longs
    }

    private fun week(
        spec: PlanSpec,
        index: Int,
        longKm: Double,
    ): List<PlanSession> {
        val easyKm = (longKm * EASY_SHARE).coerceIn(MIN_EASY, MAX_EASY)
        val week = MutableList(spec.days) { PlanSteps.easy(easyKm) }
        week[spec.days - 1] = PlanSteps.long(longKm)
        if (spec.improve) week[if (spec.days == 2) 0 else 1] = hard(spec, index)
        return week
    }

    private fun hard(
        spec: PlanSpec,
        index: Int,
    ): PlanSession {
        val extra = minOf(index / 2, if (spec.gentle) 1 else 3)
        val km = PlanSpec.meters(spec.distance) / 1000
        if (index % 2 == 0) {
            return when {
                spec.distance <= 3 -> PlanSteps.intervals(5 + extra, 400)
                spec.distance <= 10 -> PlanSteps.intervals(4 + extra, 800)
                else -> PlanSteps.intervals(5 + extra, 1000)
            }
        }
        return PlanSteps.tempo((km * TEMPO_SHARE + extra * 0.5).coerceIn(1.0, km.coerceIn(1.5, MAX_TEMPO)))
    }

    private fun raceWeek(spec: PlanSpec): List<PlanSession> {
        val km = PlanSpec.meters(spec.distance) / 1000
        val short = (km * RACE_SHARE).coerceIn(MIN_EASY, MAX_RACE_EASY)
        return List(spec.days - 1) { PlanSteps.easy(short) } + PlanSteps.race(PlanSpec.meters(spec.distance))
    }

    private const val MIN_BASE = 8
    private const val MAX_BASE = 30
    private const val GENTLE_EVERY = 3
    private const val IMPROVE_WEEKS = 4
    private const val MAX_BUILD = 40
    private const val CUT_EVERY = 4
    private const val CUT = 0.75
    private const val ROUNDING = 0.25
    private const val START_SHARE = 0.75
    private const val GROWTH = 0.1
    private const val MIN_STEP = 0.75
    private const val MAX_STEP = 1.5
    private const val GENTLE = 0.75
    private const val EASY_SHARE = 0.55
    private const val MIN_EASY = 1.5
    private const val MAX_EASY = 10.0
    private const val TEMPO_SHARE = 0.35
    private const val MAX_TEMPO = 10.0
    private const val RACE_SHARE = 0.3
    private const val MAX_RACE_EASY = 5.0
}
