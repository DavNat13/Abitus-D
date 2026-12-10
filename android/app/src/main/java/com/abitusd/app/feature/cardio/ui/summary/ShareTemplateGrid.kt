package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.theme.AppColors
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val THUMB_SCALE = 0.4f
private val THUMB_RADIUS = 14.dp
private val BORDER = 2.dp

/** Two-column grid of ready-made cards, each with a live thumbnail of this activity. */
@Composable
fun ShareTemplateGrid(
    card: ShareCard,
    format: ShareFormat,
    selected: ShareTemplate,
    palette: AppColors,
    onSelect: (ShareTemplate) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        ShareTemplate.entries.filter { it.available(card) }.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
                pair.forEach { template ->
                    ShareTemplateCell(
                        template = template,
                        card = card,
                        format = format,
                        palette = palette,
                        selected = template == selected,
                        onClick = { onSelect(template) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ShareTemplateCell(
    template: ShareTemplate,
    card: ShareCard,
    format: ShareFormat,
    palette: AppColors,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val thumb by produceState<ImageBitmap?>(null, card, format, template, palette) {
        val colors = template.background.colors(palette)
        val zone = ShareLayoutPlan.mapZone(template.layout, format, card.place.isNotBlank())
        val basemap =
            template.background.map?.let {
                captureBasemap(context, card.route, format, it.url, THUMB_SCALE, zone)
            }
        value =
            withContext(Dispatchers.Default) {
                ShareImage.render(card, format, colors, basemap, THUMB_SCALE, template.layout).asImageBitmap()
            }
    }
    val label = stringResource(template.label)
    val description =
        if (template.layout == ShareLayout.Splits) "$label. ${stringResource(R.string.share_splits_scale)}" else label
    val shape = RoundedCornerShape(THUMB_RADIUS)
    val ring = if (selected) palette.primary else palette.outline
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(role = Role.RadioButton, onClick = onClick),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(format.width.toFloat() / format.height)
                .clip(shape)
                .transparencyBackdrop(template.background == ShareBackground.Clear)
                .border(BORDER, ring, shape),
            contentAlignment = Alignment.Center,
        ) {
            thumb?.let {
                Image(
                    bitmap = it,
                    contentDescription = description,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Text(
            label,
            style = AppTheme.typography.label,
            color = if (selected) palette.primary else palette.textSecondary,
            modifier = Modifier.padding(top = AppSpacing.xs),
        )
    }
}
