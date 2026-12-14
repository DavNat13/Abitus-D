package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.sizeIn
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abitusd.app.core.designsystem.motion.AppMotion
import com.abitusd.app.core.designsystem.motion.pressScale
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

private val ItemWidth = 92.dp
private val CircleSize = 64.dp
private val GlyphSize = 28.dp
private const val DISABLED_ALPHA = 0.4f

/** One action of the rail: an [icon] in a circle, or the [appIcon] of the app it sends to. */
class RailAction(
    val label: String,
    @DrawableRes val icon: Int = 0,
    val appIcon: ImageBitmap? = null,
    val busy: Boolean = false,
    val onClick: () -> Unit,
)

/** Carousel of round actions with their label below; it scrolls sideways and the next one peeks in. */
@Composable
fun ActionRail(
    actions: List<RailAction>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fill: Boolean = false,
) {
    val scroll = rememberScrollState()
    Row(
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        modifier = modifier.fillMaxWidth().then(if (fill) Modifier else Modifier.horizontalScroll(scroll)),
    ) {
        // With [fill] every action shares the width, so none hides past the edge.
        actions.forEach { RailItem(it, enabled, if (fill) Modifier.weight(1f) else Modifier.width(ItemWidth)) }
    }
}

@Composable
private fun RailItem(
    action: RailAction,
    enabled: Boolean,
    size: Modifier,
) {
    val colors = AppTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        modifier =
            size
                .alpha(if (enabled || action.busy) 1f else DISABLED_ALPHA)
                .pressScale(interaction, AppMotion.PRESS_SCALE_BUTTON)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = action.onClick,
                ),
    ) {
        val app = action.appIcon
        if (app != null && !action.busy) {
            Image(app, contentDescription = null, modifier = Modifier.size(CircleSize))
        } else {
            Box(
                Modifier.sizeIn(maxWidth = CircleSize).fillMaxWidth().aspectRatio(1f).clip(CircleShape).background(colors.surfaceSoft),
                contentAlignment = Alignment.Center,
            ) {
                if (action.busy) {
                    CircularProgressIndicator(Modifier.size(GlyphSize), color = colors.primary)
                } else {
                    Icon(
                        painterResource(action.icon),
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(GlyphSize),
                    )
                }
            }
        }
        Text(action.label, style = AppTheme.typography.label, color = colors.textPrimary, textAlign = TextAlign.Center)
    }
}
