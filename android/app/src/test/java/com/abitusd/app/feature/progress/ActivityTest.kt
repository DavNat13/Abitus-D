package com.abitusd.app.feature.progress

import com.abitusd.app.feature.progress.domain.Activity
import com.abitusd.app.feature.progress.domain.HourBlock
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneOffset

class ActivityTest {
    private val zone = ZoneOffset.UTC

    private fun at(text: String) = LocalDateTime.parse(text).toInstant(zone).toEpochMilli()

    @Test
    fun patternCountsAndPicksTheBest() {
        // Two Monday evenings and one Wednesday morning.
        val p = Activity.pattern(listOf(at("2026-11-23T18:00"), at("2026-11-30T19:30"), at("2026-11-25T07:00")), zone)
        assertEquals(2, p.byWeekday[DayOfWeek.MONDAY])
        assertEquals(1, p.byWeekday[DayOfWeek.WEDNESDAY])
        assertEquals(DayOfWeek.MONDAY, p.bestDay)
        assertEquals(2, p.byBlock[HourBlock.EVENING])
        assertEquals(HourBlock.EVENING, p.bestBlock)
    }

    @Test
    fun blockEdges() {
        assertEquals(HourBlock.NIGHT, Activity.block(4))
        assertEquals(HourBlock.MORNING, Activity.block(5))
        assertEquals(HourBlock.AFTERNOON, Activity.block(12))
        assertEquals(HourBlock.EVENING, Activity.block(17))
        assertEquals(HourBlock.NIGHT, Activity.block(22))
    }

    @Test
    fun perDayAndTags() {
        val days = Activity.perDay(listOf(at("2026-11-30T07:00"), at("2026-11-30T19:00")), zone)
        assertEquals(2, days.values.single())
        assertEquals(listOf("gimnasio", "mañana"), Activity.tags(" Gimnasio, ,mañana,gimnasio "))
    }
}
