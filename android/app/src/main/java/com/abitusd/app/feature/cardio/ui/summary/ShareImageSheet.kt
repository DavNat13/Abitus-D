package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.component.SegmentedTabs
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val PREVIEW_SCALE = 1f
private const val EXPORT_SCALE = 2f
private val PREVIEW_HEIGHT = 360.dp

/** Sheet to pick the shape and template of the activity image, with a live preview and the video. */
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
    val background = template.background
    val colors = background.colors(palette)
    val basemap by produceState<ShareBasemap?>(null, card, format, background) {
        value = background.map?.let { captureBasemap(context, card.route, format, it.url, PREVIEW_SCALE) }
    }
    val preview by produceState<ImageBitmap?>(null, card, format, template, basemap, palette) {
        value =
            withContext(Dispatchers.Default) {
                ShareImage.render(card, format, colors, basemap, PREVIEW_SCALE, template.layout).asImageBitmap()
            }
    }
    AppBottomSheet(chooser, onDismiss) {
        // A transparent card is shown over a dark backdrop, so its white text can be judged.
        val backdrop = if (background == ShareBackground.Clear) palette.textPrimary else Color.Transparent
        Box(
            Modifier
                .fillMaxWidth()
                .height(PREVIEW_HEIGHT)
                .background(backdrop)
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
        SectionTitle(stringResource(R.string.share_sheet_template))
        ShareTemplateGrid(card, format, template, palette) { template = it }
        AppButton(
            chooser,
            {
                exporting = true
                scope.launch {
                    val export =
                        background.map?.let {
                            captureBasemap(context, card.route, format, it.url, EXPORT_SCALE)
                        }
                    val bitmap: Bitmap =
                        withContext(Dispatchers.Default) {
                            ShareImage.render(card, format, colors, export, EXPORT_SCALE, template.layout)
                        }
                    withContext(Dispatchers.IO) { ShareImage.share(context, bitmap, chooser) }
                    exporting = false
                }
            },
            enabled = !exporting,
            loading = exporting,
            icon = AppIcons.Share,
        )
        ShareVideoSection(card, format, background, colors, basemap, backdrop)
    }
}
