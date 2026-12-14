package com.abitusd.app.feature.workout.ui.active

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.catalog.SessionExerciseFacts
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.WorkoutSessionEntity
import com.abitusd.app.feature.library.domain.ExerciseNames
import com.abitusd.app.feature.train.data.RoutineRepository
import com.abitusd.app.feature.workout.data.Comeback
import com.abitusd.app.feature.workout.data.SessionPlanner
import com.abitusd.app.feature.workout.domain.ReturnPlan
import com.abitusd.app.feature.workout.data.WorkoutRepository
import com.abitusd.app.feature.workout.domain.ExerciseTarget
import com.abitusd.app.feature.workout.domain.TargetMatcher
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

/**
 * Builds the blocks of the active session with names, last time, catalog facts and today's
 * target. The target is not stored: it is read again from the routine and the block
 * progression of the day the session started (no schema change). One instance per screen.
 */
class SessionBlocks
    @Inject
    constructor(
        private val workouts: WorkoutRepository,
        private val names: ExerciseNames,
        private val routines: RoutineRepository,
        private val planner: SessionPlanner,
        private val comeback: Comeback,
        private val database: AbitusDatabase,
    ) {
        private var nameCache: Map<String, String> = emptyMap()
        private val lastTimes = mutableMapOf<String, List<SetEntity>>()
        private val facts = mutableMapOf<String, SessionExerciseFacts>()
        private val equipment = mutableMapOf<String, List<String>>()
        private var plannedFor: String? = null
        private var planned: List<RoutineExerciseEntity> = emptyList()

        suspend fun build(
            session: WorkoutSessionEntity?,
            exercises: List<SessionExerciseEntity>,
            sets: List<SetEntity>,
        ): List<ExerciseBlock> {
            if (nameCache.isEmpty()) nameCache = names.all()
            exercises.filter { it.exerciseId !in lastTimes }.forEach {
                lastTimes[it.exerciseId] = workouts.lastTime(it.exerciseId, it.sessionId)
            }
            val missing = exercises.map { it.exerciseId }.filter { it !in facts }.distinct()
            if (missing.isNotEmpty()) {
                database.libraryDao().sessionFacts(missing).forEach { facts[it.id] = it }
                val slugs = database.periodizationDao().equipmentSlugs(missing).groupBy({ it.exerciseId }, { it.slug })
                missing.forEach { equipment[it] = slugs[it].orEmpty() }
            }
            val rows = TargetMatcher.match(exercises, planned(session))
            val targets =
                rows.mapNotNull { (rowId, row) ->
                    ExerciseTarget.of(row, facts[row.exerciseId]?.usesBodyweight == true)?.let { rowId to it }
                }
            return buildBlocks(exercises, sets, BlockContext(nameCache, lastTimes, facts, targets.toMap(), equipment, rows))
        }

        /** The routine after the progression of the session's start day, read once per session. */
        private suspend fun planned(session: WorkoutSessionEntity?): List<RoutineExerciseEntity> {
            if (session == null || plannedFor == session.id) return planned
            val routineId = session.routineId
            val day = Instant.ofEpochMilli(session.startedAt).atZone(ZoneId.systemDefault()).toLocalDate()
            planned =
                routineId
                    ?.let { routines.exercisesOnce(it) }
                    ?.takeIf { it.isNotEmpty() }
                    ?.let { planner.plan(it, travel = false, today = day, excludeSessionId = session.id).exercises }
                    ?.let { ReturnPlan.apply(it, comeback.percentOf(session.id)) }
                    .orEmpty()
            plannedFor = session.id
            return planned
        }
    }
