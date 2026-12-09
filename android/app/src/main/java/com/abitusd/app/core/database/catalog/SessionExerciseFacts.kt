package com.abitusd.app.core.database.catalog

/** What the active session needs of an exercise: whether its load is added load and its discipline icon. */
data class SessionExerciseFacts(
    val id: String,
    val usesBodyweight: Boolean,
    val iconKey: String?,
)
