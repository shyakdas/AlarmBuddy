package com.quirkyalarm.game

import android.graphics.Point
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import com.quirkyalarm.R
import com.quirkyalarm.utils.QuirkyAlarmExoPlayer
import com.quirkyalarm.widget.QAImageView
import com.quirkyalarm.widget.imageutil.QAImageUtil
import java.util.*
import kotlin.math.floor


class StopGifGameActivity : AppCompatActivity() {

    // ScreenSize
    private var screenWidth: Int = 0

    // Images
    private lateinit var kittyThree: QAImageView

    //Position
    private var arrowRightX: Float = 0f

    private var timer = Timer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stop_gif_game)
        initThemeMusic()
        kittyThree = findViewById(R.id.kitty3)
        initTheGif()
        findViewById<ViewGroup>(R.id.gameView)

        // Get screen size
        val windowManager = windowManager
        val display = windowManager.defaultDisplay
        val size = Point()
        display.getSize(size)
        screenWidth = size.x

        kittyThree.x = screenWidth + 80.0f

        timer.schedule(object : TimerTask() {
            override fun run() {
                changePosition()
            }
        }, 0, 20)
    }

    private fun initTheGif() {
        QAImageUtil.loadGif(kittyThree, R.drawable.ic_frosty_snow_surfing, null)
    }

    private fun changePosition() {
        //Right
        arrowRightX += 10
        if (kittyThree.x > screenWidth) {
            arrowRightX = -100f
        }
        kittyThree.x = arrowRightX
    }

    private fun initThemeMusic() {
        QuirkyAlarmExoPlayer.initializePlayer(this, R.raw.frosty)
    }

    override fun onDestroy() {
        super.onDestroy()
        QuirkyAlarmExoPlayer.releasePlayer()
    }
}