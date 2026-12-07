package com.abitusd.app.feature.train.domain

import com.abitusd.app.core.database.planning.ProgramDayEntity
import java.util.UUID

/**
 * Copia los días de la semana 1 en las semanas 2 a [weeks]. Cada copia lleva un id nuevo y apunta
 * a la misma rutina, así que editar la rutina cambia todas las semanas a la vez.
 */
fun copyFirstWeek(
    days: List<ProgramDayEntity>,
    programId: String,
    weeks: Int,
): List<ProgramDayEntity> {
    val first = days.filter { it.weekIndex == FIRST_WEEK }
    val copies =
        (FIRST_WEEK + 1 until weeks).flatMap { week ->
            first.map {
                it.copy(
                    id = UUID.randomUUID().toString(),
                    programId = programId,
                    weekIndex = week,
                    updatedAt = 0,
                    dirty = false,
                )
            }
        }
    return first + copies
}

private const val FIRST_WEEK = 0
