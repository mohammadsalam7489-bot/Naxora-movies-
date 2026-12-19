package com.example.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

/**
 * Privacy-preserving Firebase Analytics wrapper for Naxora Movies.
 */
object AnalyticsTracker {

    private fun instance(context: Context): FirebaseAnalytics? {
        return try {
            FirebaseAnalytics.getInstance(context.applicationContext)
        } catch (_: Throwable) {
            null
        }
    }

    fun logScreenView(context: Context, screenName: String) {
        try {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, "MainActivity")
            }
            instance(context)?.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        } catch (_: Throwable) {
        }
    }
}
