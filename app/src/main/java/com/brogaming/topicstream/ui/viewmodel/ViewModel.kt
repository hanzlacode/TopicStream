package com.brogaming.topicstream.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brogaming.topicstream.data.FirebaseRepository
import com.brogaming.topicstream.data.model.HistoryEntity
import com.brogaming.topicstream.data.model.SessionEntity
import com.brogaming.topicstream.data.model.VideoEntity
import com.brogaming.topicstream.data.repository.UserDataRepository
import com.brogaming.topicstream.data.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.sql.Date

@HiltViewModel
class ViewModel @Inject constructor(
    private val videoRepository: VideoRepository,
    private val userRepository: UserDataRepository,
    private val firebaseRepository: FirebaseRepository
) : ViewModel() {
    var category by mutableStateOf("")


     fun getVideosIfNeeded(context: Context) {
             viewModelScope.launch {
                 category = userRepository.getUser()?.category ?: "Study"
                 Log.d("firebaseDebug","Loaded category: $category")
                 firebaseRepository.fetchCategoryVideosIfNeeded(context, category)
         }
    }

    fun signUpUser(category: String) { viewModelScope.launch {    Log.d("Category","Runs"); userRepository.signupUser(category) }  }
    fun getUser() = viewModelScope.launch { category = userRepository.getUser()?.category ?: "Study" }
    private val _videos = MutableStateFlow<List<VideoEntity>>(emptyList())
    val videos: StateFlow<List<VideoEntity>> = _videos

    fun loadVideos() {
        viewModelScope.launch {
            try {
                val category = userRepository.getUser()?.category ?: "Study"
                // Get data from local DB or JSON
                val allVideos = videoRepository.getAllVideos(category)
                _videos.value = allVideos
//                _videos.value = allVideos.filter {
//                    Log.d("ui/ux", "videos view model home ${it.title}")
//                    it.category.equals(category, ignoreCase = true) }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun saveWatchLater(id: String) = viewModelScope.launch { userRepository.addToWatchLater(id) }
    fun saveFavorite(id: String) = viewModelScope.launch { userRepository.addToFavorites(id) }
     fun saveHistory(id:String,second: Float){
        viewModelScope.launch {
        userRepository.saveHistory(id,second)
        Log.d("YouTubePlayer", "Save History clicked. Current: $id $second")}
    }
    suspend fun getHistoryById(id: String): HistoryEntity? =
        userRepository.getHistoryById(id)


    suspend fun addWatchTime(date:String,second: Long){
        userRepository.addWatchTime(date,second)
    }

    suspend fun updateVideoStats(id: String, second:Long){
        userRepository.updateVideoStats(id,second)
        Log.d("YouTubePlayer", "saved Video Stats. Current: $id $second")
    }


    private var currentSessionStart: Long? = null

    fun startSession() {
        viewModelScope.launch {
            currentSessionStart = userRepository.startSession()
        }
    }

    fun endSession() {
        viewModelScope.launch {
            currentSessionStart?.let { start ->
                userRepository.endSession(start)
            }
        }
    }

    fun getDailyUsageByDate(date: String) = viewModelScope.launch {
            userRepository.getDailyUsageByDate(date)
        }

    private val _todayMinutes = MutableStateFlow(0)
    val todayMinutes: StateFlow<Int> = _todayMinutes

    fun loadToday() {
        viewModelScope.launch {
            val date = getTodayDate()
            val data = userRepository.getDailyUsageByDate(date)
            _todayMinutes.value = ((data?.watchSeconds ?: 0L) / 60).toInt()
        }
    }

    private val _weeklyUsage = MutableStateFlow<List<Int>>(emptyList())
    val weeklyUsage: StateFlow<List<Int>> = _weeklyUsage

    fun loadWeekly() {
        viewModelScope.launch {
            val list = userRepository.getLast7Days()
            _weeklyUsage.value = list.map { (it.watchSeconds / 60).toInt() }
        }
    }

    private val _categoryBreakdown = MutableStateFlow<List<Pair<String, Int>>>(emptyList())
    val categoryBreakdown: StateFlow<List<Pair<String, Int>>> = _categoryBreakdown

    fun loadCategoryBreakdown() {
        viewModelScope.launch {
            _categoryBreakdown.value = userRepository.getCategoryBreakdownLast7Days()
        }
    }

    fun getTodayUsage(onResult: (Long) -> Unit) {
        viewModelScope.launch {
            val total = userRepository.getTodayUsage()
            onResult(total)
        }
    }

    private val _sessionsToday = MutableStateFlow<List<SessionEntity>>(emptyList())
    val sessionsToday: StateFlow<List<SessionEntity>> = _sessionsToday

    fun loadSessionsToday() {
        viewModelScope.launch {
            _sessionsToday.value = userRepository.getTodaySessions()  // from Room
        }
    }


    private val _historyToday = MutableStateFlow<List<HistoryEntity>>(emptyList())
    val historyToday = _historyToday

    fun loadTodayHistory() {
        viewModelScope.launch {
            _historyToday.value = userRepository.getTodayHistory()
        }
    }



    private val _history = MutableStateFlow<List<VideoEntity>>(emptyList())
    val history = _history

    private val _watchLater = MutableStateFlow<List<VideoEntity>>(emptyList())
    val watchLater = _watchLater

    private val _favorites = MutableStateFlow<List<VideoEntity>>(emptyList())
    val favorites = _favorites

    fun loadVideoListByType(type: String) {

        viewModelScope.launch {
            when (type) {
                "history" -> _history.value = loadVideosByIds(
                    userRepository.getHistory().map { it.videoId })

                "watchlater" -> _watchLater.value = loadVideosByIds(
                    userRepository.getWatchLater().map { it.videoId })

                "favorite" -> _favorites.value = loadVideosByIds(
                    userRepository.getFavorites().map { it.videoId })
            }
        }
    }


    suspend fun loadVideosByIds(ids: List<String>) = videoRepository.getVideosByIds(ids)

    fun deleteFromListVideo(type: String,videoId:String){
        viewModelScope.launch {
            when(type){
                "history" -> userRepository.removeHistory(videoId)
                "watchlater" -> userRepository.removeWatchLater(videoId)
                "favorite" -> userRepository.removeFavorites(videoId)
            }
        };loadVideoListByType(type)
    }


    fun getTodayDate(): String {
        val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        return formatter.format(java.util.Date())
    }


//    override fun onCleared() {
//        super.onCleared()
//        viewModelScope.launch {
//            userRepository.endSession()
//        }
//    }

}
