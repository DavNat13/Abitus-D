package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** Read-only field that shows the current choice and opens a picker when tapped. */
@Composable
internal fun SelectField(
    label: String,
    value: String,
    modifier: Modifier,
    onOpen: () -> Unit,
) {
    val colors = AppTheme.colors
    Box(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { Icon(painterResource(AppIcons.ExpandMore), null, tint = colors.textSecondary) },
            shape = AppShapes.field,
            textStyle = AppTheme.typography.body,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceSoft,
                    unfocusedContainerColor = colors.surfaceSoft,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.inputBorder,
                    focusedLabelColor = colors.primary,
                    unfocusedLabelColor = colors.textSecondary,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                ),
            modifier = Modifier.fillMaxWidth(),
        )
        Box(
            Modifier
                .matchParentSize()
                .clip(
                    AppShapes.field,
                ).clickable(role = Role.DropdownList, onClickLabel = label, onClick = onOpen),
        )
    }
}

/**
 * Multiple choice (redesign 19c): the field lists what is selected and opens a bottom sheet with
 * one checkbox row per option and a Done button, instead of a menu that covers the screen.
 */
@Composable
fun <T> AppMultiDropdown(
    label: String,
    options: List<ChoiceOption<T>>,
    selected: Set<T>,
    onToggle: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val current = options.filter { it.value in selected }.joinToString(", ") { it.label }
    SelectField(label, current, modifier) { open = true }
    if (open) {
        AppBottomSheet(label, { open = false }) {
            options.forEach { option -> CheckRow(option.label, option.value in selected) { onToggle(option.value) } }
            AppButton(stringResource(R.string.common_done), { open = false })
        }
    }
}

/** Whole-row checkbox of 48 dp minimum, toggled by a tap anywhere on it. */
@Composable
private fun ColumnScope.CheckRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = AppSizes.touchTarget)
            .clip(AppShapes.field)
            .toggleable(checked, role = Role.Checkbox, onValueChange = { onToggle() }),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        Checkbox(
            checked,
            onCheckedChange = null,
            colors =
                CheckboxDefaults.colors(
                    checkedColor = AppTheme.colors.primary,
                    uncheckedColor = AppTheme.colors.inputBorder,
                ),
        )
        Text(label, style = AppTheme.typography.body, color = AppTheme.colors.textPrimary)
    }
}
