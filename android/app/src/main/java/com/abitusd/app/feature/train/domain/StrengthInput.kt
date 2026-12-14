package com.abitusd.app.feature.train.domain

/** What the plan is built from: weekly days, usable equipment, goal, level and minutes. */
data class StrengthInput(
    val days: Int,
    val available: Set<String>,
    val goal: String?,
    val level: String?,
    val minutes: Int,
)
