package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import java.text.DecimalFormatSymbols

/**
 * Compact value field of a target row (the row carries the visible label); empty means "not set".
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
    TargetTextField(text, description, modifier, if (decimal) KeyboardType.Decimal else KeyboardType.Number) { input ->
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
) = TargetTextField(value, description, modifier, KeyboardType.Text) {
    onValue(it.filter(Char::isLetter).take(1).uppercase())
}

/**
 * Filled field without internal padding, so a 16 sp value is never clipped in the 36 dp box.
 * The box grows with the font scale (minimum height only); the value is right-aligned and a dash
 * shows while it is empty.
 */
@Composable
private fun TargetTextField(
    text: String,
    description: String,
    modifier: Modifier,
    keyboard: KeyboardType,
    onChange: (String) -> Unit,
) {
    val colors = AppTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val focusBorder = if (focused) AppSizes.borderFocus else AppSizes.none
    BasicTextField(
        value = text,
        onValueChange = onChange,
        singleLine = true,
        textStyle = AppTheme.typography.body.copy(color = colors.textPrimary, textAlign = TextAlign.End),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        cursorBrush = SolidColor(colors.primary),
        interactionSource = interaction,
        decorationBox = { inner ->
            Box(Modifier.fillMaxSize().padding(horizontal = AppSpacing.sm), contentAlignment = Alignment.CenterEnd) {
                if (text.isEmpty()) Text("–", style = AppTheme.typography.body, color = colors.textSecondary)
                inner()
            }
        },
        modifier =
            modifier
                .heightIn(min = FIELD_HEIGHT)
                .background(colors.surfaceSoft, AppShapes.field)
                .border(focusBorder, if (focused) colors.primary else Color.Transparent, AppShapes.field)
                .semantics { contentDescription = description },
    )
}

private const val MAX_CHARS = 7

private val FIELD_HEIGHT = 36.dp

private fun format(
    value: Number,
    separator: Char,
): String =
    if (value is Double && value % 1.0 != 0.0) {
        value.toString().replace('.', separator)
    } else {
        value.toLong().toString()
    }
