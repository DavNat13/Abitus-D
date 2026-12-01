package com.abitusd.app.feature.cardio.data

import android.content.Context
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.ActiveCardioEntity
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.GeoPoint
import com.abitusd.app.feature.cardio.domain.LiveStats
import com.abitusd.app.feature.cardio.domain.LiveTracker
import com.abitusd.app.feature.cardio.domain.WorkoutStatus
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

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
        private val weather: WeatherLog,
    ) {
        private val dao = database.cardioDao()
        private val mutex = Mutex()
        private var tracker: LiveTracker? = null
        private var steps: WorkoutTracker? = null
        private val live = MutableStateFlow<CardioLive?>(null)
        val state: StateFlow<CardioLive?> = live.asStateFlow()
        private val route = RouteBuffer()

        /** Copy of the accepted fixes of the activity in progress, for the live route trace. */
        fun routeSnapshot(): List<GeoPoint> = route.snapshot()

        private fun resetRoute(points: List<GeoPoint> = emptyList()) = route.reset(points)

        suspend fun start(
            activity: CardioActivity,
            autoPause: Boolean,
            batterySaver: Boolean,
            test: String = "",
            workout: String = "",
        ) = mutex.withLock {
            if (dao.active() != null) return@withLock
            val active = saver.open(activity, autoPause, batterySaver, test, workout)
            tracker = newTracker(active)
            steps = WorkoutTracker.decode(active.workout)?.let(::WorkoutTracker)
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
                    steps = WorkoutTracker.decode(active.workout)?.let(::WorkoutTracker)
                    points.forEach { p -> t.add(p.toGeo())?.second?.let { steps?.update(it.movingS, it.distanceM) } }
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
                route.add(stored)
                weather.onFix(current.active, stored.lat, stored.lon, System.currentTimeMillis())
                live.value =
                    current.copy(
                        stats = stats,
                        fixes = current.fixes + 1,
                        workout = steps?.update(stats.movingS, stats.distanceM),
                    )
            }

        /** Step counter reading (counts since boot); the first one is the baseline. */
        suspend fun onSteps(value: Int) =
            mutex.withLock {
                val current = live.value ?: return@withLock
                val next = current.active.copy(stepBase = current.active.stepBase ?: value, stepLast = value)
                dao.setActive(next)
                live.value = current.copy(active = next)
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
                routeSnapshot().lastOrNull()?.let {
                    weather.onFinish(
                        active,
                        it.lat,
                        it.lon,
                        System.currentTimeMillis(),
                    )
                }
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
    }
