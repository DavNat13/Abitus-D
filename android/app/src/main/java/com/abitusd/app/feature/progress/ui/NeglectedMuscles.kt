package com.abitusd.app.feature.progress.ui

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.i18n.AppLocale
import com.abitusd.app.feature.train.data.VolumeCalculator
import com.abitusd.app.feature.train.domain.PlannedSets
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.ZoneId

/** "What to train today": muscles under the weekly minimum with their sets and frequency. */
internal class NeglectedMuscles(
    private val database: AbitusDatabase,
    private val volume: VolumeCalculator,
    private val zone: ZoneId,
) {
    /** Muscles under the weekly minimum over the last 7 days, the biggest gap first. */
    suspend fun trainToday(
        today: LocalDate,
        minSets: Int,
    ): List<MuscleHabit> {
        val week = sets(today.minusDays(WEEK), today.plusDays(1)).associateBy { it.id }
        val dayCounts = mutableMapOf<Int, Int>()
        for (d in 0 until FREQUENCY_DAYS) {
            val day = today.minusDays(d.toLong())
            sets(day, day.plusDays(1)).filter { it.sets > 0 }.forEach {
                dayCounts[it.id] =
                    (dayCounts[it.id] ?: 0) + 1
            }
        }
        val names = database.libraryDao().muscleGroups(AppLocale.current()).first()
        return names
            .map { m ->
                MuscleHabit(
                    m.name,
                    week[m.id]?.sets ?: 0.0,
                    (dayCounts[m.id] ?: 0) * WEEK.toDouble() / FREQUENCY_DAYS,
                )
            }.filter { it.sets < minSets }
            .sortedBy { it.sets }
            .take(TOP)
    }

    private suspend fun sets(
        from: LocalDate,
        to: LocalDate,
    ) = volume.byMuscle(
        database.progressDao().setsPerExercise(ms(from), ms(to)).map { PlannedSets(it.exerciseId, it.sets) },
        AppLocale.current(),
    )

    private fun ms(d: LocalDate) = d.atStartOfDay(zone).toInstant().toEpochMilli()

    private companion object {
        const val WEEK = 7L
        const val FREQUENCY_DAYS = 28
        const val TOP = 3
    }
}
