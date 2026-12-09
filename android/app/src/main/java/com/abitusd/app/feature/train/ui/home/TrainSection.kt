package com.abitusd.app.feature.train.ui.home

import androidx.annotation.StringRes
import com.abitusd.app.R
import kotlinx.serialization.Serializable

/** Screens opened from the cards of the Entrenar front page; history keeps its own route. */
@Serializable
enum class TrainSection(
    @param:StringRes val title: Int,
    @param:StringRes val subtitle: Int,
) {
    ROUTINES(R.string.train_tab_routines, R.string.train_routines_subtitle),
    PROGRAMS(R.string.train_tab_programs, R.string.train_programs_subtitle),
    CALENDAR(R.string.train_tab_calendar, R.string.train_calendar_subtitle),
    TEMPLATES(R.string.train_tile_templates, R.string.train_templates_subtitle),
}
