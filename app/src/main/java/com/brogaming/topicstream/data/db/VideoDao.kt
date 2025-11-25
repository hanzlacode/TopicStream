package com.brogaming.topicstream.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.brogaming.topicstream.data.model.VideoEntity

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos WHERE category LIKE :category || '%'")
    suspend fun getAllVideos(category: String): List<VideoEntity>

    @Query("SELECT COUNT(*) FROM videos WHERE category = :category")
    suspend fun countVideos(category: String): Int

    @Query("SELECT * FROM videos WHERE videoId IN (:ids)")
    suspend fun getVideosByIds(ids: List<String>): List<VideoEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<VideoEntity>)  // ✅ Add bulk insert


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: VideoEntity)   // ✅ non-null

    @Query("DELETE FROM videos")
    suspend fun clearAll()
}
