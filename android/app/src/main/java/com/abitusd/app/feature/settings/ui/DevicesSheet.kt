package com.abitusd.app.feature.settings.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.CompactTextButton
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Devices with an open session; any other one can be signed out from here. */
@Composable
fun DevicesSheet(
    ui: SecurityUi,
    onLoad: () -> Unit,
    onRevoke: (String) -> Unit,
    onSignOutAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    LaunchedEffect(Unit) { onLoad() }
    AppBottomSheet(stringResource(R.string.settings_devices), onDismiss = onDismiss) {
        Text(stringResource(R.string.settings_devices_note), color = AppTheme.colors.textSecondary)
        ui.devicesError?.let { Text(stringResource(it), color = AppTheme.colors.error) }
        GroupList {
            ui.devices.orEmpty().forEachIndexed { index, device ->
                if (index > 0) GroupDivider()
                val seen = stringResource(R.string.settings_device_seen, formatSeen(device.lastSeenAt))
                GroupRow(
                    device.name,
                    supporting = if (device.current) stringResource(R.string.settings_device_current) else seen,
                    icon = AppIcons.Devices,
                    trailing =
                        if (device.current) {
                            null
                        } else {
                            {
                                // Compact so the device name keeps the row width; hidden while it signs out.
                                if (ui.revoking != device.id) {
                                    CompactTextButton(stringResource(R.string.settings_device_revoke)) {
                                        onRevoke(device.id)
                                    }
                                }
                            }
                        },
                )
            }
        }
        AppButton(
            stringResource(R.string.settings_sign_out_all),
            onClick = onSignOutAll,
            style = AppButtonStyle.Destructive,
            loading = ui.signingOutAll,
            icon = AppIcons.Logout,
        )
        ui.signOutError?.let { Text(stringResource(it), color = AppTheme.colors.error) }
    }
}

private fun formatSeen(iso: String): String =
    runCatching {
        OffsetDateTime
            .parse(iso)
            .atZoneSameInstant(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))
    }.getOrDefault(iso)
