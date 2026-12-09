package com.abitusd.app.feature.cardio.ui.health

import androidx.health.connect.client.HealthConnectClient
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.data.HealthDay
import com.abitusd.app.feature.cardio.data.HealthRepository
import com.abitusd.app.feature.cardio.domain.HealthAccess
import com.abitusd.app.feature.cardio.domain.HeartZones
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/** Health Connect state: availability, permission and today's summary. */
data class HealthUi(
    val status: Int = HealthConnectClient.SDK_UNAVAILABLE,
    val access: HealthAccess = HealthAccess.UNAVAILABLE,
    val connected: Boolean = false,
    val day: HealthDay? = null,
)

@HiltViewModel
class HealthViewModel
    @Inject
    constructor(
        private val health: HealthRepository,
        private val database: AbitusDatabase,
        private val prefs: CardioPrefs,
        private val sync: SyncScheduler,
    ) : ViewModel() {
        private val mutable = MutableStateFlow(HealthUi())
        val ui = mutable.asStateFlow()
        val permissions get() = health.permissions

        init {
            refresh()
        }

        fun refresh() {
            viewModelScope.launch {
                val status = health.status()
                val connected =
                    status == HealthConnectClient.SDK_AVAILABLE && health.granted().containsAll(health.permissions)
                val day = if (connected) health.today() else null
                mutable.value = HealthUi(status, HealthAccess.of(status), connected, day)
            }
        }

        /** Maximum heart rate: measured in settings, else Tanaka from the athlete's birth year. */
        suspend fun maxHr(): Int? {
            val measured = prefs.settings.value.hrMax
            val year = if (measured == null) database.athleteDao().profileOnce()?.birthYear else null
            return measured ?: year?.let { HeartZones.tanaka(LocalDate.now().year - it) }
        }

        /** Imports average, maximum and zones of one activity's time window into its track. */
        fun importHeartRate(
            trackId: String,
            start: Long,
            end: Long,
        ) {
            viewModelScope.launch {
                val samples = health.heartRate(Instant.ofEpochMilli(start), Instant.ofEpochMilli(end))
                val max = maxHr() ?: samples.maxOfOrNull { it.bpm } ?: return@launch
                val summary = HeartZones.summarize(samples, max) ?: return@launch
                val dao = database.cardioDao()
                val track = dao.findTrack(trackId) ?: return@launch
                val zones = summary.zoneSeconds.joinToString(",", "[", "]")
                dao.upsertTracks(
                    listOf(
                        track.copy(
                            avgHr = summary.avg,
                            maxHr = summary.max,
                            hrZones = zones,
                            updatedAt = System.currentTimeMillis(),
                            dirty = true,
                        ),
                    ),
                )
                sync.requestSync()
            }
        }
    }
