package com.abitusd.app.core.designsystem.motion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue

/**
 * Eases a 0-1 value (progress bars, goals) toward [target] instead of jumping to it. With reduced
 * motion the value applies at once.
 */
@Composable
fun rememberAnimatedFraction(target: Float): Float {
    val reduce = rememberReduceMotion()
    val value: Float by animateFloatAsState(
        targetValue = target.coerceIn(0f, 1f),
        animationSpec = tween(if (reduce) 0 else AppMotion.SCREEN_MS, easing = AppMotion.Standard),
        label = "fraction",
    )
    return value
}
