package com.abitusd.app.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.component.SectionHeader
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.i18n.WeekStartPreference
import com.abitusd.app.feature.cardio.data.CardioPrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.DayOfWeek
import java.time.format.TextStyle
import javax.inject.Inject

@HiltViewModel
class UnitsViewModel
    @Inject
    constructor(
        private val weekStart: WeekStartPreference,
        private val cardio: CardioPrefs,
    ) : ViewModel() {
        val firstDay = weekStart.day
        val cardioSettings = cardio.settings

        fun setFirstDay(day: DayOfWeek) = weekStart.set(day)

        fun setDistance(unit: DistanceUnit) = cardio.set(cardio.settings.value.copy(unit = unit))
    }

private val FIRST_DAYS = listOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY, DayOfWeek.SATURDAY)

/** First day of the week and units; stored values never change, only how they are shown. */
@Composable
fun UnitsCard(viewModel: UnitsViewModel = hiltViewModel()) {
    val firstDay by viewModel.firstDay.collectAsStateWithLifecycle()
    val cardio by viewModel.cardioSettings.collectAsStateWithLifecycle()
    val locale = LocalConfiguration.current.locales[0]
    AppCard {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
            SectionHeader(stringResource(R.string.settings_week_start))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                FIRST_DAYS.forEach { day ->
                    val label =
                        day
                            .getDisplayName(
                                TextStyle.FULL_STANDALONE,
                                locale,
                            ).replaceFirstChar { it.titlecase(locale) }
                    AppChip(label, day == firstDay, { viewModel.setFirstDay(day) })
                }
            }
            SectionHeader(stringResource(R.string.settings_distance))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                AppChip(stringResource(R.string.cardio_unit_km_long), cardio.unit == DistanceUnit.KM, {
                    viewModel.setDistance(DistanceUnit.KM)
                })
                AppChip(stringResource(R.string.cardio_unit_mi_long), cardio.unit == DistanceUnit.MI, {
                    viewModel.setDistance(DistanceUnit.MI)
                })
            }
        }
    }
}
