//package com.brogaming.topicstream.ui.viewmodel
//
//import androidx.compose.runtime.mutableStateListOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.brogaming.topicstream.data.model.Video
//import com.brogaming.topicstream.data.repository.VideoRepository
//import dagger.hilt.android.lifecycle.HiltViewModel
//import jakarta.inject.Inject
//import kotlinx.coroutines.launch
//
//@HiltViewModel
//class VideoWebViewModel @Inject constructor(
//    private val repository: VideoRepository
//) : ViewModel() {
//
//    private var videos = mutableStateOf()<Video>()
//
//    init {
//        viewModelScope.launch {
//            videos.addAll(repository.getVideo())
//        }
//    }
//
//    fun getVideoById(videoId: String): Video? {
//        return videos.find { it.videoId == videoId }
//    }
//}
