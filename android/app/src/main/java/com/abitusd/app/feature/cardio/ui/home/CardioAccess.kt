package com.abitusd.app.feature.cardio.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AccessTile
import com.abitusd.app.core.designsystem.component.TileGrid
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.i18n.dayLabel
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.FieldTest
import com.abitusd.app.feature.cardio.domain.WorkoutTemplates
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.health.HealthViewModel
import com.abitusd.app.feature.cardio.ui.hub.CardioHubState
import java.time.Instant
import java.time.ZoneId

private data class Access(
    @param:DrawableRes val icon: Int,
    val title: String,
    val meta: String,
    val onClick: () -> Unit,
)

/** The access cards of the front page (19e): each opens its screen and shows one live figure. */
@Composable
internal fun CardioAccess(
    s: CardioHubState,
    actions: CardioActions,
    health: HealthViewModel = hiltViewModel(),
) {
    val hc by health.ui.collectAsStateWithLifecycle()
    // Back from the Salud screen or from Health Connect: read the connection again.
    LifecycleResumeEffect(Unit) {
        health.refresh()
        onPauseOrDispose {}
    }
    val go = actions.onScreen
    val pool =
        s.pool?.let { stringResource(R.string.ongoing_pool, it.laps.size) } ?: stringResource(R.string.swim_pool_hint)
    val five = TileFacts.fiveKSeconds(s.records)
    val performance =
        when {
            five != null -> stringResource(R.string.cardio_tile_prediction, CardioFormat.duration(Math.round(five)))
            s.records.isNotEmpty() -> stringResource(R.string.cardio_tile_records, s.records.size)
            else -> stringResource(R.string.cardio_tile_no_data)
        }
    val history =
        s.history.firstOrNull()?.let {
            val date = Instant.ofEpochMilli(it.startedAt).atZone(ZoneId.systemDefault()).toLocalDate()
            stringResource(R.string.cardio_tile_history_meta, s.history.size, dayLabel(date))
        } ?: stringResource(R.string.cardio_history_empty)
    val gear =
        stringResource(
            R.string.cardio_tile_gear_meta,
            stringResource(CardioLabels.unit(s.settings.unit)),
            stringResource(if (s.settings.autoPause) R.string.cardio_on else R.string.cardio_off),
        )
    val items =
        listOf(
            Access(CardioIcons.of("pool"), stringResource(R.string.cardio_tile_pool), pool, actions.onPool),
            Access(
                AppIcons.Edit,
                stringResource(R.string.cardio_manual),
                stringResource(R.string.cardio_tile_manual_meta, CardioActivity.entries.size),
            ) { go(CardioScreen.MANUAL) },
            Access(
                AppIcons.Timer,
                stringResource(R.string.cardio_tile_training),
                stringResource(
                    R.string.cardio_tile_training_meta,
                    WorkoutTemplates.presets.size,
                    PLANS,
                    FieldTest.entries.size,
                ),
            ) { go(CardioScreen.TRAINING) },
            Access(AppIcons.Progression, stringResource(R.string.cardio_tile_performance), performance) {
                go(CardioScreen.PERFORMANCE)
            },
            Access(
                AppIcons.Safety,
                stringResource(R.string.cardio_tile_health),
                stringResource(TileFacts.healthState(hc.status, hc.connected)),
            ) { go(CardioScreen.HEALTH) },
            Access(AppIcons.History, stringResource(R.string.cardio_tile_history), history) {
                go(CardioScreen.HISTORY)
            },
            Access(CardioIcons.Settings, stringResource(R.string.cardio_tile_gear), gear) { go(CardioScreen.GEAR) },
        )
    val c = AppTheme.colors
    TileGrid(items) { a, modifier ->
        AccessTile(a.icon, a.title, a.meta, a.onClick, modifier, container = c.cardioContainer, tint = c.cardio)
    }
}

/** The 5 and 10 km plans of the workouts screen. */
private const val PLANS = 2
