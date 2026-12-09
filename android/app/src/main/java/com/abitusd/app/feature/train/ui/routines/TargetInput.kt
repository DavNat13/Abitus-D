package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppTheme
import java.text.DecimalFormatSymbols

/**
 * Bare text input of a target tile (the tile carries the visible label); empty means "not set".
 * [onValue] always receives a dot as decimal separator; the field shows the language separator.
 */
@Composable
internal fun TargetInput(
    value: Number?,
    description: String,
    onValue: (String) -> Unit,
    modifier: Modifier = Modifier,
    decimal: Boolean = false,
) {
    val separator = remember { DecimalFormatSymbols.getInstance().decimalSeparator }
    var text by remember(value) { mutableStateOf(value?.let { format(it, separator) }.orEmpty()) }
    TargetTextField(text, description, decimal, modifier) { input ->
        val clean = input.replace(',', '.').filter { it.isDigit() || (decimal && it == '.') }.take(MAX_CHARS)
        text = clean.replace('.', separator)
        onValue(clean)
    }
}

/** Single-letter input for the superset group. */
@Composable
internal fun TargetLetter(
    value: String,
    description: String,
    onValue: (String) -> Unit,
    modifier: Modifier = Modifier,
) = TargetTextField(value, description, false, modifier, KeyboardType.Text) {
    onValue(it.filter(Char::isLetter).take(1).uppercase())
}

@Composable
private fun TargetTextField(
    text: String,
    description: String,
    decimal: Boolean,
    modifier: Modifier,
    keyboard: KeyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
    onChange: (String) -> Unit,
) {
    val colors = AppTheme.colors
    OutlinedTextField(
        value = text,
        onValueChange = onChange,
        placeholder = {
            Text("–", color = colors.textSecondary, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
        },
        singleLine = true,
        shape = AppShapes.field,
        textStyle = AppTheme.typography.body.copy(textAlign = TextAlign.End),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceSoft,
                unfocusedContainerColor = colors.surfaceSoft,
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = Color.Transparent,
            ),
        modifier = modifier.height(FIELD_HEIGHT).semantics { contentDescription = description },
    )
}

private const val MAX_CHARS = 7

private fun format(
    value: Number,
    separator: Char,
): String =
    if (value is Double && value % 1.0 != 0.0) {
        value.toString().replace('.', separator)
    } else {
        value.toLong().toString()
    }

private val FIELD_HEIGHT = 48.dp
