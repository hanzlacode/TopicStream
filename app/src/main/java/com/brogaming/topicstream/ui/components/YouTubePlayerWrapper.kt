package com.brogaming.topicstream.ui.components

//package com.brogaming.topicstream.player

import android.content.Context
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.options.IFramePlayerOptions
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

/**
 * Small wrapper that ensures the YouTubePlayerView gets MATCH_PARENT layout params
 * and exposes loadVideo + fullscreen listener wiring.
 */
class YouTubePlayerWrapper(context: Context) : FrameLayout(context) {

    val playerView = YouTubePlayerView(context)
    private var youTubePlayer: YouTubePlayer? = null
    private var fullscreenCallback: ((Boolean) -> Unit)? = null

    init {
        // Ensure the view will fill parent. We'll explicitly set layout params.
        playerView.enableAutomaticInitialization = false

        val lp = LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        playerView.layoutParams = lp
        addView(playerView, lp)
        // we won't auto initialize here; caller will call initialize via loadVideo
    }

    fun addFullscreenListener(cb: (Boolean) -> Unit) {
        fullscreenCallback = cb

        try {
            playerView.addFullscreenListener(object :
                com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.FullscreenListener {

                override fun onEnterFullscreen(fullscreenView: View, exitFullscreen: () -> Unit) {
                    Log.d("YouTubeWrapper", "ENTER FULLSCREEN")
                    fullscreenCallback?.invoke(true)
                }

                override fun onExitFullscreen() {
                    Log.d("YouTubeWrapper", "EXIT FULLSCREEN")
                    fullscreenCallback?.invoke(false)
                }
            })
        } catch (t: Throwable) {
            Log.w("YouTubeWrapper", "FullscreenListener not available: ${t.message}")
        }
    }

    private var lastVideoId: String? = null


    fun loadVideo(videoId: String) {
        // Build options for the iframe player
        if (lastVideoId == videoId && youTubePlayer != null) {
            return // prevent reload if same video
        }
        lastVideoId = videoId

        val options = IFramePlayerOptions.Builder(context)
            .controls(1)
            .rel(0)
            .ivLoadPolicy(3)
            .ccLoadPolicy(0)
            .build()

        playerView.initialize(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayerInstance: YouTubePlayer) {
                youTubePlayer = youTubePlayerInstance
                Log.d("YouTubeWrapper", "Ready - loading: $videoId")
                youTubePlayerInstance.loadVideo(videoId, 0f)
            }

            override fun onStateChange(youTubePlayer: YouTubePlayer, state: PlayerConstants.PlayerState) {
                super.onStateChange(youTubePlayer, state)
//                if (state == PlayerConstants.PlayerState.ENDED) {
////                    youTubePlayer.pause()
//                    youTubePlayer.seekTo(0f)
//                }
            }

            override fun onError(youTubePlayer: YouTubePlayer, error: PlayerConstants.PlayerError) {
                super.onError(youTubePlayer, error)
                Log.e("YouTubeWrapper", "Player error: $error")
            }
        }, options)
    }

    fun release() {
        youTubePlayer = null
        try {
            playerView.release()
        } catch (t: Throwable) {
            Log.w("YouTubeWrapper", "release error: ${t.message}")
        }
    }
}
