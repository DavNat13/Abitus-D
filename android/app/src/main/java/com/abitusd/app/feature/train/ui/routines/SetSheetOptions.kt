package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.abitusd.app.R
import com.abitusd.app.core.database.session.SetType
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.ui.active.typeLabel
import com.abitusd.app.feature.workout.ui.fields.MeasureChoice
import com.abitusd.app.feature.workout.ui.fields.measureLabel

/** The set types as tiles with an icon each. */
@Composable
internal fun SetTypeCard(
    selected: String,
    onSelect: (String) -> Unit,
) {
    val colors = AppTheme.colors
    SectionCard(stringResource(R.string.set_sheet_type), icon = AppIcons.Lap) {
        Grid(SetType.ALL) { type, cell ->
            val on = type == selected
            val tint = if (on) colors.onPrimary else colors.textPrimary
            Column(
                cell
                    .clip(AppShapes.card)
                    .background(if (on) colors.primary else colors.surfaceSoft)
                    .selectable(on, role = Role.RadioButton) { onSelect(type) }
                    .padding(vertical = AppSpacing.sm, horizontal = AppSpacing.xxs),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
            ) {
                Icon(painterResource(typeIcon(type)), contentDescription = null, tint = tint)
                Text(
                    stringResource(typeLabel(type)),
                    style = AppTheme.typography.caption.copy(textAlign = TextAlign.Center),
                    color = tint,
                )
            }
        }
    }
}

/** Every measure in view; turning one on adds its field above. */
@Composable
internal fun MeasuresCard(
    choice: MeasureChoice,
    onChange: (MeasureChoice) -> Unit,
) {
    val colors = AppTheme.colors
    SectionCard(stringResource(R.string.measures_title), icon = AppIcons.Add) {
        Text(
            stringResource(R.string.set_sheet_whole_exercise),
            style = AppTheme.typography.caption,
            color = colors.textSecondary,
        )
        Grid(Measure.entries) { measure, cell ->
            val on = measure in choice.measures
            Box(
                cell
                    .heightIn(min = AppSizes.touchTarget)
                    .clip(AppShapes.field)
                    .background(if (on) colors.primaryContainer else colors.surface)
                    .border(AppSizes.borderThin, if (on) colors.primary else colors.outline, AppShapes.field)
                    .toggleable(on, role = Role.Checkbox) {
                        val next = if (on) choice.measures - measure else choice.measures + measure
                        // An empty choice would fall back to the proposal of the exercise type.
                        if (next.isNotEmpty()) onChange(choice.copy(measures = next))
                    }.padding(AppSpacing.xxs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(measureLabel(measure)),
                    style = AppTheme.typography.caption.copy(textAlign = TextAlign.Center),
                    color = if (on) colors.onPrimaryContainer else colors.textSecondary,
                )
            }
        }
    }
}

/** Cells of equal width and height; two per row with very large text. */
@Composable
private fun <T> Grid(
    items: List<T>,
    cell: @Composable (T, Modifier) -> Unit,
) {
    val columns = if (LocalDensity.current.fontScale >= LARGE_TEXT) 2 else COLUMNS
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
        items.chunked(columns).forEach { row ->
            Row(
                Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
            ) {
                row.forEach { cell(it, Modifier.weight(1f).fillMaxHeight()) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private fun typeIcon(type: String) =
    when (type) {
        SetType.WARMUP -> R.drawable.ic_whatshot
        SetType.DROP -> AppIcons.MoveDown
        SetType.AMRAP -> R.drawable.ic_repeat
        SetType.FAILURE -> AppIcons.Lap
        SetType.REST_PAUSE -> AppIcons.Pause
        SetType.CLUSTER -> R.drawable.ic_link
        SetType.NEGATIVE -> R.drawable.ic_trending_down
        SetType.ISOMETRIC -> R.drawable.ic_hourglass_bottom
        else -> AppIcons.Check
    }

private const val COLUMNS = 3
private const val LARGE_TEXT = 1.5f
