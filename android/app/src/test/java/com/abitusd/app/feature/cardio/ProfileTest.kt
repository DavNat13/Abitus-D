package com.abitusd.app.feature.cardio

import com.abitusd.app.feature.cardio.domain.ActivityProfile
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.TrackMetrics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileTest {
    @Test
    fun oneSampleEvery100mWithPaceAndAltitude() {
        val points = Routes.north(List(300) { 1000.0 / 300 }).mapIndexed { i, p -> p.copy(altitudeM = 500.0 + i / 10) }
        val profile = ActivityProfile.build(points, TrackMetrics.progress(points, CardioActivity.RUN.stopSpeedMps))
        assertEquals(11, profile.size)
        assertEquals(1000.0, profile.last().m, 0.01)
        assertTrue(profile.all { it.a != null })
        ActivityProfile.pace(profile).forEach { assertEquals(300.0, it.second, 1.0) }
    }

    @Test
    fun longActivitiesAreCappedAndStoredInTheSummary() {
        val summary = CardioSummaries.summarize(Routes.north(List(7200) { 3.0 }), CardioActivity.RUN)
        val profile = CardioSummaries.decodeProfile(summary.profileJson)
        assertTrue(profile.size <= ActivityProfile.MAX_SAMPLES + 1)
        assertTrue("bytes ${summary.profileJson.length}", summary.profileJson.length < 12_000)
    }
}
