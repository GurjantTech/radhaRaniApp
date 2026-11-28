package com.radharani.app.ads

import com.radharani.app.analytics.Analytics

import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateMapOf
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.radharani.app.BuildConfig
import java.util.concurrent.TimeUnit

/**
 * Loads and caches one native ad per placement, so scrolling a list doesn't
 * request a new ad every time a card re-appears. Ads refresh after ~50 minutes.
 */
object NativeAds {

    // Placement keys
    const val HOME_FEED = "home_feed"
    const val HOME_LIST = "home_list_"      // + index
    const val SHORTS = "shorts"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val JAAP = "jaap"
    const val MANTRA_INFO = "mantra_info"
    const val EXIT = "exit"
    const val SHORTS_ROW = "shorts_row_"    // + slot index (Bite-size Shorts carousel)
    const val SHORTS_GRID = "shorts_grid_"  // + slot index (Shorts tab grid)
    const val STORIES = "stories_"          // + slot index (story lists)
    const val FAVORITES_LIST = "favs_"      // + slot index (My Favourites)

    private const val TAG = "NativeAds"
    private val FRESH_MILLIS = TimeUnit.MINUTES.toMillis(50)
    private val RETRY_AFTER_FAIL_MILLIS = TimeUnit.MINUTES.toMillis(1)

    /** Observable by Compose: a card appears as soon as its ad is loaded. */
    private val ads = mutableStateMapOf<String, NativeAd>()
    private val loadedAt = mutableMapOf<String, Long>()
    /** Observable so in-list ad slots can disappear when their ad fails to load. */
    private val failedAt = mutableStateMapOf<String, Long>()
    private val loading = mutableSetOf<String>()

    fun get(key: String): NativeAd? = ads[key]

    /** True when a slot should be hidden (ads off, or its ad failed recently). */
    fun isUnavailable(key: String): Boolean =
        !AdsManager.canRequestAds || System.currentTimeMillis() - (failedAt[key] ?: 0) < RETRY_AFTER_FAIL_MILLIS

    fun preload(context: Context, key: String, portrait: Boolean = false) {
        if (!AdsManager.canRequestAds || key in loading) return
        val now = System.currentTimeMillis()
        if (ads[key] != null && now - (loadedAt[key] ?: 0) < FRESH_MILLIS) return
        if (now - (failedAt[key] ?: 0) < RETRY_AFTER_FAIL_MILLIS) return

        loading += key
        AdLoader.Builder(context.applicationContext, BuildConfig.ADMOB_NATIVE_ID)
            .forNativeAd { ad ->
                ad.setOnPaidEventListener { AdRevenue.report("native", key, it, ad.responseInfo) }
                loading -= key
                failedAt.remove(key)
                ads.remove(key)?.destroy()
                ads[key] = ad
                loadedAt[key] = System.currentTimeMillis()
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    loading -= key
                    failedAt[key] = System.currentTimeMillis()
                    Log.w(TAG, "[$key] load failed: ${error.message}")
                    Analytics.event(Analytics.Event.AD_LOAD_FAILED, "ad_format" to "native", "placement" to key, "code" to error.code)
                }
            })
            .withNativeAdOptions(
                NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .setMediaAspectRatio(
                        if (portrait) NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_PORTRAIT
                        else NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_LANDSCAPE
                    )
                    .build()
            )
            .build()
            .loadAd(AdRequest.Builder().build())
    }
}
