package com.quirkyalarm.player

import android.content.Context
import com.google.android.exoplayer2.*
import com.google.android.exoplayer2.extractor.DefaultExtractorsFactory
import com.google.android.exoplayer2.source.ExtractorMediaSource
import com.google.android.exoplayer2.trackselection.AdaptiveTrackSelection
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DataSpec
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter
import com.google.android.exoplayer2.upstream.RawResourceDataSource

object QuirkyPlayer {
    lateinit var simpleExoPlayer: SimpleExoPlayer
    private var playbackPosition = 0L
    private val bandwidthMeter by lazy {
        DefaultBandwidthMeter()
    }
    private val adaptiveTrackSelectionFactory by lazy {
        AdaptiveTrackSelection.Factory(bandwidthMeter)
    }

    fun releaseExoPlayer() {
        playbackPosition = simpleExoPlayer.currentPosition
        simpleExoPlayer.release()
    }


    fun initializeExoPlayer(themeAudio: Int, context: Context, isMute: Boolean) {
        simpleExoPlayer = ExoPlayerFactory.newSimpleInstance(
            DefaultRenderersFactory(context),
            DefaultTrackSelector(adaptiveTrackSelectionFactory),
            DefaultLoadControl()
        )

        prepareExoPlayer(themeAudio, context)
        simpleExoPlayer.repeatMode = Player.REPEAT_MODE_ONE
        simpleExoPlayer.playWhenReady = !isMute
    }

    private fun prepareExoPlayer(audio: Int, context: Context) {
        val dataSpec = DataSpec(RawResourceDataSource.buildRawResourceUri(audio))
        val rawResourceDataSource = RawResourceDataSource(context)
        rawResourceDataSource.open(dataSpec)
        val factory = DataSource.Factory { rawResourceDataSource }
        val audioSource = ExtractorMediaSource(
            rawResourceDataSource.uri,
            factory, DefaultExtractorsFactory(), null, null
        )
        simpleExoPlayer.prepare(audioSource)
    }

    fun setVolume(isMute: Boolean, volume: Float) {
        if (isMute) {
            simpleExoPlayer.volume = volume
            simpleExoPlayer.playWhenReady = true
        } else {
            simpleExoPlayer.volume = volume
        }
    }
}