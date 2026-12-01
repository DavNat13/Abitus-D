package com.abitusd.app.feature.cardio.ui.live

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.abitusd.app.core.designsystem.theme.AppSpacing

/** Two stat tiles side by side. */
@Composable
internal fun Tiles(
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        first(Modifier.weight(1f))
        second(Modifier.weight(1f))
    }
}
