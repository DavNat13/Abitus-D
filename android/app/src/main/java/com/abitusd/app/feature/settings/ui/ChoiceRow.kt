package com.abitusd.app.feature.settings.ui

import androidx.annotation.DrawableRes
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme

/** One option of a settings choice; [hint] adds a short line under the label. */
data class SettingOption<T>(
    val value: T,
    val label: String,
    val hint: String? = null,
)

/**
 * Settings row that shows the current value and opens a bottom sheet with the options; the
 * chosen one carries a check (approved style: icon cards, sheets, no loose chips).
 */
@Composable
fun <T> ChoiceRow(
    title: String,
    @DrawableRes icon: Int,
    options: List<SettingOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    GroupRow(
        title,
        supporting = options.firstOrNull { it.value == selected }?.label,
        icon = icon,
        onClick = { open = true },
    )
    if (open) {
        AppBottomSheet(title, onDismiss = { open = false }) {
            GroupList {
                options.forEachIndexed { index, option ->
                    if (index > 0) GroupDivider()
                    GroupRow(
                        option.label,
                        supporting = option.hint,
                        onClick = {
                            open = false
                            if (option.value != selected) onSelect(option.value)
                        },
                        trailing =
                            if (option.value == selected) {
                                { Icon(painterResource(AppIcons.Check), null, tint = AppTheme.colors.primary) }
                            } else {
                                {} // No chevron: choosing does not open another screen.
                            },
                    )
                }
            }
        }
    }
}

/** Same row for several choices at once; the sheet lists them with checkboxes. */
@Composable
fun <T> MultiChoiceRow(
    title: String,
    @DrawableRes icon: Int,
    summary: String,
    hint: String,
    options: List<SettingOption<T>>,
    selected: Set<T>,
    onToggle: (T) -> Unit,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    GroupRow(title, supporting = summary, icon = icon, onClick = { open = true })
    if (open) {
        AppBottomSheet(title, onDismiss = { open = false }) {
            Text(hint, color = AppTheme.colors.textSecondary)
            GroupList {
                options.forEachIndexed { index, option ->
                    if (index > 0) GroupDivider()
                    GroupRow(option.label, onClick = { onToggle(option.value) }) {
                        Checkbox(option.value in selected, { onToggle(option.value) })
                    }
                }
            }
        }
    }
}
