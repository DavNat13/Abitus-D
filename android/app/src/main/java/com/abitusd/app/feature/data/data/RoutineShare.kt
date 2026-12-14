package com.abitusd.app.feature.data.data

import android.content.Context
import android.net.Uri
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.i18n.AppLocale
import com.abitusd.app.feature.data.domain.RoutineFile
import com.abitusd.app.feature.train.data.RoutineRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** Result of importing a routine file. */
sealed interface RoutineImportResult {
    data class Added(
        val name: String,
        val skipped: Int,
    ) : RoutineImportResult

    data class AlreadyThere(
        val name: String,
    ) : RoutineImportResult

    data object NotARoutine : RoutineImportResult
}

/** Routines shared between friends as small JSON files (Phase 9). */
@Singleton
class RoutineShare
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val database: AbitusDatabase,
        private val routines: RoutineRepository,
    ) {
        /** Writes the routine to the share cache; null if it no longer exists. */
        suspend fun export(routineId: String): File? =
            withContext(Dispatchers.IO) {
                val routine = routines.routine(routineId) ?: return@withContext null
                val exercises = routines.exercisesOnce(routineId)
                val locale = AppLocale.current()
                val names =
                    exercises.map { it.exerciseId }.distinct().associateWith { id ->
                        val texts = database.libraryDao().texts(id).first()
                        (texts.firstOrNull { it.locale == locale } ?: texts.firstOrNull())?.name.orEmpty()
                    }
                val dir = File(context.cacheDir, "share").apply { mkdirs() }
                val safe =
                    routine.name
                        .replace(
                            Regex("[^A-Za-z0-9]+"),
                            "-",
                        ).trim('-')
                        .ifEmpty { "rutina" }
                        .take(MAX_FILE)
                File(dir, "$safe.abitus-rutina.json").apply {
                    writeText(RoutineFile.encode(routine, exercises, names, routines.groups(routineId)))
                }
            }

        /** Adds the routine in [uri] unless the same routine (name and exercises) is already here. */
        suspend fun import(uri: Uri): RoutineImportResult =
            withContext(Dispatchers.IO) {
                val text =
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.readLimited(MAX_BYTES)?.decodeToString()
                    } ?: return@withContext RoutineImportResult.NotARoutine
                val ids = Regex("\"exerciseId\"\\s*:\\s*\"([0-9a-fA-F-]{36})\"").findAll(text).map { it.groupValues[1] }
                val known = database.libraryDao().existingIds(ids.distinct().toList()).toSet()
                val parsed = RoutineFile.decode(text, known) ?: return@withContext RoutineImportResult.NotARoutine
                val sameName =
                    routines.routines().first().filter {
                        it.name.equals(
                            parsed.routine.name,
                            ignoreCase = true,
                        )
                    }
                val wanted = parsed.exercises.map { it.exerciseId }
                if (sameName.any { r -> routines.exercisesOnce(r.id).map { it.exerciseId } == wanted }) {
                    return@withContext RoutineImportResult.AlreadyThere(parsed.routine.name)
                }
                routines.save(parsed.routine, parsed.exercises, parsed.groups)
                RoutineImportResult.Added(parsed.routine.name, parsed.skipped)
            }

        private companion object {
            const val MAX_FILE = 40
            const val MAX_BYTES = 256 * 1024
        }
    }

/** Whole stream, or null when it is longer than [max] bytes (a routine file is a few KB). */
private fun java.io.InputStream.readLimited(max: Int): ByteArray? {
    val out = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(BUFFER)
    var total = 0
    while (true) {
        val n = read(buffer)
        if (n < 0) break
        total += n
        if (total > max) return null
        out.write(buffer, 0, n)
    }
    return out.toByteArray()
}

private const val BUFFER = 8192
