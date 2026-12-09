package com.abitusd.app.feature.cardio.ui.health

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.health.connect.client.PermissionController
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.domain.HealthAccess
import com.abitusd.app.feature.cardio.ui.summary.Line

private const val HC_PACKAGE = "com.google.android.apps.healthdata"

/**
 * What to offer when Health Connect is not ready (09c): nothing to do on phones without it, install
 * on Android 10 to 13, or the permission request. Shared by Salud and Esta semana.
 */
@Composable
internal fun HealthOffer(
    access: HealthAccess,
    permissions: Set<String>,
    onResult: () -> Unit,
) {
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(PermissionController.createRequestPermissionResultContract()) {
            onResult()
        }
    when (access) {
        HealthAccess.UNAVAILABLE -> {
            InfoPill(stringResource(R.string.health_unavailable))
        }

        HealthAccess.INSTALL -> {
            Line(stringResource(R.string.health_install_why), "")
            AppButton(stringResource(R.string.health_install), {
                val uri = Uri.parse("market://details?id=$HC_PACKAGE&url=healthconnect%3A%2F%2Fonboarding")
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage("com.android.vending"))
                }
            }, style = AppButtonStyle.Tonal, icon = AppIcons.Add)
        }

        HealthAccess.AVAILABLE -> {
            Line(stringResource(R.string.health_why), "")
            AppButton(stringResource(R.string.health_connect), { launcher.launch(permissions) }, icon = AppIcons.Check)
        }
    }
}
