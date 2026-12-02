package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.theme.AppSpacing

/** Section closed by default with Ver más / Ver menos, so the cardio hub stays short (11g C). */
@Composable
fun Collapsible(
    title: String,
    content: @Composable () -> Unit,
) {
    var open by rememberSaveable(title) { mutableStateOf(false) }
    SectionTitle(
        title,
        actionLabel = stringResource(if (open) R.string.cardio_show_less else R.string.cardio_show_more),
        onAction = { open = !open },
    )
    AnimatedVisibility(open) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) { content() }
    }
}
