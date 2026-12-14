package com.abitusd.app.feature.workout.ui.fields

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/** A big typed number with its caption below, for the set sheet. */
@Composable
fun ValueTile(
    value: String,
    onValueChange: (String) -> Unit,
    caption: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Number,
    display: (String) -> String = { it },
) {
    val colors = AppTheme.colors
    var focused by remember { mutableStateOf(false) }
    val style: TextStyle = AppTheme.typography.headline.copy(color = colors.textPrimary, textAlign = TextAlign.Center)
    Column(
        modifier
            .clip(AppShapes.card)
            .background(if (focused) colors.surface else colors.surfaceSoft)
            .border(2.dp, if (focused) colors.primary else Color.Transparent, AppShapes.card)
            .padding(vertical = AppSpacing.sm, horizontal = AppSpacing.xxs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BasicTextField(
            value = if (focused) value else display(value),
            onValueChange = onValueChange,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
                    .semantics { contentDescription = caption },
            textStyle = style,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            cursorBrush = SolidColor(colors.primary),
            decorationBox = { field ->
                Box(contentAlignment = Alignment.Center) {
                    if (value.isEmpty() && !focused) {
                        Text("-", style = style.copy(color = colors.textSecondary))
                    }
                    field()
                }
            },
        )
        Text(
            caption,
            style = AppTheme.typography.caption.copy(textAlign = TextAlign.Center),
            color = colors.textSecondary,
        )
    }
}
