package com.abitusd.app.feature.data.domain

import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID

/** Routine as shared between friends: no ids, no sync fields, SI units, plus readable names. */
@Serializable
data class RoutineFileDto(
    val format: String,
    val version: Int,
    val name: String,
    val notes: String = "",
    val exercises: List<RoutineFileExercise>,
) {
    companion object {
        const val FORMAT = "abitus-d-routine"
    }
}

@Serializable
data class RoutineFileExercise(
    val exerciseId: String,
    val exerciseName: String = "",
    val groupId: String = "",
    val targetSets: Int? = null,
    val targetRepsMin: Int? = null,
    val targetRepsMax: Int? = null,
    val targetLoadKg: Double? = null,
    val targetRpe: Double? = null,
    val targetRir: Int? = null,
    val targetDurationS: Int? = null,
    val targetDistanceM: Double? = null,
    val restSeconds: Int? = null,
    val notes: String = "",
)

/** A routine read from a file with fresh ids; [skipped] exercises are unknown on this phone. */
data class RoutineImport(
    val routine: RoutineEntity,
    val exercises: List<RoutineExerciseEntity>,
    val skipped: Int,
)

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

    fun encode(
        routine: RoutineEntity,
        exercises: List<RoutineExerciseEntity>,
        names: Map<String, String>,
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
        return RoutineImport(routine, rows, dto.exercises.size - rows.size)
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
