package com.abitusd.app.feature.workout.ui.fields

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.workout.domain.FieldKeyboard
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.domain.SetField
import com.abitusd.app.feature.workout.domain.SetFieldText
import java.text.DecimalFormatSymbols

/** The fields of the chosen measures of one set, two per row, all typed by hand. */
@Composable
fun SetValueFields(
    set: PlannedSet,
    measures: Set<Measure>,
    onChange: ((PlannedSet) -> PlannedSet) -> Unit,
    performed: Boolean = false,
    loadType: LoadType? = null,
    tiles: Boolean = false,
) {
    val large = LocalDensity.current.fontScale >= LARGE_TEXT
    val perRow = if (large) 1 else if (tiles) TILES_PER_ROW else 2
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        val fields = SetFieldText.fields(measures).filterNot { performed && it == SetField.REPS_MAX }
        fields.chunked(perRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                row.forEach { ValueField(set, it, onChange, loadLabel(it, loadType), Modifier.weight(1f), tiles) }
                // Tiles stretch to fill their row; plain fields keep their column.
                if (row.size < perRow && !tiles) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ValueField(
    set: PlannedSet,
    field: SetField,
    onChange: ((PlannedSet) -> PlannedSet) -> Unit,
    label: Int,
    modifier: Modifier,
    tile: Boolean,
) {
    // The typed text is kept as is while editing ("5:", "7,"); the set gets the parsed value.
    // Stored text uses a dot; the field shows the separator of the language.
    val separator = remember { DecimalFormatSymbols.getInstance().decimalSeparator }
    val decimal = field.keyboard == FieldKeyboard.DECIMAL
    val stored = SetFieldText.read(set, field).let { if (decimal) it.replace('.', separator) else it }
    var text by remember(field) { mutableStateOf(stored) }
    var focused by remember { mutableStateOf(false) }
    // Undo, copy or a saved correction replace the text once the athlete leaves the field.
    LaunchedEffect(stored, focused) {
        val typed = SetFieldText.read(SetFieldText.write(set, field, text), field)
        if (!focused && typed != SetFieldText.read(set, field)) text = stored
    }
    val type: (String) -> Unit = { input ->
        if (SetFieldText.accepts(field, input)) {
            text = input.take(MAX_CHARS)
            onChange { SetFieldText.write(it, field, text) }
        }
    }
    val sized = modifier.fillMaxWidth().onFocusChanged { focused = it.hasFocus }
    if (tile) {
        ValueTile(text, type, stringResource(label), sized, keyboardOf(field.keyboard))
    } else {
        AppTextField(text, type, stringResource(label), sized, keyboardType = keyboardOf(field.keyboard))
    }
}

/** The weight field says what the number is when it is lastre or assistance. */
private fun loadLabel(
    field: SetField,
    type: LoadType?,
) = when {
    field != SetField.LOAD -> fieldLabel(field)
    type == LoadType.ADDED -> R.string.field_load_added
    type == LoadType.ASSISTED -> R.string.field_load_assisted
    else -> fieldLabel(field)
}

private fun keyboardOf(keyboard: FieldKeyboard) =
    when (keyboard) {
        FieldKeyboard.WHOLE -> KeyboardType.Number
        FieldKeyboard.DECIMAL -> KeyboardType.Decimal
        FieldKeyboard.TEXT -> KeyboardType.Text
    }

private const val LARGE_TEXT = 1.5f
private const val TILES_PER_ROW = 3
private const val MAX_CHARS = 12
