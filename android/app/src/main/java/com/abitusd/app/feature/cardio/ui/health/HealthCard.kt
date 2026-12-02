package com.abitusd.app.feature.cardio.ui.health

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.ui.summary.Line

private const val HC_PACKAGE = "com.google.android.apps.healthdata"
private const val MINUTES = 60

/**
 * Health Connect in the cardio hub (09c): explains and connects, offers to install it on Android
 * 10 to 13, and shows today's steps, last night's sleep and resting heart rate. Without it the
 * card only informs; nothing else in the app depends on it.
 */
@Composable
fun HealthCard(viewModel: HealthViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(
            PermissionController.createRequestPermissionResultContract(),
        ) { viewModel.refresh() }
    SectionCard(stringResource(R.string.health_title), icon = AppIcons.Safety) {
        when {
            ui.status == HealthConnectClient.SDK_UNAVAILABLE -> {
                InfoPill(stringResource(R.string.health_unavailable))
            }

            ui.status == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> {
                Line(stringResource(R.string.health_install_why), "")
                AppButton(stringResource(R.string.health_install), {
                    val uri = Uri.parse("market://details?id=$HC_PACKAGE&url=healthconnect%3A%2F%2Fonboarding")
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, uri).setPackage("com.android.vending"),
                        )
                    }
                }, style = AppButtonStyle.Tonal, icon = AppIcons.Add)
            }

            !ui.connected -> {
                Line(stringResource(R.string.health_why), "")
                AppButton(
                    stringResource(R.string.health_connect),
                    { launcher.launch(viewModel.permissions) },
                    icon = AppIcons.Check,
                )
            }

            else -> {
                val day = ui.day
                Line(stringResource(R.string.cardio_steps), day?.stepsToday?.toString() ?: "-")
                Line(
                    stringResource(R.string.health_sleep),
                    day?.sleepLastNight?.let {
                        stringResource(
                            R.string.health_hours,
                            it.toHours(),
                            it.toMinutes() % MINUTES,
                        )
                    }
                        ?: "-",
                )
                Line(
                    stringResource(R.string.health_resting),
                    day?.restingHr?.let { stringResource(R.string.health_bpm, it) } ?: "-",
                )
            }
        }
    }
}
