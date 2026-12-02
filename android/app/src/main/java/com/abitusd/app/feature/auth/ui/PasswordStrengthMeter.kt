package com.abitusd.app.feature.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.auth.domain.CredentialRules
import com.abitusd.app.feature.auth.domain.PasswordStrength

/** Strength of a new password as three segments and a word; hidden while the field is empty. */
@Composable
fun PasswordStrengthMeter(password: String) {
    if (password.isEmpty()) return
    val strength = CredentialRules.strength(password)
    val colors = AppTheme.colors
    val (text, color) =
        when (strength) {
            PasswordStrength.WEAK -> R.string.password_strength_weak to colors.error
            PasswordStrength.MEDIUM -> R.string.password_strength_medium to colors.warning
            PasswordStrength.STRONG -> R.string.password_strength_strong to colors.successText
        }
    val filled = strength.ordinal + 1
    // Three segments plus the word, so strength never relies on color alone (05-UI-UX).
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
            repeat(STRENGTH_STEPS) { i ->
                Box(
                    Modifier.weight(1f).height(AppSizes.sheetHandle).background(
                        if (i <
                            filled
                        ) {
                            color
                        } else {
                            colors.outline
                        },
                        AppShapes.pill,
                    ),
                )
            }
        }
        Text(text = stringResource(text), style = AppTheme.typography.caption, color = color)
    }
}

private const val STRENGTH_STEPS = 3
