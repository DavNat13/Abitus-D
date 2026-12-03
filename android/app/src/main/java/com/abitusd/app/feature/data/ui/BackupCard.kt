package com.abitusd.app.feature.data.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.ConfirmDialog
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.data.data.RestoreResult
import com.abitusd.app.feature.settings.ui.SettingToggle
import java.time.LocalDate

/** Encrypted backup to a file, restore from one, and a weekly backup into a chosen folder. */
@Composable
fun BackupCard(viewModel: BackupViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    var pending by remember { mutableStateOf<Uri?>(null) }
    val save =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) {
            it?.let(viewModel::save)
        }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { pending = it }
    val folder =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { it?.let(viewModel::weekly) }
    if (!ui.available) {
        Text(stringResource(R.string.backup_unavailable), color = AppTheme.colors.textSecondary)
        return
    }
    GroupList {
        GroupRow(
            stringResource(R.string.backup_save),
            supporting = stringResource(R.string.backup_save_note),
            icon = AppIcons.Safety,
            onClick = if (ui.busy) null else ({ save.launch("abitus-d-respaldo-${LocalDate.now()}.abk") }),
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.backup_restore),
            supporting = stringResource(R.string.backup_restore_note),
            icon = AppIcons.Undo,
            onClick = if (ui.busy) null else ({ open.launch(arrayOf("*/*")) }),
        )
        GroupDivider()
        SettingToggle(R.string.backup_weekly, R.string.backup_weekly_note, ui.weekly, AppIcons.Calendar) { on ->
            if (on) folder.launch(null) else viewModel.weekly(null)
        }
    }
    message(ui.saved, ui.restore)?.let { Text(stringResource(it), color = AppTheme.colors.textSecondary) }
    pending?.let { uri ->
        ConfirmDialog(
            title = stringResource(R.string.backup_restore),
            message = stringResource(R.string.backup_restore_warning),
            confirmLabel = stringResource(R.string.backup_restore_confirm),
            dismissLabel = stringResource(R.string.detail_cancel),
            onConfirm = {
                pending = null
                viewModel.restore(uri)
            },
            onDismiss = { pending = null },
        )
    }
}

private fun message(
    saved: Boolean?,
    restore: RestoreResult?,
): Int? =
    when {
        saved == true -> R.string.backup_saved
        saved == false -> R.string.data_failed
        restore == RestoreResult.WRONG_ACCOUNT -> R.string.backup_wrong_account
        restore == RestoreResult.NEWER_APP -> R.string.backup_newer
        restore == RestoreResult.NO_KEY -> R.string.backup_unavailable
        restore == RestoreResult.FAILED -> R.string.data_failed
        else -> null
    }
