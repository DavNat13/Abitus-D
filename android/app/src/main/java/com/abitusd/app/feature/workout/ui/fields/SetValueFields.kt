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
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.workout.domain.FieldKeyboard
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.domain.SetField
import com.abitusd.app.feature.workout.domain.SetFieldText

/** The fields of the chosen measures of one set, two per row, all typed by hand. */
@Composable
fun SetValueFields(
    set: PlannedSet,
    measures: Set<Measure>,
    onChange: ((PlannedSet) -> PlannedSet) -> Unit,
    performed: Boolean = false,
) {
    val perRow = if (LocalDensity.current.fontScale >= LARGE_TEXT) 1 else 2
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        val fields = SetFieldText.fields(measures).filterNot { performed && it == SetField.REPS_MAX }
        fields.chunked(perRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                row.forEach { ValueField(set, it, onChange, Modifier.weight(1f)) }
                if (row.size < perRow) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ValueField(
    set: PlannedSet,
    field: SetField,
    onChange: ((PlannedSet) -> PlannedSet) -> Unit,
    modifier: Modifier,
) {
    // The typed text is kept as is while editing ("5:", "7,"); the set gets the parsed value.
    val stored = SetFieldText.read(set, field)
    var text by remember(field) { mutableStateOf(stored) }
    var focused by remember { mutableStateOf(false) }
    // Undo, copy or a saved correction replace the text once the athlete leaves the field.
    LaunchedEffect(stored, focused) {
        if (!focused && SetFieldText.read(SetFieldText.write(set, field, text), field) != stored) text = stored
    }
    AppTextField(
        value = text,
        onValueChange = { input ->
            text = input.take(MAX_CHARS)
            onChange { SetFieldText.write(it, field, text) }
        },
        label = stringResource(fieldLabel(field)),
        modifier = modifier.fillMaxWidth().onFocusChanged { focused = it.hasFocus },
        keyboardType = keyboardOf(field.keyboard),
    )
}

private fun keyboardOf(keyboard: FieldKeyboard) =
    when (keyboard) {
        FieldKeyboard.WHOLE -> KeyboardType.Number
        FieldKeyboard.DECIMAL -> KeyboardType.Decimal
        FieldKeyboard.TEXT -> KeyboardType.Text
    }

private const val LARGE_TEXT = 1.5f
private const val MAX_CHARS = 12
