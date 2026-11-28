package com.radharani.app.ads

import com.radharani.app.analytics.Analytics

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.radharani.app.BuildConfig
import java.util.concurrent.TimeUnit

/**
 * Interstitial ads at natural break points (currently: leaving a Mantra Info page).
 * Frequency-capped, never back-to-back with another full-screen ad, and switched off
 * entirely for the session once the user has watched a rewarded ad.
 */
object InterstitialAdManager {

    private const val TAG = "InterstitialAd"

    /** At most one interstitial every 2 minutes. */
    private val MIN_INTERVAL_MILLIS = TimeUnit.MINUTES.toMillis(2)

    /** Keep a gap after any other full-screen ad (e.g. app open). */
    private val GAP_AFTER_OTHER_FULLSCREEN_MILLIS = TimeUnit.MINUTES.toMillis(1)

    /** Google recommends discarding interstitials older than 1 hour. */
    private val AD_EXPIRY_MILLIS = TimeUnit.HOURS.toMillis(1)

    private var ad: InterstitialAd? = null
    private var loadedAt = 0L
    private var isLoading = false
    private var isShowing = false
    private var lastShownAt = 0L

    fun load(context: Context) {
        if (!AdsManager.canRequestAds || AdsManager.fullScreenAdsPaused || isLoading || isFresh()) return
        isLoading = true
        InterstitialAd.load(
            context.applicationContext,
            BuildConfig.ADMOB_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(loaded: InterstitialAd) {
                    ad = loaded
                    loadedAt = System.currentTimeMillis()
                    isLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    isLoading = false
                    Log.w(TAG, "Load failed: ${error.message}")
                    Analytics.event(Analytics.Event.AD_LOAD_FAILED, "ad_format" to "interstitial", "code" to error.code)
                }
            }
        )
    }

    /** Shows the interstitial if one is ready and every cap allows it. */
    fun showIfAllowed(activity: Activity) {
        val now = System.currentTimeMillis()
        val current = ad
        if (isShowing || AdsManager.fullScreenAdsPaused || current == null || !isFresh()) return
        if (now - lastShownAt < MIN_INTERVAL_MILLIS) return
        if (now - AdsManager.lastFullScreenAdAt < GAP_AFTER_OTHER_FULLSCREEN_MILLIS) return

        current.setOnPaidEventListener { AdRevenue.report("interstitial", "mantra_info_exit", it, current.responseInfo) }
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                lastShownAt = System.currentTimeMillis()
                AdsManager.lastFullScreenAdAt = lastShownAt
            }

            override fun onAdDismissedFullScreenContent() {
                ad = null
                isShowing = false
                load(activity) // ready for next time
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                ad = null
                isShowing = false
                Log.w(TAG, "Show failed: ${error.message}")
            }
        }
        isShowing = true
        current.show(activity)
    }

    private fun isFresh() = ad != null && System.currentTimeMillis() - loadedAt < AD_EXPIRY_MILLIS
}
