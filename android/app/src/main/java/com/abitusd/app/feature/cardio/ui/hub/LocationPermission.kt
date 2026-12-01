package com.abitusd.app.feature.cardio.ui.hub

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.IconRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.data.CardioService

/** Runs [onGranted] now when location is allowed, otherwise asks for it through [ask]. */
class LocationGate(
    val hasPermission: () -> Boolean,
    val ask: () -> Unit,
)

/**
 * Location permission with an explanation first (09c, Permisos): the sheet says why and what is
 * stored, then the system dialog. Notifications are asked together on Android 13 and later.
 */
@Composable
fun rememberLocationGate(onResult: (Boolean) -> Unit): LocationGate {
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            onResult(
                result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    result[Manifest.permission.ACCESS_COARSE_LOCATION] == true,
            )
        }
    return LocationGate({ CardioService.hasPermission(context) }) {
        val asked =
            mutableListOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACTIVITY_RECOGNITION,
            )
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            asked += Manifest.permission.POST_NOTIFICATIONS
        }
        launcher.launch(asked.toTypedArray())
    }
}

/** Explanation shown before the system dialog. */
@Composable
fun LocationExplainSheet(
    onContinue: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(stringResource(R.string.cardio_permission_title), onDismiss) {
        IconRow(AppIcons.Info, stringResource(R.string.cardio_permission_why))
        IconRow(AppIcons.Safety, stringResource(R.string.cardio_permission_privacy))
        IconRow(AppIcons.Timer, stringResource(R.string.cardio_permission_screen_off))
        AppButton(stringResource(R.string.cardio_permission_continue), onContinue, icon = AppIcons.Check)
        AppButton(stringResource(R.string.common_cancel), onDismiss, style = AppButtonStyle.Text)
    }
}
