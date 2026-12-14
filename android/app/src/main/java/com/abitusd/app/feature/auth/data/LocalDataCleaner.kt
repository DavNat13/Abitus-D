package com.abitusd.app.feature.auth.data

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.sync.SyncScheduler
import com.abitusd.app.feature.clock.data.ClockStore
import com.abitusd.app.feature.library.data.OwnExerciseRepository
import javax.inject.Inject
import javax.inject.Singleton

/** Deletes every user row on the device at sign-out; the catalog stays. */
@Singleton
class LocalDataCleaner
    @Inject
    constructor(
        private val database: AbitusDatabase,
        private val ownExercises: OwnExerciseRepository,
        private val syncScheduler: SyncScheduler,
        private val clockStore: ClockStore,
        private val shareCache: ShareCache,
        private val healthKeys: com.abitusd.app.core.security.HealthKeys,
        private val appLock: com.abitusd.app.core.security.AppLock,
        @param:dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context,
    ) {
        suspend fun clear() {
            syncScheduler.cancel()
            ownExercises.clear()
            database.planningDao().clearAll()
            database.sessionDao().run {
                clearActive()
                clearSets()
                clearSessionExercises()
                clearSessions()
            }
            database.periodizationDao().run {
                clearBlocks()
                clearSubstitutions()
                clearTargets()
            }
            database.athleteDao().clear()
            database.measurementDao().clear()
            database.assessmentDao().run {
                clearAssessments()
                clearPauses()
            }
            database.goalDao().clear()
            database.cardioDao().run {
                clearActive()
                clearPoints()
                clearWeather()
                clearTracks()
            }
            database.shoeDao().clearShoes()
            database.clockDao().run {
                clearFavorites()
                clearProfiles()
            }
            clockStore.clearAll()
            database.syncStateDao().clear()
            shareCache.clear()
            healthKeys.clear()
            appLock.setEnabled(false)
            // The weekly backup folder belonged to this account; stop writing there.
            com.abitusd.app.feature.data.data.BackupWorker
                .cancel(context)
            runCatching {
                com.abitusd.app.feature.data.data.BackupFolder
                    .set(context, null)
            }
        }
    }
