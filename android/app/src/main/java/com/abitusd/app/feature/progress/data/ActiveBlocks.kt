package com.abitusd.app.feature.progress.data

import com.abitusd.app.feature.progress.domain.BlockSpecRange
import com.abitusd.app.feature.progress.domain.Period
import com.abitusd.app.feature.progress.domain.Periods
import com.abitusd.app.feature.train.data.BlockRepository
import com.abitusd.app.feature.train.data.ProgramRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Date ranges of the blocks of the active program, in program order; empty without one. */
@OptIn(ExperimentalCoroutinesApi::class)
fun activeBlockPeriods(
    programs: ProgramRepository,
    blocks: BlockRepository,
): Flow<List<Period>> =
    programs
        .programs()
        .map { list -> list.firstOrNull { it.isActive && it.startDate != null } }
        .flatMapLatest { p ->
            if (p == null) {
                flowOf(emptyList())
            } else {
                blocks.blocks(p.id).map { rows ->
                    val specs = rows.map(BlockRepository::spec).sortedBy { it.position }
                    Periods.blocks(LocalDate.parse(p.startDate), specs.map { BlockSpecRange(it.weeks) })
                }
            }
        }
