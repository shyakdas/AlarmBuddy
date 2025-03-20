package com.quirkyalarm.presentation.screens.home

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * ViewModel for managing app-related actions such as opening URLs and navigating to the Play Store.
 * This ViewModel is scoped to the application lifecycle.
 *
 * @param application The application instance, used to access app-level context.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(application: Application) : AndroidViewModel(application) {

    /**
     * Opens the given URL in a web browser.
     *
     * @param context The context used to start the intent.
     * @param url The URL to open in the browser.
     */
    fun openUrl(context: Context, url: String) {
        // Create an intent to open the URL in a web browser
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        // Set the intent to open outside the app
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        // Start the intent
        context.startActivity(intent)
    }

    /**
     * Opens the app's Play Store page for rating the app.
     * If the Play Store is not available, it falls back to the web version of the Play Store.
     *
     * @param context The context used to start the intent.
     */
    fun openPlayStore(context: Context) {
        // Get the app's package name
        val packageName = context.packageName
        // Create a URI for the Play Store page
        val uri = Uri.parse("market://details?id=$packageName")
        // Create an intent to open the Play Store page
        val intent = Intent(Intent.ACTION_VIEW, uri)
        // Set the intent to open outside the app
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK

        // Try to open the Play Store page
        try {
            // Start the intent
            context.startActivity(intent)
        } catch (e: Exception) {
            // If Play Store is unavailable, fallback to browser
            val webUri = Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            // Start the intent
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }
}
