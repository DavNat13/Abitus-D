package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.WeatherSample
import com.abitusd.app.feature.cardio.domain.WeatherSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherScheduleTest {
    private val minute = 60_000L

    @Test
    fun asksAtTheStartAndEvery15Minutes() {
        assertTrue(WeatherSchedule.due(null, 0))
        assertFalse(WeatherSchedule.due(0, 14 * minute))
        assertTrue(WeatherSchedule.due(0, 15 * minute))
        // A one hour run: start plus 4 more while running.
        var last: Long? = null
        var asked = 0
        for (t in 0..60 * minute step 1000) {
            if (WeatherSchedule.due(last, t)) {
                asked++
                last = t
            }
        }
        assertEquals(5, asked)
    }

    @Test
    fun appendKeepsOrderWithoutDuplicates() {
        var text = "[]"
        text = WeatherSchedule.append(text, WeatherSample(900, 18.0))
        text = WeatherSchedule.append(text, WeatherSample(0, 17.0))
        text = WeatherSchedule.append(text, WeatherSample(900, 18.5))
        val list = WeatherSchedule.decode(text)
        assertEquals(listOf(0, 900), list.map { it.t })
        assertEquals(18.5, list.last().c!!, 0.0)
        assertEquals(emptyList<WeatherSample>(), WeatherSchedule.decode("nope"))
    }
}
