package com.example.engine

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"
private const val META_PREFS = "ultra_fps_appcheck_meta"
private const val KEY_EXPLICIT_HARNESS_TOKEN = "has_explicit_harness_token"
private const val PENDING_PUBLISH_PLACEHOLDER = "recaptcha-site-key-pending-publish"

object AppCheckDiagnostics {
    @Volatile
    var activeProviderName: String = "Initializing"
        private set

    internal fun updateProvider(name: String) {
        activeProviderName = name
    }
}

/**
 * Configures Firebase App Check before any UI rendering, ViewModel initialization,
 * or Firebase call. Must be invoked in MainActivity.onCreate() with the launch Intent.
 *
 * Behavior:
 * 1. If a debug token is supplied via launch Intent extra (AI Studio harness / ADB), persist it
 *    synchronously with commit() and install DebugAppCheckProviderFactory.
 * 2. On sideloaded phones launching the debug APK normally from the launcher (no Intent extra),
 *    prefer RecaptchaAppCheckProviderFactory when a provisioned recaptcha_site_key exists so real
 *    devices do not fail with unregistered local debug UUIDs ("App Check token is invalid").
 */
fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val metaPrefs = context.getSharedPreferences(META_PREFS, Context.MODE_PRIVATE)

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // Synchronous commit() is required before DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                metaPrefs.edit()
                    .putBoolean(KEY_EXPLICIT_HARNESS_TOKEN, true)
                    .commit()
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                AppCheckDiagnostics.updateProvider("Debug Token (Test Harness)")
                Log.d(TAG, "App Check debug secret configured from Intent extra.")
                return
            }

            if (metaPrefs.getBoolean(KEY_EXPLICIT_HARNESS_TOKEN, false)) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                AppCheckDiagnostics.updateProvider("Debug Token (Saved)")
                Log.d(TAG, "DebugAppCheckProviderFactory installed from saved harness token.")
                return
            }
        }

        val resId = context.resources.getIdentifier(
            RECAPTCHA_SITE_KEY_RES,
            "string",
            context.packageName
        )
        val siteKey = if (resId != 0) context.getString(resId).trim() else ""
        if (siteKey.isNotBlank() && siteKey != PENDING_PUBLISH_PLACEHOLDER) {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                RecaptchaAppCheckProviderFactory.getInstance(siteKey)
            )
            AppCheckDiagnostics.updateProvider("reCAPTCHA Enterprise")
            Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
        } else if (BuildConfig.DEBUG) {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            AppCheckDiagnostics.updateProvider("Debug Local UUID (Unregistered)")
            Log.w(TAG, "No recaptcha_site_key available; falling back to DebugAppCheckProviderFactory.")
        } else {
            AppCheckDiagnostics.updateProvider("Missing site key")
            Log.e(TAG, "recaptcha_site_key missing or blank in release build.")
        }
    } catch (e: Exception) {
        AppCheckDiagnostics.updateProvider("Init error")
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
