package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.ui.CardioLabels

/** List of activities to start or log. */
@Composable
internal fun ActivityList(
    items: List<CardioActivity>,
    onPick: (CardioActivity) -> Unit,
) {
    GroupList {
        items.forEachIndexed { i, a ->
            if (i > 0) GroupDivider()
            GroupRow(stringResource(CardioLabels.name(a)), icon = CardioIcons.of(a.key), onClick = { onPick(a) })
        }
    }
}

/** Entry to the pool swim screen (lengths counted by tapping, no GPS). */
@Composable
internal fun PoolRow(onPool: () -> Unit) {
    GroupList {
        GroupRow(
            stringResource(R.string.swim_pool),
            supporting = stringResource(R.string.swim_pool_hint),
            icon = CardioIcons.of("pool"),
            onClick = onPool,
        )
    }
}
