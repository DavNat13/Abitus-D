package com.abitusd.app.feature.cardio.ui.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.cardio.data.CardioSettings
import com.abitusd.app.feature.cardio.domain.HeartZones

private val HR_RANGE = 30..250

/**
 * Maximum and resting heart rate (11f): measured values typed by the athlete, or the maximum
 * estimated with Tanaka (2001) and its margin when none is typed. They set the zones.
 */
@Composable
fun HeartSettings(
    settings: CardioSettings,
    onChange: (CardioSettings) -> Unit,
    viewModel: HealthViewModel = hiltViewModel(),
) {
    var estimated by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(settings.hrMax) { if (settings.hrMax == null) estimated = viewModel.maxHr() }
    SectionCard(stringResource(R.string.health_heart_settings), icon = AppIcons.Progression) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            NumberField(settings.hrMax, stringResource(R.string.health_max_measured), {
                onChange(settings.copy(hrMax = it.toIntOrNull()?.takeIf { v -> v in HR_RANGE }))
            }, Modifier.weight(1f))
            NumberField(settings.hrRest, stringResource(R.string.health_rest_measured), {
                onChange(settings.copy(hrRest = it.toIntOrNull()?.takeIf { v -> v in HR_RANGE }))
            }, Modifier.weight(1f))
        }
        if (settings.hrMax == null) {
            InfoPill(
                estimated?.let { stringResource(R.string.health_max_estimated, it, HeartZones.ESTIMATE_MARGIN) }
                    ?: stringResource(R.string.health_max_unknown),
            )
        }
    }
}
