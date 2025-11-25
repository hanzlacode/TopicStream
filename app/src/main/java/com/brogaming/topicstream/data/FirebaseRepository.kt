package com.brogaming.topicstream.data

import android.util.Log
import com.brogaming.topicstream.data.api.FirebaseApi
import com.brogaming.topicstream.data.repository.VideoRepository
import jakarta.inject.Singleton
import javax.inject.Inject

@Singleton
class FirebaseRepository @Inject constructor(
//    private val api: YouTubeApiService,
    private val VideoRepository: VideoRepository,
    private val firebase: FirebaseApi
) {
    suspend fun fetchCategoryVideosIfNeeded(context: android.content.Context,category:String){
        val videos = firebase.fetchCategoryVideosIfNeeded(context, category)
        Log.d("firebaseDebug","repos $videos $category")
        VideoRepository.insertVideos(videos)
    }
//    suspend fun getVideosByQuery(query: String) = withContext(Dispatchers.IO) {
//        api.searchVideos(query = query)
//    }
}

