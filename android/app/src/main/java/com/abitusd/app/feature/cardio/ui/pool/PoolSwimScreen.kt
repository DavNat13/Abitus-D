package com.abitusd.app.feature.cardio.ui.pool

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ButtonRow
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.PoolSwim
import com.abitusd.app.feature.cardio.ui.CardioInfo

private const val LAP_BUTTON_DP = 180

/**
 * Pool swim (09c Natación): one big button per length, usable with wet hands; rest, undo and
 * stroke change; the screen stays on while swimming.
 */
@Composable
fun PoolSwimScreen(
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
    viewModel: PoolViewModel = hiltViewModel(),
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    val view = LocalView.current
    DisposableEffect(ui.state != null) {
        view.keepScreenOn = ui.state != null
        onDispose { view.keepScreenOn = false }
    }
    FormScreen(
        stringResource(R.string.swim_pool),
        onBack = onBack,
        info = { InfoButton(CardioInfo.pool) },
    ) {
        val s = ui.state
        if (s == null) {
            PoolSetup(viewModel::start)
            return@FormScreen
        }
        PoolHero(s, ui.now, settings.swimYards)
        SetCard(s, ui.now)
        AppDropdown(
            stringResource(R.string.swim_stroke),
            PoolSwim.STROKES.map {
                ChoiceOption(it, stringResource(strokeLabel(it)))
            },
            s.stroke,
            {
                it?.let(viewModel::setStroke)
            },
        )
        val resting = s.restSinceMs != null
        Button(
            viewModel::lap,
            Modifier.fillMaxWidth().height(LAP_BUTTON_DP.dp),
            enabled = !resting,
            shape = AppShapes.hero,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = AppTheme.colors.cardio,
                    contentColor = AppTheme.colors.onHero,
                ),
        ) { Text(stringResource(R.string.swim_lap), style = AppTheme.typography.displayNumeric) }
        ButtonRow(first = {
            AppButton(
                stringResource(if (resting) R.string.swim_resume else R.string.swim_rest),
                viewModel::toggleRest,
                it,
                AppButtonStyle.Tonal,
                icon = if (resting) AppIcons.Start else AppIcons.Pause,
            )
        }, second = {
            AppButton(
                stringResource(R.string.swim_undo),
                viewModel::undo,
                it,
                AppButtonStyle.Tonal,
                icon = AppIcons.Undo,
            )
        })
        AppButton(stringResource(R.string.cardio_finish), { confirm = true }, icon = AppIcons.Finish)
    }
    if (confirm) {
        ConfirmDialog(
            stringResource(R.string.cardio_finish_title),
            stringResource(R.string.swim_finish_message),
            stringResource(R.string.cardio_finish),
            stringResource(R.string.common_cancel),
            { viewModel.finish(onSaved) },
            { confirm = false },
            destructive = false,
        )
    }
}
