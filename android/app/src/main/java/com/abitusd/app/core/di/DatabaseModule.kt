package com.abitusd.app.core.di

import android.content.Context
import androidx.room3.Room
import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.SyncStateDao
import com.abitusd.app.core.database.catalog.CatalogWriteDao
import com.abitusd.app.core.database.catalog.LibraryDao
import com.abitusd.app.core.database.planning.PlanningDao
import com.abitusd.app.core.security.DatabaseEncryption
import com.abitusd.app.core.security.TokenCipher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.zetetic.database.sqlcipher.driver.SQLCipherDriver
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun database(
        @ApplicationContext context: Context,
        cipher: TokenCipher,
    ): AbitusDatabase {
        // Encrypted at rest with SQLCipher (Phase 9); the passphrase never leaves the Keystore wrap.
        val password = DatabaseEncryption.prepare(context, AbitusDatabase.NAME, cipher)
        return Room
            .databaseBuilder(context, AbitusDatabase::class.java, AbitusDatabase.NAME)
            .setDriver(SQLCipherDriver(password, null, null))
            .build()
    }

    @Provides
    fun syncStateDao(database: AbitusDatabase): SyncStateDao = database.syncStateDao()

    @Provides
    fun catalogWriteDao(database: AbitusDatabase): CatalogWriteDao = database.catalogWriteDao()

    @Provides
    fun libraryDao(database: AbitusDatabase): LibraryDao = database.libraryDao()

    @Provides
    fun planningDao(database: AbitusDatabase): PlanningDao = database.planningDao()

    @Provides
    fun sessionDao(database: AbitusDatabase): com.abitusd.app.core.database.session.SessionDao = database.sessionDao()

    @Provides
    fun periodizationDao(database: AbitusDatabase): com.abitusd.app.core.database.planning.PeriodizationDao =
        database.periodizationDao()

    @Provides
    fun workoutHistoryDao(database: AbitusDatabase): com.abitusd.app.core.database.session.WorkoutHistoryDao =
        database.workoutHistoryDao()
}
