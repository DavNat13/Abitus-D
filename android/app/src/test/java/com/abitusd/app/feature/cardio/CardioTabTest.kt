package com.abitusd.app.feature.cardio

import androidx.health.connect.client.HealthConnectClient
import com.abitusd.app.R
import com.abitusd.app.core.i18n.WeekStart
import com.abitusd.app.core.navigation.HomeReturn
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.CardioDay
import com.abitusd.app.feature.cardio.domain.CardioPeriods
import com.abitusd.app.feature.cardio.domain.Ongoing
import com.abitusd.app.feature.cardio.domain.RunRecord
import com.abitusd.app.feature.cardio.ui.home.TileFacts
import com.abitusd.app.feature.home.ui.MainTab
import com.abitusd.app.feature.home.ui.ongoingBarVisible
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

/** Logic of the cardio tab (19e, task C): week by day, what is running, the bar and the tile figures. */
class CardioTabTest {
    // Wednesday 2 December 2026.
    private val today = LocalDate.of(2026, 12, 2)

    @Test
    fun weekDaysListsSevenDaysFromMondayWithTheirDistance() {
        WeekStart.first = DayOfWeek.MONDAY
        val days =
            listOf(
                CardioDay(today, 5000.0, 1500, 0.0),
                CardioDay(today, 2000.0, 600, 0.0),
                CardioDay(today.minusDays(2), 3000.0, 900, 0.0),
                CardioDay(today.minusWeeks(1), 9000.0, 2700, 0.0),
            )
        val week = CardioPeriods.weekDays(days, today)
        assertEquals(7, week.size)
        assertEquals(LocalDate.of(2026, 11, 30), week.first().first)
        assertEquals(listOf(3000.0, 0.0, 7000.0, 0.0, 0.0, 0.0, 0.0), week.map { it.second })
    }

    @Test
    fun ongoingPrefersGpsThenPoolThenGym() {
        assertEquals(Ongoing.Gps(CardioActivity.RIDE), Ongoing.of("ride", 4, "Pierna"))
        assertEquals(Ongoing.Pool(4), Ongoing.of(null, 4, "Pierna"))
        assertEquals(Ongoing.Gym("Pierna"), Ongoing.of(null, null, "Pierna"))
        assertNull(Ongoing.of(null, null, null))
        assertTrue(Ongoing.Pool(0).keepsPlace)
        assertFalse(Ongoing.Gym("").keepsPlace)
    }

    @Test
    fun returnHomeKeepsLiveActivitiesAndDrafts() {
        assertTrue(HomeReturn.shouldReset(returned = true, unsaved = false, live = false))
        assertFalse(HomeReturn.shouldReset(returned = true, unsaved = false, live = true))
        assertFalse(HomeReturn.shouldReset(returned = true, unsaved = true, live = false))
        assertFalse(HomeReturn.shouldReset(returned = false, unsaved = false, live = false))
    }

    @Test
    fun barHidesWhereTheMainCardAlreadyShowsTheActivity() {
        val run = Ongoing.Gps(CardioActivity.RUN)
        assertTrue(ongoingBarVisible(run, MainTab.HOME))
        assertFalse(ongoingBarVisible(run, MainTab.CARDIO))
        assertFalse(ongoingBarVisible(Ongoing.Pool(2), MainTab.CARDIO))
        assertTrue(ongoingBarVisible(Ongoing.Gym("A"), MainTab.CARDIO))
        assertFalse(ongoingBarVisible(Ongoing.Gym("A"), MainTab.TRAIN))
        assertFalse(ongoingBarVisible(null, MainTab.LIBRARY))
    }

    @Test
    fun cardioIsTheThirdOfFiveTabs() {
        assertEquals(
            listOf(MainTab.HOME, MainTab.TRAIN, MainTab.CARDIO, MainTab.PROGRESS, MainTab.LIBRARY),
            MainTab.entries,
        )
    }

    @Test
    fun healthStateReadsOneOfFourPhrases() {
        assertEquals(
            R.string.health_state_unavailable,
            TileFacts.healthState(HealthConnectClient.SDK_UNAVAILABLE, false),
        )
        assertEquals(
            R.string.health_state_install,
            TileFacts.healthState(HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED, false),
        )
        assertEquals(R.string.health_state_connected, TileFacts.healthState(HealthConnectClient.SDK_AVAILABLE, true))
        assertEquals(
            R.string.health_state_disconnected,
            TileFacts.healthState(HealthConnectClient.SDK_AVAILABLE, false),
        )
    }

    @Test
    fun fiveKPredictionNeedsARecordOfAtLeastOnePointFiveKm() {
        assertNull(TileFacts.fiveKSeconds(listOf(RunRecord(1000.0, 240.0, "a", 0))))
        val five = TileFacts.fiveKSeconds(listOf(RunRecord(5000.0, 1500.0, "b", 0)))
        assertEquals(1500.0, five!!, 0.001)
    }
}
