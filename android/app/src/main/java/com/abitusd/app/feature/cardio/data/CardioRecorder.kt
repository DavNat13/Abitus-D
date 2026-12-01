package com.abitusd.app.feature.cardio.data

import android.content.Context
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.ActiveCardioEntity
import com.abitusd.app.core.database.cardio.GpsPointEntity
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.GeoPoint
import com.abitusd.app.feature.cardio.domain.LiveStats
import com.abitusd.app.feature.cardio.domain.LiveTracker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** Live view of the GPS activity in progress. */
data class CardioLive(
    val active: ActiveCardioEntity,
    val stats: LiveStats,
    val fixes: Int,
)

/**
 * Records one GPS activity: writes each accepted fix to Room first (offline-first, survives
 * process death) and keeps the live stats. After a restart the tracker is rebuilt by replaying
 * the stored fixes. Saving the summary is in [CardioSaver].
 */
@Singleton
class CardioRecorder
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val database: AbitusDatabase,
        private val saver: CardioSaver,
        private val weather: CardioWeather,
    ) {
        private val dao = database.cardioDao()
        private val mutex = Mutex()
        private var tracker: LiveTracker? = null
        private val live = MutableStateFlow<CardioLive?>(null)
        val state: StateFlow<CardioLive?> = live.asStateFlow()
        private val route = ArrayList<GeoPoint>()

        /** Copy of the accepted fixes of the activity in progress, for the live route trace. */
        fun routeSnapshot(): List<GeoPoint> = synchronized(route) { route.toList() }

        private fun resetRoute(points: List<GeoPoint> = emptyList()) =
            synchronized(route) {
                route.clear()
                route.addAll(points)
            }

        suspend fun start(
            activity: CardioActivity,
            autoPause: Boolean,
            batterySaver: Boolean,
        ) = mutex.withLock {
            if (dao.active() != null) return@withLock
            val active = saver.open(activity, autoPause, batterySaver)
            tracker = newTracker(active)
            resetRoute()
            live.value = CardioLive(active, tracker!!.stats(), 0)
            CardioService.start(context)
        }

        /** Rebuilds the live state from Room; returns the active row, or null when idle. */
        suspend fun restore(): ActiveCardioEntity? =
            mutex.withLock {
                val active = dao.active() ?: return@withLock null.also { live.value = null }
                if (tracker == null) {
                    val t = newTracker(active)
                    val points = dao.points(active.sessionExerciseId)
                    points.forEach { t.add(it.toGeo()) }
                    resetRoute(points.map { it.toGeo() })
                    tracker = t
                    live.value = CardioLive(active, t.stats(), points.size)
                }
                active
            }

        suspend fun onFix(point: GeoPoint) =
            mutex.withLock {
                val current = live.value ?: return@withLock
                val manual = current.active.pausedSinceMs != null
                val (stored, stats) = tracker?.add(point.copy(paused = manual)) ?: return@withLock
                dao.insertPoint(stored.toEntity(current.active.sessionExerciseId))
                synchronized(route) { route.add(stored) }
                if (current.fixes == 0) weather.fetchOnce(current.active.sessionId, stored.lat, stored.lon)
                live.value = current.copy(stats = stats, fixes = current.fixes + 1)
            }

        suspend fun togglePause(now: Long = System.currentTimeMillis()) =
            mutex.withLock {
                val current = live.value ?: return@withLock
                val a = current.active
                val since = a.pausedSinceMs
                val next =
                    since?.let { a.copy(pausedSinceMs = null, pausedMs = a.pausedMs + now - it) }
                        ?: a.copy(pausedSinceMs = now)
                dao.setActive(next)
                live.value = current.copy(active = next)
            }

        /** Saves the summary and ends the activity; returns the session id. */
        suspend fun finish(): String? =
            mutex.withLock {
                val active = dao.active() ?: return@withLock null
                saver.finish(active)
                tracker = null
                resetRoute()
                live.value = null
                CardioService.stop(context)
                active.sessionId
            }

        suspend fun discard() =
            mutex.withLock {
                val active = dao.active() ?: return@withLock
                saver.discard(active)
                tracker = null
                resetRoute()
                live.value = null
                CardioService.stop(context)
            }

        private fun newTracker(active: ActiveCardioEntity) =
            LiveTracker(CardioActivity.of(active.activity), active.autoPause, CardioSummaries.KM)

        private fun GpsPointEntity.toGeo() = GeoPoint(timeMs, lat, lon, altitudeM, accuracyM, paused)

        private fun GeoPoint.toEntity(sessionExerciseId: String) =
            GpsPointEntity(
                sessionExerciseId = sessionExerciseId,
                timeMs = timeMs,
                lat = lat,
                lon = lon,
                altitudeM = altitudeM,
                accuracyM = accuracyM,
                paused = paused,
            )
    }
