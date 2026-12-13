package com.abitusd.app.feature.workout.data

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.timer.RestLog
import com.abitusd.app.core.timer.RestScheduler
import javax.inject.Inject

/** Rest of the active session: persisted end time plus the exact alarm (10f, 09c). */
class SessionRest
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val scheduler: RestScheduler,
        val log: RestLog,
    ) {
        private val dao get() = database.sessionDao()

        suspend fun start(
            seconds: Int,
            label: String,
            amrap: Boolean = false,
        ) {
            if (seconds <= 0) return
            val now = System.currentTimeMillis()
            val endsAt = now + seconds * MS
            log.start(now, endsAt, amrap)
            dao.active()?.let { dao.setActive(it.copy(restEndsAt = endsAt, restTotalS = seconds)) }
            scheduler.start(endsAt, label)
        }

        suspend fun skip() {
            scheduler.cancel()
            log.end(System.currentTimeMillis())
            dao.active()?.let { dao.setActive(it.copy(restEndsAt = null, restTotalS = 0)) }
        }

        /** Adds or removes [seconds]; removing all that is left ends the rest. */
        suspend fun adjust(seconds: Int) {
            val active = dao.active() ?: return
            val stored = active.restEndsAt ?: return
            val total = (active.restTotalS + seconds).coerceAtLeast(1)
            val now = System.currentTimeMillis()
            val left = remainingMs(stored, now) + seconds * MS
            if (left <= 0) return skip()
            // A negative end means paused: it keeps the time left, not an instant.
            val endsAt = if (stored < 0) -left else now + left
            dao.setActive(active.copy(restEndsAt = endsAt, restTotalS = total))
            if (stored > 0) {
                log.end(endsAt)
                scheduler.start(endsAt, "")
            }
        }

        /** Stops the countdown and the alarm, or starts them again with the time left. */
        suspend fun togglePause() {
            val active = dao.active() ?: return
            val stored = active.restEndsAt ?: return
            val now = System.currentTimeMillis()
            val endsAt = if (stored < 0) now - stored else -remainingMs(stored, now).coerceAtLeast(1)
            dao.setActive(active.copy(restEndsAt = endsAt))
            if (endsAt > 0) {
                log.end(endsAt)
                scheduler.start(endsAt, "")
            } else {
                scheduler.cancel()
            }
        }

        /** Counts the whole rest again from now. */
        suspend fun restart() {
            val total = dao.active()?.restTotalS ?: return
            start(total, "")
        }

        private fun remainingMs(
            stored: Long,
            now: Long,
        ) = if (stored < 0) -stored else stored - now

        private companion object {
            const val MS = 1000L
        }
    }
