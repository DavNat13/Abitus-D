package com.abitusd.app.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.profile.ui.AccountDataCard
import com.abitusd.app.feature.profile.ui.EnglishNamesPicker
import com.abitusd.app.feature.profile.ui.LanguagePicker
import com.abitusd.app.feature.profile.ui.ThemePicker

/** Settings by section (Phase 9): general preferences, account and security. */
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    FormScreen(title = stringResource(R.string.settings_title), onBack = onBack) {
        SectionTitle(stringResource(R.string.settings_general))
        AppCard {
            Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                LanguagePicker()
                ThemePicker()
                EnglishNamesPicker()
            }
        }
        SectionTitle(stringResource(R.string.settings_units))
        UnitsCard()
        SectionTitle(stringResource(R.string.settings_training))
        TrainingSettings()
        SectionTitle(stringResource(R.string.settings_notifications))
        NotificationSettings()
        SectionTitle(stringResource(R.string.settings_privacy))
        PrivacySettings()
        SectionTitle(stringResource(R.string.settings_storage))
        StorageSettings()
        SectionTitle(stringResource(R.string.settings_security))
        SecurityCard()
        SectionTitle(stringResource(R.string.settings_your_data))
        AccountDataCard()
        com.abitusd.app.feature.data.ui
            .LocalDataCard()
        SectionTitle(stringResource(R.string.backup_title))
        com.abitusd.app.feature.data.ui
            .BackupCard()
    }
}
