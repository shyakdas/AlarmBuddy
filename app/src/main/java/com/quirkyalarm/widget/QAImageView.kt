package com.quirkyalarm.widget

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.appcompat.widget.AppCompatImageView
import com.bumptech.glide.Priority
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.BitmapTransitionOptions
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.DrawableImageViewTarget
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.request.transition.Transition
import com.quirkyalarm.R
import com.quirkyalarm.widget.imageutil.GlideApp
import com.quirkyalarm.widget.imageutil.GlideRequest
import com.quirkyalarm.widget.imageutil.QACrossFadeFactory
import com.quirkyalarm.widget.imageutil.QAImageUtil

class QAImageView : AppCompatImageView {

    private var mPlaceholderImageResId: Int? = null
    private var mErrorImageResId: Int? = null
    private var mHardwareConfigDisabled = false
    private lateinit var mTarget: DrawableImageViewTarget
    private lateinit var mGifTarget: DrawableImageViewTarget
    private var mLoadingListener: LoadingListener? = null
    private var mSkipMemoryCache: Boolean? = null

    private var mAspectRatio: Float? = null

    private var mAnimateLoading: Boolean = true

    private val requestPriority = Priority.IMMEDIATE
    // these requests are made from the image view. Assuming they are the highest priority
    // possible.

    constructor(context: Context) : super(context) {
        init(null)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(
        context,
        attrs
    ) {
        init(attrs)
    }

    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyleAttr: Int
    ) : super(context, attrs, defStyleAttr) {
        init(attrs)
    }

    private fun init(attrs: AttributeSet?) {
        setAspectRatioFromAttribute(attrs)

        mTarget = object : DrawableImageViewTarget(this) {
            override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
                super.onResourceReady(resource, transition)
                mLoadingListener?.onLoadFinishedFromUrl(resource)
            }

            override fun onLoadCleared(placeholder: Drawable?) {
                super.onLoadCleared(placeholder)
                mLoadingListener?.onLoadCancelled()
            }

            override fun onLoadFailed(errorDrawable: Drawable?) {
                super.onLoadFailed(errorDrawable)
                mLoadingListener?.onLoadFailed()
            }

            override fun onLoadStarted(placeholder: Drawable?) {
                super.onLoadStarted(placeholder)
                mLoadingListener?.onLoadStarted()
            }
        }

        mGifTarget = object : DrawableImageViewTarget(this) {
            override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
                super.onResourceReady(resource, transition)
                mLoadingListener?.onLoadFinishedFromLocalResource(resource)
            }

            override fun onLoadCleared(placeholder: Drawable?) {
                super.onLoadCleared(placeholder)
                mLoadingListener?.onLoadCancelled()
            }

            override fun onLoadFailed(errorDrawable: Drawable?) {
                super.onLoadFailed(errorDrawable)
                mLoadingListener?.onLoadFailed()
            }

