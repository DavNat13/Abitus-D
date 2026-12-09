package com.abitusd.app.feature.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.IconBadge
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.designsystem.theme.LightAppColors

private val SheetOverlap = 24.dp

/** Welcome: the brand band of the access screens, a sheet with three benefits, and the two actions at thumb reach. */
@Composable
fun WelcomeScreen(
    onCreateAccount: () -> Unit,
    onSignIn: () -> Unit,
) {
    val colors = AppTheme.colors
    val brand = LightAppColors
    Column(Modifier.fillMaxSize().background(colors.background).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars))
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 232.dp)
                .background(Brush.verticalGradient(listOf(brand.navy, brand.primary))),
        ) {
            TrackLanes(Modifier.matchParentSize())
            Text(
                stringResource(R.string.app_name),
                style = AppTheme.typography.titleMedium,
                color = brand.onHero,
                modifier = Modifier.align(Alignment.TopStart).padding(start = AppSpacing.screenMargin, top = 28.dp),
            )
            Text(
                stringResource(R.string.welcome_title),
                style = AppTheme.typography.headline,
                color = brand.onHero,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = AppSpacing.screenMargin, bottom = 40.dp)
                    .semantics { heading() },
            )
        }
        Column(
            Modifier
                .weight(1f)
                .widthIn(max = AppSizes.maxContentWidth)
                .fillMaxWidth()
                .offset(y = -SheetOverlap)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(colors.surface)
                .verticalScroll(rememberScrollState())
                .padding(start = AppSpacing.screenMargin, end = AppSpacing.screenMargin, top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
        ) {
            Text(stringResource(R.string.welcome_subtitle), style = AppTheme.typography.body, color = colors.textSecondary)
            Benefit(AppIcons.Train, R.string.welcome_record_title, R.string.welcome_record_description)
            Benefit(AppIcons.Calendar, R.string.welcome_plan_title, R.string.welcome_plan_description)
            Benefit(AppIcons.Progress, R.string.welcome_progress_title, R.string.welcome_progress_description)
            Spacer(Modifier.height(AppSpacing.sm))
            AppButton(stringResource(R.string.welcome_create_account), onCreateAccount, icon = AppIcons.Add)
            AppButton(
                stringResource(R.string.welcome_sign_in),
                onSignIn,
                style = AppButtonStyle.Secondary,
                icon = AppIcons.Profile,
            )
        }
    }
}

@Composable
private fun Benefit(icon: Int, titleRes: Int, descriptionRes: Int) {
    val colors = AppTheme.colors
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        IconBadge(icon, size = AppSizes.headerBadge)
        Column {
            Text(stringResource(titleRes), style = AppTheme.typography.titleMedium, color = colors.textPrimary)
            Text(stringResource(descriptionRes), style = AppTheme.typography.body, color = colors.textSecondary)
        }
    }
}
