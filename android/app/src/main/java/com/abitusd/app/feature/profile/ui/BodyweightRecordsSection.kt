package com.abitusd.app.feature.profile.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.clock.ui.ClockLabels

/**
 * Bodyweight records grouped by discipline (18b item 7): best reps or best time of each
 * exercise without external load, such as push-ups, pull-ups or a plank.
 */
@Composable
internal fun BodyweightRecordsSection(groups: List<DisciplineRecords>) {
    if (groups.isEmpty()) return
    SectionTitle(stringResource(R.string.training_bodyweight))
    groups.forEach { group ->
        GroupList {
            GroupRow(group.discipline, icon = AppIcons.Muscles)
            group.records.forEach { r ->
                GroupDivider()
                val detail =
                    listOfNotNull(
                        r.maxReps?.let { stringResource(R.string.progress_record_reps, it) },
                        r.maxDurationS?.let {
                            stringResource(
                                R.string.progress_record_time,
                                ClockLabels.time(it * MS),
                            )
                        },
                    ).joinToString("\n")
                GroupRow(r.name, supporting = detail)
            }
        }
    }
}

private const val MS = 1_000L
