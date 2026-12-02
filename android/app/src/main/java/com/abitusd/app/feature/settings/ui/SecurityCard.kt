package com.abitusd.app.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons

/** Password change and active devices. */
@Composable
fun SecurityCard(viewModel: SecurityViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    var password by rememberSaveable { mutableStateOf(false) }
    var devices by rememberSaveable { mutableStateOf(false) }
    GroupList {
        GroupRow(
            stringResource(R.string.settings_password),
            supporting = stringResource(R.string.settings_password_short),
            icon = AppIcons.Safety,
            onClick = { password = true },
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.settings_devices),
            supporting = stringResource(R.string.settings_devices_short),
            icon = AppIcons.Devices,
            onClick = { devices = true },
        )
        GroupDivider()
        AppLockRow()
    }
    if (password) {
        PasswordChangeSheet(ui, viewModel::changePassword) {
            password = false
            viewModel.passwordSheetClosed()
        }
    }
    if (devices) {
        DevicesSheet(
            ui,
            onLoad = viewModel::loadDevices,
            onRevoke = viewModel::revoke,
            onSignOutAll = viewModel::signOutEverywhere,
            onDismiss = { devices = false },
        )
    }
}
