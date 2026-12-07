package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.component.SegmentedTabs
import com.abitusd.app.core.designsystem.icon.AppIcons
import kotlinx.coroutines.launch

/** Video part of the image sheet: live preview, speed choice and the export button. */
@Composable
fun ShareVideoSection(
    card: ShareCard,
    format: ShareFormat,
    background: ShareBackground,
    colors: ShareColors,
    basemap: ShareBasemap?,
    backdrop: Color,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var speed by rememberSaveable { mutableStateOf(ShareVideoSpeed.Normal) }
    var exporting by remember { mutableStateOf(false) }
    val videoChooser = stringResource(R.string.share_video_chooser)
    SectionTitle(stringResource(R.string.share_sheet_video))
    ShareVideoPreview(card, format, colors, basemap, backdrop)
    SectionTitle(stringResource(R.string.share_sheet_speed))
    SegmentedTabs(
        labels = ShareVideoSpeed.entries.map { stringResource(it.label) },
        selected = ShareVideoSpeed.entries.indexOf(speed),
        onSelect = { speed = ShareVideoSpeed.entries[it] },
    )
    AppButton(
        stringResource(R.string.share_video_button),
        {
            exporting = true
            scope.launch {
                ShareVideo.render(context, card, format, background, colors, speed)?.let {
                    ShareVideo.share(context, it, videoChooser)
                }
                exporting = false
            }
        },
        style = AppButtonStyle.Secondary,
        enabled = !exporting,
        loading = exporting,
        icon = AppIcons.Start,
    )
}
