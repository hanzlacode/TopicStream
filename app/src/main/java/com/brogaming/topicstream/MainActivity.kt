package com.brogaming.topicstream

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.brogaming.topicstream.data.ThemePreferences
import com.brogaming.topicstream.ui.components.TopicStreamBottomBar
import com.brogaming.topicstream.ui.screens.DashboardScreen
import com.brogaming.topicstream.ui.screens.HomeScreen
import com.brogaming.topicstream.ui.screens.SettingsScreen
import com.brogaming.topicstream.ui.screens.VideoPlayerScreen
import com.brogaming.topicstream.ui.theme.TopicStreamTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.brogaming.topicstream.ui.screens.SearchScreen
import com.brogaming.topicstream.ui.screens.VideosListScreen
import com.brogaming.topicstream.ui.viewmodel.ViewModel
import com.google.firebase.FirebaseApp

@HiltAndroidApp
class TopicStreamApp : Application()

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var prefs: ThemePreferences
    private val viewModel: ViewModel by viewModels()


    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        FirebaseApp.initializeApp(this)
        viewModel.getUser()
        viewModel.getVideosIfNeeded(applicationContext)
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            AppLifecycleObserver(viewModel)
        )
//        viewModel.startSession()
        viewModel.getTodayUsage { totalData -> Log.d("YouTubePlayer", "Sessions usage: $totalData") }
        prefs = ThemePreferences(this)
//        enableEdgeToEdge()
        val startTheme = runBlocking { prefs.themeFlow.first() }

        setContent {
            var isFullscreen by remember { mutableStateOf(false) }
            val navController = rememberNavController()

            // Handle system UI based on fullscreen state
            LaunchedEffect(isFullscreen) {
                if (isFullscreen) {
                    hideSystemBars(this@MainActivity)
                } else {
                    showSystemBars(this@MainActivity)
                }
            }

            // Reset fullscreen when navigating away from video player
            LaunchedEffect(navController) {
                navController.addOnDestinationChangedListener { _, destination, _ ->
                    val isVideoPlayer = destination.route?.startsWith("videoPlayer") == true
                    if (!isVideoPlayer && isFullscreen) {
                        isFullscreen = false
                    }
                }
            }

            TopicStreamTheme(appTheme = startTheme) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Hide bottom bar in fullscreen
                        if (!isFullscreen) {
                            TopicStreamBottomBar(navController)
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = if (isFullscreen) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier.padding(innerPadding)
                        }
                    ) {
                        composable("home") { HomeScreen(navController) }
                        composable("dashboard") { DashboardScreen(navController, prefs) }
                        composable("settings") { SettingsScreen() }
                        composable("videoPlayer/{videoId}") { backStackEntry ->
                            val videoId = backStackEntry.arguments?.getString("videoId") ?: ""
                            VideoPlayerScreen(
                                navController = navController,
                                videoId = videoId,
                                onFullscreenChange = { fs ->
                                    isFullscreen = fs
                                }
                            )
                        }
                        composable("search") { SearchScreen(navController) }
                        composable("videos_list/{type}") { backStack ->
                            val type = backStack.arguments?.getString("type") ?: "history"
                            VideosListScreen(navController,type = type)
                        }

                    }
                }
            }
        }
    }

}

class AppLifecycleObserver(
    private val viewModel: ViewModel
) : DefaultLifecycleObserver {

    override fun onStart(owner: LifecycleOwner) {
        // App enters foreground
//        viewModel.signUpUser("Youtube")
        viewModel.startSession()
    }

    override fun onStop(owner: LifecycleOwner) {
        // App goes to background (home button, recents close, screen off, etc)
        viewModel.endSession()
    }
}


@RequiresApi(Build.VERSION_CODES.R)
fun hideSystemBars(activity: Activity) {
    val window = activity.window
    val decorView = window.decorView

    // Set to immersive mode
    WindowCompat.setDecorFitsSystemWindows(window, false)
    window.insetsController?.let { controller ->
        controller.hide(WindowInsets.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    val controller = WindowInsetsControllerCompat(window, decorView)

    // Hide both status and navigation bars
    controller.hide(WindowInsetsCompat.Type.statusBars())
    controller.hide(WindowInsetsCompat.Type.navigationBars())

    // Keep them hidden even when user swipes
    controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
}

fun showSystemBars(activity: Activity) {
    val window = activity.window
    val decorView = window.decorView

    // Restore normal mode
    WindowCompat.setDecorFitsSystemWindows(window, true)

    val controller = WindowInsetsControllerCompat(window, decorView)

    // Show both status and navigation bars
    controller.show(WindowInsetsCompat.Type.statusBars())
    controller.show(WindowInsetsCompat.Type.navigationBars())

    // Normal behavior
    controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
}