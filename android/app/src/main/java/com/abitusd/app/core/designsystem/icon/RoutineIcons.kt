package com.abitusd.app.core.designsystem.icon

import androidx.annotation.DrawableRes
import com.abitusd.app.R

/**
 * Icons of the planned-target rows of the routine editor, one distinct icon per target. Same
 * source and weight as [AppIcons] (Material Symbols Outlined, weight 400, 24 dp). Kept apart
 * from [SetIcons] so the session cards keep their own icons.
 */
object RoutineIcons {
    /** Effort (RPE): intensity of the set. */
    @DrawableRes val Rpe = R.drawable.ic_whatshot

    /** Reps in reserve (RIR): margin left before failure. */
    @DrawableRes val Rir = R.drawable.ic_shield

    /** Rest between sets: time waiting. */
    @DrawableRes val Rest = R.drawable.ic_hourglass_bottom

    /** Superset: exercises linked in sequence. */
    @DrawableRes val Group = R.drawable.ic_link
}
