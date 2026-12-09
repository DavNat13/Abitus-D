package com.abitusd.app.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * The one information sheet of the app: bottom sheet with an icon header and a close button, the
 * summary, one card per section, notices, the expandable example and the glossary shortcut.
 */
@Composable
fun InfoSheet(
    info: ScreenInfo,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(
        stringResource(R.string.info_title, stringResource(info.title)),
        onDismiss,
        icon = info.icon,
        closeLabel = stringResource(R.string.info_close),
    ) {
        Text(stringResource(info.summary), style = AppTheme.typography.body, color = AppTheme.colors.textSecondary)
        info.sections.forEach { InfoSectionCard(it) }
        info.notices.forEach { InfoNoticeBox(it) }
        info.example?.let { InfoExampleCard(it) }
        LocalOpenGlossary.current?.let { openGlossary ->
            GroupList {
                GroupRow(
                    stringResource(R.string.glossary_open),
                    supporting = stringResource(R.string.info_glossary_hint),
                    icon = AppIcons.Library,
                    onClick = {
                        onDismiss()
                        openGlossary()
                    },
                )
            }
        }
    }
}
