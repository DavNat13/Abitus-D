package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.core.designsystem.theme.LightAppColors
import com.abitusd.app.feature.workout.domain.PlannedSet
import com.abitusd.app.feature.workout.domain.SetPlan

/** Gradient header: the exercise, which set is open and the others one tap away. */
@Composable
internal fun SetSheetHero(
    name: String,
    sets: List<PlannedSet>,
    index: Int,
    onSets: (List<PlannedSet>) -> Unit,
    onIndex: (Int?) -> Unit,
) {
    // Brand colors are fixed so the white text keeps its contrast in the dark theme too.
    val brand = LightAppColors
    Column(
        Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(brand.primary, brand.navy)))
            .padding(horizontal = AppSpacing.screenMargin, vertical = AppSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        Box(
            Modifier
                .align(Alignment.CenterHorizontally)
                .size(AppSizes.sheetHandleWidth, AppSizes.sheetHandle)
                .background(brand.onPrimary.copy(alpha = SOFT), AppShapes.pill),
        )
        Text(name, style = AppTheme.typography.label, color = brand.onPrimary.copy(alpha = MUTED))
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text(
                stringResource(R.string.plan_set, index + 1),
                style = AppTheme.typography.headline,
                color = brand.onPrimary,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(R.string.set_sheet_of, sets.size),
                style = AppTheme.typography.body,
                color = brand.onPrimary.copy(alpha = MUTED),
            )
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
        ) {
            sets.indices.forEach { i ->
                val on = i == index
                Box(
                    Modifier
                        .size(AppSizes.touchTarget)
                        .clip(CircleShape)
                        .background(if (on) brand.surface else brand.onPrimary.copy(alpha = FAINT))
                        .selectable(on, role = Role.Tab) { onIndex(i) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        (i + 1).toString(),
                        style = AppTheme.typography.titleMedium,
                        color = if (on) brand.primary else brand.onPrimary,
                    )
                }
            }
            if (sets.size < SetPlan.MAX_SETS) {
                val add = stringResource(R.string.plan_add_set)
                Box(
                    Modifier
                        .size(AppSizes.touchTarget)
                        .clip(CircleShape)
                        .border(1.5.dp, brand.onPrimary.copy(alpha = SOFT), CircleShape)
                        .clickable(role = Role.Button) {
                            onSets(sets + sets.last())
                            onIndex(sets.size)
                        }.semantics { contentDescription = add },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(AppIcons.Add), contentDescription = null, tint = brand.onPrimary)
                }
            }
        }
    }
}

private const val MUTED = 0.8f
private const val SOFT = 0.5f
private const val FAINT = 0.14f
