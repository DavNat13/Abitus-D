package com.abitusd.app.feature.progress.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.core.designsystem.component.AccessTile
import com.abitusd.app.core.designsystem.component.TileGrid
import com.abitusd.app.core.designsystem.motion.staggeredEnter
import com.abitusd.app.feature.progress.data.ExerciseAnalysis
import com.abitusd.app.feature.progress.ui.ProgressState

/** "Todo el progreso": one card per screen, with its icon, its name and a live figure. */
@Composable
internal fun ProgressAccess(
    s: ProgressState,
    isStagnant: (ExerciseAnalysis) -> Boolean,
    onOpen: (ProgressTarget) -> Unit,
) {
    val metas = progressMetas(s, isStagnant)
    val sections = ProgressSection.entries
    TileGrid(sections) { section, modifier ->
        AccessTile(
            section.icon,
            stringResource(section.title),
            metas[section].orEmpty(),
            { onOpen(ProgressTarget(section)) },
            modifier.staggeredEnter(section.ordinal),
        )
    }
}
