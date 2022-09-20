package com.quirkyalarm.game

import android.graphics.Point
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.quirkyalarm.R
import com.quirkyalarm.utils.QuirkyAlarmExoPlayer
import com.quirkyalarm.widget.QAImageView
import com.quirkyalarm.widget.imageutil.QAImageUtil
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*
import kotlin.math.abs
import kotlin.math.floor


class StopGifGameActivity : AppCompatActivity(), View.OnClickListener {

    // ScreenSize
    private var screenWidth: Int = 0

    // Images
    private lateinit var kittyThree: QAImageView

    //Position
    private var arrowRightX: Float = 0f

    private lateinit var timer: Timer

    private var periodDuration = 20L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stop_gif_game)
        initThemeMusic()
        kittyThree = findViewById(R.id.kitty3)
        initTheGif()
        findViewById<ViewGroup>(R.id.gameView).setOnClickListener(this)
        findViewById<Button>(R.id.slow).setOnClickListener(this)
        findViewById<Button>(R.id.medium).setOnClickListener(this)
        findViewById<Button>(R.id.fast).setOnClickListener(this)

        // Get screen size
        val windowManager = windowManager
        val display = windowManager.defaultDisplay
        val size = Point()
        display.getSize(size)
        screenWidth = size.x

        kittyThree.x = screenWidth + 80.0f
        startTheGame()
    }

    private fun startTheGame() {
        timer = Timer()
        timer.schedule(object : TimerTask() {
            override fun run() {
                changePosition()
            }
        }, 0, periodDuration)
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

    override fun onStop() {
        super.onStop()
        timer.cancel()
        timer.purge()
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.gameView -> stopTheGame()

            R.id.slow -> showTheGameWithSlowSpeed()

            R.id.medium -> showTheGameWithMediumSpeed()

            R.id.fast -> showTheGameWithFastSpeed()
        }
    }

    private fun showTheGameWithFastSpeed() {
        periodDuration = 5L
        timer.cancel()
        timer.purge()
        startTheGame()
    }

    private fun showTheGameWithMediumSpeed() {
        periodDuration = 20L
        timer.cancel()
        timer.purge()
        startTheGame()
    }

    private fun showTheGameWithSlowSpeed() {
        periodDuration = 60L
        timer.cancel()
        timer.purge()
        startTheGame()
    }

    private fun stopTheGame() {
        Log.d("TAG", "Step==finalValue" + findViewById<ImageView>(R.id.middleElement).x)
        Log.d("TAG", "Step==kittyPositionValue" + kittyThree.x)
        val finalValue = findViewById<ImageView>(R.id.middleElement).x
        val kittyPositionValue = kittyThree.x
        if (abs(finalValue - kittyPositionValue) <= 5 || abs(kittyPositionValue - finalValue) <= 5) {
            timer.cancel()
            Toast.makeText(this, "Hurray You made it", Toast.LENGTH_SHORT).show()
        } else {
            timer.cancel()
            timer.purge()
            Toast.makeText(this, "Sorry, Let's try again", Toast.LENGTH_SHORT).show()
            GlobalScope.launch {
                delay(10000)
            }
            startTheGame()
        }
    }
}