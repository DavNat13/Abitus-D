package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Superset letter: one letter, upper case; empty means no superset. */
@Composable
fun GroupField(
    value: String,
    onValue: (String) -> Unit,
    modifier: Modifier,
) {
    val colors = AppTheme.colors
    val label = stringResource(R.string.routine_group)
    // Label above, like NumberField, so the row keeps one field style (redesign 19c).
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
        Text(label, style = AppTheme.typography.caption, color = colors.textSecondary, maxLines = 1)
        OutlinedTextField(
            value = value,
            onValueChange = { onValue(it.filter(Char::isLetter).take(1).uppercase()) },
            singleLine = true,
            shape = AppShapes.field,
            textStyle = AppTheme.typography.body,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceSoft,
                    unfocusedContainerColor = colors.surfaceSoft,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.inputBorder,
                ),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
        )
    }
}
