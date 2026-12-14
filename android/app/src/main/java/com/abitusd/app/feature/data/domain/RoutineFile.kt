package com.abitusd.app.feature.data.domain

import com.abitusd.app.core.database.planning.GroupKind
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.planning.RoutineGroupEntity
import kotlinx.serialization.json.Json
import java.util.UUID

/** Encodes and decodes shared routine files. Pure; decoding never trusts sizes or ranges. */
object RoutineFile {
    private val json = Json { ignoreUnknownKeys = true }
    private val pretty = Json { prettyPrint = true }
    private const val MAX_NAME = 80
    private const val MAX_TEXT = 500
    private const val MAX_EXERCISES = 60
    private const val MAX_COUNT = 1000
    private const val MAX_RPE = 10.0
    private const val MAX_REST_S = 3600
    private const val HOURS = 4

    fun encode(
        routine: RoutineEntity,
        exercises: List<RoutineExerciseEntity>,
        names: Map<String, String>,
        groups: List<RoutineGroupEntity> = emptyList(),
    ): String =
        pretty.encodeToString(
            RoutineFileDto.serializer(),
            RoutineFileDto(
                format = RoutineFileDto.FORMAT,
                version = 1,
                name = routine.name,
                notes = routine.notes,
                exercises =
                    exercises.sortedBy { it.position }.map {
                        RoutineFileExercise(
                            it.exerciseId,
                            names[it.exerciseId].orEmpty(),
                            it.groupId,
                            it.targetSets,
                            it.targetRepsMin,
                            it.targetRepsMax,
                            it.targetLoadKg,
                            it.targetRpe,
                            it.targetRir,
                            it.targetDurationS,
                            it.targetDistanceM,
                            it.restSeconds,
                            it.notes,
                        )
                    },
                groups = groups.map { RoutineFileGroup(it.code, it.kind, it.rounds, it.timeCapS, it.restS) },
            ),
        )

    /** Null when the text is not a routine file; only exercises in [known] are kept. */
    fun decode(
        text: String,
        known: Set<String>,
    ): RoutineImport? {
        val dto = runCatching { json.decodeFromString(RoutineFileDto.serializer(), text) }.getOrNull()
        if (dto?.format != RoutineFileDto.FORMAT || dto.name.isBlank()) return null
        val id = UUID.randomUUID().toString()
        val usable = dto.exercises.take(MAX_EXERCISES).filter { it.exerciseId in known }
        val rows = usable.mapIndexed { index, e -> row(id, index, e) }
        val routine = RoutineEntity(id, dto.name.trim().take(MAX_NAME), dto.notes.take(MAX_TEXT), updatedAt = 0)
        return RoutineImport(routine, rows, dto.exercises.size - rows.size, groups(id, dto.groups))
    }

    private fun groups(
        routineId: String,
        groups: List<RoutineFileGroup>,
    ) = groups
        .take(MAX_EXERCISES)
        .filter { it.kind == GroupKind.SUPERSET || it.kind == GroupKind.AMRAP }
        .distinctBy { it.code }
        .map { g ->
            RoutineGroupEntity(
                id = UUID.randomUUID().toString(),
                routineId = routineId,
                code = g.code.take(MAX_NAME),
                kind = g.kind,
                rounds = g.rounds?.takeIf { it in 1..MAX_COUNT },
                timeCapS = g.timeCapS?.takeIf { it in 1..MAX_REST_S * HOURS },
                restS = g.restS?.takeIf { it in 0..MAX_REST_S },
                updatedAt = 0,
            )
        }

    private fun row(
        routineId: String,
        index: Int,
        e: RoutineFileExercise,
    ) = RoutineExerciseEntity(
        id = UUID.randomUUID().toString(),
        routineId = routineId,
        exerciseId = e.exerciseId,
        position = index,
        groupId = e.groupId.take(MAX_NAME),
        targetSets = e.targetSets?.takeIf { it in 1..MAX_COUNT },
        targetRepsMin = e.targetRepsMin?.takeIf { it in 0..MAX_COUNT },
        targetRepsMax = e.targetRepsMax?.takeIf { it in 0..MAX_COUNT },
        targetLoadKg = e.targetLoadKg?.takeIf { it in 0.0..MAX_COUNT.toDouble() },
        targetRpe = e.targetRpe?.takeIf { it in 0.0..MAX_RPE },
        targetRir = e.targetRir?.takeIf { it in 0..MAX_COUNT },
        targetDurationS = e.targetDurationS?.takeIf { it >= 0 },
        targetDistanceM = e.targetDistanceM?.takeIf { it >= 0 },
        restSeconds = e.restSeconds?.takeIf { it in 0..MAX_REST_S },
        notes = e.notes.take(MAX_TEXT),
        updatedAt = 0,
    )
}
