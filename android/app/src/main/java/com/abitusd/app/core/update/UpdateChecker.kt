package com.abitusd.app.core.update

import android.content.Context
import androidx.core.content.edit
import com.abitusd.app.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/** A published version newer than the installed one. */
data class AvailableUpdate(
    val version: String,
    val url: String,
)

@Serializable
private data class ReleaseDto(
    @kotlinx.serialization.SerialName("tag_name") val tag: String,
    @kotlinx.serialization.SerialName("html_url") val page: String,
)

/**
 * New version notice (Phase 10): asks GitHub for the latest public release at most every 3 hours.
 * Sends nothing about the person; GitHub only sees the request. Never blocks or fails the app.
 */
@Singleton
class UpdateChecker
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        private val json = Json { ignoreUnknownKeys = true }
        private val mutable = MutableStateFlow(cached())
        val update: StateFlow<AvailableUpdate?> = mutable.asStateFlow()

        suspend fun check() {
            if (System.currentTimeMillis() - prefs.getLong(CHECKED_AT, 0) < INTERVAL_MS) return
            val release = withContext(Dispatchers.IO) { runCatching { fetch() }.getOrNull() } ?: return
            prefs.edit {
                putLong(CHECKED_AT, System.currentTimeMillis())
                putString(VERSION, release.tag.removePrefix("v"))
                putString(URL_KEY, release.page)
            }
            mutable.value = cached()
        }

        private fun fetch(): ReleaseDto {
            val connection = URL(RELEASES).openConnection() as HttpURLConnection
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            return connection.inputStream.use {
                json.decodeFromString(
                    ReleaseDto.serializer(),
                    it.readBytes().decodeToString(),
                )
            }
        }

        private fun cached(): AvailableUpdate? {
            val version = prefs.getString(VERSION, null)
            val url = prefs.getString(URL_KEY, null)?.takeIf { it.startsWith(PAGE_PREFIX) }
            return if (version != null && url != null && Versions.isNewer(version, BuildConfig.VERSION_NAME)) {
                AvailableUpdate(version, url)
            } else {
                null
            }
        }

        private companion object {
            const val PREFS = "abitusd_update"
            const val CHECKED_AT = "checked_at"
            const val VERSION = "version"
            const val URL_KEY = "url"
            /** A new version should show up the same day it is published. */
            const val INTERVAL_MS = 3L * 60 * 60 * 1000
            const val TIMEOUT_MS = 10_000
            const val RELEASES = "https://api.github.com/repos/DavNat13/Abitus-D/releases/latest"
            const val PAGE_PREFIX = "https://github.com/DavNat13/Abitus-D/releases/"
        }
    }

/** Semantic version comparison of "1.2.3"; anything unreadable is never newer. Pure. */
object Versions {
    fun isNewer(
        candidate: String,
        installed: String,
    ): Boolean {
        val a = parts(candidate)
        val b = parts(installed)
        if (a == null || b == null) return false
        return a.zip(b).firstOrNull { (x, y) -> x != y }?.let { (x, y) -> x > y } ?: false
    }

    private fun parts(version: String): List<Int>? =
        version
            .substringBefore('-')
            .split('.')
            .map { it.toIntOrNull() ?: return null }
            .takeIf { it.size == SIZE }

    private const val SIZE = 3
}
