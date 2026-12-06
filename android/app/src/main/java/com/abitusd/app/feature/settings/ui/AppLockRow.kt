package com.abitusd.app.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.security.AppLock
import com.abitusd.app.core.security.LockPrompt
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AppLockViewModel
    @Inject
    constructor(
        private val lock: AppLock,
    ) : ViewModel() {
        val enabled = lock.enabled

        fun set(on: Boolean) = lock.setEnabled(on)
    }

/** App lock switch; turning it on first asks the phone, so nobody locks themselves out. */
@Composable
fun AppLockRow(viewModel: AppLockViewModel = hiltViewModel()) {
    val enabled by viewModel.enabled.collectAsStateWithLifecycle()
    val activity = androidx.activity.compose.LocalActivity.current as FragmentActivity
    val available = LockPrompt.available(activity)
    val title = stringResource(R.string.lock_title)
    SettingToggle(
        R.string.lock_setting,
        if (available) R.string.lock_setting_hint else R.string.lock_unavailable,
        enabled,
        com.abitusd.app.core.designsystem.icon.AppIcons.Safety,
    ) { on ->
        when {
            !on -> viewModel.set(false)
            available -> LockPrompt.show(activity, title) { viewModel.set(true) }
        }
    }
}
