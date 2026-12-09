package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import java.text.DecimalFormatSymbols

/**
 * Small numeric field; empty means "not set". The label sits above the field and stays visible
 * whether or not it has a value (05c, Evolución 2026-11-29), so a row of fields never mixes two
 * styles. [compact] drops the label (column headers already name the values).
 */
@Composable
fun NumberField(
    value: Number?,
    label: String,
    onValue: (String) -> Unit,
    modifier: Modifier = Modifier,
    decimal: Boolean = false,
    compact: Boolean = false,
) {
    val colors = AppTheme.colors
    // Shown with the decimal separator of the app language (comma in Spanish); [onValue] always
    // receives a dot so callers parse it the same way in every language.
    val separator = remember { DecimalFormatSymbols.getInstance().decimalSeparator }
    var text by remember(value) { mutableStateOf(value?.let { formatNumber(it, separator) }.orEmpty()) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
        if (!compact) {
            Text(
                label,
                style = AppTheme.typography.caption,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                // The field already carries the label for screen readers; read it once.
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
        OutlinedTextField(
            value = text,
            onValueChange = { input ->
                val clean = input.replace(',', '.').filter { it.isDigit() || (decimal && it == '.') }.take(MAX_CHARS)
                text = clean.replace('.', separator)
                onValue(clean)
            },
            placeholder = if (compact) ({ Text(label, style = AppTheme.typography.caption, maxLines = 1) }) else null,
            singleLine = true,
            shape = AppShapes.field,
            textStyle = AppTheme.typography.body,
            keyboardOptions =
                KeyboardOptions(
                    keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
                ),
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

private const val MAX_CHARS = 7

private fun formatNumber(
    value: Number,
    separator: Char,
): String =
    if (value is Double && value % 1.0 != 0.0) {
        value.toString().replace('.', separator)
    } else {
        value.toLong().toString()
    }
