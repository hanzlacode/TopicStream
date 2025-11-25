package com.brogaming.topicstream.ui.screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.brogaming.topicstream.data.model.VideoEntity
import com.brogaming.topicstream.ui.viewmodel.ViewModel
import kotlin.math.roundToInt


@SuppressLint("UnrememberedMutableState")
@Composable
fun VideosListScreen(
    navController: NavHostController,
    type: String
) {
    val viewModel: ViewModel = hiltViewModel()

    // Load only once per type
    LaunchedEffect(type) {
        viewModel.loadVideoListByType(type)
    }

    // Observe proper state based on type
    val videos by when (type) {
        "history" -> viewModel.history.collectAsState()
        "watchlater" -> viewModel.watchLater.collectAsState()
        "favorite" -> viewModel.favorites.collectAsState()
        else -> mutableStateOf(emptyList())
    }

    Column(modifier = Modifier.fillMaxSize()) {

        Text(
            text = type.uppercase(),
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.headlineSmall
        )

        if (videos.isEmpty()) {
            EmptyState()
        } else {
            LazyColumn {
                items(
                    items = videos,
                    key = { it.videoId }
                ) { video ->
                    SmallVideoRow(
                        video = video,
                        onClick = { navController.navigate("videoPlayer/${video.videoId}") },
                        onDelete = { viewModel.deleteFromListVideo(type, video.videoId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("No videos added yet.")
    }
}


@Composable
fun SmallVideoRow(
    video: VideoEntity,
    onClick: (String) -> Unit,
    onDelete: (VideoEntity) -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }

    val animatedOffsetX by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = tween(200),
        label = "swipe"
    )

    val deleteThreshold = -200f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(video.videoId) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()

                        // allow only left swiping
                        val newValue = offsetX + dragAmount
                        if (newValue <= 0) offsetX = newValue
                    },
                    onDragEnd = {
                        if (offsetX < deleteThreshold) {
                            offsetX = -1000f
                            onDelete(video)
                        } else {
                            offsetX = 0f
                        }
                    }
                )
            }
    ) {
        // Background delete area
        if (animatedOffsetX < 0) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Red),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(end = 20.dp)
                )
            }
        }

        // Foreground content
        Row(
            modifier = Modifier
                .offset { IntOffset(animatedOffsetX.roundToInt(), 0) }
                .fillMaxWidth()
                .clickable { onClick(video.videoId) }
                .padding(12.dp)
        ) {
            Image(
                painter = rememberAsyncImagePainter(video.thumbnailUrl),
                contentDescription = null,
                modifier = Modifier
                    .width(150.dp)
                    .height(90.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(video.title, fontWeight = FontWeight.SemiBold, maxLines = 2)
                video.channelName?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
                video.uploadDate?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
