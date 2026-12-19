package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_entries")
data class GameEntryEntity(
    @PrimaryKey val packageName: String,
    val displayTitle: String,
    val isAddedToHub: Boolean = false,
    val isFavorite: Boolean = false,
    val isHidden: Boolean = false,
    val isAutoDetectedGame: Boolean = false,
    val category: String = "app",
    val profile: String = "balanced",
    val coverTheme: String = "none",
    val customCoverUri: String? = null,
    val muteOnLaunch: Boolean = false,
    val isHeroPinned: Boolean = false,
    val heroOrder: Int = 999,
    val totalPlaytimeMs: Long = 0L,
    val launchCount: Int = 0,
    val lastPlayedAtMs: Long = 0L,
    val installedAtMs: Long = 0L
)

@Entity(tableName = "game_sessions")
data class GameSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val packageName: String,
    val appLabel: String,
    val startedAtMs: Long,
    val durationMs: Long,
    val profileUsed: String
)
