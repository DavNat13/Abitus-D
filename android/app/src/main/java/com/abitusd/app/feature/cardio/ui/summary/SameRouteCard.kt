package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.designsystem.chart.LineChart
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.cardio.domain.PastRoute
import com.abitusd.app.feature.cardio.domain.PolylineCodec
import com.abitusd.app.feature.cardio.domain.RouteHistory
import com.abitusd.app.feature.cardio.ui.CardioFormat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

/** Every GPS activity reduced to start, end and distance, for matching routes. */
@HiltViewModel
class PastRoutesViewModel
    @Inject
    constructor(
        database: AbitusDatabase,
    ) : ViewModel() {
        val routes =
            database
                .cardioDao()
                .history()
                .map { rows ->
                    rows.filter { it.track.polyline.isNotEmpty() }.map { r ->
                        val line = PolylineCodec.decode(r.track.polyline)
                        PastRoute(
                            r.sessionId,
                            r.startedAt,
                            r.track.distanceM,
                            r.track.movingDurationS,
                            line.firstOrNull(),
                            line.lastOrNull(),
                            r.track.bestEfforts,
                        )
                    }
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MS), emptyList())

        private companion object {
            const val STOP_MS = 5_000L
        }
    }

/** Same route (11g B3): earlier times on this route with a trend line, when there are at least two. */
@Composable
fun SameRouteCard(
    sessionId: String,
    viewModel: PastRoutesViewModel = hiltViewModel(),
) {
    val routes by viewModel.routes.collectAsStateWithLifecycle()
    val target = routes.firstOrNull { it.sessionId == sessionId } ?: return
    val same = RouteHistory.sameRoute(target, routes)
    if (same.size < 2) return
    SectionCard(stringResource(R.string.cardio_same_route), icon = AppIcons.History) {
        LineChart(
            same.map { it.startedAt to it.movingS.toDouble() },
            { CardioFormat.duration(Math.round(it)) },
            stringResource(R.string.cardio_same_route_chart),
            color = AppTheme.colors.cardio,
        )
        same.takeLast(SHOWN).reversed().forEach {
            val date = Instant.ofEpochMilli(it.startedAt).atZone(ZoneId.systemDefault()).toLocalDate()
            Line(dayLabel(date), CardioFormat.duration(it.movingS.toLong()))
        }
    }
}

private const val SHOWN = 5