            override fun onLoadStarted(placeholder: Drawable?) {
                super.onLoadStarted(placeholder)
                mLoadingListener?.onLoadStarted()
            }
        }
    }

    private fun setAspectRatioFromAttribute(attrs: AttributeSet?) {
        var aspectRatioAttributeValue: String? = null
        context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.QAImageView,
            0, 0
        ).apply {
            try {
                aspectRatioAttributeValue = getString(R.styleable.QAImageView_aspectRatio)
            } finally {
                recycle()
            }
        }
        aspectRatioAttributeValue?.let {
            try {
                mAspectRatio = AspectRatio.valueOf(it).aspectRatio
            } catch (exception: IllegalArgumentException) {
                // TODO: crash with assert that aspect ratio should have enum defined for it
            }
        }
    }

    /**
     * Sets aspect ratio for this image view at runtime
     * @param defaultWidth : if known, then width of the image requested from the url
     * @param defaultHeight : if known, then the height of the image requested from the url
     */
    private fun setAspectRatio(defaultWidth: Int, defaultHeight: Int) {
        mAspectRatio = defaultWidth.div(defaultHeight.toFloat())
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        mAspectRatio?.let {
            fixHeightFromWidth(it, widthMeasureSpec)
        }
    }

    private fun fixHeightFromWidth(aspectRatioFloat: Float, widthMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = (width / aspectRatioFloat).toInt()
        setMeasuredDimension(width, height)
    }

    /**
     * Sets the static placeholder image resource for this image view
     *
     * @param resId drawable resource ID
     * @return this image view for further chaining
     */
    fun withPlaceholderImageRes(@DrawableRes resId: Int): QAImageView {
        mPlaceholderImageResId = resId
        return this
    }

    /**
     * Sets the static error image resource for this image view
     *
     * @param resId drawable resource ID
     * @return this image view for further chaining
     */
    fun withErrorImageRes(@DrawableRes resId: Int): QAImageView {
        mErrorImageResId = resId
        return this
    }

    /**
     * Sets the default fallback image resource for this image view
     *
     * @param resId drawable resource ID
     * @return this image view for further chaining
     */
    fun withDefaultImageRes(@DrawableRes resId: Int): QAImageView {
        mPlaceholderImageResId = resId
        mErrorImageResId = resId
        return this
    }

    /**
     * Sets whether skip to cache image in memory
     * @param skipMemoryCache boolean to skip memory cache
     * @return this image view for further chaining
     */
    fun skipMemoryCache(skipMemoryCache: Boolean): QAImageView {
        mSkipMemoryCache = skipMemoryCache
        return this
    }

    /**
     * Disable use of hardware bitmaps
     * @return this image view for further chaining
     */
    fun disableHardwareConfig(): QAImageView {
        mHardwareConfigDisabled = true
        return this
    }

    /**
     * Disable crossfade loading animation
     * @return this image view for further chaining
     */
    fun disableLoadingAnimation(): QAImageView {
        mAnimateLoading = false
        return this
    }

    private fun getGlideRequest(
        imageUrl: String?,
        loadingListener: LoadingListener?
    ): GlideRequest<Bitmap> {
        initImageLoadingListener(loadingListener)
        var glideRequest = getGlideRequestForUrl(imageUrl)
        glideRequest = setGlideDefaults(glideRequest)
        if (mAnimateLoading) {
            glideRequest = glideRequest.transition(BitmapTransitionOptions.withCrossFade())
        }
        return glideRequest
    }

    private fun getGlideRequestAsDrawable(
        imageUrl: String?,
        loadingListener: LoadingListener?
    ): GlideRequest<Drawable> {
        initImageLoadingListener(loadingListener)
        var glideRequest = getGlideRequestForUrlAsDrawable(imageUrl)
        glideRequest = setGlideDefaults(glideRequest)
        if (mAnimateLoading) {
            glideRequest =
                glideRequest.transition(DrawableTransitionOptions.with(QACrossFadeFactory()))
        }
        return glideRequest
    }

    /**
     * Loads the network image resource at the given url returning callbacks to the passed listener
     * @param imageUrl          String url at which to find the image
     * @param loadingListener   a [LoadingListener] or [LoadingListenerAdapter] to receive loading related callbacks.
     */
    fun loadUrl(
        imageUrl: String?,
        loadingListener: LoadingListener?
    ) {
        loadingListener?.onLoadAttempted()
        if (!QAImageUtil.isFailedImageUrl(imageUrl)) {
            val glideRequest = getGlideRequestAsDrawable(
                imageUrl,
                getCombinedListenerWithFailureListener(loadingListener, imageUrl)
            )
            glideRequest.into(mTarget)
        } else {
            //call failed listener
            loadingListener?.onLoadFailed()
        }
        resetImageView()
    }

    /**
     * Loads the network image resource at the given url returning callbacks to the passed listener
     *
     * @param imageUrl          String url at which to find the image
     * @param loadingListener   a [LoadingListener] or [LoadingListenerAdapter] to receive loading related callbacks.
     * @param defaultWidth      if known, then the width of the image requested from the url
     * @param defaultHeight     if known, then the height of the image requested from the url
     * @param shouldUseOverride should the size of bitmap loaded be over ridden to ( [defaultWidth] *
     * [defaultHeight] ). Bitmap loaded is not guranteed to be of this size though, and will depend
     * on DownSampling Strategy and Transformation applied by Glide.
     */
    @SuppressLint("CheckResult")
    fun loadUrl(
        imageUrl: String?,
        loadingListener: LoadingListener?,
        defaultWidth: Int,
        defaultHeight: Int,
        shouldUseOverride: Boolean = false
    ) {
        loadingListener?.onLoadAttempted()
        setAspectRatio(defaultWidth, defaultHeight)
        if (!QAImageUtil.isFailedImageUrl(imageUrl)) {
            val glideRequest = getGlideRequestAsDrawable(
                imageUrl,
                getCombinedListenerWithFailureListener(loadingListener, imageUrl)
            )
            if (shouldUseOverride) {
                glideRequest.override(defaultWidth, defaultHeight)
            }
            glideRequest.into(mTarget)
        } else {
            loadingListener?.onLoadFailed()
        }
        resetImageView()
    }

    /**
     * Combined listener for failed image caching and loading
     */
    private fun getCombinedListenerWithFailureListener(
        loadingListener: LoadingListener?,
        imageUrl: String?
    ): LoadingListener? {

        val failureListener: LoadingListener = object : LoadingListener {
            override fun onLoadStarted() {
                //not used
            }

            override fun onLoadFailed() {
                Log.d("imageLoadFailed", "$imageUrl loading failed")
            }

            override fun onLoadFinishedFromUrl(resource: Drawable) {
                //not used
            }

            override fun onLoadFinishedFromLocalResource(resource: Drawable) {
                //not used
            }

            override fun onLoadCancelled() {
                //not used
            }
        }
        return QAImageUtil.combineListeners(loadingListener, failureListener)
    }

    fun loadGif(
        @DrawableRes
        imageDrawable: Int?,
        loadingListener: LoadingListener?
    ) {
        initImageLoadingListener(loadingListener)
        val glideRequest = getGlideRequestForGif(imageDrawable)
        glideRequest.into(mGifTarget)
        resetImageView()
    }

    private fun <Type> setGlideDefaults(glideRequest: GlideRequest<Type>): GlideRequest<Type> {
        var request = glideRequest
        if (mPlaceholderImageResId != null) {
            request = request.placeholder(mPlaceholderImageResId!!)
            setImageResource(mPlaceholderImageResId!!)
        }
        if (mErrorImageResId != null) {
            request = request.error(mErrorImageResId!!)
        }
        if (mHardwareConfigDisabled) {
            request = request.disallowHardwareConfig()
        }
        mSkipMemoryCache?.let {
            request.skipMemoryCache(it)
        }
        return request
    }

    private fun <Type> setBitmapSize(
        defaultWidth: Int,
        defaultHeight: Int,
        glideRequest: GlideRequest<Type>
    ): GlideRequest<Type> {
        return glideRequest.override(defaultWidth, defaultHeight)
    }

    private fun initImageLoadingListener(loadingListener: LoadingListener?) {
        mLoadingListener = loadingListener
    }

    private fun getGlideRequestForUrl(imageUrl: String?): GlideRequest<Bitmap> {
        return GlideApp.with(this).asBitmap().priority(requestPriority).load(imageUrl)
    }

    private fun getGlideRequestForUrlAsDrawable(imageUrl: String?): GlideRequest<Drawable> {
        return GlideApp.with(this).asDrawable().priority(requestPriority).load(imageUrl)
    }

    @Suppress("UNCHECKED_CAST")
    private fun getGlideRequestForGif(@DrawableRes imageDrawable: Int?):
            GlideRequest<Drawable> {
        val glideRequest: GlideRequest<GifDrawable> =
            GlideApp.with(this).asGif().priority(requestPriority)
        val glideRequestDrawable = glideRequest.load(imageDrawable).listener(object :
            RequestListener<GifDrawable?> {


            override fun onResourceReady(
                resource: GifDrawable?,
                model: Any?,
                target: Target<GifDrawable?>?,
                dataSource: DataSource?,
                isFirstResource: Boolean
            ): Boolean {
                // Here we are setting up the gif animation count
                // Here we do not need to set the loop count for now
                // For separate requirement please write another method
                // resource?.setLoopCount(10000)
                return false
            }

            override fun onLoadFailed(
                e: GlideException?,
                model: Any?,
                target: Target<GifDrawable?>?,
                isFirstResource: Boolean
            ): Boolean {
                return false
            }
        })
        return glideRequestDrawable as GlideRequest<Drawable>
    }

    private fun resetImageView() {
        mPlaceholderImageResId = null
        mErrorImageResId = null
        mHardwareConfigDisabled = false
    }

    interface LoadingListener {
        fun onLoadAttempted() {}
        fun onLoadStarted() {}
        fun onLoadFailed() {}
        fun onLoadFinishedFromUrl(resource: Drawable) {}
        fun onLoadFinishedFromLocalResource(resource: Drawable) {}
        fun onLoadCancelled() {}
    }

    /**
     *  this public enum is being used to set the aspect ratio for this image view at runtime
     */
    private enum class AspectRatio(val aspectRatio: Float) {
        ASPECT_RATIO_16_BY_9(16F / 9),
        ASPECT_RATIO_4_BY_3(4F / 3)
    }
}