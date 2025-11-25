package com.brogaming.topicstream.data.repository


import android.util.Log
import com.brogaming.topicstream.data.db.VideoDao
import com.brogaming.topicstream.data.model.VideoEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoRepository @Inject constructor(
    private val videoDao: VideoDao,
    private val firestore: FirebaseFirestore
) {

    suspend fun syncVideos(category: String) {
        val count = videoDao.countVideos(category)

        if (count > 0) {
            Log.d("Sync", "Local data available — no fetch required")
            return
        }

        Log.d("Sync", "Fetching from Firebase...")

        val result = firestore.collection("videos")
            .whereEqualTo("category", category)
            .get()
            .await()

        val videos = result.toObjects(VideoEntity::class.java)

        videoDao.insertVideos(videos)

        Log.d("Sync", "Downloaded and stored ${videos.size} videos")
    }
    suspend fun insertVideos(videos:List<VideoEntity>) = videoDao.insertVideos(videos)
    suspend fun getAllVideos(category: String): List<VideoEntity> {

        val local = videoDao.getAllVideos(category)
        // Optional: fallback to asset or remote if DB is empty
        Log.d("ui/ux", "videos repo running ")

        return if (!local.isEmpty()) {
            local
        } else {
            emptyList()
        }
    }

    suspend fun getVideosByIds(ids: List<String>): List<VideoEntity> {
        return videoDao.getVideosByIds(ids)
    }

    suspend fun insertVideo(video: VideoEntity) {
        videoDao.insertVideo(video)
        Log.d("ui/ux", "videos repo title:${video?.title} id:${video?.videoId}")

    }

    suspend fun clearVideos() {
        videoDao.clearAll()
    }
}
