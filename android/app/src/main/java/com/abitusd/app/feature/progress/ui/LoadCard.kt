package com.abitusd.app.feature.progress.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.progress.domain.Adherence

/** Internal load and plan adherence in Resumen (phase 6b); both sides of each figure are shown. */
@Composable
internal fun LoadCard(viewModel: LoadViewModel = hiltViewModel()) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val week = s.week ?: return
    SectionTitle(stringResource(R.string.load_title))
    GroupList {
        GroupRow(
            stringResource(R.string.load_week),
            supporting = stringResource(R.string.load_week_value, week.load, s.previous?.load ?: 0),
            icon = AppIcons.Progress,
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.load_monotony),
            supporting =
                week.monotony?.let { stringResource(R.string.load_monotony_value, it, week.strain ?: 0) }
                    ?: stringResource(R.string.load_monotony_none),
            icon = AppIcons.Info,
        )
        if (week.unrated > 0) {
            GroupDivider()
            GroupRow(stringResource(R.string.load_unrated, week.unrated), icon = AppIcons.Info)
        }
    }
    SectionTitle(stringResource(R.string.adherence_title))
    GroupList {
        GroupRow(stringResource(R.string.adherence_week), supporting = adherence(s.planWeek), icon = AppIcons.Calendar)
        s.planBlock?.let {
            GroupDivider()
            GroupRow(
                stringResource(R.string.adherence_block, s.blockNumber),
                supporting = adherence(it),
                icon = AppIcons.Calendar,
            )
        }
    }
}

@Composable
private fun adherence(a: Adherence): String =
    a.percent?.let { stringResource(R.string.adherence_value, a.done, a.planned, it) }
        ?: stringResource(R.string.adherence_none)
