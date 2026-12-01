package com.abitusd.app.feature.cardio.data

import com.abitusd.app.core.database.cardio.ActiveCardioEntity
import com.abitusd.app.feature.cardio.domain.LiveStats
import com.abitusd.app.feature.cardio.domain.WorkoutStatus

/** Live view of the GPS activity in progress. */
data class CardioLive(
    val active: ActiveCardioEntity,
    val stats: LiveStats,
    val fixes: Int,
    val workout: WorkoutStatus? = null,
)
