package com.abitusd.app.feature.profile.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.network.ApiResult
import com.abitusd.app.feature.auth.data.AccountData
import com.abitusd.app.feature.auth.ui.errorText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class AccountDataUi(
    val exporting: Boolean = false,
    val exported: File? = null,
    @param:StringRes val exportError: Int? = null,
    val deleting: Boolean = false,
    @param:StringRes val deleteError: Int? = null,
)

@HiltViewModel
class AccountDataViewModel
    @Inject
    constructor(
        private val data: AccountData,
    ) : ViewModel() {
        private val state = MutableStateFlow(AccountDataUi())
        val ui: StateFlow<AccountDataUi> = state

        fun export() {
            if (state.value.exporting) return
            state.value = state.value.copy(exporting = true, exportError = null)
            viewModelScope.launch {
                val result = data.export()
                state.value =
                    state.value.copy(
                        exporting = false,
                        exported = (result as? ApiResult.Success)?.value,
                        exportError = result.errorText(),
                    )
            }
        }

        fun exportShown() {
            state.value = state.value.copy(exported = null)
        }

        /** On success the session ends and the app returns to sign-in on its own. */
        fun delete(password: String) {
            if (state.value.deleting) return
            state.value = state.value.copy(deleting = true, deleteError = null)
            viewModelScope.launch {
                val result = data.delete(password)
                state.value = state.value.copy(deleting = false, deleteError = deleteError(result))
            }
        }

        @StringRes
        private fun deleteError(result: ApiResult<Unit>): Int? =
            if ((result as? ApiResult.Problem)?.code == "AUTH_INVALID_CREDENTIALS") {
                R.string.account_wrong_password
            } else {
                result.errorText()
            }
    }
