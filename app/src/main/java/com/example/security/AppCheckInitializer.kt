package com.example.security

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

private const val TAG = "FirebaseInit"

/**
 * Ensures FirebaseApp is reliably initialized across local, emulator, and GitHub release APKs.
 */
fun ensureFirebaseInitialized(context: Context): Boolean {
    return try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            val app = try { FirebaseApp.initializeApp(context) } catch (_: Exception) { null }
            if (app != null) return true

            val options = FirebaseOptions.Builder()
                .setApplicationId("1:657289271011:android:c14d5bc26cfebf7b3897d6")
                .setApiKey("AIzaSyAZCBUDiDG0HyWpAKPGQClWefcKMa628iA")
                .setProjectId("gen-lang-client-0869349442")
                .setGcmSenderId("657289271011")
                .setStorageBucket("gen-lang-client-0869349442.firebasestorage.app")
                .build()
            FirebaseApp.initializeApp(context.applicationContext, options)
        }
        FirebaseApp.getApps(context).isNotEmpty()
    } catch (e: Exception) {
        Log.w(TAG, "FirebaseApp initialization check: ${e.message}")
        FirebaseApp.getApps(context).isNotEmpty()
    }
}
