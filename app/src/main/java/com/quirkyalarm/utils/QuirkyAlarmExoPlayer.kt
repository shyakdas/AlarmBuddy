package com.quirkyalarm.utils

import android.content.Context
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.upstream.RawResourceDataSource

/**
 * This is player code of Quirky Alarm
 * This class is a singleton class
 */
object QuirkyAlarmExoPlayer {

    /**
     * Player instance
     */
    private var player: SimpleExoPlayer? = null

    /**
     * This method will initialize the mp3 music
     */
    fun initializePlayer(context: Context, media: Int) {
        // Before initializing the player we need to check the instance
        if (player != null) {
            player?.play()
            player?.playWhenReady = true
        } else {
            player = SimpleExoPlayer.Builder(context).build().also {
                val uri = RawResourceDataSource.buildRawResourceUri(media)
                it.setMediaItem(MediaItem.fromUri(uri))
                it.prepare()
                it.playWhenReady = true
            }
        }
    }

    /**
     * By this method we will release the player
     */
    fun releasePlayer() {
        player?.run {
            player = null
            playWhenReady = this.playWhenReady
            release()
        }
    }

    /**
     * By this method we will pause the player
     */
    fun pausePlayer() {
        player?.let {
            it.pause()
            it.playWhenReady = false
        }
    }

    /**
     * By this method we will resume the player
     */
    fun resumePlayer() {
        player?.let {
            it.playWhenReady = true
        }
    }

    /**
     * This method is responsible to mute player
     */
    fun mutePlayer() {
        player?.let {
            it.volume = 0f
        }
    }

    /**
     * This method is responsible to un-mute player
     */
    fun unMutePlayer() {
        player?.let {
            it.volume = 90f
        }
    }
}