package com.abitusd.app.feature.cardio.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.QuickTile
import com.abitusd.app.core.designsystem.component.TileGrid
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.ui.CardioLabels

/** GPS activities of the quick start; the run comes first and wide, one tap from the tab. */
internal val QUICK_GPS =
    listOf(CardioActivity.WALK, CardioActivity.HIKE, CardioActivity.RIDE, CardioActivity.SWIM)

/** Inicio rápido (19e): the run as the main tile, then walk, hike, ride and open water. */
@Composable
internal fun QuickStart(onStart: (CardioActivity) -> Unit) {
    val c = AppTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        QuickTile(
            CardioIcons.of(CardioActivity.RUN.key),
            stringResource(CardioLabels.name(CardioActivity.RUN)),
            { onStart(CardioActivity.RUN) },
            hint = stringResource(R.string.cardio_quick_start_hint),
            container = c.cardioContainer,
            onContainer = c.onCardioContainer,
            tint = c.cardio,
        )
        TileGrid(QUICK_GPS) { activity, modifier ->
            QuickTile(
                CardioIcons.of(activity.key),
                stringResource(CardioLabels.name(activity)),
                { onStart(activity) },
                modifier,
                container = c.cardioContainer,
                onContainer = c.onCardioContainer,
                tint = c.cardio,
            )
        }
    }
}
