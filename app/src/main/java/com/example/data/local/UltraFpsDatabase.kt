package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "boost_sessions")
data class BoostSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestampMs: Long,
    val targetGameName: String,
    val profileApplied: String,
    val beforeAvailRamMb: Long,
    val afterAvailRamMb: Long,
    val beforeTempC: Float,
    val afterTempC: Float,
    val beforePingMs: Int?,
    val afterPingMs: Int?,
    val beforeThermal: String,
    val refreshRateHz: Float,
    val summaryEn: String,
    val summaryBn: String
)

@Entity(tableName = "detected_games")
data class DetectedGameEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val isPriority: Boolean,
    val categoryLabel: String,
    val isKnownEsports: Boolean,
    val versionName: String,
    val launchCount: Int = 0,
    val lastLaunchedMs: Long = 0L
)

@Dao
interface UltraFpsDao {
    @Query("SELECT * FROM boost_sessions ORDER BY timestampMs DESC LIMIT 30")
    fun observeBoostSessions(): Flow<List<BoostSessionEntity>>

    @Insert
    suspend fun insertBoostSession(session: BoostSessionEntity): Long

    @Query("DELETE FROM boost_sessions")
    suspend fun clearBoostSessions()

    @Query("SELECT * FROM detected_games ORDER BY isPriority DESC, isKnownEsports DESC, appName ASC")
    fun observeGames(): Flow<List<DetectedGameEntity>>

    @Query("SELECT * FROM detected_games")
    suspend fun getAllGamesOnce(): List<DetectedGameEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGames(games: List<DetectedGameEntity>)

    @Query("UPDATE detected_games SET launchCount = launchCount + 1, lastLaunchedMs = :timestampMs WHERE packageName = :packageName")
    suspend fun recordGameLaunch(packageName: String, timestampMs: Long)

    @Query("DELETE FROM detected_games WHERE packageName NOT IN (:activePackages)")
    suspend fun pruneUninstalledGames(activePackages: List<String>)

    @Query("DELETE FROM detected_games")
    suspend fun clearGames()
}

@Database(
    entities = [BoostSessionEntity::class, DetectedGameEntity::class],
    version = 1,
    exportSchema = false
)
abstract class UltraFpsDatabase : RoomDatabase() {
    abstract fun dao(): UltraFpsDao

    companion object {
        @Volatile
        private var instance: UltraFpsDatabase? = null

        fun getInstance(context: Context): UltraFpsDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    UltraFpsDatabase::class.java,
                    "ultra_fps_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    instance = it
                }
            }
        }
    }
}
