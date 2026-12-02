package com.abitusd.app.feature.data.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.data.data.ImportResult
import com.abitusd.app.feature.data.data.LocalDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/** Outcome shown under the card: a finished export, an import summary or a failure. */
sealed interface LocalDataMessage {
    data object Saved : LocalDataMessage

    data class Imported(
        val result: ImportResult,
    ) : LocalDataMessage

    data object NotOurs : LocalDataMessage

    data object Failed : LocalDataMessage
}

/** CSV and GPX files saved where the person chooses, and import of a sets CSV. */
@Composable
fun LocalDataCard(viewModel: LocalDataViewModel = hiltViewModel()) {
    val message by viewModel.message.collectAsStateWithLifecycle()
    val day = LocalDate.now()
    val sets =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("text/csv"),
        ) { it?.let(viewModel::sets) }
    val cardio =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("text/csv"),
        ) { it?.let(viewModel::cardio) }
    val gpx =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/zip"),
        ) { it?.let(viewModel::gpx) }
    val import =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { it?.let(viewModel::import) }
    GroupList {
        GroupRow(
            stringResource(R.string.data_export_sets),
            supporting = stringResource(R.string.data_export_sets_note),
            icon = AppIcons.Train,
            onClick = { sets.launch("abitus-d-series-$day.csv") },
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.data_export_cardio),
            supporting = stringResource(R.string.data_export_cardio_note),
            icon = AppIcons.Progress,
            onClick = { cardio.launch("abitus-d-actividades-$day.csv") },
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.data_export_gpx),
            supporting = stringResource(R.string.data_export_gpx_note),
            icon = AppIcons.Share,
            onClick = { gpx.launch("abitus-d-rutas-$day.zip") },
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.data_import_sets),
            supporting = stringResource(R.string.data_import_sets_note),
            icon = AppIcons.Add,
            onClick = { import.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain")) },
        )
    }
    message?.let { Text(text(it), color = AppTheme.colors.textSecondary) }
}

@Composable
private fun text(message: LocalDataMessage): String =
    when (message) {
        LocalDataMessage.Saved -> {
            stringResource(R.string.data_saved)
        }

        LocalDataMessage.NotOurs -> {
            stringResource(R.string.data_not_ours)
        }

        LocalDataMessage.Failed -> {
            stringResource(R.string.data_failed)
        }

        is LocalDataMessage.Imported -> {
            pluralStringResource(R.plurals.data_imported, message.result.sessions, message.result.sessions) + " " +
                stringResource(R.string.data_imported_detail, message.result.sets, message.result.skipped)
        }
    }
