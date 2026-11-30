package com.abitusd.app.feature.progress.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.progress.AssessmentEntity
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.progress.domain.AssessmentDelta
import com.abitusd.app.feature.progress.domain.Assessments
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

data class AssessmentState(
    val last: LocalDate? = null,
    val deltas: List<AssessmentDelta> = emptyList(),
    val due: Boolean = false,
    val next: LocalDate? = null,
)

/** Periodic assessments (phase 6b): a snapshot of weight, perimeters and estimated 1RM, compared. */
@HiltViewModel
class AssessmentViewModel
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val scheduler: SyncScheduler,
    ) : ViewModel() {
        private val dao = database.assessmentDao()

        val state: StateFlow<AssessmentState> =
            dao
                .assessments()
                .map { rows ->
                    val today = LocalDate.now()
                    val last = rows.firstOrNull()
                    val lastDay = last?.let { LocalDate.parse(it.assessedOn) }
                    AssessmentState(
                        lastDay,
                        last
                            ?.let {
                                Assessments.compare(
                                    decode(it.results),
                                    rows.getOrNull(1)?.let { p ->
                                        decode(p.results)
                                    },
                                )
                            }.orEmpty(),
                        Assessments.isDue(lastDay, today),
                        lastDay?.let { Assessments.nextDue(it, today) },
                    )
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), AssessmentState())

        /** Saves today's battery: latest measurement plus the estimated 1RM given by Progress. */
        fun assess(e1rm: Map<String, Double>) =
            viewModelScope.launch {
                val m =
                    database
                        .measurementDao()
                        .all()
                        .first()
                        .asReversed()
                val results = linkedMapOf<String, Double>()
                m.firstNotNullOfOrNull { it.weightKg }?.let { results[KEY_WEIGHT] = it }
                m.firstNotNullOfOrNull { it.waistM }?.let { results[KEY_WAIST] = it }
                m.firstNotNullOfOrNull { it.chestM }?.let { results[KEY_CHEST] = it }
                m.firstNotNullOfOrNull { it.hipM }?.let { results[KEY_HIP] = it }
                m.firstNotNullOfOrNull { it.armM }?.let { results[KEY_ARM] = it }
                m.firstNotNullOfOrNull { it.thighM }?.let { results[KEY_THIGH] = it }
                e1rm.forEach { (id, v) -> results[E1RM_PREFIX + id] = v }
                if (results.isEmpty()) return@launch
                val row =
                    AssessmentEntity(
                        UUID.randomUUID().toString(),
                        LocalDate.now().toString(),
                        Json.encodeToString(results as Map<String, Double>),
                        updatedAt = System.currentTimeMillis(),
                        dirty = true,
                    )
                dao.upsertAssessments(listOf(row))
                scheduler.requestSync()
            }

        private fun decode(text: String): Map<String, Double> =
            runCatching {
                Json.decodeFromString<Map<String, Double>>(text)
            }.getOrDefault(emptyMap())

        companion object {
            const val KEY_WEIGHT = "weight_kg"
            const val KEY_WAIST = "waist_m"
            const val KEY_CHEST = "chest_m"
            const val KEY_HIP = "hip_m"
            const val KEY_ARM = "arm_m"
            const val KEY_THIGH = "thigh_m"
            const val E1RM_PREFIX = "e1rm_kg:"
            private const val STOP_MS = 5_000L
        }
    }
