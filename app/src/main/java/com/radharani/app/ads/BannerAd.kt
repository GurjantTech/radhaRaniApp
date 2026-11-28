package com.radharani.app.ads

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.radharani.app.BuildConfig
import com.radharani.app.analytics.Analytics

/**
 * Anchored adaptive banner (full width). Takes no space until an ad has loaded,
 * and is hidden entirely when ads can't be requested (no consent yet / SDK not ready).
 */
@Composable
fun BannerAd(placement: String, modifier: Modifier = Modifier) {
    if (!AdsManager.canRequestAds) return
    val context = LocalContext.current
    val widthDp = LocalConfiguration.current.screenWidthDp
    val adSize = remember(widthDp) {
        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
    }
    var loaded by remember { mutableStateOf(false) }

    val adView = remember(adSize) {
        AdView(context).apply {
            setAdSize(adSize)
            adUnitId = BuildConfig.ADMOB_BANNER_ID
            setOnPaidEventListener { AdRevenue.report("banner", placement, it, responseInfo) }
            adListener = object : AdListener() {
                override fun onAdLoaded() { loaded = true }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    loaded = false
                    Analytics.event(
                        Analytics.Event.AD_LOAD_FAILED,
                        "ad_format" to "banner", "placement" to placement, "code" to error.code
                    )
                }
            }
            loadAd(AdRequest.Builder().build())
        }
    }
    DisposableEffect(adView) { onDispose { adView.destroy() } }

    AndroidView(
        factory = { adView },
        modifier = modifier
            .fillMaxWidth()
            .height(if (loaded) adSize.height.dp else 0.dp)
    )
}
