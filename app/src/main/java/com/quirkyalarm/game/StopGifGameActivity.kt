package com.quirkyalarm.game

import android.graphics.Point
import android.os.Bundle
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
    private var screenHeight: Int = 0

    // Images
    private lateinit var kittyOne: QAImageView
    private lateinit var kittyTwo: QAImageView
    private lateinit var kittyThree: QAImageView

    //Position
    private var arrowUpX: Float = 0f
    private var arrowUpY: Float = 0f
    private var arrowDownX: Float = 0f
    private var arrowDownY: Float = 0f
    private var arrowRightX: Float = 0f
    private var arrowRightY: Float = 0f
    private var arrowLeftX: Float = 0f
    private var arrowLeftYY: Float = 0f

    private var timer = Timer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stop_gif_game)
        initThemeMusic()
        kittyOne = findViewById(R.id.kitty1)
        kittyTwo = findViewById(R.id.kitty2)
        kittyThree = findViewById(R.id.kitty3)

        QAImageUtil.loadGif(kittyOne, R.drawable.kitty01, null)
        QAImageUtil.loadGif(kittyTwo, R.drawable.kitty02, null)
        QAImageUtil.loadGif(kittyThree, R.drawable.kitty03, null)

        findViewById<ViewGroup>(R.id.gameView)

        // Get screen size
        val windowManager = windowManager
        val display = windowManager.defaultDisplay
        val size = Point()
        display.getSize(size)
        screenWidth = size.x
        screenHeight = size.y

        // Move to out screen
        kittyOne.x = -80f
        kittyOne.y = -80f

        kittyTwo.x = -80f
        kittyTwo.y = screenHeight + 80.0f

        kittyThree.x = screenWidth + 80.0f
        kittyThree.y = -80.0f

        kittyOne.x = -80f
        kittyOne.y = -80f

        // start the timer
        timer.schedule(object : TimerTask() {
            override fun run() {
                changePosition()
            }
        }, 0, 10)
    }

    private fun changePosition() {
        // Up
        arrowUpY -= 10
        if (kittyOne.y + kittyOne.height < 0) {
            arrowUpX = floor(Math.random() * (screenWidth - kittyOne.width)).toFloat()
            arrowUpY = screenHeight + 100f
        }
        kittyOne.x = arrowUpX
        kittyOne.y = arrowUpY

        // Down
        arrowDownY += 10
        if (kittyTwo.y > screenHeight) {
            arrowDownX = floor(Math.random() * (screenWidth - kittyTwo.width)).toFloat()
            arrowDownY = -100f
        }
        kittyTwo.x = arrowDownX
        kittyTwo.y = arrowDownY

        //Right
        arrowRightX += 10
        if (kittyThree.x > screenWidth) {
            arrowRightX = -100f
            arrowRightY = floor(Math.random() * (screenHeight - kittyThree.height)).toFloat()
        }
        kittyThree.x = arrowRightX
        kittyThree.y = arrowRightY

        //Left
        arrowLeftX -= 10
        if (kittyOne.x + kittyOne.width < 0) {
            arrowLeftX = screenWidth + 100f
            arrowLeftYY = floor(Math.random() * (screenHeight - kittyOne.height)).toFloat()
        }
        kittyOne.x = arrowLeftX
        kittyOne.y = arrowLeftYY
    }

    private fun initThemeMusic() {
        QuirkyAlarmExoPlayer.initializePlayer(this, R.raw.kitty)
    }

    override fun onDestroy() {
        super.onDestroy()
        QuirkyAlarmExoPlayer.releasePlayer()
    }
}