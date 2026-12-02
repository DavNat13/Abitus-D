package com.abitusd.app.feature.data.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.feature.data.data.LocalDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LocalDataViewModel
    @Inject
    constructor(
        private val repository: LocalDataRepository,
    ) : ViewModel() {
        val message = MutableStateFlow<LocalDataMessage?>(null)

        fun run(block: suspend () -> LocalDataMessage) {
            message.value = null
            viewModelScope.launch {
                message.value =
                    runCatching { block() }.getOrElse { error ->
                        if (error is CancellationException) throw error
                        LocalDataMessage.Failed
                    }
            }
        }

        fun sets(uri: Uri) = run { repository.exportSets(uri).let { LocalDataMessage.Saved } }

        fun cardio(uri: Uri) = run { repository.exportCardio(uri).let { LocalDataMessage.Saved } }

        fun gpx(uri: Uri) = run { repository.exportGpx(uri).let { LocalDataMessage.Saved } }

        fun import(uri: Uri) =
            run { repository.importSets(uri)?.let { LocalDataMessage.Imported(it) } ?: LocalDataMessage.NotOurs }
    }
