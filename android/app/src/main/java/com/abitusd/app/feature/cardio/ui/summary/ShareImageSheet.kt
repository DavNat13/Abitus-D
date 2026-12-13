package com.abitusd.app.feature.cardio.ui.summary

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.component.SegmentedTabs
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val PREVIEW_SCALE = 1f
private const val SETTLE_MS = 400L
private val PREVIEW_HEIGHT = 360.dp

/** Sheet to pick the shape and template of the activity image, with a live preview, quick actions and the video. */
@Composable
fun ShareImageSheet(
    card: ShareCard,
    chooser: String,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val palette = AppTheme.colors
    val scope = rememberCoroutineScope()
    var format by rememberSaveable { mutableStateOf(ShareFormat.Portrait) }
    var template by rememberSaveable { mutableStateOf(ShareTemplate.Complete) }
    var exporting by remember { mutableStateOf(false) }
    // Thumbnails and video wait until the sheet is up; drawing everything at once delayed it for seconds.
    val settled by produceState(false) {
        delay(SETTLE_MS)
        value = true
    }
    val background = template.background
    val colors = background.colors(palette)
    val basemap by produceState<ShareBasemap?>(null, card, format, template) {
        val zone = ShareLayoutPlan.mapZone(template.layout, format, card.place.isNotBlank())
        value = background.map?.let { captureBasemap(context, card.route, format, it.url, PREVIEW_SCALE, zone) }
    }
    // The video always uses the light map, whatever template is picked above.
    val videoBackground = ShareBackground.MapLight
    val videoColors = videoBackground.colors(palette)
    val videoBasemap by produceState<ShareBasemap?>(null, card, format) {
        value = videoBackground.map?.let { captureBasemap(context, card.route, format, it.url, PREVIEW_SCALE) }
    }
    val preview by produceState<ImageBitmap?>(null, card, format, template, basemap, palette) {
        value =
            withContext(Dispatchers.Default) {
                ShareImage.render(card, format, colors, basemap, PREVIEW_SCALE, template.layout).asImageBitmap()
            }
    }
    AppBottomSheet(chooser, onDismiss) {
        // A transparent card is shown over a grey checkerboard, so its transparency and white text can be judged.
        val backdrop = if (background == ShareBackground.Clear) palette.textPrimary else Color.Transparent
        Box(
            Modifier
                .fillMaxWidth()
                .height(PREVIEW_HEIGHT)
                .transparencyBackdrop(background == ShareBackground.Clear)
                .padding(AppSpacing.xs),
            contentAlignment = Alignment.Center,
        ) {
            preview?.let {
                Image(
                    bitmap = it,
                    contentDescription = stringResource(R.string.share_preview),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(PREVIEW_HEIGHT),
                )
            }
        }
        SectionTitle(stringResource(R.string.share_sheet_format))
        SegmentedTabs(
            labels = ShareFormat.entries.map { stringResource(it.label) },
            selected = ShareFormat.entries.indexOf(format),
            onSelect = { format = ShareFormat.entries[it] },
        )
        SectionTitle(stringResource(R.string.share_sheet_actions))
        ShareQuickActions(enabled = !exporting) { action, target ->
            exporting = true
            scope.launch {
                try {
                    ShareActions
                        .perform(context, action, card, format, background, template.layout, colors, chooser, target)
                        ?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                } catch (e: Exception) {
                    Toast.makeText(context, R.string.share_save_failed, Toast.LENGTH_SHORT).show()
                } finally {
                    exporting = false
                }
            }
        }
        SectionTitle(stringResource(R.string.share_sheet_template))
        if (settled) ShareTemplateGrid(card, format, template, palette) { template = it }
        if (settled) ShareVideoSection(card, format, videoBackground, videoColors, videoBasemap, backdrop)
    }
}
