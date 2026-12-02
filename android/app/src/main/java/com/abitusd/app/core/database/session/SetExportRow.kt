package com.abitusd.app.core.database.session

/** One set with its session and exercise; the columns of the sets CSV (SI units). */
data class SetExportRow(
    val sessionId: String,
    val sessionTitle: String,
    val startedAt: Long,
    val endedAt: Long?,
    val sessionExerciseId: String,
    val exerciseId: String,
    val position: Int,
    val exerciseName: String,
    val setId: String,
    val setIndex: Int,
    val setType: String,
    val side: String,
    val reps: Int?,
    val loadKg: Double?,
    val addedLoadKg: Double?,
    val durationS: Int?,
    val distanceM: Double?,
    val rpe: Double?,
    val rir: Int?,
    val restS: Int?,
    val performedAt: Long,
    val completedAt: Long?,
    val notes: String,
)
