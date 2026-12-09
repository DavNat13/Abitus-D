package com.abitusd.app.feature.cardio.ui.health

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.ui.summary.Line

private const val MINUTES = 60

/**
 * Health Connect (09c): explains and connects, offers to install it on Android 10 to 13, and shows
 * last night's sleep and resting heart rate. Today's steps appear only with [showSteps] (Ajustes);
 * in Cardio the steps live in "Esta semana". Without Health Connect nothing else depends on it.
 */
@Composable
fun HealthCard(
    showSteps: Boolean = true,
    viewModel: HealthViewModel = hiltViewModel(),
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    SectionCard(stringResource(R.string.health_title), icon = AppIcons.Safety) {
        if (!ui.connected) {
            HealthOffer(ui.access, viewModel.permissions, viewModel::refresh)
            return@SectionCard
        }
        val day = ui.day
        if (showSteps) Line(stringResource(R.string.cardio_steps), day?.stepsToday?.toString() ?: "-")
        Line(
            stringResource(R.string.health_sleep),
            day?.sleepLastNight?.let {
                stringResource(R.string.health_hours, it.toHours(), it.toMinutes() % MINUTES)
            } ?: "-",
        )
        Line(
            stringResource(R.string.health_resting),
            day?.restingHr?.let { stringResource(R.string.health_bpm, it) } ?: "-",
        )
    }
}
