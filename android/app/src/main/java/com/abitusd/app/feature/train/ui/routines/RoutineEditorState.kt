package com.abitusd.app.feature.train.ui.routines

import com.abitusd.app.core.database.planning.RoutineGroupEntity
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.feature.train.data.CalendarRepository
import com.abitusd.app.feature.train.data.RoutineRepository
import java.time.LocalDate

enum class RoutineAction { DUPLICATE, ARCHIVE, DELETE, SCHEDULE_TODAY }

/** Runs [action] on the saved routine [id]. */
internal suspend fun RoutineRepository.perform(
    action: RoutineAction,
    id: String,
    archived: Boolean,
    copySuffix: String,
    calendar: CalendarRepository,
) = when (action) {
    RoutineAction.DUPLICATE -> duplicate(id, copySuffix)
    RoutineAction.ARCHIVE -> setArchived(id, !archived)
    RoutineAction.DELETE -> delete(id)
    RoutineAction.SCHEDULE_TODAY -> calendar.schedule(id, LocalDate.now())
}

data class RoutineEditorState(
    val isNew: Boolean = true,
    val routine: RoutineEntity = RoutineRepository.newRoutine(),
    val items: List<RoutineExerciseEntity> = emptyList(),
    val names: Map<String, String> = emptyMap(),
    val profiles: Map<String, ExerciseProfile> = emptyMap(),
    val volume: List<Pair<String, Double>> = emptyList(),
    val picking: Boolean = false,
    val groups: List<RoutineGroupEntity> = emptyList(),
    val error: Int? = null,
    /** True once the user edits anything; drives the leave confirmation. */
    val changed: Boolean = false,
)

internal fun RoutineEditorState.loaded(
    saved: RoutineEntity?,
    savedItems: List<RoutineExerciseEntity>,
    allNames: Map<String, String>,
    savedGroups: List<RoutineGroupEntity>,
) = copy(
    isNew = saved == null,
    routine = saved ?: routine,
    items = savedItems,
    names = allNames,
    groups = savedGroups,
)
