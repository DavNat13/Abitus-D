package com.abitusd.app.feature.train.ui.programs

/** Choice for one cell of the weekly grid. */
sealed interface DayChoice {
    data object Unassigned : DayChoice

    data object Rest : DayChoice

    data object ActiveRest : DayChoice

    data class Train(
        val routineId: String,
    ) : DayChoice
}
