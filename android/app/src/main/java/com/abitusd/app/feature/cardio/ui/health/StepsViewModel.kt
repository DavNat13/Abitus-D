package com.abitusd.app.feature.cardio.ui.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.feature.cardio.data.HealthRepository
import com.abitusd.app.feature.cardio.domain.HealthAccess
import com.abitusd.app.feature.cardio.domain.StepsLogic
import com.abitusd.app.feature.cardio.domain.StepsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/** Steps of the week, read from Health Connect each time the screen opens; nothing is saved. */
@HiltViewModel
class StepsViewModel
    @Inject
    constructor(
        private val health: HealthRepository,
    ) : ViewModel() {
        private val mutable = MutableStateFlow<StepsState>(StepsState.Loading)
        val state = mutable.asStateFlow()
        val permissions get() = health.stepsPermissions

        fun refresh() {
            viewModelScope.launch {
                val today = LocalDate.now()
                val access = HealthAccess.of(health.status())
                val allowed = StepsLogic.hasAccess(health.granted(), health.stepsPermissions)
                val granted = access == HealthAccess.AVAILABLE && allowed
                val first = StepsLogic.weekStart(today)
                val counts = if (granted) health.stepsByDay(first, first.plusDays(6)) else null
                mutable.value = StepsLogic.state(access, granted, counts, today)
            }
        }
    }
