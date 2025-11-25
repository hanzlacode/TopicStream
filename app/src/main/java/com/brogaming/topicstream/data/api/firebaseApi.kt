package com.brogaming.topicstream.data.api
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.brogaming.topicstream.data.model.VideoEntity
import com.google.firebase.firestore.FirebaseFirestore
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

@Singleton
class FirebaseApiImpl @Inject constructor(): FirebaseApi {

    override suspend fun fetchCategoryVideosIfNeeded(context: Context, category: String): List<VideoEntity> {
        val prefs: SharedPreferences = context.getSharedPreferences("prefs", Context.MODE_PRIVATE)
        val lastFetch = prefs.getLong("last_fetch_time_$category", 0)
        val currentTime = System.currentTimeMillis()
        return if (currentTime - lastFetch >= TimeUnit.HOURS.toMillis(6)) {
            val videos = fetchCategoryVideos(category)
            Log.d("firebaseDebug","$lastFetch $videos $category")
            prefs.edit().putLong("last_fetch_time_$category", currentTime).apply()
            videos
        } else {
            emptyList()
        }
    }

    suspend fun fetchCategoryVideos(category: String): List<VideoEntity> {
        val db = FirebaseFirestore.getInstance()

        val result = db.collection("videos")
            .whereGreaterThanOrEqualTo("category", category)
            .whereLessThan("category", category + "\uF7FF")
            .get()
            .await()

        return result.documents.map { doc ->
            VideoEntity(
                videoId = doc.id,
                title = doc.getString("title") ?: "",
                description = doc.getString("description"),
                thumbnailUrl = doc.getString("thumbnailUrl") ?: "",
                category = doc.getString("category") ?: "",
                tags = doc.get("tags") as? List<String>,
                channelName = doc.getString("channelName"),
                uploadDate = doc.getString("uploadDate"),
                submittedBy = doc.getString("submittedBy"),
                transcript = doc.getString("transcript"),
                vector = (doc.get("vector") as? List<Double>)?.map { it.toFloat() },
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
            )
        }
    }

}


interface FirebaseApi {
    suspend fun fetchCategoryVideosIfNeeded(context: Context, category: String): List<VideoEntity>
}
