package com.quirkyalarm.utils

import android.app.Application
import android.util.Log
import com.amplitude.api.Amplitude
import com.amplitude.api.AmplitudeClient
import org.json.JSONObject

object QuirkyAmplitudeAnalytics {

    /**
     * This method will return singleton Amplitude Client object
     */
    private fun getAmplitudeInstance(application: Application): AmplitudeClient {
        return Amplitude.getInstance()
            .initialize(application, "62b810093be6d04cf61742c71676d204")
            .enableForegroundTracking(application).trackSessionEvents(true)
            .setLogLevel(Log.VERBOSE)
    }

    /**
     * Track on click events
     */
    fun trackOnClickEvent(application: Application, eventType: String) {
        val eventProperties = JSONObject()
        eventProperties.put(eventType, "On Click")
        getAmplitudeInstance(application).logEvent(eventType, eventProperties)
    }

    /**
     * Track events with data
     */
    fun trackDataEvent(application: Application, eventType: String, eventValue: String) {
        val eventProperties = JSONObject()
        eventProperties.put(eventType, eventValue)
        getAmplitudeInstance(application).logEvent("Alarm Data", eventProperties)
    }

    /**
     * Track events with data on Click event
     */
    fun trackDataClickEvent(application: Application, eventType: String, eventValue: String) {
        val eventProperties = JSONObject()
        eventProperties.put(eventType, "On Click")
        eventProperties.put(eventType, eventValue)
        getAmplitudeInstance(application).logEvent(eventType, eventProperties)
    }
}