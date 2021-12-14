package com.quirkyalarm.widget.imageutil

import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import com.quirkyalarm.widget.QAImageView

object QAImageUtil {

    private const val DEFAULT_FAILED_IMAGE_COUNT = 1

    //cache data
    private var failedUrlCache = HashMap<String?, Int>()

    fun loadUrlUseMemoryCache(
        url: String?, imageView: QAImageView,
        loadingListener: QAImageView.LoadingListener?
    ) {
        imageView.skipMemoryCache(false)
            .loadUrl(url, loadingListener)
    }

    fun loadUrl(
        imageView: QAImageView,
        url: String?,
        loadingListener: QAImageView.LoadingListener? = null
    ) {
        imageView.loadUrl(
            url,
            loadingListener
        )
    }

    fun loadUrl(
        imageView: QAImageView,
        url: String?,
        loadingListener: QAImageView.LoadingListener? = null,
        defaultWidth: Int,
        defaultHeight: Int,
        shouldUseOverride: Boolean = false
    ) {
        imageView.loadUrl(
            url,
            loadingListener,
            defaultWidth = defaultWidth,
            defaultHeight = defaultHeight,
            shouldUseOverride = shouldUseOverride
        )
    }

    fun loadGif(
        imageView: QAImageView,
        @DrawableRes
        gifDrawable: Int?,
        loadingListener: QAImageView.LoadingListener? = null
    ) {
        imageView.loadGif(
            gifDrawable,
            loadingListener
        )
    }

    /**
     * Load URL loading image. On Error, display error image
     */
    fun loadUrlWithErrorAndLoadingImage(
        url: String?,
        imageView: QAImageView,
        @DrawableRes loadingImage: Int,
        @DrawableRes errorImage: Int,
        loadingListener: QAImageView.LoadingListener?
    ) {
        imageView.withPlaceholderImageRes(loadingImage)
            .withErrorImageRes(errorImage)
            .loadUrl(url, loadingListener)
    }

    /*
     * Load URL with placeholder image
     */
    fun loadUrlWithPlaceholder(
        imageView: QAImageView,
        url: String?,
        @DrawableRes placeholderResId: Int,
        defaultHeight: Int,
        defaultWidth: Int,
        loadingListener: QAImageView.LoadingListener?,
        shouldUseOverride: Boolean = false
    ) {
        loadUrl(
            imageView.withPlaceholderImageRes(placeholderResId),
            url, loadingListener, defaultWidth, defaultHeight, shouldUseOverride
        )
    }

    /*
     * Load URL with placeholder image
     */
    fun loadUrlWithPlaceholder(
        imageView: QAImageView,
        url: String?,
        @DrawableRes placeholderResId: Int,
        loadingListener: QAImageView.LoadingListener? = null
    ) {
        loadUrl(
            imageView.withPlaceholderImageRes(placeholderResId),
            url, loadingListener
        )
    }

    /**
     * @param imageView Cancels the current image loading on this view
     */
    fun cancelTask(imageView: QAImageView) {
        GlideApp.with(imageView).clear(imageView)
    }

    /**
     * merge multiple listeners for use as a single listener for the image loading
     */
    fun combineListeners(
        vararg loadingListeners: QAImageView.LoadingListener?
    ): QAImageView.LoadingListener? {
        return object : QAImageView.LoadingListener {
            override fun onLoadAttempted() {
                loadingListeners.forEach { loadingListener -> loadingListener?.onLoadAttempted() }
            }

            override fun onLoadStarted() {
                loadingListeners.forEach { loadingListener -> loadingListener?.onLoadStarted() }
            }

            override fun onLoadFailed() {
                loadingListeners.forEach { loadingListener -> loadingListener?.onLoadFailed() }
            }

            override fun onLoadFinishedFromUrl(resource: Drawable) {
                loadingListeners.forEach { loadingListener ->
                    loadingListener?.onLoadFinishedFromUrl(
                        resource
                    )
                }
            }

            override fun onLoadFinishedFromLocalResource(resource: Drawable) {
                loadingListeners.forEach { loadingListener ->
                    loadingListener?.onLoadFinishedFromLocalResource(
                        resource
                    )
                }
            }

            override fun onLoadCancelled() {
                loadingListeners.forEach { loadingListener -> loadingListener?.onLoadCancelled() }
            }
        }
    }

    /**
     * Method stores the failed image url in the cache
     */
    fun cacheFailedImageUrl(imageUrl: String?) {
        if (failedUrlCache.containsKey(imageUrl)) {
            //increment the count
            failedUrlCache.put(imageUrl, failedUrlCache.getValue(imageUrl).inc())
        } else {
            failedUrlCache.put(imageUrl, 1)
        }
    }

    /**
     *  Method to check if the failed image url is cached
     *  If cached check if it failed more then once
     *  return true is failed count more then 1 else false
     */
    fun isFailedImageUrl(imageUrl: String?): Boolean {
        if (failedUrlCache.containsKey(imageUrl) &&
            failedUrlCache.getValue(imageUrl) > DEFAULT_FAILED_IMAGE_COUNT
        ) {
            //check if the cached image count is greater then 1
            return true
        }
        return false
    }
}