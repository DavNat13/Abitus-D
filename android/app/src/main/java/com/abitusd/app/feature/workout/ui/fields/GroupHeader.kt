package com.abitusd.app.feature.workout.ui.fields

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.GroupKind
import com.abitusd.app.core.designsystem.icon.RoutineIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** The title of a group above its exercises: kind, letter and what it asks for. */
@Composable
fun GroupHeader(
    kind: String,
    code: String,
    rounds: Int?,
    timeCapS: Int?,
    restS: Int?,
    onClick: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    val colors = AppTheme.colors
    val title = if (kind == GroupKind.AMRAP) R.string.group_amrap else R.string.group_superset
    val details =
        listOfNotNull(
            rounds?.takeIf { kind != GroupKind.AMRAP }?.let { stringResource(R.string.group_summary_rounds, it) },
            timeCapS?.takeIf { kind == GroupKind.AMRAP }?.let {
                stringResource(R.string.group_summary_cap, "%d:%02d".format(it / MINUTE, it % MINUTE))
            },
            restS?.takeIf { kind != GroupKind.AMRAP }?.let { stringResource(R.string.group_summary_rest, it) },
        ).joinToString(", ")
    Column(
        Modifier
            .fillMaxWidth()
            .clip(AppShapes.card)
            .background(colors.primaryContainer)
            .then(onClick?.let { Modifier.clickable(role = Role.Button, onClick = it) } ?: Modifier)
            .padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Icon(painterResource(RoutineIcons.Group), null, tint = colors.onPrimaryContainer)
            Column(Modifier.weight(1f)) {
                Text(stringResource(title, code), style = AppTheme.typography.titleMedium, color = colors.onPrimaryContainer)
                if (details.isNotEmpty()) {
                    Text(details, style = AppTheme.typography.caption, color = colors.onPrimaryContainer)
                }
            }
        }
        actions()
    }
}

private const val MINUTE = 60
