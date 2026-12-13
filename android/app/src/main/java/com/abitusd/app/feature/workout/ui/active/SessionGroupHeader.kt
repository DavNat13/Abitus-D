package com.abitusd.app.feature.workout.ui.active

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.planning.GroupKind
import com.abitusd.app.core.database.planning.SessionGroupEntity
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.ui.fields.GroupHeader

/** Group title in the session; an AMRAP starts its time cap and counts rounds here. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SessionGroupHeader(
    s: ActiveSessionState,
    code: String,
    onRound: (String) -> Unit,
    onStart: (SessionGroupEntity) -> Unit,
) {
    val group = s.groups.firstOrNull { it.code == code }
    val kind = group?.kind ?: GroupKind.SUPERSET
    GroupHeader(kind, code, group?.rounds, group?.timeCapS, group?.restS) {
        if (group != null && kind == GroupKind.AMRAP) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                if (group.timeCapS != null) {
                    TextButton(onClick = { onStart(group) }) {
                        Text(stringResource(R.string.group_start_amrap), style = AppTheme.typography.label)
                    }
                }
                TextButton(onClick = { onRound(group.id) }) {
                    Text(stringResource(R.string.group_add_round), style = AppTheme.typography.label)
                }
                Text(
                    stringResource(R.string.group_rounds_done, group.roundsDone),
                    style = AppTheme.typography.label,
                    color = AppTheme.colors.onPrimaryContainer,
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }
        }
    }
}
