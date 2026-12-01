package com.abitusd.app.core.database.cardio

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Upsert
import com.abitusd.app.core.database.planning.SyncRow
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/** Running shoe (11c Calzado, migration 022). Distance in m: start distance plus its tracks. */
@Serializable
@Entity(tableName = "shoes", indices = [Index("dirty")])
data class ShoeEntity(
    @PrimaryKey override val id: String,
    val name: String,
    val startDistanceM: Double = 0.0,
    val retired: Boolean = false,
    override val updatedAt: Long,
    override val deletedAt: Long? = null,
    override val dirty: Boolean = false,
) : SyncRow

/** Meters covered by each shoe in its tracks. */
data class ShoeDistance(
    val shoeId: String,
    val meters: Double,
)

@Dao
interface ShoeDao {
    @Upsert suspend fun upsertShoes(rows: List<ShoeEntity>)

    @Query("SELECT * FROM shoes WHERE deletedAt IS NULL ORDER BY retired, name")
    fun shoes(): Flow<List<ShoeEntity>>

    @Query(
        "SELECT shoeId, SUM(distanceM) AS meters FROM cardio_tracks " +
            "WHERE deletedAt IS NULL AND shoeId IS NOT NULL GROUP BY shoeId",
    )
    fun distances(): Flow<List<ShoeDistance>>

    @Query("SELECT * FROM shoes WHERE id = :id")
    suspend fun findShoe(id: String): ShoeEntity?

    @Query("SELECT * FROM shoes WHERE dirty = 1")
    suspend fun dirtyShoes(): List<ShoeEntity>

    @Query("UPDATE shoes SET dirty = 0 WHERE id = :id AND updatedAt = :at")
    suspend fun cleanShoe(
        id: String,
        at: Long,
    )

    @Query("DELETE FROM shoes")
    suspend fun clearShoes()
}
