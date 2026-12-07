package com.abitusd.app.core.designsystem.motion

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith

/** Crossfade between the main tabs (05c): the new tab fades in while the old one fades out. */
fun tabMotion(reduce: Boolean): ContentTransform {
    if (reduce) return EnterTransition.None togetherWith ExitTransition.None
    return fadeIn(tween(AppMotion.ELEMENT_MS, easing = AppMotion.Standard)) togetherWith
        fadeOut(tween(AppMotion.MICRO_MS, easing = AppMotion.Standard))
}
