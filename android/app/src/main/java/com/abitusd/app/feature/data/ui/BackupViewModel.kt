package com.abitusd.app.feature.data.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.feature.data.data.BackupFolder
import com.abitusd.app.feature.data.data.BackupRepository
import com.abitusd.app.feature.data.data.BackupWorker
import com.abitusd.app.feature.data.data.RestoreResult
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BackupUi(
    val available: Boolean = false,
    val weekly: Boolean = false,
    val busy: Boolean = false,
    val saved: Boolean? = null,
    val restore: RestoreResult? = null,
)

@HiltViewModel
class BackupViewModel
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val backups: BackupRepository,
    ) : ViewModel() {
        val ui = MutableStateFlow(BackupUi(backups.available(), BackupFolder.get(context) != null))

        fun save(uri: Uri) {
            ui.value = ui.value.copy(busy = true, saved = null, restore = null)
            viewModelScope.launch {
                val ok = runCatching { backups.backupTo(uri) }.getOrDefault(false)
                ui.value = ui.value.copy(busy = false, saved = ok)
            }
        }

        fun restore(uri: Uri) {
            ui.value = ui.value.copy(busy = true, saved = null, restore = null)
            viewModelScope.launch {
                val result = runCatching { backups.restoreFrom(uri) }.getOrDefault(RestoreResult.FAILED)
                ui.value = ui.value.copy(busy = false, restore = result)
                if (result == RestoreResult.DONE) backups.restart()
            }
        }

        fun weekly(tree: Uri?) {
            runCatching { BackupFolder.set(context, tree) }
            if (tree == null) BackupWorker.cancel(context) else BackupWorker.schedule(context)
            ui.value = ui.value.copy(weekly = BackupFolder.get(context) != null)
        }
    }
