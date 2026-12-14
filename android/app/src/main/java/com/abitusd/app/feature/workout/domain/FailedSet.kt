package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.database.session.SetEntity

/** Tried and missed: a completed set with zero reps. Needs no new column on either side. */
val SetEntity.failed: Boolean get() = completedAt != null && reps == 0
