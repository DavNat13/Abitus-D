package com.abitusd.app.core.security

import android.content.Context
import android.os.SystemClock
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Optional app lock with the phone's own fingerprint, face, PIN, pattern or password (Phase 9).
 * The app never sees or stores them: Android checks them. Locks on start and after the app
 * spent more than [GRACE_MS] in the background.
 */
@Singleton
class AppLock
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        private val mutableEnabled = MutableStateFlow(prefs.getBoolean(ENABLED, false))
        val enabled: StateFlow<Boolean> = mutableEnabled.asStateFlow()
        private val mutableLocked = MutableStateFlow(mutableEnabled.value)
        val locked: StateFlow<Boolean> = mutableLocked.asStateFlow()
        private var leftAt: Long? = null

        fun setEnabled(on: Boolean) {
            prefs.edit { putBoolean(ENABLED, on) }
            mutableEnabled.value = on
            if (!on) mutableLocked.value = false
        }

        fun onBackground() {
            leftAt = SystemClock.elapsedRealtime()
        }

        fun onForeground() {
            val away = leftAt?.let { SystemClock.elapsedRealtime() - it } ?: return
            leftAt = null
            if (mutableEnabled.value && away > GRACE_MS) mutableLocked.value = true
        }

        fun unlock() {
            mutableLocked.value = false
        }

        companion object {
            /** Biometrics or the screen lock; this pair is accepted from API 29 (our minimum). */
            const val AUTHENTICATORS = BIOMETRIC_WEAK or DEVICE_CREDENTIAL
            private const val PREFS = "abitusd_lock"
            private const val ENABLED = "enabled"
            private const val GRACE_MS = 30_000L
        }
    }
