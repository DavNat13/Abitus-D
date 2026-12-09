package com.abitusd.app.core.designsystem.icon

import androidx.annotation.DrawableRes
import com.abitusd.app.R

/**
 * Semantic icons of the session cards (19e Tarea E), same source and weight as [AppIcons]
 * (Material Symbols Outlined, weight 400, 24 dp). Kept apart only because AppIcons is at the
 * 150-line limit; screens use these names, never drawable files.
 */
object SetIcons {
    @DrawableRes val Reps = R.drawable.ic_repeat

    @DrawableRes val Rpe = R.drawable.ic_speed

    @DrawableRes val Rir = R.drawable.ic_battery_horiz_050

    @DrawableRes val Load = R.drawable.ic_fitness_center

    @DrawableRes val AddedLoad = R.drawable.ic_weight

    @DrawableRes val Duration = R.drawable.ic_timer

    @DrawableRes val Drag = R.drawable.ic_drag_indicator

    @DrawableRes val SetType = R.drawable.ic_tune

    @DrawableRes val Target = R.drawable.ic_flag

    @DrawableRes val Done = R.drawable.ic_check_circle

    @DrawableRes val Warmup = R.drawable.ic_trending_up
}
