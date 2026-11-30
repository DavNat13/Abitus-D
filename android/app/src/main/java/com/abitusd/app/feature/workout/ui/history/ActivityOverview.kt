package com.abitusd.app.feature.workout.ui.history

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.chart.HeatGrid
import com.abitusd.app.core.designsystem.component.AppChip
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.progress.domain.HourBlock
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle

/** Tag filter, annual calendar and time pattern above the session list. */
@Composable
internal fun ActivityOverview(
    state: ActivityState,
    onTag: (String?) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        if (state.tags.isNotEmpty()) {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                AppChip(stringResource(R.string.activity_all), state.tag == null, { onTag(null) })
                state.tags.forEach { t -> AppChip(t, state.tag == t, { onTag(if (state.tag == t) null else t) }) }
            }
        }
        if (state.query.isNotBlank() || state.tag != null) return@Column
        SectionTitle(stringResource(R.string.activity_year))
        val total = state.perDay.values.sum()
        val dayText = stringResource(R.string.activity_day)
        val fmt = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
        HeatGrid(
            counts = state.perDay,
            today = LocalDate.now(),
            describe = stringResource(R.string.activity_year_desc, total),
            label = { day, n -> String.format(locale, dayText, day.format(fmt), n) },
        )
        val p = state.pattern ?: return@Column
        if (p.bestDay == null) return@Column
        SectionTitle(stringResource(R.string.activity_when))
        GroupList {
            GroupRow(
                stringResource(R.string.activity_best_day),
                supporting = p.bestDay.getDisplayName(TextStyle.FULL, locale),
            )
            p.bestBlock?.let {
                GroupDivider()
                GroupRow(stringResource(R.string.activity_best_block), supporting = stringResource(blockLabel(it)))
            }
        }
    }
}

private fun blockLabel(b: HourBlock): Int =
    when (b) {
        HourBlock.MORNING -> R.string.activity_morning
        HourBlock.AFTERNOON -> R.string.activity_afternoon
        HourBlock.EVENING -> R.string.activity_evening
        HourBlock.NIGHT -> R.string.activity_night
    }
