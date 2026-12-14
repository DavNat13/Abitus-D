package com.abitusd.app.feature.cardio.ui

import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.ui.map.MapStyle
import org.junit.Assert.assertEquals
import org.junit.Test

/** Which map each activity gets unless the runner picked another one. */
class MapStyleTest {
    private fun style(
        activity: CardioActivity,
        chosen: String? = null,
        satellite: Boolean = true,
    ) = MapStyle.forActivity(activity, chosen, general = "positron", satellite = satellite)

    @Test
    fun eachActivityHasItsOwnDefault() {
        assertEquals(MapStyle.POSITRON, style(CardioActivity.RUN))
        assertEquals(MapStyle.POSITRON, style(CardioActivity.WALK))
        assertEquals(MapStyle.SATELLITE, style(CardioActivity.HIKE))
        assertEquals(MapStyle.CYCLE, style(CardioActivity.RIDE))
    }

    @Test
    fun withoutASatelliteKeyHikingUsesTheDetailedMap() {
        assertEquals(MapStyle.LIBERTY, style(CardioActivity.HIKE, satellite = false))
        assertEquals(MapStyle.LIBERTY, style(CardioActivity.HIKE, chosen = "satellite", satellite = false))
    }

    @Test
    fun theChoiceOfTheRunnerWins() {
        assertEquals(MapStyle.DARK, style(CardioActivity.RIDE, chosen = "dark"))
    }
}
