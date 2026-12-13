package com.abitusd.app.core.timer

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** When each rest started and ended, kept on the device to tell the story of the session. */
@Singleton
class RestLog
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val prefs = context.getSharedPreferences("rest_log", Context.MODE_PRIVATE)

        /** Pairs of start and end, oldest first. */
        fun entries(): List<Pair<Long, Long>> =
            prefs.getString(KEY, "").orEmpty().split(';').mapNotNull { entry ->
                val parts = entry.split(',').mapNotNull { it.toLongOrNull() }
                if (parts.size == 2) parts[0] to parts[1] else null
            }

        /** A new rest; one still running ends now. */
        fun start(
            now: Long,
            endsAt: Long,
        ) {
            val before = entries().map { it.first to minOf(it.second, now) }
            save(before + (now to endsAt))
        }

        /** The last rest now ends at [endsAt]: adjusted, resumed or skipped. */
        fun end(endsAt: Long) {
            val all = entries()
            val last = all.lastOrNull() ?: return
            save(all.dropLast(1) + (last.first to endsAt))
        }

        private fun save(all: List<Pair<Long, Long>>) {
            val text = all.takeLast(MAX).joinToString(";") { "${it.first},${it.second}" }
            prefs.edit().putString(KEY, text).apply()
        }

        private companion object {
            const val KEY = "entries"
            const val MAX = 100
        }
    }
