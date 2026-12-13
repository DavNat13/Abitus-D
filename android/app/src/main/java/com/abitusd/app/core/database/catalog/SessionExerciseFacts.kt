package com.abitusd.app.core.database.catalog

/**
 * What the active session needs of an exercise: whether its load is added load, its discipline
 * icon and its default rest (used when a set has no rest of its own).
 */
data class SessionExerciseFacts(
    val id: String,
    val usesBodyweight: Boolean,
    val iconKey: String?,
    val defaultRestSeconds: Int? = null,
    val metricType: String = "",
)
