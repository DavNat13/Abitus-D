package com.abitusd.app.core.timer

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** A countdown of the session: a rest, or the time cap of an AMRAP. */
data class RestEntry(
    val start: Long,
    val end: Long,
    val amrap: Boolean = false,
)

/** When each rest started and ended, kept on the device to tell the story of the session. */
@Singleton
class RestLog
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val prefs = context.getSharedPreferences("rest_log", Context.MODE_PRIVATE)

        /** Oldest first. */
        fun entries(): List<RestEntry> =
            prefs.getString(KEY, "").orEmpty().split(';').mapNotNull { entry ->
                val parts = entry.split(',').mapNotNull { it.toLongOrNull() }
                if (parts.size == 3) RestEntry(parts[0], parts[1], parts[2] == 1L) else null
            }

        /** A new countdown; one still running ends now. */
        fun start(
            now: Long,
            endsAt: Long,
            amrap: Boolean = false,
        ) {
            val before = entries().map { it.copy(end = minOf(it.end, now)) }
            save(before + RestEntry(now, endsAt, amrap))
        }

        /** The last countdown now ends at [endsAt]: adjusted, resumed or skipped. */
        fun end(endsAt: Long) {
            val all = entries()
            val last = all.lastOrNull() ?: return
            save(all.dropLast(1) + last.copy(end = endsAt))
        }

        private fun save(all: List<RestEntry>) {
            val text = all.takeLast(MAX).joinToString(";") { "${it.start},${it.end},${if (it.amrap) 1 else 0}" }
            prefs.edit().putString(KEY, text).apply()
        }

        private companion object {
            const val KEY = "entries"
            const val MAX = 100
        }
    }
