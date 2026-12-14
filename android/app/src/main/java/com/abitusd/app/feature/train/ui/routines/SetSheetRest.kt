package com.abitusd.app.feature.train.ui.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionCard
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.workout.ui.fields.ValueTile

/** The rest after the set: a big typed number and the usual times in one bar. */
@Composable
internal fun RestCard(
    index: Int,
    restS: Int?,
    onRest: (Int?) -> Unit,
) {
    val colors = AppTheme.colors
    var text by remember(index) { mutableStateOf(restS?.toString().orEmpty()) }
    SectionCard(stringResource(R.string.set_sheet_rest), icon = AppIcons.Timer) {
        ValueTile(
            value = text,
            onValueChange = { input ->
                text = input.filter(Char::isDigit).take(MAX_REST_DIGITS)
                onRest(text.toIntOrNull()?.coerceAtMost(MAX_REST))
            },
            caption = stringResource(R.string.set_rest_caption),
            modifier = Modifier.fillMaxWidth(),
            display = { it.toIntOrNull()?.let(::clock).orEmpty() },
        )
        Row(
            Modifier
                .fillMaxWidth()
                .background(colors.surfaceSoft, AppShapes.pill)
                .padding(AppSpacing.xxs),
        ) {
            REST_PRESETS.forEach { seconds ->
                val on = restS == seconds
                Box(
                    Modifier
                        .weight(1f)
                        .heightIn(min = AppSizes.touchTarget)
                        .clip(AppShapes.pill)
                        .background(if (on) colors.primary else colors.surfaceSoft)
                        .selectable(on, role = Role.RadioButton) {
                            text = seconds.toString()
                            onRest(seconds)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        clock(seconds),
                        style = AppTheme.typography.label.copy(textAlign = TextAlign.Center),
                        color = if (on) colors.onPrimary else colors.textPrimary,
                    )
                }
            }
        }
    }
}

private fun clock(seconds: Int) = "%d:%02d".format(seconds / MINUTE, seconds % MINUTE)

private const val MINUTE = 60
private const val MAX_REST = 3600
private const val MAX_REST_DIGITS = 4
private val REST_PRESETS = listOf(30, 60, 90, 120, 180)
