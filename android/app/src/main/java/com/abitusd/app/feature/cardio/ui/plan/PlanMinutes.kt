package com.abitusd.app.feature.cardio.ui.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

private const val MAX = 420
private const val DIGITS = 3

/** Minutes of continuous running, typed by hand: the same large centred figure, no buttons. */
@Composable
internal fun PlanMinutes(
    value: Int,
    onChange: (Int) -> Unit,
) {
    val colors = AppTheme.colors
    val label = stringResource(R.string.plan_continuous)
    var text by remember(value) { mutableStateOf(if (value == 0) "" else value.toString()) }
    val style = AppTheme.typography.headline.copy(color = colors.textPrimary, textAlign = TextAlign.Center)
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
    ) {
        Text(
            label,
            style = AppTheme.typography.label,
            color = colors.textSecondary,
            modifier = Modifier.clearAndSetSemantics {},
        )
        BasicTextField(
            value = text,
            onValueChange = { input ->
                val typed = input.filter(Char::isDigit).take(DIGITS).toIntOrNull()?.coerceAtMost(MAX)
                text = typed?.toString().orEmpty()
                onChange(typed ?: 0)
            },
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            modifier = Modifier.heightIn(min = AppSizes.sessionButton).semantics { contentDescription = label },
            decorationBox = { field ->
                // The unit follows the figure, so the whole row is one touch target for typing.
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(Modifier.width(IntrinsicSize.Min)) {
                        if (text.isEmpty()) Text("0", style = style.copy(color = colors.textDisabled))
                        field()
                    }
                    Text(stringResource(R.string.plan_minutes_unit), style = style)
                }
            },
        )
    }
}
