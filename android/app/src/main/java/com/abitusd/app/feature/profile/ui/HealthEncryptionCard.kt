package com.abitusd.app.feature.profile.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.security.HealthKeyResult
import com.abitusd.app.feature.auth.data.HealthEncryption
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HealthEncryptionUi(
    val enabled: Boolean = false,
    val busy: Boolean = false,
    val result: HealthKeyResult? = null,
)

@HiltViewModel
class HealthEncryptionViewModel
    @Inject
    constructor(
        private val encryption: HealthEncryption,
    ) : ViewModel() {
        val ui = MutableStateFlow(HealthEncryptionUi(enabled = encryption.enabled))

        fun enable(password: String) {
            ui.value = ui.value.copy(busy = true, result = null)
            viewModelScope.launch {
                val result = encryption.enable(password)
                ui.value = HealthEncryptionUi(encryption.enabled, busy = false, result = result)
            }
        }
    }

/** End-to-end encryption of health data (02q): state and activation with the password. */
@Composable
fun HealthEncryptionCard(viewModel: HealthEncryptionViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    var open by rememberSaveable { mutableStateOf(false) }
    GroupList {
        GroupRow(
            stringResource(R.string.e2e_title),
            supporting = stringResource(if (ui.enabled) R.string.e2e_on else R.string.e2e_off),
            icon = AppIcons.Safety,
            onClick = if (ui.enabled) null else ({ open = true }),
        )
    }
    if (open) {
        var password by rememberSaveable { mutableStateOf("") }
        AppBottomSheet(stringResource(R.string.e2e_title), onDismiss = { open = false }) {
            Text(stringResource(R.string.e2e_explain), color = AppTheme.colors.textSecondary)
            AppTextField(
                password,
                { password = it },
                stringResource(R.string.e2e_password),
                isPassword = true,
                imeAction = ImeAction.Done,
                error = if (ui.result == HealthKeyResult.FAILED) stringResource(R.string.e2e_failed) else null,
            )
            ui.result?.takeIf { it == HealthKeyResult.RESET }?.let {
                Text(stringResource(R.string.e2e_reset), color = AppTheme.colors.textSecondary)
            }
            AppButton(
                stringResource(R.string.e2e_enable),
                onClick = { viewModel.enable(password) },
                enabled = password.isNotEmpty() && !ui.busy,
            )
        }
        if (ui.enabled && ui.result != HealthKeyResult.RESET) open = false
    }
}
