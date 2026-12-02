package com.abitusd.app.feature.profile.ui

import android.content.Context
import android.content.Intent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import java.io.File

/** Export of all account data and permanent deletion (02q). */
@Composable
fun AccountDataCard(viewModel: AccountDataViewModel = hiltViewModel()) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val chooser = stringResource(R.string.account_export)
    var deleting by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(ui.exported) {
        ui.exported?.let {
            shareExport(context, it, chooser)
            viewModel.exportShown()
        }
    }
    GroupList {
        GroupRow(
            stringResource(R.string.account_export),
            supporting = ui.exportError?.let { stringResource(it) } ?: stringResource(R.string.account_export_note),
            icon = AppIcons.Share,
            onClick = if (ui.exporting) null else viewModel::export,
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.account_delete),
            supporting = stringResource(R.string.account_delete_short),
            icon = AppIcons.Delete,
            onClick = { deleting = true },
        )
    }
    if (deleting) {
        var password by rememberSaveable { mutableStateOf("") }
        AppBottomSheet(stringResource(R.string.account_delete), onDismiss = { deleting = false }) {
            Text(stringResource(R.string.account_delete_warning), color = AppTheme.colors.textSecondary)
            AppTextField(
                password,
                { password = it },
                stringResource(R.string.account_password),
                isPassword = true,
                imeAction = ImeAction.Done,
                error = ui.deleteError?.let { stringResource(it) },
            )
            AppButton(
                stringResource(R.string.account_delete_confirm),
                onClick = { viewModel.delete(password) },
                style = AppButtonStyle.Destructive,
                enabled = password.isNotEmpty(),
                loading = ui.deleting,
                icon = AppIcons.Delete,
            )
        }
    }
}

private fun shareExport(
    context: Context,
    file: File,
    chooserTitle: String,
) {
    val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
    val send =
        Intent(Intent.ACTION_SEND)
            .setType("application/json")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(send, chooserTitle))
}
