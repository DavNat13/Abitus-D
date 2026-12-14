package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.FieldTest
import com.abitusd.app.feature.cardio.domain.RacePredictor
import com.abitusd.app.feature.cardio.domain.RunRecord
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.summary.Value

/** Race predictions with Riegel (1981) from the longest record of at least 1.5 km. */
@Composable
fun PredictionCard(
    records: List<RunRecord>,
    unit: DistanceUnit,
    fiveK: List<Pair<Long, Double>> = emptyList(),
) {
    val predictions = RacePredictor.predict(records)
    if (predictions.isEmpty()) return
    val pace = stringResource(CardioLabels.paceUnit(unit))
    SectionTitle(stringResource(R.string.cardio_prediction))
    if (fiveK.size > 1) {
        com.abitusd.app.core.designsystem.chart.LineChart(
            fiveK.map { it.first to -it.second },
            { CardioFormat.duration(Math.round(-it)) },
            stringResource(R.string.cardio_prediction_chart),
            color = com.abitusd.app.core.designsystem.theme.AppTheme.colors.cardio,
        )
    }
    GroupList {
        predictions.forEachIndexed { i, (m, s) ->
            if (i > 0) GroupDivider()
            val name = if (m == RacePredictor.MARATHON_M) R.string.cardio_marathon else effortName(m)
            GroupRow(
                stringResource(name),
                supporting =
                    stringResource(
                        R.string.cardio_value_unit,
                        CardioFormat.pace(s * CardioFormat.KM_1 / m, unit),
                        pace,
                    ),
                icon = AppIcons.Progression,
                trailing = { Value(CardioFormat.duration(Math.round(s))) },
            )
        }
    }
}

/** Field tests that end on their own: Cooper (12 minutes) and 5 km. */
@Composable
fun TestsCard(onStart: (FieldTest) -> Unit) {
    var chosen by remember { mutableStateOf<FieldTest?>(null) }
    SectionTitle(stringResource(R.string.cardio_tests))
    GroupList {
        FieldTest.entries.forEachIndexed { i, t ->
            if (i > 0) GroupDivider()
            val hint = if (t == FieldTest.COOPER) R.string.cardio_test_cooper_hint else R.string.cardio_test_5k_hint
            GroupRow(
                stringResource(t.label),
                supporting = stringResource(hint),
                icon = AppIcons.Timer,
                onClick = { chosen = t },
            )
        }
    }
    chosen?.let { t ->
        val hint = if (t == FieldTest.COOPER) R.string.cardio_test_cooper_hint else R.string.cardio_test_5k_hint
        WorkoutDetailSheet(
            stringResource(t.label),
            WorkoutBrief.of(t),
            steps = emptyList(),
            summary = stringResource(hint),
            onContinue = {
                chosen = null
                onStart(t)
            },
            onDismiss = { chosen = null },
        )
    }
}
