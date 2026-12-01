package com.abitusd.app.feature.cardio.data

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.ActiveCardioEntity
import com.abitusd.app.core.database.cardio.ActiveWeatherEntity
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.cardio.domain.WeatherSample
import com.abitusd.app.feature.cardio.domain.WeatherSchedule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Weather recorded on its own during a GPS activity: at the start, every 15 minutes and at the
 * end, each time with the current position (WeatherSchedule). Samples wait in active_weather and
 * move to the track when it is saved; the first one also fills the session conditions.
 */
@Singleton
class WeatherLog
    @Inject
    constructor(
        private val weather: CardioWeather,
        private val database: AbitusDatabase,
        private val prefs: CardioPrefs,
        private val sync: SyncScheduler,
    ) {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        private val mutex = Mutex()
        private val dao = database.cardioDao()

        /** Called with every accepted fix; asks only when a sample is due. */
        fun onFix(
            active: ActiveCardioEntity,
            lat: Double,
            lon: Double,
            nowMs: Long,
        ) {
            if (!prefs.settings.value.weather) return
            scope.launch {
                val due =
                    mutex.withLock {
                        val row = dao.weather(active.sessionExerciseId) ?: ActiveWeatherEntity(active.sessionExerciseId)
                        WeatherSchedule
                            .due(
                                row.askedMs,
                                nowMs,
                            ).also { if (it) dao.setWeather(row.copy(askedMs = nowMs)) }
                    }
                if (!due) return@launch
                val reading = weather.now(lat, lon) ?: return@launch
                val sample = reading.toSample(((nowMs - active.startedAtMs) / MS_PER_S).toInt())
                mutex.withLock {
                    val row = dao.weather(active.sessionExerciseId) ?: return@withLock
                    dao.setWeather(row.copy(samples = WeatherSchedule.append(row.samples, sample)))
                }
                fillSession(active.sessionId, reading)
            }
        }

        /** Samples collected so far, to store in the track when the activity ends. */
        suspend fun takeSamples(sessionExerciseId: String): String =
            mutex.withLock {
                dao.weather(sessionExerciseId)?.samples
                    ?: "[]"
            }

        /** Last sample with the final position, added to the saved track. */
        fun onFinish(
            active: ActiveCardioEntity,
            lat: Double,
            lon: Double,
            nowMs: Long,
        ) {
            if (!prefs.settings.value.weather) return
            scope.launch {
                val reading = weather.now(lat, lon) ?: return@launch
                val track = dao.trackOnce(active.sessionExerciseId) ?: return@launch
                val sample = reading.toSample(((nowMs - active.startedAtMs) / MS_PER_S).toInt())
                dao.upsertTracks(
                    listOf(
                        track.copy(
                            weather = WeatherSchedule.append(track.weather, sample),
                            updatedAt = nowMs,
                            dirty = true,
                        ),
                    ),
                )
                sync.requestSync()
            }
        }

        private suspend fun fillSession(
            sessionId: String,
            r: WeatherReading,
        ) {
            val sessions = database.sessionDao()
            val s = sessions.session(sessionId) ?: return
            if (s.temperatureC != null || s.weatherCode != null) return
            sessions.upsertSessions(
                listOf(
                    s.copy(
                        temperatureC = r.temperatureC,
                        humidityPct = r.humidityPct,
                        altitudeM = r.elevationM,
                        windMps = r.windMps,
                        weatherCode = r.code,
                        updatedAt = System.currentTimeMillis(),
                        dirty = true,
                    ),
                ),
            )
            sync.requestSync()
        }

        private fun WeatherReading.toSample(t: Int) = WeatherSample(t, temperatureC, humidityPct, windMps, code)

        private companion object {
            const val MS_PER_S = 1000L
        }
    }
