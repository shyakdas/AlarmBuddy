package com.quirkyalarm.widget.imageutil

import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.SystemClock
import androidx.annotation.NonNull
import androidx.annotation.Nullable

/**
 * A Drawable that is intended to cross-fade between two drawables. It makes sure the image isn't
 * stretched when the images have different aspect ratio's. To start the transition, call {@link
 * #startTransition()} or {@link #startTransition(float)} if you want to change the duration.
 *
 *  Glide github link for issue : https://github.com/bumptech/glide/issues/386
 *  PR from which this class is borrowed: https://github.com/bumptech/glide/pull/3913/files
 *
 * Create a new CrossFadeDrawable with two drawables to cross fade.
 * @param previousDrawable The first drawable which will be animated away.
 * @param currentDrawable The second drawable which will be animated in
 */

class QACrossFadeDrawable (
    previousDrawable: Drawable,
    currentDrawable: Drawable
) :
    Drawable(), Drawable.Callback {
    private var previousDrawable: Drawable?
    private val currentDrawable: Drawable?
    private var fadeDuration = 300f
    private var startTimeMillis = 0L
    private var animating = false
    private var alpha = 0xFF

    /**
     * Indicates whether the cross fade is enabled for this transition.
     * @return True if cross fading is enabled, false otherwise.
     */
    var isCrossFadeEnabled = false

    /**
     * Start the cross fade transition with a specific duration
     * @param duration The duration of the transition in milliseconds
     */
    fun startTransition(duration: Float) {
        fadeDuration = duration
        startTransition()
    }

    /**
     * Start the cross fade transition
     */
    fun startTransition() {
        animating = true
        startTimeMillis = SystemClock.uptimeMillis()
        invalidateSelf()
    }

    /**
     * Get the time of the ongoing animation and normalize it so it can't go above or below their
     * maximum and minimum
     *
     * @return The normalized time of the ongoing animation or 0 if it hasn't started yet.
     */
    private val normalizedTime: Float
        get() = if (startTimeMillis == 0L) {
            0f
        } else Math.min(1f, (SystemClock.uptimeMillis() - startTimeMillis) / fadeDuration)

    override fun setAlpha(alpha: Int) {
        this.alpha = alpha
    }

    override fun draw(canvas: Canvas) {
        if (!animating) {
            if (previousDrawable != null) {
                previousDrawable!!.draw(canvas)
            } else {
                currentDrawable!!.draw(canvas)
            }
        } else {
            val normalized = normalizedTime
            if (normalized >= 1f) {
                previousDrawable!!.callback = null
                animating = false
                previousDrawable = null
                currentDrawable!!.draw(canvas)
            } else {
                if (isCrossFadeEnabled) {
                    val partialAlpha = (alpha * normalized).toInt()
                    if (previousDrawable != null) {
                        previousDrawable!!.alpha = 255 - partialAlpha
                        previousDrawable!!.draw(canvas)
                        previousDrawable!!.alpha = alpha
                    }
                    currentDrawable!!.alpha = partialAlpha
                    currentDrawable.draw(canvas)
                    currentDrawable.alpha = alpha
                } else {
                    if (previousDrawable != null) {
                        previousDrawable!!.draw(canvas)
                    } else {
                        currentDrawable!!.draw(canvas)
                    }
                }
                invalidateSelf()
            }
        }
    }

    override fun getAlpha(): Int {
        return alpha
    }

    override fun setColorFilter(@Nullable colorFilter: ColorFilter?) {}
    override fun onBoundsChange(bounds: Rect?) {
        super.onBoundsChange(bounds)
        if (previousDrawable != null) {
            previousDrawable!!.bounds = bounds!!
        }
        if (currentDrawable != null) {
            currentDrawable.bounds = bounds!!
        }
    }

    override fun getIntrinsicWidth(): Int {
        return if (!animating && previousDrawable != null) {
            previousDrawable!!.intrinsicWidth
        } else {
            currentDrawable!!.intrinsicWidth
        }
    }

    override fun getIntrinsicHeight(): Int {
        return if (!animating && previousDrawable != null) {
            previousDrawable!!.intrinsicHeight
        } else {
            currentDrawable!!.intrinsicHeight
        }
    }

    override fun getOpacity(): Int {
        return PixelFormat.TRANSPARENT
    }

    override fun invalidateDrawable(@NonNull who: Drawable) {
        invalidateSelf()
    }

    override fun scheduleDrawable(
        @NonNull who: Drawable,
        @NonNull what: Runnable,
        `when`: Long
    ) {
        scheduleSelf(what, `when`)
    }

    override fun unscheduleDrawable(
        @NonNull who: Drawable,
        @NonNull what: Runnable
    ) {
        unscheduleSelf(what)
    }

    init {
        this.previousDrawable = previousDrawable
        this.currentDrawable = currentDrawable
        previousDrawable.callback = this
        currentDrawable.callback = this
    }
}