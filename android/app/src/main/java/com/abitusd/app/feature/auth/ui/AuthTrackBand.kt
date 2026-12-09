package com.abitusd.app.feature.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.designsystem.theme.LightAppColors

/** Full-bleed brand band for access screens: track lanes, a back button and the screen title. */
@Composable
fun AuthTrackBand(title: String, onBack: () -> Unit) {
    val brand = LightAppColors
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 168.dp)
            .background(Brush.verticalGradient(listOf(brand.navy, brand.primary))),
    ) {
        TrackLanes(Modifier.matchParentSize())
        IconButton(onClick = onBack, modifier = Modifier.padding(4.dp).align(Alignment.TopStart)) {
            Icon(
                painter = painterResource(AppIcons.Back),
                contentDescription = stringResource(R.string.common_back),
                tint = brand.onHero,
            )
        }
        Text(
            title,
            style = AppTheme.typography.headline,
            color = brand.onHero,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = AppSpacing.screenMargin, bottom = 40.dp)
                .semantics { heading() },
        )
    }
}
