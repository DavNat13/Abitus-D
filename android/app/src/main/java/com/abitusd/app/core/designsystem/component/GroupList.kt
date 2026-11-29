package com.abitusd.app.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** One card holding several rows (the GroupCard of 05d). Put [GroupRow] and [GroupDivider] inside. */
@Composable
fun GroupList(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    AppCard(modifier) { Column(Modifier.padding(vertical = AppSpacing.xxs), content = content) }
}

/** 1 dp outline between the rows of a [GroupList], aligned with the row text. */
@Composable
fun GroupDivider() {
    HorizontalDivider(Modifier.padding(horizontal = AppSpacing.md), color = AppTheme.colors.outline)
}

/**
 * Row of a [GroupList]: optional icon badge, title, supporting text and a trailing element.
 * With [onClick] it is a button of at least 48 dp and shows a chevron unless [trailing] replaces it.
 */
@Composable
fun GroupRow(
    title: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    @DrawableRes icon: Int? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val base = if (onClick != null) modifier.clickable(role = Role.Button, onClick = onClick) else modifier
    Row(
        base
            .fillMaxWidth()
            .heightIn(
                min = AppSizes.touchTarget,
            ).padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon?.let { IconBadge(it, size = AppSizes.headerBadge) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(AppSpacing.xxxs)) {
            Text(title, style = AppTheme.typography.body, color = colors.textPrimary)
            supporting?.let { Text(it, style = AppTheme.typography.caption, color = colors.textSecondary) }
        }
        when {
            trailing != null -> trailing()
            onClick != null -> Icon(painterResource(AppIcons.ChevronRight), null, tint = colors.textSecondary)
        }
    }
}
