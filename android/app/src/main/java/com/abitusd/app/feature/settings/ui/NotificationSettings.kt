package com.abitusd.app.feature.settings.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.settings.data.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NotificationSettingsViewModel
    @Inject
    constructor(
        private val app: AppSettings,
    ) : ViewModel() {
        val values = app.values

        fun dayReminder(on: Boolean) = app.update { it.copy(dayReminder = on) }

        fun quiet(on: Boolean) = app.update { it.copy(quietHours = on) }

        fun start(hour: Int) = app.update { it.copy(quietStart = hour) }

        fun end(hour: Int) = app.update { it.copy(quietEnd = hour) }
    }

/** Channel id and its title; each opens the system page where its sound and display are chosen. */
private val CHANNELS =
    listOf(
        Triple("workout_reminder", R.string.settings_notify_reminders, AppIcons.Calendar),
        Triple("rest_done", R.string.settings_notify_rest, AppIcons.Timer),
        Triple("cardio_live", R.string.settings_notify_cardio, AppIcons.Steps),
        Triple("clock_live", R.string.settings_notify_clock, AppIcons.History),
    )

/** Notifications by type (system channel pages) and quiet hours for reminders. */
@Composable
fun NotificationSettings(viewModel: NotificationSettingsViewModel = hiltViewModel()) {
    val values by viewModel.values.collectAsStateWithLifecycle()
    val context = LocalContext.current
    GroupList {
        CHANNELS.forEachIndexed { index, (channel, title, icon) ->
            if (index > 0) GroupDivider()
            GroupRow(stringResource(title), icon = icon, onClick = { openChannel(context, channel) })
        }
    }
    GroupList {
        SettingToggle(
            R.string.settings_day_reminder,
            R.string.settings_day_reminder_hint,
            values.dayReminder,
            AppIcons.Calendar,
            viewModel::dayReminder,
        )
        GroupDivider()
        SettingToggle(
            R.string.settings_quiet,
            R.string.settings_quiet_hint,
            values.quietHours,
            AppIcons.Rest,
            viewModel::quiet,
        )
        if (values.quietHours) {
            val hours = (0 until HOURS).map { ChoiceOption(it, "%02d:00".format(it)) }
            Row(Modifier.padding(AppSpacing.md), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                AppDropdown(stringResource(R.string.settings_quiet_from), hours, values.quietStart, {
                    it?.let(viewModel::start)
                }, Modifier.weight(1f))
                AppDropdown(stringResource(R.string.settings_quiet_to), hours, values.quietEnd, {
                    it?.let(viewModel::end)
                }, Modifier.weight(1f))
            }
        }
    }
}

private const val HOURS = 24

private fun openChannel(
    context: Context,
    channel: String,
) {
    val intent =
        Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            .putExtra(Settings.EXTRA_CHANNEL_ID, channel)
    context.startActivity(intent)
}
