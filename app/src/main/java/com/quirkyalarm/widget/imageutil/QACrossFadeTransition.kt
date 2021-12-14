package com.quirkyalarm.widget.imageutil

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import com.bumptech.glide.request.transition.Transition

/**
 * A cross fade {@link Transition} for {@link android.graphics.drawable.Drawable}s that uses an
 * {@link android.graphics.drawable.TransitionDrawable} to transition from an existing drawable
 * already visible on the target to a new drawable. If no existing drawable exists, this class can
 * instead fall back to a default animation that doesn't rely on {@link
 * android.graphics.drawable.TransitionDrawable}.
 *
 * @param duration The duration that the cross fade animation should run if there is something to
 * cross fade from when a new {@link android.graphics.drawable.Drawable} is put.
 * @param isCrossFadeEnabled If {@code true}, animates the previous resource's alpha to 0 while
 * animating the new resource's alpha to 100. Otherwise, only animates the new resource's alpha to
 * 100 while leaving the previous resource's alpha at 100.
 *
 *  Glide github link for issue : https://github.com/bumptech/glide/issues/386
 *  PR from which this class is borrowed: https://github.com/bumptech/glide/pull/3913/files
 */
class QACrossFadeTransition (private var duration: Int, private var isCrossFadeEnabled: Boolean) :
    Transition<Drawable> {

    /**
     * Animates from the previous drawable to the current drawable in one of two ways:
     *
     * Using the default animation provided in the constructor if the previous drawable is null
     * Using the cross fade animation with the duration provided in the constructor if the
     * previous drawable is non null
     *
     * @param current {@inheritDoc}
     * @param adapter {@inheritDoc}
     * @return {@inheritDoc}
     */
    override fun transition(
        current: Drawable?,
        adapter: Transition.ViewAdapter
    ): Boolean {
        var previous = adapter.currentDrawable
        if (previous == null) {
            previous = ColorDrawable(Color.TRANSPARENT)
        }
        val crossFadeDrawable = QACrossFadeDrawable(previous, current!!)
        crossFadeDrawable.isCrossFadeEnabled = isCrossFadeEnabled
        crossFadeDrawable.startTransition(duration.toFloat())
        adapter.setDrawable(crossFadeDrawable)
        return true
    }
}
