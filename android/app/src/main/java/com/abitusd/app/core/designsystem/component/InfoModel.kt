package com.abitusd.app.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * Structured content of the "Cómo usar" sheet of one screen: what it is for ([summary]), one
 * card per part ([sections]), warnings and tips ([notices]) and an optional [example] that the
 * person opens on demand. Everything is a string resource, so it is localized.
 */
data class ScreenInfo(
    @param:StringRes val title: Int,
    @param:DrawableRes val icon: Int,
    @param:StringRes val summary: Int,
    val sections: List<InfoSection> = emptyList(),
    val notices: List<InfoNotice> = emptyList(),
    val example: InfoExample? = null,
) {
    /** Every string resource the sheet shows, for the tests that guard the content. */
    fun strings(): List<Int> =
        listOf(title, summary) +
            sections.flatMap { listOfNotNull(it.title, it.text) + it.points + it.steps } +
            notices.map { it.text } +
            listOfNotNull(example?.title, example?.code, example?.caption)
}

/** One card: icon and title, then an optional sentence, short points and numbered steps. */
data class InfoSection(
    @param:DrawableRes val icon: Int,
    @param:StringRes val title: Int,
    @param:StringRes val text: Int? = null,
    val points: List<Int> = emptyList(),
    val steps: List<Int> = emptyList(),
)

/** A tip, or a warning when [warning] is true (a typical mistake or a limit). */
data class InfoNotice(
    @param:StringRes val text: Int,
    val warning: Boolean = false,
)

/** Text shown in monospace inside an expandable card ("Ver ejemplo"), with a copy button. */
data class InfoExample(
    @param:StringRes val title: Int,
    @param:StringRes val code: Int,
    @param:StringRes val caption: Int? = null,
)
