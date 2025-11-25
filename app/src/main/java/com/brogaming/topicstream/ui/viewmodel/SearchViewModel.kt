package com.brogaming.topicstream.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brogaming.topicstream.data.model.VideoEntity
import com.brogaming.topicstream.data.repository.UserDataRepository
import com.brogaming.topicstream.data.repository.VideoRepository
import com.brogaming.tsagent.embedding.EmbeddingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val TAG = "SearchVM"

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val videoRepo: VideoRepository,
    private val embedRepo: EmbeddingRepository,
    private val userRepo: UserDataRepository,
) : ViewModel() {

    private val _videos = MutableStateFlow<List<VideoEntity>>(emptyList())
    val videos: StateFlow<List<VideoEntity>> = _videos

    private var fullList: List<VideoEntity> = emptyList()
    private val loadingState = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = loadingState

    fun loadVideos() {
        if (fullList.isNotEmpty()) return // prevent reload

        viewModelScope.launch {
            loadingState.value = true
            try {
                val category = userRepo.getUser()?.category ?: "Study"
                fullList = videoRepo.getAllVideos(category)
                _videos.value = fullList
            } catch (e: Exception) {
                Log.e(TAG, "Load error: ${e.message}")
            } finally {
                loadingState.value = false
            }
        }
    }

    fun resetSearch() {
        _videos.value = fullList
    }

    fun search(query: String) {
        viewModelScope.launch(Dispatchers.IO) {

            val q = query.trim().lowercase()
            if (q.isEmpty()) {
                resetSearch()
                return@launch
            }

            val embedding = embedRepo.embedVideoText(query, null, null)
            val queryVector = toVector(embedding)

            val vectorResults = mutableListOf<Pair<VideoEntity, Float>>()

            queryVector?.let { qv ->
                fullList.forEach { video ->
                    val v = extractVector(video) ?: return@forEach
                    val sim = cosineSimilarity(qv, v)
                    vectorResults.add(video to sim)
                }
            }

            val ranked = vectorResults.sortedByDescending { it.second }
            val topScore = ranked.firstOrNull()?.second ?: 0f

            val semanticMatches = if (topScore >= 0.50f) {
                ranked.filter { it.second >= topScore * 0.65 }.map { it.first }
            } else emptyList()

            val keywordMatches = fullList.filter {
                it.title?.contains(q, true) == true ||
                        it.description?.contains(q, true) == true ||
                        it.transcript?.contains(q, true) == true
            }

            _videos.value = (semanticMatches + keywordMatches).distinctBy { it.videoId }
        }
    }

    private fun toVector(any: Any?): FloatArray? = when (any) {
        is FloatArray -> any
        is List<*> -> runCatching { (any as List<Float>).toFloatArray() }.getOrNull()
        else -> null
    }

    private fun extractVector(video: VideoEntity): FloatArray? {
        val raw = video.vector ?: return null
        return when (raw) {
            is FloatArray -> raw
            is List<*> -> runCatching { (raw as List<Float>).toFloatArray() }.getOrNull()
            else -> null
        }
    }

    private fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size) return 0f
        var dot = 0f; var na = 0f; var nb = 0f
        for (i in a.indices) {
            dot += a[i] * b[i]
            na += a[i] * a[i]
            nb += b[i] * b[i]
        }
        return if (na == 0f || nb == 0f) 0f else dot / (kotlin.math.sqrt(na) * kotlin.math.sqrt(nb))
    }
}
