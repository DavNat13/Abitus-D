package com.abitusd.app.feature.cardio.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.feature.cardio.domain.HealthAccess
import com.abitusd.app.feature.cardio.domain.StepsLogic
import com.abitusd.app.feature.cardio.domain.StepsState
import com.abitusd.app.feature.cardio.ui.health.HealthOffer
import com.abitusd.app.feature.cardio.ui.health.StepsViewModel
import com.abitusd.app.feature.cardio.ui.summary.Line
import java.text.NumberFormat

/**
 * Steps of today and of each day of the week with the weekly total (19e, task D), read from
 * Health Connect when the screen opens. Offers to install or connect it when it is not ready.
 */
@Composable
internal fun StepsCard(viewModel: StepsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Back from the permission dialog, the store or Health Connect: read again.
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose {}
    }
    val locale = LocalConfiguration.current.locales[0]
    val number = NumberFormat.getIntegerInstance(locale)
    SectionCard(stringResource(R.string.steps_title), icon = CardioIcons.of("walk")) {
        when (val s = state) {
            StepsState.Loading -> {
                Line(stringResource(R.string.steps_today), "-")
            }

            StepsState.Unavailable -> {
                HealthOffer(HealthAccess.UNAVAILABLE, viewModel.permissions, viewModel::refresh)
            }

            StepsState.InstallNeeded -> {
                HealthOffer(HealthAccess.INSTALL, viewModel.permissions, viewModel::refresh)
            }

            StepsState.NeedsPermission -> {
                HealthOffer(HealthAccess.AVAILABLE, viewModel.permissions, viewModel::refresh)
            }

            StepsState.NoData -> {
                Line(stringResource(R.string.steps_today), number.format(0))
                Line(stringResource(R.string.steps_empty), "")
            }

            is StepsState.Data -> {
                Line(stringResource(R.string.steps_today), number.format(s.week.today))
                DayBars(
                    s.week.days.map { it.date to (it.steps ?: 0L).toDouble() },
                    { StepsLogic.compact(it.toLong(), locale) },
                    stringResource(R.string.steps_unit),
                )
                Line(stringResource(R.string.steps_week_total), number.format(s.week.total))
            }
        }
    }
}
