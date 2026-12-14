package com.abitusd.app.feature.train.ui.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.planning.PlanningDao
import com.abitusd.app.core.database.planning.RoutineEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

private const val STOP_TIMEOUT_MS = 5000L

/** Routines grouped by folder, archived ones last. */
@HiltViewModel
class RoutinesViewModel
    @Inject
    constructor(
        dao: PlanningDao,
    ) : ViewModel() {
        val routines: StateFlow<List<RoutineEntity>> =
            dao.routines().stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())
    }
