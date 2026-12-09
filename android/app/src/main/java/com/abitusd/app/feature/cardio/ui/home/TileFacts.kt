package com.abitusd.app.feature.cardio.ui.home

import androidx.annotation.StringRes
import androidx.health.connect.client.HealthConnectClient
import com.abitusd.app.R
import com.abitusd.app.feature.cardio.domain.RacePredictor
import com.abitusd.app.feature.cardio.domain.RunRecord
import kotlin.math.abs

/** The live figure of some access cards of the cardio front page, kept apart so it can be tested. */
internal object TileFacts {
    private const val FIVE_K_M = 5000.0

    /** Health Connect state in one phrase: unavailable, to install, connected or not connected. */
    @StringRes
    fun healthState(
        status: Int,
        connected: Boolean,
    ): Int =
        when {
            status == HealthConnectClient.SDK_UNAVAILABLE -> R.string.health_state_unavailable
            status == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> R.string.health_state_install
            connected -> R.string.health_state_connected
            else -> R.string.health_state_disconnected
        }

    /** Predicted 5 km time in seconds from the running records (Riegel), or null without a source. */
    fun fiveKSeconds(records: List<RunRecord>): Double? =
        RacePredictor.predict(records).firstOrNull { abs(it.first - FIVE_K_M) < 1 }?.second
}
