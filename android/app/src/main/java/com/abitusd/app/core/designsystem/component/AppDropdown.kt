package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * Single choice in a compact field-like dropdown (05d). [noneLabel] adds an "any" entry that
 * selects null. Long lists open a bottom sheet instead of a menu that covers the screen (19c).
 */
@Composable
fun <T> AppDropdown(
    label: String,
    options: List<ChoiceOption<T>>,
    selected: T?,
    onSelect: (T?) -> Unit,
    modifier: Modifier = Modifier,
    noneLabel: String? = null,
) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.value == selected }?.label ?: noneLabel.orEmpty()
    val entries =
        listOfNotNull(noneLabel?.let { ChoiceOption<T?>(null, it) }) +
            options.map { ChoiceOption<T?>(it.value, it.label) }
    val pick = { value: T? ->
        onSelect(value)
        open = false
    }
    Box(modifier.fillMaxWidth()) {
        SelectField(label, current, Modifier) { open = true }
        if (entries.size <= SHEET_THRESHOLD) {
            DropdownMenu(open, { open = false }, containerColor = AppTheme.colors.surface, shape = AppShapes.field) {
                entries.forEach { MenuEntry(it.label, it.value == selected) { pick(it.value) } }
            }
        }
    }
    if (open && entries.size > SHEET_THRESHOLD) {
        AppBottomSheet(label, { open = false }) {
            entries.forEach { SheetEntry(it.label, it.value == selected) { pick(it.value) } }
        }
    }
}

@Composable
private fun MenuEntry(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = {
            Text(
                text,
                style = if (selected) AppTheme.typography.label else AppTheme.typography.body,
                color = if (selected) AppTheme.colors.primary else AppTheme.colors.textPrimary,
            )
        },
        onClick = onClick,
    )
}

/** One option of the sheet: whole-row target, check mark on the current one. */
@Composable
private fun SheetEntry(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = AppSizes.touchTarget)
            .clip(AppShapes.field)
            .selectable(selected, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            style = if (selected) AppTheme.typography.label else AppTheme.typography.body,
            color = if (selected) colors.primary else colors.textPrimary,
            modifier = Modifier.weight(1f),
        )
        if (selected) Icon(painterResource(AppIcons.Check), null, tint = colors.primary)
    }
}

/** Above this many entries a single choice opens a bottom sheet instead of a menu. */
private const val SHEET_THRESHOLD = 6
