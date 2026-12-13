package com.abitusd.app.feature.workout.domain

import com.abitusd.app.core.timer.RestEntry

/** A moment of the session: it started, a set was completed or a rest ran out or was skipped. */
data class TimelineEvent(
    val at: Long,
    val setId: String? = null,
    val restEnd: Boolean = false,
    val amrap: Boolean = false,
)

object SessionTimeline {
    /**
     * Newest first. [done] are completed sets as id and time; [rests] are the countdowns.
     * A rest still running (or paused, [resting]) has not ended yet.
     */
    fun of(
        startedAt: Long,
        done: List<Pair<String, Long>>,
        rests: List<RestEntry>,
        now: Long,
        resting: Boolean,
    ): List<TimelineEvent> {
        val mine = rests.filter { it.start >= startedAt }
        val over = if (resting) mine.dropLast(1) else mine
        val events =
            listOf(TimelineEvent(startedAt)) +
                done.map { TimelineEvent(it.second, setId = it.first) } +
                over.filter { it.end <= now }.map { TimelineEvent(it.end, restEnd = true, amrap = it.amrap) }
        return events.sortedByDescending { it.at }
    }
}
