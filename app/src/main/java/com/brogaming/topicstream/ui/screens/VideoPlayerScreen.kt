@file:OptIn(ExperimentalMaterial3Api::class)

package com.brogaming.topicstream.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.os.Build
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.brogaming.topicstream.ui.components.VideoCard
import com.brogaming.topicstream.ui.components.YouTubePlayerWrapper
import com.brogaming.topicstream.ui.viewmodel.ViewModel
//import com.brogaming.topicstream.player.YouTubePlayerWrapper
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import kotlinx.coroutines.delay
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun VideoPlayerScreen(
    navController: NavHostController,
    videoId: String,
    onFullscreenChange: (Boolean) -> Unit
) {
    val viewModel: ViewModel = hiltViewModel()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    var currentVideoId by rememberSaveable { mutableStateOf(videoId) }
    var isDescExpanded by remember { mutableStateOf(false) }
    var isFullscreen by rememberSaveable { mutableStateOf(false) }

    var initSecond by rememberSaveable { mutableStateOf(0F) }


    LaunchedEffect(Unit) {
        viewModel.loadVideos()
        initSecond= viewModel.getHistoryById(videoId)?.lastSecond ?: 0F
    }

    // Immediately notify parent of fullscreen changes
    LaunchedEffect(isFullscreen) {
        Log.d("VideoPlayerScreen", "Fullscreen changed to: $isFullscreen")
        onFullscreenChange(isFullscreen)
    }

    val videos by viewModel.videos.collectAsState()
    val currentVideo = videos.find { it.videoId == currentVideoId }
    val recommendedVideos = videos.filter { it.videoId != currentVideoId }.take(10)

    if (currentVideo == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Handle back press in fullscreen
    BackHandler(enabled = isFullscreen) {
        Log.d("VideoPlayerScreen", "Back pressed in fullscreen")
        isFullscreen = false
        lockOrientation(context.findActivity(), false)
    }

    // When fullscreen true, we render only the player that fills entire screen
    if (isFullscreen) {
        // Fullscreen-only tree: no scaffold, no padding, no parent constraints
        ProductionYouTubePlayer(
            lifecycleOwner = lifecycleOwner,
            videoId = currentVideoId,
            isFullscreen = true,
            onFullscreenToggle = { fs ->
                Log.d("VideoPlayerScreen", "Fullscreen toggle clicked (fullscreen tree): $fs")
                isFullscreen = fs
                lockOrientation(context.findActivity(), fs)
            },
            initSecond = initSecond
        )
        return
    }

    // Normal UI tree (player + other content)
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Video Player Box (non-fullscreen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            ) {
                ProductionYouTubePlayer(
                    lifecycleOwner = lifecycleOwner,
                    videoId = currentVideoId,
                    isFullscreen = false,
                    onFullscreenToggle = { fs ->
                        Log.d("VideoPlayerScreen", "Fullscreen toggle clicked (normal tree): $fs")
                        isFullscreen = fs
                        lockOrientation(context.findActivity(), fs)
                    },
                    initSecond = initSecond
                )
            }

            // Scrollable content below video
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(2.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    VideoInfoSection(
                        video = currentVideo,
                        isDescExpanded = isDescExpanded,
                        onToggleDesc = { isDescExpanded = !isDescExpanded },
                        onShareClick = { /* TODO: Implement share */ }
                    )
                }

                if (recommendedVideos.isNotEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
//                                .padding(horizontal = 16.dp, vertical = 12.dp)
                            ,
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Up Next",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(12.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    items(recommendedVideos) { recVideo ->
                        VideoCard(
                            navController = navController,
                            video = recVideo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoInfoSection(
    video: com.brogaming.topicstream.data.model.VideoEntity,
    isDescExpanded: Boolean,
    onToggleDesc: () -> Unit,
    onShareClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Text(
            text = video.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = if (isDescExpanded) Int.MAX_VALUE else 2,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!video.channelName.isNullOrBlank()) {
                Text(
                    text = video.channelName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

//            IconButton(
//                onClick = onShareClick,
//                modifier = Modifier
//                    .clip(CircleShape)
//                    .background(MaterialTheme.colorScheme.secondaryContainer)
//            ) {
//                Icon(
//                    imageVector = Icons.Default.Share,
//                    contentDescription = "Share",
//                    tint = MaterialTheme.colorScheme.onSecondaryContainer
//                )
//            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onToggleDesc() }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isDescExpanded) "Description" else "Show Description",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Icon(
                        imageVector = if (isDescExpanded)
                            Icons.Default.KeyboardArrowUp
                        else
                            Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                AnimatedVisibility(visible = isDescExpanded) {
                    Column {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = video.description ?: "No description available.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!isDescExpanded && !video.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = video.description.take(100) + if (video.description.length > 100) "..." else "",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

/**
 * Merged player implementation — uses YouTubePlayerWrapper internally so we get:
 * - MATCH_PARENT layout
 * - addFullscreenListener wiring
 * - safe release
 */
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProductionYouTubePlayer(
    lifecycleOwner: LifecycleOwner,
    videoId: String,
    isFullscreen: Boolean,
    onFullscreenToggle: (Boolean) -> Unit,
    initSecond: Float
) {
    val viewModel: ViewModel = hiltViewModel()
    val context = LocalContext.current
    var isControlsVisible by remember { mutableStateOf(true) }
    var wrapperRef = remember { mutableStateOf<YouTubePlayerWrapper?>(null) }
    var currentSecond by rememberSaveable { mutableStateOf(0F) }
    var lastSavedSecond by remember { mutableStateOf(0f) }
    var resumeApplied by remember { mutableStateOf(false) }

    // Save history once when player loads
    LaunchedEffect(Unit) {
        viewModel.saveHistory(videoId, 0f)
    }

// resume position saving
    LaunchedEffect(currentSecond,resumeApplied) {
        if (!resumeApplied) return@LaunchedEffect
        if (currentSecond > 3f) {
            delay(3000) // throttle
            viewModel.saveHistory(videoId, currentSecond)
        }
    }

// total watch time tracking
    LaunchedEffect(currentSecond) {
        val diff = currentSecond - lastSavedSecond

        if (diff >= 20f) { // save every 20 seconds watched
            viewModel.updateVideoStats(videoId, diff.toLong())
            val today = LocalDate.now().toString()
            viewModel.addWatchTime(today, 20f.toLong())
            lastSavedSecond = currentSecond
        }
    }


    // Auto-hide controls in fullscreen
    LaunchedEffect(isFullscreen, isControlsVisible) {
        if (isFullscreen && isControlsVisible) {
            delay(3000)
            isControlsVisible = false
        }
    }

    AndroidView(
        factory = { ctx ->
            val wrapper = YouTubePlayerWrapper(ctx)
            wrapperRef.value = wrapper

            // Make sure the wrapper/view will actually be MATCH_PARENT in layout
            wrapper.layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            // listen for fullscreen toggle coming from the internal player UI
            wrapper.addFullscreenListener { fs ->
                // pass up to compose
                onFullscreenToggle(fs)
            }

            // load the requested video
//            wrapper.loadVideo(videoId)

            wrapper.playerView.addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                override fun onReady(youTubePlayer: YouTubePlayer) {
                    Log.d("YouTubePlayer", "onReady, cueing video")
                    youTubePlayer.cueVideo(videoId, 0f)
                }

                override fun onStateChange(youTubePlayer: YouTubePlayer, state: PlayerConstants.PlayerState) {
                    if (state == PlayerConstants.PlayerState.VIDEO_CUED) {
                        Log.d("YouTubePlayer", "CUED → seeking to initSecond = $initSecond")
                        youTubePlayer.seekTo(initSecond)
                        resumeApplied = true
                        youTubePlayer.play()
                    }
                }

                override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
                    currentSecond = second
                }
            })


            wrapper
        },
        modifier = Modifier.then(
            if (isFullscreen) Modifier
                .fillMaxSize()
                .background(Color.Black)
            else Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        ),
        update = { wrapper ->
            // if videoId changed, reload
            if (wrapperRef.value != null && wrapperRef.value !== wrapper) wrapperRef.value = wrapper
        }
    )

    // overlay controls (keeps your existing overlay style)
    AnimatedVisibility(
        visible = !isFullscreen || isControlsVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(0.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.7f),
                                Color.Transparent
                            )
                        )
                    )
            )

            IconButton(
                onClick = {
                    onFullscreenToggle(!isFullscreen)
                    Log.d("YouTubePlayer", "Fullscreen button clicked. Current: $isFullscreen")
                    isControlsVisible = true
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(12.dp)
                    .size(48.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = if (isFullscreen)
                        Icons.Default.FullscreenExit
                    else
                        Icons.Default.Fullscreen,
                    contentDescription = if (isFullscreen) "Exit Fullscreen" else "Enter Fullscreen",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }

    // Release when this composable leaves composition
    DisposableEffect(Unit) {
        onDispose {
            wrapperRef.value?.release()
            wrapperRef.value = null
        }
    }
}

private fun lockOrientation(activity: Activity?, fullscreen: Boolean) {
    if (activity == null) return

    activity.requestedOrientation = if (fullscreen) {
        Log.d("Orientation", "Locking to landscape")
        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    } else {
        Log.d("Orientation", "Unlocking orientation")
        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
}

private fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
