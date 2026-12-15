package com.abitusd.app.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.workout.ui.tools.JumpCalculatorSheet
import com.abitusd.app.feature.workout.ui.tools.LoadCalculatorSheet
import com.abitusd.app.feature.workout.ui.tools.SwimCalculatorSheet

/** The clock and the calculators; one sheet open at a time. */
@Composable
internal fun HomeTools(onOpenClock: () -> Unit) {
    var open by rememberSaveable { mutableIntStateOf(NONE) }
    GroupList {
        GroupRow(
            stringResource(R.string.clock_title),
            supporting = stringResource(R.string.home_clock_supporting),
            icon = AppIcons.Timer,
            onClick = onOpenClock,
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.load_calc_title),
            supporting = stringResource(R.string.load_calc_help),
            icon = AppIcons.Calculator,
            onClick = { open = LOAD },
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.jump_title),
            supporting = stringResource(R.string.jump_short),
            icon = AppIcons.Progression,
            onClick = { open = JUMP },
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.swim_title),
            supporting = stringResource(R.string.swim_short),
            icon = AppIcons.Timer,
            onClick = { open = SWIM },
        )
    }
    val close = { open = NONE }
    when (open) {
        LOAD -> LoadCalculatorSheet(close)
        JUMP -> JumpCalculatorSheet(close)
        SWIM -> SwimCalculatorSheet(close)
    }
}

private const val NONE = 0
private const val LOAD = 1
private const val JUMP = 2
private const val SWIM = 3
