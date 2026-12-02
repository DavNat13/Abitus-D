package com.abitusd.app.feature.settings.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.network.ApiResult
import com.abitusd.app.core.network.dto.ActiveDeviceDto
import com.abitusd.app.feature.auth.ui.errorText
import com.abitusd.app.feature.settings.data.SecurityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SecurityUi(
    val devices: List<ActiveDeviceDto>? = null,
    @param:StringRes val devicesError: Int? = null,
    val changing: Boolean = false,
    val changed: Boolean = false,
    @param:StringRes val passwordError: Int? = null,
    val revoking: String? = null,
    val signingOutAll: Boolean = false,
    @param:StringRes val signOutError: Int? = null,
)

@HiltViewModel
class SecurityViewModel
    @Inject
    constructor(
        private val repository: SecurityRepository,
    ) : ViewModel() {
        private val state = MutableStateFlow(SecurityUi())
        val ui: StateFlow<SecurityUi> = state

        fun loadDevices() {
            viewModelScope.launch {
                val result = repository.devices()
                state.value =
                    state.value.copy(
                        devices = (result as? ApiResult.Success)?.value ?: state.value.devices,
                        devicesError = result.errorText(),
                    )
            }
        }

        fun revoke(id: String) {
            if (state.value.revoking != null) return
            state.value = state.value.copy(revoking = id)
            viewModelScope.launch {
                val result = repository.revoke(id)
                state.value = state.value.copy(revoking = null, devicesError = result.errorText())
                loadDevices()
            }
        }

        fun changePassword(
            current: String,
            new: String,
        ) {
            if (state.value.changing) return
            state.value = state.value.copy(changing = true, changed = false, passwordError = null)
            viewModelScope.launch {
                val result = repository.changePassword(current, new)
                val error =
                    if ((result as? ApiResult.Problem)?.code == "AUTH_INVALID_CREDENTIALS") {
                        R.string.account_wrong_password
                    } else {
                        result.errorText()
                    }
                state.value = state.value.copy(changing = false, changed = error == null, passwordError = error)
            }
        }

        fun passwordSheetClosed() {
            state.value = state.value.copy(changed = false, passwordError = null)
        }

        /** On success the session ends and the app returns to sign-in on its own. */
        fun signOutEverywhere() {
            if (state.value.signingOutAll) return
            state.value = state.value.copy(signingOutAll = true, signOutError = null)
            viewModelScope.launch {
                val result = repository.signOutEverywhere()
                state.value = state.value.copy(signingOutAll = false, signOutError = result.errorText())
            }
        }
    }
