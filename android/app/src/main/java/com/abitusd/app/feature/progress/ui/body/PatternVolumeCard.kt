package com.abitusd.app.feature.progress.ui.body

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.progress.PatternVolume
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.feature.library.ui.LibraryLabels
import com.abitusd.app.feature.progress.domain.PeriodUnit
import com.abitusd.app.feature.progress.domain.Periods
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlin.math.roundToInt

/** Sets and volume per movement pattern, this week against the previous one (phase 6b). */
@HiltViewModel
class PatternVolumeViewModel
    @Inject
    constructor(
        database: AbitusDatabase,
    ) : ViewModel() {
        private val dao = database.progressDao()
        private val zone = ZoneId.systemDefault()

        private fun range(offset: Int) =
            Periods.of(PeriodUnit.WEEK, LocalDate.now(), offset).let {
                dao.patternVolume(
                    it.start
                        .atStartOfDay(zone)
                        .toInstant()
                        .toEpochMilli(),
                    it.end
                        .atStartOfDay(zone)
                        .toInstant()
                        .toEpochMilli(),
                )
            }

        val rows =
            combine(range(0), range(1)) { now, before ->
                val previous = before.associateBy { it.pattern }
                val patterns = (now.map { it.pattern } + before.map { it.pattern }).distinct()
                patterns.map { p -> (now.firstOrNull { it.pattern == p } ?: PatternVolume(p, 0, 0.0)) to previous[p] }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

        private companion object {
            const val STOP_MS = 5_000L
        }
    }

@Composable
internal fun PatternVolumeCard(vm: PatternVolumeViewModel = hiltViewModel()) {
    val rows by vm.rows.collectAsStateWithLifecycle()
    if (rows.isEmpty()) return
    SectionTitle(stringResource(R.string.pattern_volume_title))
    GroupList {
        rows.forEachIndexed { i, (now, before) ->
            if (i > 0) GroupDivider()
            GroupRow(
                stringResource(LibraryLabels.pattern(now.pattern)),
                supporting =
                    stringResource(
                        R.string.pattern_volume_value,
                        now.sets,
                        now.volumeKg.roundToInt(),
                        before?.sets ?: 0,
                        before?.volumeKg?.roundToInt() ?: 0,
                    ),
            )
        }
    }
}
