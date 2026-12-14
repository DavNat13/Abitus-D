package com.abitusd.app.core.database

import androidx.room3.AutoMigration
import androidx.room3.ColumnTypeConverters
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.Upsert
import com.abitusd.app.core.database.catalog.CatalogWriteDao
import com.abitusd.app.core.database.catalog.DisciplineEntity
import com.abitusd.app.core.database.catalog.DisciplineTextEntity
import com.abitusd.app.core.database.catalog.EquipmentEntity
import com.abitusd.app.core.database.catalog.EquipmentTextEntity
import com.abitusd.app.core.database.catalog.ExerciseEntity
import com.abitusd.app.core.database.catalog.ExerciseEquipmentEntity
import com.abitusd.app.core.database.catalog.ExerciseMuscleEntity
import com.abitusd.app.core.database.catalog.ExerciseRelationEntity
import com.abitusd.app.core.database.catalog.ExerciseTextEntity
import com.abitusd.app.core.database.catalog.LibraryDao
import com.abitusd.app.core.database.catalog.MuscleGroupEntity
import com.abitusd.app.core.database.catalog.MuscleGroupTextEntity
import com.abitusd.app.core.database.catalog.StringListConverter
import com.abitusd.app.core.database.planning.PlanningDao
import com.abitusd.app.core.database.planning.ProgramDayEntity
import com.abitusd.app.core.database.planning.ProgramEntity
import com.abitusd.app.core.database.planning.RoutineEntity
import com.abitusd.app.core.database.planning.RoutineExerciseEntity
import com.abitusd.app.core.database.planning.RoutineGroupEntity
import com.abitusd.app.core.database.planning.SessionGroupEntity
import com.abitusd.app.core.database.planning.ScheduledWorkoutEntity
import com.abitusd.app.core.database.session.ActiveSessionEntity
import com.abitusd.app.core.database.session.SessionDao
import com.abitusd.app.core.database.session.SessionExerciseEntity
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.core.database.session.WorkoutSessionEntity

/**
 * Local source of truth (09b-FRONTEND-OFFLINE-SYNC.md). v2: catalog and own exercises;
 * v3: planning. Schemas are exported to app/schemas.
 */
@Database(
    entities = [
        SyncStateEntity::class,
        com.abitusd.app.core.database.athlete.AthleteProfileEntity::class,
        com.abitusd.app.core.database.clock.ExerciseFavoriteEntity::class,
        com.abitusd.app.core.database.clock.TimerProfileEntity::class,
        com.abitusd.app.core.database.clock.ClockStateEntity::class,
        com.abitusd.app.core.database.progress.BodyMeasurementEntity::class,
        com.abitusd.app.core.database.progress.AssessmentEntity::class,
        com.abitusd.app.core.database.progress.TrainingPauseEntity::class,
        com.abitusd.app.core.database.progress.GoalEntity::class,
        DisciplineEntity::class,
        DisciplineTextEntity::class,
        MuscleGroupEntity::class,
        MuscleGroupTextEntity::class,
        EquipmentEntity::class,
        EquipmentTextEntity::class,
        ExerciseEntity::class,
        ExerciseTextEntity::class,
        ExerciseMuscleEntity::class,
        ExerciseEquipmentEntity::class,
        ExerciseRelationEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        RoutineGroupEntity::class,
        SessionGroupEntity::class,
        ProgramEntity::class,
        ProgramDayEntity::class,
        ScheduledWorkoutEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        SetEntity::class,
        ActiveSessionEntity::class,
        com.abitusd.app.core.database.planning.ProgramBlockEntity::class,
        com.abitusd.app.core.database.planning.BlockSubstitutionEntity::class,
        com.abitusd.app.core.database.planning.MuscleTargetEntity::class,
        com.abitusd.app.core.database.cardio.CardioTrackEntity::class,
        com.abitusd.app.core.database.cardio.GpsPointEntity::class,
        com.abitusd.app.core.database.cardio.ActiveCardioEntity::class,
        com.abitusd.app.core.database.cardio.ActiveWeatherEntity::class,
        com.abitusd.app.core.database.cardio.ShoeEntity::class,
    ],
    version = 25,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5), AutoMigration(from = 5, to = 6), AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8), AutoMigration(from = 8, to = 9), AutoMigration(from = 9, to = 10),
        AutoMigration(from = 10, to = 11), AutoMigration(from = 11, to = 12), AutoMigration(from = 12, to = 13),
        AutoMigration(from = 13, to = 14), AutoMigration(from = 14, to = 15), AutoMigration(from = 15, to = 16),
        AutoMigration(from = 16, to = 17), AutoMigration(from = 17, to = 18), AutoMigration(from = 18, to = 19),
        AutoMigration(from = 19, to = 20), AutoMigration(from = 20, to = 21), AutoMigration(from = 21, to = 22),
        AutoMigration(from = 22, to = 23), AutoMigration(from = 23, to = 24), AutoMigration(from = 24, to = 25),
    ],
)
@ColumnTypeConverters(StringListConverter::class)
// One abstract accessor per DAO is how Room exposes them; the count grows with the schema.
@Suppress("TooManyFunctions")
abstract class AbitusDatabase : RoomDatabase() {
    abstract fun athleteDao(): com.abitusd.app.core.database.athlete.AthleteDao
    abstract fun clockDao(): com.abitusd.app.core.database.clock.ClockDao
    abstract fun progressDao(): com.abitusd.app.core.database.progress.ProgressDao
    abstract fun measurementDao(): com.abitusd.app.core.database.progress.MeasurementDao
    abstract fun assessmentDao(): com.abitusd.app.core.database.progress.AssessmentDao
    abstract fun goalDao(): com.abitusd.app.core.database.progress.GoalDao
    abstract fun cardioDao(): com.abitusd.app.core.database.cardio.CardioDao
    abstract fun shoeDao(): com.abitusd.app.core.database.cardio.ShoeDao
    abstract fun syncStateDao(): SyncStateDao
    abstract fun catalogWriteDao(): CatalogWriteDao
    abstract fun libraryDao(): LibraryDao
    abstract fun planningDao(): PlanningDao
    abstract fun groupDao(): com.abitusd.app.core.database.planning.GroupDao
    abstract fun sessionDao(): SessionDao
    abstract fun periodizationDao(): com.abitusd.app.core.database.planning.PeriodizationDao
    abstract fun workoutHistoryDao(): com.abitusd.app.core.database.session.WorkoutHistoryDao
    abstract fun healthResealDao(): HealthResealDao

    companion object {
        const val NAME = "abitusd.db"
    }
}

/** Key value pairs of the sync engine: pull cursor, catalog version. */
@Entity(tableName = "sync_state")
data class SyncStateEntity(
    @PrimaryKey val key: String,
    val value: String,
)

@Dao
interface SyncStateDao {
    @Query("SELECT value FROM sync_state WHERE `key` = :key")
    suspend fun get(key: String): String?

    @Upsert
    suspend fun put(entity: SyncStateEntity)

    @Query("DELETE FROM sync_state")
    suspend fun clear()
}
