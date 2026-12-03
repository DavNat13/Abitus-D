package com.abitusd.app.feature.settings.ui

import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.core.designsystem.component.GroupRow

/** Row with a title, a hint and a switch; the whole row toggles. */
@Composable
fun SettingToggle(
    title: Int,
    hint: Int,
    value: Boolean,
    @androidx.annotation.DrawableRes icon: Int? = null,
    onChange: (Boolean) -> Unit,
) {
    val label = stringResource(title)
    GroupRow(label, supporting = stringResource(hint), icon = icon, onClick = { onChange(!value) }) {
        Switch(value, onChange, Modifier.semantics { contentDescription = label })
    }
}
