package com.abitusd.app.feature.progress.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.progress.GoalEntity
import com.abitusd.app.core.sync.SyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

/** Dated goals: saved on the device first, then sent with the rest of the user data. */
@HiltViewModel
class GoalsViewModel
    @Inject
    constructor(
        database: AbitusDatabase,
        private val scheduler: SyncScheduler,
    ) : ViewModel() {
        private val dao = database.goalDao()

        val goals = dao.goals().stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

        fun add(
            exerciseId: String,
            start: Double,
            target: Double,
            weeks: Int,
        ) = save(
            GoalEntity(
                UUID.randomUUID().toString(),
                exerciseId,
                target,
                start,
                LocalDate.now().toString(),
                LocalDate.now().plusWeeks(weeks.toLong()).toString(),
                updatedAt = System.currentTimeMillis(),
                dirty = true,
            ),
        )

        fun remove(goal: GoalEntity) {
            val now = System.currentTimeMillis()
            save(goal.copy(deletedAt = now, updatedAt = now, dirty = true))
        }

        private fun save(row: GoalEntity) =
            viewModelScope.launch {
                dao.upsert(listOf(row))
                scheduler.requestSync()
            }

        private companion object {
            const val STOP_MS = 5_000L
        }
    }
