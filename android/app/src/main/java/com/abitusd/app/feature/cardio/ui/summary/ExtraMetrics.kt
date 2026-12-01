package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.GradePace
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels

private const val ROW_SPLIT_M = 500.0

/**
 * Cadence and steps (step counter), grade adjusted pace (Minetti 2002) and, for indoor rowing,
 * the pace per 500 m that ergometers show. Rows appear only when there is data for them.
 */
@Composable
fun ExtraMetrics(
    t: CardioTrackEntity,
    unit: DistanceUnit,
    isRow: Boolean,
) {
    val rows = mutableListOf<@Composable () -> Unit>()
    val paceUnit = stringResource(CardioLabels.paceUnit(unit))
    t.avgCadenceSpm?.let { c ->
        rows +=
            {
                GroupRow(stringResource(R.string.cardio_cadence), icon = AppIcons.Steps, trailing = {
                    Value(stringResource(R.string.cardio_spm, c))
                })
            }
    }
    t.steps?.let { s ->
        rows +=
            {
                GroupRow(
                    stringResource(R.string.cardio_steps),
                    icon = AppIcons.ActiveRest,
                    trailing = { Value(s.toString()) },
                )
            }
    }
    GradePace
        .paceSPerKm(CardioSummaries.decodeProfile(t.profile))
        ?.takeIf {
            t.elevationGainM != null &&
                t.elevationGainM > 0
        }?.let { g ->
            rows += {
                GroupRow(
                    stringResource(R.string.cardio_gap),
                    supporting = stringResource(R.string.cardio_gap_hint),
                    icon = AppIcons.Progression,
                    trailing = {
                        Value(
                            stringResource(R.string.cardio_value_unit, CardioFormat.pace(g, unit), paceUnit),
                        )
                    },
                )
            }
        }
    if (isRow && t.distanceM > 0) {
        val split = t.movingDurationS * ROW_SPLIT_M / t.distanceM
        rows +=
            {
                GroupRow(stringResource(R.string.cardio_row_split), icon = AppIcons.Timer, trailing = {
                    Value(CardioFormat.duration(Math.round(split)))
                })
            }
    }
    if (rows.isEmpty()) return
    GroupList {
        rows.forEachIndexed { i, row ->
            if (i > 0) GroupDivider()
            row()
        }
    }
}
