package com.abitusd.app.core.security

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Email shown pre-filled at sign-in (Phase 9). Kept on sign-out on purpose; removed when the
 * person unticks "remember" or deletes the account. Only the address, never the password.
 */
@Singleton
class RememberedEmail
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) {
        private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        fun get(): String? = prefs.getString(EMAIL, null)

        fun remember(
            email: String,
            keep: Boolean,
        ) = prefs.edit { if (keep) putString(EMAIL, email.trim()) else remove(EMAIL) }

        fun clear() = prefs.edit { remove(EMAIL) }

        private companion object {
            const val PREFS = "abitusd_login"
            const val EMAIL = "email"
        }
    }
