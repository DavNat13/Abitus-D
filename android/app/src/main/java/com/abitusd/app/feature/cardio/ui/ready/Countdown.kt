package com.abitusd.app.feature.cardio.ui.ready

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.motion.AppMotion
import com.abitusd.app.core.designsystem.motion.rememberReduceMotion
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import kotlinx.coroutines.delay

private const val SECOND_MS = 1000L
private const val FROM_SCALE = 1.4f
private const val DIGIT_SCALE = 3.5f

/** Full screen count down of [seconds] before recording; [onDone] fires once unless the runner cancels. */
@Composable
internal fun Countdown(
    seconds: Int,
    onDone: () -> Unit,
    onCancel: () -> Unit,
) {
    var left by remember { mutableIntStateOf(seconds) }
    val done by rememberUpdatedState(onDone)
    val reduce = rememberReduceMotion()
    val scale = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        while (left > 0) {
            delay(SECOND_MS)
            left--
        }
        done()
    }
    LaunchedEffect(left) {
        if (reduce) return@LaunchedEffect
        scale.snapTo(FROM_SCALE)
        scale.animateTo(1f, tween(AppMotion.ELEMENT_MS, easing = AppMotion.Standard))
    }
    val colors = AppTheme.colors
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            // Swallows touches so the screen behind cannot be used during the count.
            .clickable(remember { MutableInteractionSource() }, indication = null) {}
            .safeDrawingPadding()
            .padding(AppSpacing.screenMargin),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xl, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.ready_get_set), style = AppTheme.typography.titleLarge, color = colors.textSecondary)
        Text(
            left.coerceAtLeast(1).toString(),
            style = AppTheme.typography.displayNumeric,
            color = colors.cardio,
            modifier =
                Modifier
                    .semantics { liveRegion = LiveRegionMode.Assertive }
                    .padding(AppSpacing.xxl)
                    .graphicsLayer {
                        scaleX = scale.value * DIGIT_SCALE
                        scaleY = scale.value * DIGIT_SCALE
                    },
        )
        AppButton(stringResource(R.string.common_cancel), onCancel, style = AppButtonStyle.Text)
    }
}
