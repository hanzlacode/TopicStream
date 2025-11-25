package com.brogaming.topicstream.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watch_later")
data class WatchLaterEntity(
    @PrimaryKey val videoId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val videoId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey val videoId: String,
    val lastSecond: Float,
    val lastWatchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_usage")
data class DailyUsageEntity(
    @PrimaryKey val date: String, // "2025-11-14"
    val watchSeconds: Long
)

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // like "2025-11-15"
    val startTime: Long,
    val endTime: Long,
    val category:String
)

@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey val id: Int = 0,
    val category:String = "Study"
)

@Entity(tableName = "video_stats")
data class VideoStatEntity(
    @PrimaryKey val videoId: String,
    val totalWatchSeconds: Long,
    val lastUpdated: Long = System.currentTimeMillis()
)
