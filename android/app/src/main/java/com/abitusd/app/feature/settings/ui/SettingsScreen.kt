package com.abitusd.app.feature.settings.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InfoButton
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.data.ui.BackupCard
import com.abitusd.app.feature.data.ui.DataInfo
import com.abitusd.app.feature.data.ui.LocalDataCard
import com.abitusd.app.feature.profile.ui.AccountDataCard

/** Settings by section (Phase 9); each title carries one line on what the section is for. */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenTrash: () -> Unit,
) {
    FormScreen(
        title = stringResource(R.string.settings_title),
        onBack = onBack,
        info = { InfoButton(DataInfo.settings) },
    ) {
        Section(R.string.settings_general, R.string.settings_general_about) { GeneralSettings() }
        Section(R.string.settings_units, R.string.settings_units_about) { UnitsCard() }
        Section(R.string.settings_training, R.string.settings_training_about) { TrainingSettings() }
        Section(R.string.settings_notifications, R.string.settings_notifications_about) { NotificationSettings() }
        Section(R.string.settings_privacy, R.string.settings_privacy_about) { PrivacySettings() }
        Section(R.string.settings_storage, R.string.settings_storage_about) { StorageSettings() }
        Section(R.string.settings_security, R.string.settings_security_about) { SecurityCard() }
        Section(R.string.settings_your_data, R.string.settings_your_data_about) {
            AccountDataCard()
            LocalDataCard()
            GroupList {
                GroupRow(
                    stringResource(R.string.trash_title),
                    supporting = stringResource(R.string.trash_note),
                    icon = AppIcons.Delete,
                    onClick = onOpenTrash,
                )
            }
        }
        Section(R.string.backup_title, R.string.backup_about) { BackupCard() }
    }
}

/** Section title, a short explanation below it and its cards. */
@Composable
private fun Section(
    @StringRes title: Int,
    @StringRes about: Int,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        SectionTitle(stringResource(title))
        Text(stringResource(about), style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
    }
    content()
}
