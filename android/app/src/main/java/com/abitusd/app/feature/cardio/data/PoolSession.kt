package com.abitusd.app.feature.cardio.data

import android.content.Context
import androidx.core.content.edit
import com.abitusd.app.feature.cardio.domain.SwimLap
import com.abitusd.app.feature.cardio.domain.SwimSet
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pool swim in progress. Times are epoch ms: [lapStartMs] is when the current length began,
 * [restSinceMs] is set while resting (rest is not swim time). Saved on every tap so it survives
 * process death.
 */
@Serializable
data class PoolState(
    val startedMs: Long,
    val poolM: Double,
    val stroke: String,
    val equipment: List<String> = emptyList(),
    val laps: List<SwimLap> = emptyList(),
    val lapStartMs: Long = startedMs,
    val restSinceMs: Long? = null,
    val set: SwimSet? = null,
)

@Singleton
class PoolSession
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val prefs = context.getSharedPreferences("abitusd_pool", Context.MODE_PRIVATE)
        private val json = Json { ignoreUnknownKeys = true }
        private val mutable = MutableStateFlow(load())
        val state: StateFlow<PoolState?> = mutable.asStateFlow()

        private fun load(): PoolState? =
            prefs.getString(KEY, null)?.let {
                runCatching { json.decodeFromString<PoolState>(it) }.getOrNull()
            }

        private fun save(value: PoolState?) {
            prefs.edit { if (value == null) remove(KEY) else putString(KEY, json.encodeToString(value)) }
            mutable.value = value
        }

        fun start(
            poolM: Double,
            stroke: String,
            equipment: List<String>,
            set: SwimSet? = null,
            now: Long = System.currentTimeMillis(),
        ) = save(PoolState(now, poolM, stroke, equipment, set = set))

        /** One more length with the time since the previous tap (or since resuming). */
        fun lap(now: Long = System.currentTimeMillis()) {
            val s = mutable.value ?: return
            if (s.restSinceMs != null) return
            save(s.copy(laps = s.laps + SwimLap((now - s.lapStartMs) / MS_PER_S, s.stroke), lapStartMs = now))
        }

        /** Removes the last length tapped by mistake; its time goes back to the current length. */
        fun undo() {
            val s = mutable.value ?: return
            val last = s.laps.lastOrNull() ?: return
            save(s.copy(laps = s.laps.dropLast(1), lapStartMs = s.lapStartMs - (last.s * MS_PER_S).toLong()))
        }

        fun toggleRest(now: Long = System.currentTimeMillis()) {
            val s = mutable.value ?: return
            save(if (s.restSinceMs == null) s.copy(restSinceMs = now) else s.copy(restSinceMs = null, lapStartMs = now))
        }

        fun setStroke(stroke: String) = mutable.value?.let { save(it.copy(stroke = stroke)) }

        fun clear() = save(null)

        private companion object {
            const val KEY = "pool_state"
            const val MS_PER_S = 1000.0
        }
    }
