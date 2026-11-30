package com.abitusd.app.feature.progress.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.core.database.progress.RangeTotals
import com.abitusd.app.feature.progress.data.ProgressRepository
import com.abitusd.app.feature.progress.domain.BlockSpecRange
import com.abitusd.app.feature.progress.domain.Period
import com.abitusd.app.feature.progress.domain.PeriodUnit
import com.abitusd.app.feature.progress.domain.Periods
import com.abitusd.app.feature.train.data.BlockRepository
import com.abitusd.app.feature.train.data.ProgramRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/** What is compared: calendar weeks, calendar months or the blocks of the active program. */
enum class CompareKind { WEEK, MONTH, BLOCK }

data class CompareState(
    val kind: CompareKind = CompareKind.WEEK,
    val options: List<Period> = emptyList(),
    val left: Int = 1,
    val right: Int = 0,
    val leftTotals: RangeTotals? = null,
    val rightTotals: RangeTotals? = null,
)

/** Two periods side by side (02l, Comparar): every figure is shown for both. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CompareViewModel
    @Inject
    constructor(
        private val repository: ProgressRepository,
        programs: ProgramRepository,
        blocks: BlockRepository,
    ) : ViewModel() {
        private val selection = MutableStateFlow(Triple(CompareKind.WEEK, 1, 0))
        private val zone = ZoneId.systemDefault()

        private val blockPeriods =
            programs
                .programs()
                .map { list ->
                    list.firstOrNull { it.isActive && it.startDate != null }
                }.flatMapLatest { p ->
                    if (p == null) {
                        flowOf(emptyList())
                    } else {
                        blocks.blocks(p.id).map { rows ->
                            val specs = rows.map(BlockRepository::spec).sortedBy { it.position }
                            Periods.blocks(LocalDate.parse(p.startDate), specs.map { BlockSpecRange(it.weeks) })
                        }
                    }
                }

        val state: StateFlow<CompareState> =
            combine(selection, blockPeriods, ::Pair)
                .flatMapLatest { (sel, blockList) ->
                    val (kind, l, r) = sel
                    val options =
                        when (kind) {
                            CompareKind.BLOCK -> {
                                blockList
                            }

                            CompareKind.WEEK -> {
                                (0 until RECENT).map {
                                    Periods.of(
                                        PeriodUnit.WEEK,
                                        LocalDate.now(),
                                        it,
                                    )
                                }
                            }

                            CompareKind.MONTH -> {
                                (0 until RECENT).map {
                                    Periods.of(
                                        PeriodUnit.MONTH,
                                        LocalDate.now(),
                                        it,
                                    )
                                }
                            }
                        }
                    val a = options.getOrNull(l)
                    val b = options.getOrNull(r)
                    if (a == null || b == null) {
                        flowOf(CompareState(kind, options, l, r))
                    } else {
                        combine(totals(a), totals(b)) { x, y -> CompareState(kind, options, l, r, x, y) }
                    }
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), CompareState())

        private fun totals(p: Period) =
            repository.totals(
                p.start
                    .atStartOfDay(zone)
                    .toInstant()
                    .toEpochMilli(),
                p.end
                    .atStartOfDay(zone)
                    .toInstant()
                    .toEpochMilli(),
            )

        fun setKind(kind: CompareKind) {
            // Blocks read in program order, so compare the first two; periods compare last with current.
            selection.value = if (kind == CompareKind.BLOCK) Triple(kind, 0, 1) else Triple(kind, 1, 0)
        }

        fun setLeft(i: Int) {
            selection.value = selection.value.copy(second = i)
        }

        fun setRight(i: Int) {
            selection.value = selection.value.copy(third = i)
        }

        private companion object {
            const val RECENT = 12
            const val STOP_MS = 5_000L
        }
    }
