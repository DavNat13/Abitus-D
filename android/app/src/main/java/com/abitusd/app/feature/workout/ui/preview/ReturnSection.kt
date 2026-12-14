package com.abitusd.app.feature.workout.ui.preview

import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.ListItemCard
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme

/** After a pause: why lighter loads are proposed and, when the routine has loads, a switch. */
@Composable
internal fun ReturnSection(
    offer: PreviewReturn,
    onChange: (Boolean) -> Unit,
) {
    if (offer.percent == 0) return
    SectionCard(stringResource(R.string.return_title), icon = AppIcons.Rest) {
        Text(
            stringResource(R.string.return_reason, offer.days.toInt()),
            style = AppTheme.typography.body,
            color = AppTheme.colors.textPrimary,
        )
        if (offer.hasLoads) {
            val label = stringResource(R.string.return_switch, offer.percent)
            ListItemCard(label, { onChange(!offer.on) }, icon = AppIcons.Rest) {
                Switch(offer.on, onChange, Modifier.semantics { contentDescription = label })
            }
        } else {
            Text(
                stringResource(R.string.return_advice, offer.percent),
                style = AppTheme.typography.caption,
                color = AppTheme.colors.textSecondary,
            )
        }
    }
}
