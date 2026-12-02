package com.abitusd.app.core.security

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/** System prompt for fingerprint, face or screen lock. */
object LockPrompt {
    fun available(context: Context): Boolean =
        BiometricManager.from(context).canAuthenticate(AppLock.AUTHENTICATORS) == BiometricManager.BIOMETRIC_SUCCESS

    fun show(
        activity: FragmentActivity,
        title: String,
        onSuccess: () -> Unit,
    ) {
        val callback =
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
            }
        val info =
            BiometricPrompt.PromptInfo
                .Builder()
                .setTitle(title)
                .setAllowedAuthenticators(AppLock.AUTHENTICATORS)
                .build()
        BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), callback).authenticate(info)
    }
}
