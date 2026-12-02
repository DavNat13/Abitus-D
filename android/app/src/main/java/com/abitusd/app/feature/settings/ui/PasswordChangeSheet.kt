package com.abitusd.app.feature.settings.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Current and new password; the server checks strength and ends the other sessions. */
@Composable
fun PasswordChangeSheet(
    ui: SecurityUi,
    onChange: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var current by rememberSaveable { mutableStateOf("") }
    var new by rememberSaveable { mutableStateOf("") }
    var repeat by rememberSaveable { mutableStateOf("") }
    val mismatch = repeat.isNotEmpty() && repeat != new
    AppBottomSheet(stringResource(R.string.settings_password), onDismiss = onDismiss) {
        if (ui.changed) {
            Text(stringResource(R.string.settings_password_done), color = AppTheme.colors.textSecondary)
            AppButton(stringResource(R.string.settings_done), onClick = onDismiss)
            return@AppBottomSheet
        }
        Text(stringResource(R.string.settings_password_note), color = AppTheme.colors.textSecondary)
        AppTextField(current, { current = it }, stringResource(R.string.account_password), isPassword = true)
        AppTextField(
            new,
            { new = it },
            stringResource(R.string.settings_password_new),
            isPassword = true,
            supportingText = stringResource(R.string.settings_password_rule),
        )
        com.abitusd.app.feature.auth.ui
            .PasswordStrengthMeter(new)
        AppTextField(
            repeat,
            { repeat = it },
            stringResource(R.string.settings_password_repeat),
            isPassword = true,
            imeAction = ImeAction.Done,
            error =
                if (mismatch) {
                    stringResource(R.string.settings_password_mismatch)
                } else {
                    ui.passwordError?.let { stringResource(it) }
                },
        )
        AppButton(
            stringResource(R.string.settings_password_save),
            onClick = { onChange(current, new) },
            enabled = current.isNotEmpty() && new.isNotEmpty() && repeat == new,
            loading = ui.changing,
        )
    }
}
