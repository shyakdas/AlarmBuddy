package com.quirkyalarm.game

import android.graphics.Point
import android.os.Bundle
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import com.quirkyalarm.R
import com.quirkyalarm.utils.QuirkyAlarmExoPlayer
import com.quirkyalarm.widget.QAImageView
import java.util.*
import kotlin.math.floor


class StopGifGameActivity : AppCompatActivity() {

    // ScreenSize
    private var screenWidth: Int = 0
    private var screenHeight: Int = 0

    // Images
    private lateinit var kittyThree: QAImageView

    //Position
    private var arrowRightX: Float = 0f
    private var arrowRightY: Float = 0f

    private var timer = Timer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stop_gif_game)
        initThemeMusic()
        kittyThree = findViewById(R.id.kitty3)

        findViewById<ViewGroup>(R.id.gameView)

        // Get screen size
        val windowManager = windowManager
        val display = windowManager.defaultDisplay
        val size = Point()
        display.getSize(size)
        screenWidth = size.x
        screenHeight = size.y

        kittyThree.x = screenWidth + 80.0f
        kittyThree.y = -80.0f

        // start the timer
        timer.schedule(object : TimerTask() {
            override fun run() {
                changePosition()
            }
        }, 0, 20)
    }

    private fun changePosition() {
        //Right
        arrowRightX += 10
        if (kittyThree.x > screenWidth) {
            arrowRightX = -100f
            arrowRightY = floor(Math.random() * (screenHeight - kittyThree.height)).toFloat()
        }
        kittyThree.x = arrowRightX
        kittyThree.y = arrowRightY
    }

    private fun initThemeMusic() {
        QuirkyAlarmExoPlayer.initializePlayer(this, R.raw.frosty)
    }

    override fun onDestroy() {
        super.onDestroy()
        QuirkyAlarmExoPlayer.releasePlayer()
    }
}