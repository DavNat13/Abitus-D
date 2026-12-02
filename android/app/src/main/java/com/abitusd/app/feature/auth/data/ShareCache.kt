package com.abitusd.app.feature.auth.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Shared files (GPX routes, images, calendar) left in the cache; routes can reveal a home. */
@Singleton
class ShareCache
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) {
        suspend fun clear() =
            withContext(Dispatchers.IO) {
                FOLDERS.forEach { File(context.cacheDir, it).deleteRecursively() }
            }

        private companion object {
            val FOLDERS = listOf("gpx", "share", "ics")
        }
    }
