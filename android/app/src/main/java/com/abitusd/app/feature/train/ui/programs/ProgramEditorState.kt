package com.abitusd.app.feature.train.ui.programs

import com.abitusd.app.core.database.planning.ProgramDayEntity
import com.abitusd.app.core.database.planning.ProgramEntity
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.feature.train.data.ProgramRepository

data class ProgramEditorState(
    val isNew: Boolean = true,
    val program: ProgramEntity = ProgramRepository.newProgram("", DEFAULT_WEEKS),
    val days: List<ProgramDayEntity> = emptyList(),
    val routines: List<RoutineEntity> = emptyList(),
    val error: Int? = null,
    /** True once the user edits the program; drives the leave confirmation. */
    val changed: Boolean = false,
)

internal const val DEFAULT_WEEKS = 4
