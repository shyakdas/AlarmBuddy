package com.quirkyalarm.utils

import android.content.Context
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.upstream.RawResourceDataSource

object QuirkyAlarmPlayer {

    private var player: SimpleExoPlayer? = null

    fun initializePlayer(context: Context, media: Int) {
        // Before initializing the player we need to check the instance
        if (player != null) {
            releasePlayer()
        }
        player = SimpleExoPlayer.Builder(context).build().also {
            val uri = RawResourceDataSource.buildRawResourceUri(media)
            it.setMediaItem(MediaItem.fromUri(uri))
            it.prepare()
            it.playWhenReady = true
        }
    }

    fun releasePlayer() {
        player?.run {
            playWhenReady = this.playWhenReady
            release()
        }
        player = null
    }

    fun pausePlayer() {
        player?.let {
            it.pause()
            it.playWhenReady = false;
        }
    }

    fun resumePlayer() {
        player?.let {
            it.playWhenReady = true
        }
    }
}