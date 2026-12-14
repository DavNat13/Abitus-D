package com.abitusd.app.core.designsystem.icon

import androidx.annotation.DrawableRes
import com.abitusd.app.R

/** Icon of each cardio activity key (phase 7), from the same Material Symbols set. */
object CardioIcons {
    @DrawableRes
    fun of(key: String): Int =
        when (key) {
            "run" -> R.drawable.ic_directions_run
            "walk", "hike" -> R.drawable.ic_directions_walk
            "ride" -> R.drawable.ic_directions_bike
            "row" -> R.drawable.ic_rowing
            "swim", "pool" -> R.drawable.ic_pool
            "match" -> R.drawable.ic_flag
            else -> R.drawable.ic_sports_gymnastics
        }

    @DrawableRes val Route = R.drawable.ic_directions_run

    @DrawableRes val Layers = R.drawable.ic_layers

    @DrawableRes val Settings = R.drawable.ic_tune
}
