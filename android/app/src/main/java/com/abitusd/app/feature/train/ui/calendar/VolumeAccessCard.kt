package com.abitusd.app.feature.train.ui.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppCard
import com.abitusd.app.core.designsystem.component.IconBadge
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** The way into the volume sheet: a card that stands out with the planned total. */
@Composable
internal fun VolumeCard(
    title: String,
    total: Int,
    onOpen: () -> Unit,
) {
    val colors = AppTheme.colors
    AppCard(Modifier.clickable(role = Role.Button, onClick = onOpen)) {
        Row(
            Modifier.fillMaxWidth().padding(AppSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(AppIcons.Muscles, size = AppSizes.headerBadge)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xxxs)) {
                Text(title, style = AppTheme.typography.body, color = colors.textPrimary)
                Text(
                    pluralStringResource(R.plurals.volume_sets, total, total.toString()),
                    style = AppTheme.typography.headline,
                    color = colors.primary,
                )
                Text(
                    stringResource(R.string.volume_open_map),
                    style = AppTheme.typography.caption,
                    color = colors.textSecondary,
                )
            }
            Icon(painterResource(AppIcons.ChevronRight), null, tint = colors.primary)
        }
    }
}
