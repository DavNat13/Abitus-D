package com.abitusd.app.feature.workout.ui.active

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

/** The wall clock, refreshed a few times per second while on screen. */
@Composable
internal fun rememberNow(): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(TICK_MS)
            now = System.currentTimeMillis()
        }
    }
    return now
}

/** Seconds left of a rest; a negative [endsAt] is a paused rest holding its time left. */
internal fun restLeft(
    endsAt: Long,
    now: Long,
): Long {
    val ms = if (endsAt < 0) -endsAt else endsAt - now
    return (ms.coerceAtLeast(0) + MS - 1) / MS
}

internal fun clockText(seconds: Long): String = "%d:%02d".format(seconds / SECONDS_PER_MIN, seconds % SECONDS_PER_MIN)

private const val TICK_MS = 250L
private const val MS = 1000L
private const val SECONDS_PER_MIN = 60
