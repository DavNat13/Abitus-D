package com.abitusd.app.feature.cardio.ui.pool

import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.component.SegmentedTabs
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.domain.PoolSwim
import com.abitusd.app.feature.cardio.domain.SwimSet
import com.abitusd.app.feature.cardio.ui.CardioFormat

private const val CUSTOM = 3
private const val MIN_POOL = 10.0
private const val MAX_POOL = 100.0

/** Pool length, first stroke and equipment before swimming (09c Natación). */
@Composable
fun PoolSetup(
    onStart: (poolM: Double, stroke: String, equipment: List<String>, yards: Boolean, set: SwimSet?) -> Unit,
) {
    var length by rememberSaveable { mutableIntStateOf(0) }
    var custom by rememberSaveable { mutableStateOf<Double?>(null) }
    var stroke by rememberSaveable { mutableStateOf(PoolSwim.STROKES.first()) }
    var gear by rememberSaveable { mutableStateOf(listOf<String>()) }
    var setIndex by rememberSaveable { mutableIntStateOf(-1) }
    SectionCard(stringResource(R.string.swim_pool_length), icon = AppIcons.Setup) {
        SegmentedTabs(
            listOf(
                stringResource(R.string.swim_25m),
                stringResource(R.string.swim_50m),
                stringResource(R.string.swim_25yd),
                stringResource(R.string.swim_custom),
            ),
            length,
            { length = it },
        )
        if (length ==
            CUSTOM
        ) {
            NumberField(custom, stringResource(R.string.swim_custom_m), {
                custom =
                    it.replace(',', '.').toDoubleOrNull()
            }, decimal = true)
        }
    }
    AppDropdown(
        stringResource(R.string.swim_stroke),
        PoolSwim.STROKES.map {
            ChoiceOption(it, stringResource(strokeLabel(it)))
        },
        stroke,
        {
            it?.let { v ->
                stroke =
                    v
            }
        },
    )
    AppDropdown(
        stringResource(R.string.swim_set),
        PoolSwim.SETS.mapIndexed { i, set ->
            ChoiceOption(
                i,
                stringResource(
                    R.string.swim_set_label,
                    set.reps,
                    set.repM.toInt(),
                    CardioFormat.duration(set.sendOffS.toLong()),
                ),
            )
        },
        setIndex.takeIf { it >= 0 },
        { setIndex = it ?: -1 },
        noneLabel = stringResource(R.string.swim_set_none),
    )
    GroupList {
        PoolSwim.EQUIPMENT.forEachIndexed { i, key ->
            if (i > 0) GroupDivider()
            val label = stringResource(equipmentLabel(key))
            val on = key in gear
            GroupRow(label, onClick = { gear = if (on) gear - key else gear + key }) {
                Switch(
                    on,
                    { gear = if (it) gear + key else gear - key },
                    Modifier.semantics {
                        contentDescription =
                            label
                    },
                )
            }
        }
    }
    val pool = if (length == CUSTOM) custom?.takeIf { it in MIN_POOL..MAX_POOL } else PoolSwim.POOL_LENGTHS_M[length]
    AppButton(
        stringResource(R.string.swim_start),
        { pool?.let { onStart(it, stroke, gear, length == 2, PoolSwim.SETS.getOrNull(setIndex)) } },
        enabled =
            pool != null,
        icon = AppIcons.Start,
    )
}

fun strokeLabel(key: String): Int =
    when (key) {
        "backstroke" -> R.string.swim_backstroke
        "breaststroke" -> R.string.swim_breaststroke
        "butterfly" -> R.string.swim_butterfly
        "individual_medley" -> R.string.swim_medley
        else -> R.string.swim_freestyle
    }

fun equipmentLabel(key: String): Int =
    when (key) {
        "pull_buoy" -> R.string.swim_pull_buoy
        "paddles" -> R.string.swim_paddles
        "fins" -> R.string.swim_fins
        else -> R.string.swim_kickboard
    }
