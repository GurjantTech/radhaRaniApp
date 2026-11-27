package com.radharani.app.ads

import android.app.Activity
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Central place for ad set-up:
 *  1. Collects consent with Google's UMP (required for EEA/UK users).
 *  2. Applies family-safe request settings (child-directed, max content rating "G").
 *  3. Initialises the Mobile Ads SDK and flips [canRequestAds] so screens can load ads.
 */
object AdsManager {

    private const val TAG = "AdsManager"

    /**
     * The app's content is made for children, so ads are requested as child-directed:
     * no personalised ads and only family-safe creatives. Keep this true unless your
     * Play Console target audience is strictly 13+ and you have reviewed the Families policy.
     */
    const val CHILD_DIRECTED = true

    private val started = AtomicBoolean(false)

    /**
     * True after the user watched a rewarded ad in Settings: no app open or interstitial
     * ads until the app process ends ("this session"). Native card ads are unaffected.
     */
    var fullScreenAdsPaused by mutableStateOf(false)
        private set

    fun pauseFullScreenAdsForSession() {
        fullScreenAdsPaused = true
    }

    /** Last time any full-screen ad was shown, so two never appear back to back. */
    @Volatile
    var lastFullScreenAdAt = 0L

    /** Becomes true once consent is resolved and the SDK is ready. Compose reads this. */
    var canRequestAds by mutableStateOf(false)
        private set

    /** Call from the launcher activity's onCreate. Safe to call more than once. */
    fun start(activity: Activity) {
        val consent = UserMessagingPlatform.getConsentInformation(activity)
        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(CHILD_DIRECTED)
            .build()

        consent.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    formError?.let { Log.w(TAG, "Consent form: ${it.message}") }
                    initIfAllowed(activity, consent)
                }
            },
            { error ->
                Log.w(TAG, "Consent update failed: ${error.message}")
                initIfAllowed(activity, consent)
            }
        )
        // Returning users who already gave consent can start loading ads right away.
        initIfAllowed(activity, consent)
    }

    private fun initIfAllowed(activity: Activity, consent: ConsentInformation) {
        if (!consent.canRequestAds() || !started.compareAndSet(false, true)) return

        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder()
                .setTagForChildDirectedTreatment(
                    if (CHILD_DIRECTED) RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE
                    else RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_UNSPECIFIED
                )
                .setTagForUnderAgeOfConsent(
                    if (CHILD_DIRECTED) RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_TRUE
                    else RequestConfiguration.TAG_FOR_UNDER_AGE_OF_CONSENT_UNSPECIFIED
                )
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                .build()
        )

        val app = activity.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            // Initialising on a background thread keeps app start smooth.
            MobileAds.initialize(app) {}
            withContext(Dispatchers.Main) {
                canRequestAds = true
                AppOpenAdManager.load(app)
                NativeAds.preload(app, NativeAds.EXIT) // ready before the user presses Back
            }
        }
    }
}
