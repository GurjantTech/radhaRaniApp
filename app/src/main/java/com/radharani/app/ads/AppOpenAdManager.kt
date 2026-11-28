package com.radharani.app.ads

import com.radharani.app.analytics.Analytics

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.AdActivity
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.radharani.app.BuildConfig
import java.util.concurrent.TimeUnit

/**
 * App open ads: shown when the app is opened (after the splash) or brought back
 * from the background. Frequency-capped so it never feels spammy, and never shown
 * before the user has finished the welcome screens.
 */
object AppOpenAdManager : Application.ActivityLifecycleCallbacks, DefaultLifecycleObserver {

    private const val TAG = "AppOpenAd"

    /** Minimum time between two app open ads. */
    private val MIN_INTERVAL_MILLIS = TimeUnit.MINUTES.toMillis(30)

    /** Google recommends discarding app open ads older than 4 hours. */
    private val AD_EXPIRY_MILLIS = TimeUnit.HOURS.toMillis(4)

    private var appOpenAd: AppOpenAd? = null
    private var loadedAt = 0L
    private var isLoading = false
    private var isShowing = false
    private var lastShownAt = 0L
    private var currentActivity: Activity? = null

    /** Extra condition supplied by the app (e.g. "onboarding finished"). */
    var shouldShow: () -> Boolean = { true }

    fun register(app: Application) {
        app.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    fun load(context: Context) {
        if (!AdsManager.canRequestAds || isLoading || isAdFresh()) return
        isLoading = true
        AppOpenAd.load(
            context.applicationContext,
            BuildConfig.ADMOB_APP_OPEN_ID,
            AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    loadedAt = System.currentTimeMillis()
                    isLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoading = false
                    Log.w(TAG, "Load failed: ${error.message}")
                    Analytics.event(Analytics.Event.AD_LOAD_FAILED, "ad_format" to "app_open", "code" to error.code)
                }
            }
        )
    }

    /** Shows the ad if one is ready and the frequency cap allows it; otherwise preloads one. */
    fun showIfAvailable(activity: Activity) {
        if (isShowing || !AdsManager.canRequestAds || AdsManager.fullScreenAdsPaused) return
        val ad = appOpenAd
        if (ad == null || !isAdFresh()) {
            load(activity)
            return
        }
        val now = System.currentTimeMillis()
        if (now - lastShownAt < MIN_INTERVAL_MILLIS || !shouldShow()) return
        if (now - AdsManager.lastFullScreenAdAt < TimeUnit.MINUTES.toMillis(1)) return

        ad.setOnPaidEventListener { AdRevenue.report("app_open", null, it, ad.responseInfo) }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastShownAt = System.currentTimeMillis()
                AdsManager.lastFullScreenAdAt = lastShownAt
            }

            override fun onAdDismissedFullScreenContent() {
                appOpenAd = null
                isShowing = false
                load(activity)
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                appOpenAd = null
                isShowing = false
                Log.w(TAG, "Show failed: ${error.message}")
                load(activity)
            }
        }
        isShowing = true
        ad.show(activity)
    }

    private fun isAdFresh() = appOpenAd != null && System.currentTimeMillis() - loadedAt < AD_EXPIRY_MILLIS

    // App came back to the foreground.
    override fun onStart(owner: LifecycleOwner) {
        currentActivity?.let { showIfAvailable(it) }
    }

    override fun onActivityStarted(activity: Activity) {
        // Don't track the ad's own activity.
        if (activity !is AdActivity && !isShowing) currentActivity = activity
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity === activity) currentActivity = null
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
}
