package com.abitusd.app.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.icon.AppIcons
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

/** First day of the week and distance unit; stored values never change, only how they are shown. */
@Composable
fun UnitsCard(viewModel: UnitsViewModel = hiltViewModel()) {
    val firstDay by viewModel.firstDay.collectAsStateWithLifecycle()
    val cardio by viewModel.cardioSettings.collectAsStateWithLifecycle()
    val locale = LocalConfiguration.current.locales[0]
    val days =
        FIRST_DAYS.map { day ->
            SettingOption(
                day,
                day.getDisplayName(TextStyle.FULL_STANDALONE, locale).replaceFirstChar { it.titlecase(locale) },
            )
        }
    val units =
        listOf(
            SettingOption(DistanceUnit.KM, stringResource(R.string.cardio_unit_km_long)),
            SettingOption(DistanceUnit.MI, stringResource(R.string.cardio_unit_mi_long)),
        )
    GroupList {
        ChoiceRow(stringResource(R.string.settings_week_start), AppIcons.Week, days, firstDay, viewModel::setFirstDay)
        GroupDivider()
        ChoiceRow(
            stringResource(R.string.settings_distance),
            AppIcons.Distance,
            units,
            cardio.unit,
            viewModel::setDistance,
        )
    }
}
