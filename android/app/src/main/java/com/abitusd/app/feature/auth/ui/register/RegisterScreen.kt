package com.abitusd.app.feature.auth.ui.register

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.CompactTextButton
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.auth.ui.AuthOptionRow
import com.abitusd.app.feature.auth.ui.AuthScreen
import com.abitusd.app.feature.auth.ui.PasswordStrengthMeter

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onRegistered: (email: String) -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.openVerification.collect(onRegistered) }
    AuthScreen(
        title = stringResource(R.string.register_title),
        subtitle = stringResource(R.string.register_subtitle),
        onBack = onBack,
    ) {
        AppTextField(
            value = state.email,
            onValueChange = viewModel::onEmail,
            label = stringResource(R.string.field_email),
            error = state.emailError?.let { stringResource(it) },
            keyboardType = KeyboardType.Email,
        )
        AppTextField(
            value = state.password,
            onValueChange = viewModel::onPassword,
            label = stringResource(R.string.field_password),
            error = state.passwordError?.let { stringResource(it) },
            supportingText = stringResource(R.string.register_password_hint),
            isPassword = true,
            imeAction = ImeAction.Done,
        )
        PasswordStrengthMeter(state.password)
        AuthOptionRow(stringResource(R.string.register_age), state.ageConfirmed, viewModel::onAge)
        AuthOptionRow(stringResource(R.string.register_legal), state.legalAccepted, viewModel::onLegal)
        // Text buttons carry 12 dp inner padding; pulling the row back aligns the link text to the field edge.
        FlowRow(Modifier.offset(x = -12.dp)) {
            CompactTextButton(stringResource(R.string.register_read_terms), onOpenTerms)
            CompactTextButton(stringResource(R.string.register_read_privacy), onOpenPrivacy)
        }
        state.error?.let { StatusBanner(stringResource(it), StatusKind.Error) }
        AppButton(
            text = stringResource(R.string.register_submit),
            onClick = viewModel::submit,
            enabled = state.canSubmit,
            icon = AppIcons.Check,
            loading = state.submitting,
        )
    }
}
