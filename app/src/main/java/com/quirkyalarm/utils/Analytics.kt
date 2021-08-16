package com.quirkyalarm.utils


object Analytics {
//    private const val NOT_ASSIGNED = "Not Assigned"
//    private var userInfo: MutableMap<String?, String?>? = null
//    private var amplitudeClient: AmplitudeClient? = null
//    //    private static Tracker tracker;
//    private var initialized = false
//
//    fun event(event: String): Event {
//        return Event(event)
//    }
//
//    fun init(application: Application) {
//        if (amplitudeClient == null) {
//            amplitudeClient = Amplitude.getInstance()
//            amplitudeClient?.initialize(
//                application,
//                "62b810093be6d04cf61742c71676d204"
//            )?.enableForegroundTracking(application)
//            amplitudeClient?.trackSessionEvents(false)
//        }
//        initialized = true
//        setUserID()
//    }
//
//    private fun setUserID() {
//        if (amplitudeClient != null && userInfo != null) {
//            try {
//                amplitudeClient?.userId = amplitudeClient?.deviceId
//            } catch (e: Exception) {
//                amplitudeClient!!.userId = null
//            }
//        }
//    }
//
//
//    @Throws(JSONException::class)
//    fun setUserProperties() {
//        if (amplitudeClient != null && userInfo != null) {
//            amplitudeClient!!.setUserProperties(JSONObject(userInfo as Map<*, *>))
//            return
//        }
//    }
//
//    fun resetAnalytics() {
//        if (amplitudeClient != null) {
//            amplitudeClient!!.userId = null
//            amplitudeClient!!.regenerateDeviceId()
//            userInfo = HashMap()
//        }
//    }
//
//    private fun assignUserProp(key: String, value: String?) {
//        if (value == null || value.trim { it <= ' ' }.isEmpty() || value.equals(
//                NOT_ASSIGNED,
//                ignoreCase = true
//            )
//        ) return
//        userInfo!![key] = value
//    }
//
//    class Event(private val mEvent: String) {
//        private val mProperties: MutableMap<String?, Any?>
//        fun prop(key: String?, value: String?): Event {
//            mProperties[key] = value
//            return this
//        }
//
//        fun prop(
//            key: String?,
//            values: List<String?>?
//        ): Event {
//            mProperties[key] = values
//            return this
//        }
//
//        fun logEvent() {
//            try {
//                if (initialized) {
//                    logEventAmplitude()
//                }
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//
//        fun logEventLTVAmplitude(productId: String?, price: String) {
//            if (initialized) {
//                val revenue = Revenue()
//                    .setPrice(price.toDouble())
//                    .setProductId(productId)
//                    .setEventProperties(JSONObject(mProperties))
//                amplitudeClient!!.logRevenueV2(revenue)
//            }
//        }
//
//        private fun logEventAmplitude() {
//            if (mEvent.equals(
//                    "Events.NOTIFICATION.ACTION_NOTIFICATION_RECEIVED",
//                    ignoreCase = true
//                )
//            ) amplitudeClient!!.logEvent(
//                mEvent,
//                JSONObject(mProperties),
//                true
//            ) else amplitudeClient!!.logEvent(mEvent, JSONObject(mProperties))
//        }
//
//        init {
//            mProperties = HashMap()
//        }
//    }
}