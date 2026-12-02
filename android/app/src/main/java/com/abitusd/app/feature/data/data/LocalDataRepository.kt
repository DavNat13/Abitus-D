package com.abitusd.app.feature.data.data

import android.content.Context
import android.net.Uri
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.i18n.AppLocale
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.cardio.domain.CardioSummaries
import com.abitusd.app.feature.cardio.domain.GpxWriter
import com.abitusd.app.feature.cardio.domain.PolylineCodec
import com.abitusd.app.feature.data.domain.CardioCsv
import com.abitusd.app.feature.data.domain.SetsCsv
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/** Result of an import: what was added and what was left out (already there or invalid). */
data class ImportResult(
    val sessions: Int,
    val sets: Int,
    val skipped: Int,
)

/** Local files of Phase 9: CSV and GPX exports to a place the person picks, and CSV import. */
@Singleton
class LocalDataRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val database: AbitusDatabase,
        private val syncScheduler: SyncScheduler,
    ) {
        suspend fun exportSets(uri: Uri) =
            write(uri) { SetsCsv.write(database.workoutHistoryDao().exportSets(AppLocale.current())).toByteArray() }

        suspend fun exportCardio(uri: Uri) =
            write(uri) { CardioCsv.write(database.cardioDao().history().first()).toByteArray() }

        /** Every activity with a route as one GPX file inside a zip. Returns how many. */
        suspend fun exportGpx(uri: Uri): Int =
            withContext(Dispatchers.IO) {
                val rows =
                    database
                        .cardioDao()
                        .history()
                        .first()
                        .filter { it.track.polyline.isNotEmpty() }
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    ZipOutputStream(out).use { zip ->
                        rows.forEach { row ->
                            val gpx =
                                GpxWriter.write(
                                    row.title,
                                    row.startedAt,
                                    PolylineCodec.decode(row.track.polyline),
                                    CardioSummaries.decodeProfile(row.track.profile),
                                )
                            zip.putNextEntry(ZipEntry("abitus-${row.sessionId.take(SHORT_ID)}.gpx"))
                            zip.write(gpx.toByteArray())
                            zip.closeEntry()
                        }
                    }
                } ?: error("no output")
                rows.size
            }

        /**
         * Adds the rows of a sets CSV that are not on the device yet (same ids are skipped), only
         * for exercises this device knows. Null when the file is not an Abitus-D sets CSV.
         */
        suspend fun importSets(uri: Uri): ImportResult? =
            withContext(Dispatchers.IO) {
                val text =
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() }
                        ?: return@withContext null
                if (text.length > MAX_IMPORT_CHARS) return@withContext null
                val batch = SetsCsv.read(text, System.currentTimeMillis()) ?: return@withContext null
                val dao = database.sessionDao()
                val known = database.libraryDao().existingIds(batch.exercises.map { it.exerciseId }.distinct()).toSet()
                val sessions = batch.sessions.filter { dao.session(it.id) == null }
                val exercises = batch.exercises.filter { it.exerciseId in known && dao.sessionExercise(it.id) == null }
                val validRows =
                    batch.exercises
                        .filter { it.exerciseId in known }
                        .map { it.id }
                        .toSet()
                val sets = batch.sets.filter { it.sessionExerciseId in validRows && dao.set(it.id) == null }
                // Parents first; ids make a repeated import after an interruption safe.
                dao.upsertSessions(sessions)
                dao.upsertSessionExercises(exercises)
                dao.upsertSets(sets)
                syncScheduler.requestSync()
                ImportResult(sessions.size, sets.size, batch.skipped + batch.sets.size - sets.size)
            }

        private suspend fun write(
            uri: Uri,
            bytes: suspend () -> ByteArray,
        ) = withContext(Dispatchers.IO) {
            val data = bytes()
            context.contentResolver.openOutputStream(uri)?.use { it.write(data) } ?: error("no output")
        }

        private companion object {
            const val SHORT_ID = 8
            const val MAX_IMPORT_CHARS = 20_000_000
        }
    }
