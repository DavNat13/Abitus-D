package com.abitusd.app.feature.cardio.ui.plan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.domain.RunRecord
import com.abitusd.app.feature.cardio.domain.WorkoutTracker
import com.abitusd.app.feature.cardio.ui.home.CardioActions
import com.abitusd.app.feature.cardio.ui.home.StartNotices
import com.abitusd.app.feature.cardio.ui.home.rememberCardioStarter
import com.abitusd.app.feature.cardio.ui.hub.CardioHubViewModel

/** Plans from 1 km to the marathon: the running one, or the questions to build one. */
@Composable
internal fun PlanSection(
    records: List<RunRecord>,
    unit: DistanceUnit,
    actions: CardioActions,
    hub: CardioHubViewModel,
    viewModel: PlanViewModel = hiltViewModel(),
) {
    val s by viewModel.state.collectAsStateWithLifecycle()
    val failed by hub.startFailed.collectAsStateWithLifecycle()
    val starter = rememberCardioStarter(hub, actions)
    StartNotices(starter, failed, actions.onManual)
    val profile = s.profile
    when {
        s.loading -> {
            Unit
        }

        s.days.isNotEmpty() -> {
            ActivePlan(s.days, unit, viewModel::cancel) {
                starter.start(CardioActivity.RUN, "", WorkoutTracker.encode(it))
            }
        }

        profile == null || !PlanAnswers.complete(profile) -> {
            SectionCard(stringResource(R.string.plan_profile_title), icon = AppIcons.Profile) {
                PlanText(stringResource(R.string.plan_profile_body))
                AppButton(stringResource(R.string.plan_profile_action), actions.onAthlete)
            }
        }

        else -> {
            PlanForm(profile, records, unit, viewModel::accept)
        }
    }
}
