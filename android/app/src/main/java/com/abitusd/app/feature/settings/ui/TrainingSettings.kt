package com.abitusd.app.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.feature.progress.data.AnalysisSettingsStore
import com.abitusd.app.feature.progress.domain.AnalysisSettings
import com.abitusd.app.feature.progress.ui.AnalysisSettingsCard
import com.abitusd.app.feature.settings.data.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TrainingSettingsViewModel
    @Inject
    constructor(
        private val analysis: AnalysisSettingsStore,
        private val app: AppSettings,
    ) : ViewModel() {
        val analysisSettings = analysis.settings
        val values = app.values

        fun analysis(change: (AnalysisSettings) -> AnalysisSettings) = analysis.update(change)

        fun keepScreenOn(on: Boolean) = app.update { it.copy(keepScreenOn = on) }
    }

/** Screen during a session, 1RM formula and progression thresholds (same store as Progress). */
@Composable
fun TrainingSettings(viewModel: TrainingSettingsViewModel = hiltViewModel()) {
    val values by viewModel.values.collectAsStateWithLifecycle()
    val analysis by viewModel.analysisSettings.collectAsStateWithLifecycle()
    GroupList {
        SettingToggle(
            R.string.settings_keep_on,
            R.string.settings_keep_on_hint,
            values.keepScreenOn,
            com.abitusd.app.core.designsystem.icon.AppIcons.Timer,
            viewModel::keepScreenOn,
        )
    }
    AnalysisSettingsCard(analysis, viewModel::analysis)
}

/** Keeps the screen on during the active session when the setting is on. */
@Composable
fun SessionKeepScreenOn(viewModel: TrainingSettingsViewModel = hiltViewModel()) {
    val values by viewModel.values.collectAsStateWithLifecycle()
    val view = LocalView.current
    DisposableEffect(values.keepScreenOn) {
        view.keepScreenOn = values.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }
}
