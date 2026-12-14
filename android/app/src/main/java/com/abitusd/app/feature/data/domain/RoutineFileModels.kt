package com.abitusd.app.feature.data.domain

import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.planning.RoutineGroupEntity
import kotlinx.serialization.Serializable

/** Routine as shared between friends: no ids, no sync fields, SI units, plus readable names. */
@Serializable
data class RoutineFileDto(
    val format: String,
    val version: Int,
    val name: String,
    val notes: String = "",
    val exercises: List<RoutineFileExercise>,
    val groups: List<RoutineFileGroup> = emptyList(),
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
    val groups: List<RoutineGroupEntity> = emptyList(),
)

/** Superset or AMRAP definition; a group letter without one is a plain superset. */
@Serializable
data class RoutineFileGroup(
    val code: String,
    val kind: String,
    val rounds: Int? = null,
    val timeCapS: Int? = null,
    val restS: Int? = null,
)
