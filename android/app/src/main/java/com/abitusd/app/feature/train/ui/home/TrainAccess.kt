package com.abitusd.app.feature.train.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AccessTile
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InfoSheet
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.component.TileGrid
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.PlanIcons
import com.abitusd.app.core.designsystem.motion.staggeredEnter
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.data.ui.ImportInfo
import com.abitusd.app.feature.data.ui.rememberRoutineImport
import com.abitusd.app.feature.train.domain.TemplateCatalog

private data class Access(
    @param:DrawableRes val icon: Int,
    val title: String,
    val meta: String,
    val onClick: () -> Unit,
)

/**
 * "Todo el entrenamiento": one card per screen with a live figure. Import opens the file picker
 * right away and tells how it went under the cards.
 */
@Composable
internal fun TrainAccess(
    s: TrainHomeState,
    onSection: (TrainSection) -> Unit,
    onHistory: () -> Unit,
) {
    val importer = rememberRoutineImport()
    var format by rememberSaveable { mutableStateOf(false) }
    val routines =
        if (s.routines == 0) {
            stringResource(R.string.train_tile_routines_empty)
        } else {
            pluralStringResource(R.plurals.train_tile_routines_meta, s.routines, s.routines)
        }
    val week = s.programWeek
    val programs =
        when {
            s.activeProgram != null && week != null -> {
                stringResource(R.string.train_tile_program_active, s.activeProgram, week.week, week.total)
            }

            s.programs > 0 -> {
                pluralStringResource(R.plurals.train_tile_programs_meta, s.programs, s.programs)
            }

            else -> {
                stringResource(R.string.train_tile_programs_empty)
            }
        }
    val calendar =
        s.next?.let { stringResource(R.string.train_tile_calendar_next, dayLabel(it)) }
            ?: stringResource(R.string.train_tile_calendar_empty)
    val history =
        s.lastSession?.let { stringResource(R.string.train_tile_history_last, dayLabel(it)) }
            ?: stringResource(R.string.train_tile_history_empty)
    val templates = TemplateCatalog.all.size
    val items =
        listOf(
            Access(AppIcons.Train, stringResource(R.string.train_tab_routines), routines) {
                onSection(TrainSection.ROUTINES)
            },
            Access(AppIcons.Week, stringResource(R.string.train_tab_programs), programs) {
                onSection(TrainSection.PROGRAMS)
            },
            Access(AppIcons.Calendar, stringResource(R.string.train_tab_calendar), calendar) {
                onSection(TrainSection.CALENDAR)
            },
            Access(AppIcons.History, stringResource(R.string.workout_history), history, onHistory),
            Access(
                PlanIcons.Templates,
                stringResource(R.string.train_tile_templates),
                pluralStringResource(R.plurals.train_tile_templates_meta, templates, templates),
            ) { onSection(TrainSection.TEMPLATES) },
            Access(
                PlanIcons.Import,
                stringResource(R.string.train_tile_import),
                stringResource(R.string.train_tile_import_meta),
                importer.open,
            ),
        )
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        TileGrid(items) { a, modifier ->
            AccessTile(a.icon, a.title, a.meta, a.onClick, modifier.staggeredEnter(items.indexOf(a)))
        }
        importer.message?.let { StatusBanner(it, if (importer.ok) StatusKind.Success else StatusKind.Warning) }
        GroupList {
            GroupRow(
                stringResource(R.string.train_import_format),
                supporting = stringResource(R.string.train_import_format_hint),
                icon = AppIcons.Info,
                onClick = { format = true },
            )
        }
    }
    if (format) InfoSheet(ImportInfo.importRoutine) { format = false }
}
