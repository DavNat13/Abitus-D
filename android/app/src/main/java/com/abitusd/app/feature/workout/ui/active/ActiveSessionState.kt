package com.abitusd.app.feature.workout.ui.active

import com.abitusd.app.core.database.catalog.SessionExerciseFacts
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.planning.SessionGroupEntity
import com.abitusd.app.core.database.session.ActiveSessionEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.feature.workout.domain.ExerciseTarget
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.Measures
import com.abitusd.app.feature.workout.domain.SetValues

/**
 * One exercise of the session with its sets, the sets of the previous time and, when it comes
 * from the routine, today's target. [bodyweight] means the load edited is added load (lastre).
 */
data class ExerciseBlock(
    val exercise: SessionExerciseEntity,
    val name: String,
    val sets: List<SetEntity>,
    val lastTime: List<SetEntity>,
    val target: ExerciseTarget? = null,
    val bodyweight: Boolean = false,
    val iconKey: String? = null,
    val defaultRestS: Int? = null,
    val metricType: String? = null,
    val equipment: List<String> = emptyList(),
    val technique: String = "",
) {
    /** Chosen for this exercise, or the catalog proposal plus whatever the sets already hold. */
    val measures: Set<Measure>
        get() {
            // A routine that asks for a load needs the field, whatever else was chosen.
            val asked = if (target?.loadKg != null) setOf(Measure.LOAD) else emptySet()
            return asked +
                if (exercise.measures.isNotBlank()) {
                    Measures.of(exercise.measures, metricType)
                } else {
                    Measures.defaults(metricType) + sets.flatMap { SetValues.present(it) }
                }
        }

    val loadType get() = LoadType.of(exercise.loadType, equipment, bodyweight)
    val done get() = sets.count { it.completedAt != null }

    val finished get() = sets.isNotEmpty() && done == sets.size
}

data class ActiveSessionState(
    val loading: Boolean = true,
    val session: WorkoutSessionEntity? = null,
    val blocks: List<ExerciseBlock> = emptyList(),
    val index: Int = 0,
    val restEndsAt: Long? = null,
    val restTotalS: Int = 0,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val groups: List<SessionGroupEntity> = emptyList(),
)

/** Lookups that turn session rows into blocks; targets are keyed by session exercise id. */
internal data class BlockContext(
    val names: Map<String, String>,
    val lastTimes: Map<String, List<SetEntity>>,
    val facts: Map<String, SessionExerciseFacts> = emptyMap(),
    val targets: Map<String, ExerciseTarget> = emptyMap(),
    val equipment: Map<String, List<String>> = emptyMap(),
    /** The routine row of each session exercise, for its own name and technique. */
    val rows: Map<String, RoutineExerciseEntity> = emptyMap(),
)

/** Groups the session rows into blocks in exercise order. */
internal fun buildBlocks(
    exercises: List<SessionExerciseEntity>,
    sets: List<SetEntity>,
    context: BlockContext,
): List<ExerciseBlock> {
    val byExercise = sets.groupBy { it.sessionExerciseId }
    return exercises.map { e ->
        val facts = context.facts[e.exerciseId]
        ExerciseBlock(
            exercise = e,
            name = context.rows[e.id]?.customName?.ifBlank { null } ?: context.names[e.exerciseId].orEmpty(),
            technique = context.rows[e.id]?.technique.orEmpty(),
            sets = byExercise[e.id].orEmpty().sortedBy { it.setIndex },
            lastTime = context.lastTimes[e.exerciseId].orEmpty(),
            target = context.targets[e.id],
            bodyweight = facts?.usesBodyweight == true,
            iconKey = facts?.iconKey,
            defaultRestS = facts?.defaultRestSeconds,
            metricType = facts?.metricType,
            equipment = context.equipment[e.exerciseId].orEmpty(),
        )
    }
}

/** The rows the screen is built from, read together. */
internal data class SessionSnapshot(
    val active: ActiveSessionEntity,
    val session: WorkoutSessionEntity?,
    val exercises: List<SessionExerciseEntity>,
    val sets: List<SetEntity>,
)

internal fun ActiveSessionEntity?.index(size: Int) = (this?.exerciseIndex ?: 0).coerceIn(0, (size - 1).coerceAtLeast(0))
