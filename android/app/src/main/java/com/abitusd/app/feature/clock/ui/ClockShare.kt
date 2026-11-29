package com.abitusd.app.feature.clock.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.feature.clock.data.ClockProfiles
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClockShareViewModel
    @Inject
    constructor(
        private val profiles: ClockProfiles,
    ) : ViewModel() {
        fun import(text: String) {
            viewModelScope.launch { profiles.importJson(text) }
        }
    }

/** Share the selected profile as a file-like text through the system sheet, or import one (11e). */
@Composable
fun ClockShare(
    draft: ClockDraft,
    vm: ClockShareViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            val text =
                uri?.let {
                    context.contentResolver.openInputStream(it)?.use { s ->
                        s.readBytes().decodeToString()
                    }
                }
            if (text != null && text.length <= MAX_CHARS) vm.import(text)
        }
    var qr by androidx.compose.runtime.saveable
        .rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    val scanner =
        rememberLauncherForActivityResult(com.journeyapps.barcodescanner.ScanContract()) { r ->
            r.contents
                ?.takeIf {
                    it.length <=
                        MAX_CHARS
                }?.let(vm::import)
        }
    val prompt = stringResource(R.string.clock_qr_prompt)
    val chooser = stringResource(R.string.clock_share)
    val fallback = stringResource(R.string.clock_title)
    val name = draft.name.ifBlank { fallback }
    // Sharing actions as one grouped list instead of four outlined buttons (redesign 19c).
    GroupList {
        GroupRow(chooser, icon = AppIcons.Share, onClick = {
            val json = ClockProfiles.exportJson(name, draft.mode, draft.spec)
            val send =
                Intent(Intent.ACTION_SEND)
                    .setType("application/json")
                    .putExtra(Intent.EXTRA_TEXT, json)
                    .putExtra(Intent.EXTRA_TITLE, "$name.abitusd.json")
            context.startActivity(Intent.createChooser(send, chooser))
        })
        GroupDivider()
        GroupRow(stringResource(R.string.clock_import), icon = AppIcons.Add, onClick = { picker.launch("*/*") })
        GroupDivider()
        GroupRow(stringResource(R.string.clock_qr_show), icon = AppIcons.Info, onClick = { qr = true })
        GroupDivider()
        GroupRow(stringResource(R.string.clock_qr_scan), icon = AppIcons.Search, onClick = {
            scanner.launch(qrScanOptions(prompt))
        })
    }
    if (qr) ProfileQrSheet(ClockProfiles.exportJson(name, draft.mode, draft.spec)) { qr = false }
}

private const val MAX_CHARS = 8_000
