package com.radharani.app.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Thin wrapper around Firebase Analytics + Crashlytics so screens log events with one call.
 * Every event is also left as a Crashlytics breadcrumb, so crash reports show what the
 * user did right before the crash.
 */
object Analytics {

    private var firebase: FirebaseAnalytics? = null

    fun init(context: Context) {
        firebase = FirebaseAnalytics.getInstance(context.applicationContext)
    }

    /** Standard GA4 screen_view, shows up under "Pages and screens" in Firebase. */
    fun screen(name: String) {
        FirebaseCrashlytics.getInstance().apply {
            setCustomKey("screen", name)
            log("screen: $name")
        }
        firebase?.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, name)
            putString(FirebaseAnalytics.Param.SCREEN_CLASS, name)
        })
    }

    /** Custom event. Names/keys: letters, digits, underscores; max 40 chars. Values ≤100 chars. */
    fun event(name: String, vararg params: Pair<String, Any?>) {
        FirebaseCrashlytics.getInstance().log("event: $name ${params.joinToString { "${it.first}=${it.second}" }}")
        firebase?.logEvent(name, Bundle().apply {
            params.forEach { (k, v) ->
                when (v) {
                    null -> Unit
                    is Int -> putLong(k, v.toLong())
                    is Long -> putLong(k, v)
                    is Double -> putDouble(k, v)
                    is Float -> putDouble(k, v.toDouble())
                    is Boolean -> putString(k, v.toString())
                    else -> putString(k, v.toString().take(100))
                }
            }
        })
    }

    /** Report a caught exception to Crashlytics without crashing the app. */
    fun nonFatal(t: Throwable) = FirebaseCrashlytics.getInstance().recordException(t)

    // ── Screen names ──
    object Screen {
        const val SPLASH = "splash"
        const val ONBOARDING = "onboarding"
        const val HOME = "home"
        const val SETTINGS = "settings"
        const val JAAP = "jaap"
        const val MANTRA_INFO = "mantra_info"
        const val FAVORITES = "favorites"
        const val PLAYER = "video_player"
        const val EXIT_DIALOG = "exit_dialog"
    }

    // ── Event names ──
    object Event {
        const val ONBOARDING_COMPLETE = "onboarding_complete"
        const val VIDEO_PLAY = "video_play"
        const val VIDEO_SHARE = "video_share"
        const val VIDEO_OPEN_YOUTUBE = "video_open_youtube"
        const val FAVORITE_TOGGLE = "favorite_toggle"
        const val CATEGORY_SELECT = "category_select"
        const val SEARCH = "search"
        const val SHORTS_SORT = "shorts_sort"
        const val MANTRA_OPEN = "mantra_open"
        const val MANTRA_SELECT = "mantra_select"
        const val MALA_COMPLETE = "mala_complete"
        const val JAAP_RESET = "jaap_reset"
        const val JAAP_VIBRATION = "jaap_vibration_toggle"
        const val SETTINGS_ACTION = "settings_action"
        const val REWARDED_EARNED = "rewarded_ad_earned"
        const val APP_EXIT = "app_exit"
        const val APP_EXIT_CANCEL = "app_exit_cancel"
        const val AD_LOAD_FAILED = "ad_load_failed"
        /** One per paid ad impression, with its revenue (see ads/AdRevenue). */
        const val AD_REVENUE = "ad_revenue"
    }
}
