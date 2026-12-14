package com.abitusd.app.feature.cardio.ui.summary

import android.content.Context
import android.content.res.Configuration
import com.abitusd.app.R
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.FieldTest
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.WorkoutLabels
import java.util.Locale

/**
 * The title of the card: the name the person gave the session, or nothing when that name is the automatic
 * name of the activity (in any language). No template prints it.
 */
internal fun customTitle(
    title: String,
    automatic: Collection<String>,
): String {
    val name = title.trim()
    return if (name.isEmpty() || automatic.any { it.trim().equals(name, ignoreCase = true) }) "" else name
}

/**
 * String resources the app uses as the automatic name of a session: every activity, the pool swim (saved by
 * PoolSaver) and the field tests (saved by CardioSaver).
 */
internal fun automaticTitleRes(): List<Int> =
    CardioActivity.entries.map { CardioLabels.name(it) } + R.string.swim_pool + FieldTest.entries.map { it.label }

/** Automatic names in the current language and in English: [automaticTitleRes] and the workout names. */
internal fun automaticTitles(context: Context): Set<String> {
    val config = Configuration(context.resources.configuration).apply { setLocale(Locale.ENGLISH) }
    val english = context.createConfigurationContext(config)
    val fromRes = automaticTitleRes().flatMap { listOf(context.getString(it), english.getString(it)) }
    val fromWorkouts = WorkoutLabels.automaticKeys().flatMap { listOf(WorkoutLabels.name(context, it), WorkoutLabels.name(english, it)) }
    return (fromRes + fromWorkouts).toSet()
}

/** A plan session name in either language; they are too many to list. */
internal fun isPlanTitle(
    context: Context,
    title: String,
): Boolean = WorkoutLabels.isPlanName(context, title.trim()) || WorkoutLabels.isPlanName(english(context), title.trim())

private fun english(context: Context): Context =
    context.createConfigurationContext(Configuration(context.resources.configuration).apply { setLocale(Locale.ENGLISH) })
