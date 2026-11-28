package com.radharani.app.ads

import com.radharani.app.analytics.Analytics

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.radharani.app.BuildConfig

/**
 * Opt-in rewarded ad behind the "Ad-free session" card in Settings.
 * Watching it to the end turns off full-screen ads (app open + interstitial)
 * until the app is closed.
 */
object RewardedAdManager {

    private const val TAG = "RewardedAd"

    enum class State { Idle, Loading, Ready, Failed }

    /** Observable by the Settings card. */
    var state by mutableStateOf(State.Idle)
        private set

    private var ad: RewardedAd? = null

    fun load(context: Context) {
        if (!AdsManager.canRequestAds || AdsManager.fullScreenAdsPaused) return
        if (state == State.Loading || state == State.Ready) return
        state = State.Loading
        RewardedAd.load(
            context.applicationContext,
            BuildConfig.ADMOB_REWARDED_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(loaded: RewardedAd) {
                    ad = loaded
                    state = State.Ready
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    ad = null
                    state = State.Failed
                    Log.w(TAG, "Load failed: ${error.message}")
                    Analytics.event(Analytics.Event.AD_LOAD_FAILED, "ad_format" to "rewarded", "code" to error.code)
                }
            }
        )
    }

    /** Shows the rewarded ad; the reward (ad-free session) is granted only if the user earns it. */
    fun show(activity: Activity) {
        val current = ad ?: return load(activity)
        current.setOnPaidEventListener { AdRevenue.report("rewarded", "ad_free_session", it, current.responseInfo) }
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdShowedFullScreenContent() {
                AdsManager.lastFullScreenAdAt = System.currentTimeMillis()
            }

            override fun onAdDismissedFullScreenContent() {
                ad = null
                state = State.Idle
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                ad = null
                state = State.Failed
                Log.w(TAG, "Show failed: ${error.message}")
            }
        }
        current.show(activity) { _ ->
            AdsManager.pauseFullScreenAdsForSession()
            Analytics.event(Analytics.Event.REWARDED_EARNED)
        }
    }
}
