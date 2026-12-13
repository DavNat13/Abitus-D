package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import java.util.UUID

/** A new session with its exercises and planned (not yet completed) sets. */
data class NewSession(
    val session: WorkoutSessionEntity,
    val exercises: List<SessionExerciseEntity>,
    val sets: List<SetEntity>,
)

/**
 * Builds sessions from a routine or from nothing. Pure: ids and clock are injected for tests.
 * For the exercises in [bodyweight] (catalog usesBodyweight) the target load is added load (lastre).
 */
class SessionFactory(
    private val bodyweight: Set<String> = emptySet(),
    private val metricTypes: Map<String, String> = emptyMap(),
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    fun fromRoutine(
        title: String,
        routineId: String?,
        scheduledWorkoutId: String?,
        planned: List<RoutineExerciseEntity>,
        now: Long,
        readiness: Readiness = Readiness(),
    ): NewSession {
        val session =
            WorkoutSessionEntity(
                id = newId(),
                routineId = routineId,
                scheduledWorkoutId = scheduledWorkoutId,
                title = title,
                startedAt = now,
                sleepQuality = readiness.sleep,
                energy = readiness.energy,
                updatedAt = now,
                dirty = true,
            )
        val ordered = planned.sortedBy { it.position }
        val exercises =
            ordered.mapIndexed { index, p ->
                exercise(session.id, p.exerciseId, index, now, p.groupId, TargetMatcher.rowId(session.id, p.id))
                    .copy(
                        measures = measuresOf(p)?.let(Measures::encode).orEmpty(),
                        loadType = p.loadType,
                        loadCount = p.loadCount,
                        perSide = p.perSide,
                    )
            }
        val sets =
            exercises.zip(ordered).flatMap { (e, p) ->
                SetPlan.expand(p).flatMapIndexed { i, target ->
                    sides(p).map { side -> plannedSet(e, i, now, target, side) }
                }
            }
        return NewSession(session, exercises, sets)
    }

    /** Null when neither the routine nor the catalog say what is measured: every target is kept. */
    private fun measuresOf(p: RoutineExerciseEntity): Set<Measure>? {
        val metric = metricTypes[p.exerciseId]
        return if (p.measures.isBlank() && metric == null) null else Measures.of(p.measures, metric)
    }

    private fun sides(p: RoutineExerciseEntity) = if (p.perSide) listOf("left", "right") else listOf("both")

    fun exercise(
        sessionId: String,
        exerciseId: String,
        position: Int,
        now: Long,
        groupId: String = "",
        id: String = newId(),
    ) = SessionExerciseEntity(
        id = id,
        sessionId = sessionId,
        exerciseId = exerciseId,
        position = position,
        groupId = groupId,
        updatedAt = now,
        dirty = true,
    )

    /**
     * A pending set with the targets of the measures chosen for the exercise; the reps default to
     * the top of the range. Added load (lastre) and assistance (negative) go apart from the load.
     */
    fun plannedSet(
        exercise: SessionExerciseEntity,
        index: Int,
        now: Long,
        target: PlannedSet? = null,
        side: String = "both",
    ): SetEntity {
        val keys = exercise.measures.split(',').toSet()

        fun <T> keep(
            measure: Measure,
            value: T?,
        ) = value.takeIf { exercise.measures.isBlank() || measure.key in keys }

        val assisted = exercise.loadType == LoadType.ASSISTED.key
        val added =
            assisted || exercise.loadType == LoadType.ADDED.key ||
                (exercise.loadType.isBlank() && exercise.exerciseId in bodyweight)
        val load = keep(Measure.LOAD, target?.loadKg)
        return SetEntity(
            id = newId(),
            sessionExerciseId = exercise.id,
            exerciseId = exercise.exerciseId,
            performedAt = now,
            setIndex = index,
            setType = target?.type ?: SetType.NORMAL,
            side = side,
            reps = keep(Measure.REPS, target?.repsMax ?: target?.repsMin),
            loadKg = load?.takeUnless { added },
            addedLoadKg = load?.takeIf { added }?.let { if (assisted) -it else it },
            durationS = keep(Measure.DURATION, target?.durationS),
            distanceM = keep(Measure.DISTANCE, target?.distanceM),
            tempo = keep(Measure.TEMPO, target?.tempo).orEmpty(),
            heightM = keep(Measure.HEIGHT, target?.heightM),
            calories = keep(Measure.CALORIES, target?.calories),
            speedMps = keep(Measure.SPEED, target?.speedMps),
            paceSPerKm = keep(Measure.PACE, target?.paceSPerKm),
            inclinePct = keep(Measure.INCLINE, target?.inclinePct),
            rpe = keep(Measure.RPE, target?.rpe),
            rir = keep(Measure.RIR, target?.rir),
            restS = target?.restS,
            updatedAt = now,
            dirty = true,
        )
    }
}

/** Pre-session check (10f): sleep and energy from 1 to 5, both optional. */
data class Readiness(
    val sleep: Int? = null,
    val energy: Int? = null,
)
