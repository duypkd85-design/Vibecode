package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CarAppShortcutDao {
    @Query("SELECT * FROM car_app_shortcuts ORDER BY isPinned DESC, sortOrder ASC, displayName ASC")
    fun observeAll(): Flow<List<CarAppShortcutEntity>>

    @Query("SELECT * FROM car_app_shortcuts WHERE isPinned = 1 ORDER BY sortOrder ASC, displayName ASC")
    fun observePinned(): Flow<List<CarAppShortcutEntity>>

    @Query("SELECT * FROM car_app_shortcuts WHERE isPinned = 1 ORDER BY sortOrder ASC, displayName ASC")
    suspend fun getPinnedSnapshot(): List<CarAppShortcutEntity>

    @Query("SELECT * FROM car_app_shortcuts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CarAppShortcutEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(shortcut: CarAppShortcutEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(shortcuts: List<CarAppShortcutEntity>)

    @Update
    suspend fun update(shortcut: CarAppShortcutEntity)

    @Query("UPDATE car_app_shortcuts SET isPinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean)

    @Query("UPDATE car_app_shortcuts SET safetyTier = :tier WHERE id = :id")
    suspend fun setSafetyTier(id: String, tier: String)

    @Query("UPDATE car_app_shortcuts SET sortOrder = :order WHERE id = :id")
    suspend fun setSortOrder(id: String, order: Int)

    @Query("UPDATE car_app_shortcuts SET usageCount = usageCount + 1, lastUsedAt = :timestamp WHERE id = :id")
    suspend fun recordUsage(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM car_app_shortcuts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM car_app_shortcuts")
    suspend fun count(): Int
}

@Dao
interface DriveProfileDao {
    @Query("SELECT * FROM drive_profiles ORDER BY id ASC")
    fun observeAll(): Flow<List<DriveProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(profiles: List<DriveProfileEntity>)

    @Query("SELECT COUNT(*) FROM drive_profiles")
    suspend fun count(): Int
}

@Dao
interface ConnectionLogDao {
    @Query("SELECT * FROM connection_logs ORDER BY timestamp DESC LIMIT 30")
    fun observeRecent(): Flow<List<ConnectionLogEntity>>

    @Insert
    suspend fun insert(log: ConnectionLogEntity)

    @Query("DELETE FROM connection_logs")
    suspend fun clearAll()
}

@Dao
interface SplitPairDao {
    @Query("SELECT * FROM split_pairs ORDER BY sortOrder ASC, createdAt DESC")
    fun observeAll(): Flow<List<SplitPairEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(pair: SplitPairEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(pairs: List<SplitPairEntity>)

    @Query("UPDATE split_pairs SET usageCount = usageCount + 1 WHERE id = :id")
    suspend fun recordUsage(id: String)

    @Query("DELETE FROM split_pairs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM split_pairs")
    suspend fun count(): Int
}
