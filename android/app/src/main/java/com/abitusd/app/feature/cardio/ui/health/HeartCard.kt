package com.abitusd.app.feature.cardio.ui.health

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioHistoryRow
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.HeartZones
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.summary.BarTableHeader
import com.abitusd.app.feature.cardio.ui.summary.BarTableRow
import com.abitusd.app.feature.cardio.ui.summary.Line

private const val PERCENT = 100

/**
 * Heart rate of the activity (11c Zonas de frecuencia cardíaca): average, maximum and time per
 * zone once imported from Health Connect; before that, a button to import it when connected.
 */
@Composable
fun HeartCard(
    row: CardioHistoryRow,
    endedAt: Long?,
    viewModel: HealthViewModel = hiltViewModel(),
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val t = row.track
    val zones =
        t.hrZones
            .trim('[', ']')
            .split(',')
            .mapNotNull { it.trim().toIntOrNull() }
    if (t.avgHr == null && !ui.connected) return
    SectionCard(stringResource(R.string.health_heart), icon = AppIcons.Progression) {
        if (t.avgHr == null) {
            AppButton(stringResource(R.string.health_import), {
                viewModel.importHeartRate(t.id, row.startedAt, endedAt ?: (row.startedAt + t.durationS * MS))
            }, style = AppButtonStyle.Tonal, icon = AppIcons.Sync)
            return@SectionCard
        }
        Line(stringResource(R.string.health_avg), stringResource(R.string.health_bpm, t.avgHr))
        t.maxHr?.let { Line(stringResource(R.string.health_max), stringResource(R.string.health_bpm, it)) }
        val total = zones.sum().takeIf { it > 0 } ?: return@SectionCard
        val most = zones.max()
        BarTableHeader(stringResource(R.string.health_zone), stringResource(R.string.cardio_time), "%")
        zones.forEachIndexed { i, s ->
            val pct = s * PERCENT / total
            val from = (HeartZones.LOWER_SHARES[i] * PERCENT).toInt()
            BarTableRow(
                stringResource(R.string.health_zone_n, i + 1),
                CardioFormat.duration(s.toLong()),
                if (most > 0) s.toFloat() / most else 0f,
                if (s == most) AppTheme.colors.cardio else AppTheme.colors.primary,
                pct.toString(),
                stringResource(
                    R.string.health_zone_description,
                    i + 1,
                    from,
                    from + ZONE_WIDTH,
                    CardioFormat.duration(s.toLong()),
                    pct,
                ),
            )
        }
    }
}

private const val MS = 1000L
private const val ZONE_WIDTH = 10
