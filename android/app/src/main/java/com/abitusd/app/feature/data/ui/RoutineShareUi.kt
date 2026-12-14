package com.abitusd.app.feature.data.ui

import com.abitusd.app.core.designsystem.component.RailAction
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.share.FileShareRow
import com.abitusd.app.feature.data.data.RoutineImportResult
import com.abitusd.app.feature.data.data.RoutineShare
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class RoutineShareViewModel
    @Inject
    constructor(
        private val share: RoutineShare,
    ) : ViewModel() {
        val imported = MutableStateFlow<RoutineImportResult?>(null)

        fun export(
            routineId: String,
            onFile: (File) -> Unit,
        ) = viewModelScope.launch { share.export(routineId)?.let(onFile) }

        fun import(uri: android.net.Uri) = viewModelScope.launch { imported.value = share.import(uri) }
    }

/** The routine actions: save it as a file, send it (chat apps, email, Drive) and [extra] ones. */
@Composable
fun RoutineFileActions(
    routineId: String,
    extra: List<RailAction>,
    viewModel: RoutineShareViewModel = hiltViewModel(),
) {
    FileShareRow(
        stringResource(R.string.routine_actions),
        "application/json",
        saveText = R.string.routine_save_file,
        withWhatsApp = false,
        extra = extra,
    ) { onFile -> viewModel.export(routineId, onFile) }
}

/** Shared routines are JSON, but chat apps often change the type on the way. */
private val IMPORT_TYPES = arrayOf("application/json", "text/plain", "application/octet-stream")

/** Opens the file picker; [message] tells how the last import went and [ok] if it was added whole. */
class RoutineImport(
    val open: () -> Unit,
    val message: String?,
    val ok: Boolean,
)

/** Imports a routine file a friend sent; the same routine twice is not duplicated. */
@Composable
fun rememberRoutineImport(viewModel: RoutineShareViewModel = hiltViewModel()): RoutineImport {
    val result by viewModel.imported.collectAsStateWithLifecycle()
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { it?.let(viewModel::import) }
    val message =
        when (val r = result) {
            is RoutineImportResult.Added -> {
                if (r.skipped == 0) {
                    stringResource(R.string.routine_imported, r.name)
                } else {
                    stringResource(R.string.routine_imported_partial, r.name, r.skipped)
                }
            }

            is RoutineImportResult.AlreadyThere -> {
                stringResource(R.string.routine_import_duplicate, r.name)
            }

            RoutineImportResult.NotARoutine -> {
                stringResource(R.string.routine_import_invalid)
            }

            null -> {
                null
            }
        }
    val ok = (result as? RoutineImportResult.Added)?.skipped == 0
    return RoutineImport({ pick.launch(IMPORT_TYPES) }, message, ok)
}
