package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HubDao {

    @Query("SELECT * FROM game_entries ORDER BY lastPlayedAtMs DESC, displayTitle ASC")
    fun observeAllEntries(): Flow<List<GameEntryEntity>>

    @Query("SELECT * FROM game_entries WHERE packageName = :packageName LIMIT 1")
    suspend fun getEntryByPackage(packageName: String): GameEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: GameEntryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEntriesIgnore(entries: List<GameEntryEntity>)

    @Update
    suspend fun updateEntry(entry: GameEntryEntity)

    @Query("UPDATE game_entries SET isHidden = 0 WHERE isHidden = 1")
    suspend fun restoreAllHidden()

    @Query(
        "UPDATE game_entries SET totalPlaytimeMs = totalPlaytimeMs + :durationMs, " +
            "launchCount = launchCount + 1, lastPlayedAtMs = :endedAtMs " +
            "WHERE packageName = :packageName"
    )
    suspend fun recordSessionStats(packageName: String, durationMs: Long, endedAtMs: Long)

    @Query("SELECT * FROM game_sessions ORDER BY startedAtMs DESC LIMIT 60")
    fun observeRecentSessions(): Flow<List<GameSessionEntity>>

    @Query("SELECT * FROM game_sessions WHERE startedAtMs >= :sinceMs ORDER BY startedAtMs ASC")
    fun observeSessionsSince(sinceMs: Long): Flow<List<GameSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: GameSessionEntity)

    @Query("DELETE FROM game_sessions")
    suspend fun clearAllSessions()

    @Query("UPDATE game_entries SET totalPlaytimeMs = 0, launchCount = 0, lastPlayedAtMs = 0")
    suspend fun resetAllPlaytimeStats()
}
