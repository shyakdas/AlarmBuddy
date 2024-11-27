package com.quirkyalarm.widget.imageutil

import android.graphics.drawable.Drawable
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.request.transition.NoTransition
import com.bumptech.glide.request.transition.Transition
import com.bumptech.glide.request.transition.TransitionFactory

/**
 * A factory class that produces a new {@link Transition} that varies depending on whether or not
 * the drawable was loaded from the memory cache and whether or not the drawable is the first image
 * to be put on the target.
 *
 * <p>Resources are usually loaded from the memory cache just before the user can see the view, for
 * example when the user changes screens or scrolls back and forth in a list. In those cases the
 * user typically does not expect to see a transition. As a result, when the resource is loaded from
 * the memory cache this factory produces an {@link NoTransition}.
 *
 *  With default CrossFadeFactory the scale type of image view won't work.
 *  Glide github link for issue : https://github.com/bumptech/glide/issues/386
 *  PR from which this class is borrowed: https://github.com/bumptech/glide/pull/3913/files
 */
class QACrossFadeFactory : TransitionFactory<Drawable> {
    override fun build(
        dataSource: DataSource,
        isFirstResource: Boolean
    ): Transition<Drawable> {
        return if (dataSource == DataSource.MEMORY_CACHE) {
            NoTransition.get()
        } else QACrossFadeTransition(0, true)
    }
}