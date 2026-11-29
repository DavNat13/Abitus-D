package com.abitusd.app.feature.legal

import androidx.annotation.RawRes
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme

enum class LegalDocument(
    @param:RawRes val raw: Int,
) {
    PRIVACY(R.raw.privacy_policy),
    TERMS(R.raw.terms),
    CREDITS(R.raw.third_party),
    BODY_LICENSE(R.raw.musclemap_license),
}

/** Shows a document from legal/ (copied at build time) with headings and paragraphs. */
@Composable
fun LegalDocumentScreen(
    document: LegalDocument,
    onBack: () -> Unit,
) {
    var showLicense by rememberSaveable { mutableStateOf(false) }
    if (showLicense) {
        LegalDocumentScreen(LegalDocument.BODY_LICENSE) { showLicense = false }
        return
    }
    val context = LocalContext.current
    val lines =
        remember(document) {
            context.resources
                .openRawResource(document.raw)
                .bufferedReader()
                .use { it.readLines() }
                .filter { it.isNotBlank() }
        }
    val title = lines.firstOrNull()?.removePrefix("# ").orEmpty()
    val blocks = remember(lines) { parseLegal(lines.drop(1)) }
    FormScreen(title = title, onBack = onBack) {
        if (document == LegalDocument.CREDITS) {
            GroupList {
                GroupRow(stringResource(R.string.body_license_title), icon = AppIcons.Info, onClick = {
                    showLicense =
                        true
                })
            }
        }
        blocks.forEach { LegalBlockView(it) }
    }
}
