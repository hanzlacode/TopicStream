package com.brogaming.topicstream.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val videoId: String,
    val title: String,
    val description: String?,
    val thumbnailUrl: String,
    val category: String,
    val tags: List<String>?,       // stored via TypeConverter (JSON)
    val channelName: String?,
    val uploadDate: String?,
    val submittedBy: String?,
    val transcript: String?,       // full transcript text (nullable)
    val vector: List<Float>? = null,   // vector embedding (nullable) -> stored via TypeConverter (JSON/array)
    val createdAt: Long
)