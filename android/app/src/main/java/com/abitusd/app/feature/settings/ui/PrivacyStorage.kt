package com.abitusd.app.feature.settings.ui

import android.content.Context
import android.text.format.Formatter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.designsystem.component.CompactTextButton
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.data.CardioPrefs
import com.abitusd.app.feature.cardio.ui.health.HealthCard
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/** Bytes used by the encrypted database and by the cache (shared files, map tiles). */
data class StorageUi(
    val database: Long = 0,
    val cache: Long = 0,
)

@HiltViewModel
class PrivacyStorageViewModel
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val cardio: CardioPrefs,
    ) : ViewModel() {
        val cardioSettings = cardio.settings
        val storage = MutableStateFlow(StorageUi())

        fun weather(on: Boolean) = cardio.set(cardio.settings.value.copy(weather = on))

        fun measure() {
            viewModelScope.launch {
                storage.value =
                    withContext(Dispatchers.IO) {
                        val db = context.getDatabasePath(AbitusDatabase.NAME)
                        val files = listOf(db, File(db.path + "-wal"), File(db.path + "-shm"))
                        StorageUi(files.sumOf { it.length() }, size(context.cacheDir))
                    }
            }
        }

        /** Only the cache: it is rebuilt on demand and holds none of the account data. */
        fun clearCache() {
            viewModelScope.launch {
                withContext(Dispatchers.IO) { context.cacheDir.listFiles()?.forEach { it.deleteRecursively() } }
                measure()
            }
        }

        private fun size(file: File): Long =
            if (file.isDirectory) file.listFiles()?.sumOf(::size) ?: 0 else file.length()
    }

@Composable
fun PrivacySettings(viewModel: PrivacyStorageViewModel = hiltViewModel()) {
    val cardio by viewModel.cardioSettings.collectAsStateWithLifecycle()
    GroupList {
        SettingToggle(
            R.string.cardio_weather,
            R.string.cardio_weather_hint,
            cardio.weather,
            AppIcons.Today,
            viewModel::weather,
        )
    }
    HealthCard()
}

@Composable
fun StorageSettings(viewModel: PrivacyStorageViewModel = hiltViewModel()) {
    val storage by viewModel.storage.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(Unit) { viewModel.measure() }
    GroupList {
        GroupRow(
            stringResource(R.string.settings_storage_db),
            supporting = Formatter.formatShortFileSize(context, storage.database),
            icon = AppIcons.Safety,
        )
        GroupDivider()
        GroupRow(
            stringResource(R.string.settings_storage_cache),
            supporting = Formatter.formatShortFileSize(context, storage.cache),
            icon = AppIcons.Archive,
        ) {
            // Compact on purpose: a full button in the trailing slot squeezes the title.
            CompactTextButton(stringResource(R.string.settings_storage_clear), viewModel::clearCache)
        }
    }
}
