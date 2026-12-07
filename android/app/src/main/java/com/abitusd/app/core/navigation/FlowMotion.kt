package com.abitusd.app.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import com.abitusd.app.core.designsystem.motion.AppMotion

/** Fraction of the screen width that a screen travels while it enters or leaves. */
private const val SLIDE_SHARE = 0.12f

/**
 * Transition between screens (05c-UI-COMPONENTES-Y-MOVIMIENTO.md): a short slide with a fade.
 * Forward moves come from the right; going back reverses the direction. With reduced motion
 * the screens change at once.
 */
internal fun AnimatedContentTransitionScope<*>.flowMotion(
    reduce: Boolean,
    forward: Boolean,
): ContentTransform {
    if (reduce) return EnterTransition.None togetherWith ExitTransition.None
    val direction = if (forward) 1 else -1
    val move = tween<IntOffset>(AppMotion.SCREEN_MS, easing = AppMotion.Standard)
    val fade = tween<Float>(AppMotion.ELEMENT_MS)
    val enter = slideInHorizontally(move) { (it * SLIDE_SHARE * direction).toInt() } + fadeIn(fade)
    val exit = slideOutHorizontally(move) { (-it * SLIDE_SHARE * direction).toInt() } + fadeOut(fade)
    return enter togetherWith exit
}
