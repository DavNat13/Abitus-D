package com.abitusd.app.core.designsystem.component

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.InfoIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import kotlinx.coroutines.launch

private const val HALF_TURN = 180f

/** "Ver ejemplo": a card closed by default that opens to a monospace block the person can copy. */
@Composable
internal fun InfoExampleCard(example: InfoExample) {
    val colors = AppTheme.colors
    var open by rememberSaveable { mutableStateOf(false) }
    val state = stringResource(if (open) R.string.info_example_open else R.string.info_example_closed)
    val code = stringResource(example.code)
    AppCard {
        Column(Modifier.padding(AppSpacing.md), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = AppSizes.touchTarget)
                    .clickable(role = Role.Button) { open = !open }
                    .semantics { stateDescription = state },
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconBadge(InfoIcons.Example, size = AppSizes.headerBadge)
                Text(
                    stringResource(example.title),
                    style = AppTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painterResource(InfoIcons.Expand),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.rotate(if (open) HALF_TURN else 0f),
                )
            }
            if (open) {
                example.caption?.let {
                    Text(stringResource(it), style = AppTheme.typography.body, color = colors.textSecondary)
                }
                SelectionContainer {
                    Text(
                        code,
                        style = AppTheme.typography.code,
                        color = colors.textPrimary,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceSoft, AppShapes.field)
                                .horizontalScroll(rememberScrollState())
                                .padding(AppSpacing.sm),
                    )
                }
                CopyButton(code)
            }
        }
    }
}

@Composable
private fun CopyButton(text: String) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    var copied by rememberSaveable { mutableStateOf(false) }
    AppButton(
        stringResource(if (copied) R.string.info_copied else R.string.info_copy),
        {
            copied = true
            scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("", text))) }
        },
        style = AppButtonStyle.Tonal,
        icon = InfoIcons.Copy,
    )
}
