package com.radharani.app.ads

import com.google.android.gms.ads.AdValue
import com.google.android.gms.ads.ResponseInfo
import com.radharani.app.analytics.Analytics

/**
 * AdMob paid events: each impression's estimated revenue, from every format, as the custom `ad_revenue` event. It is not
 * Firebase's standard `ad_impression`, which a linked AdMob account logs on its own (logging both would count the revenue
 * twice). Gives ad revenue per user in BigQuery. `value` is in `currency` units (micros / 1,000,000).
 */
internal object AdRevenue {
    fun report(format: String, placement: String?, value: AdValue, info: ResponseInfo?) {
        val precision = when (value.precisionType) {
            AdValue.PrecisionType.PRECISE -> "precise"
            AdValue.PrecisionType.ESTIMATED -> "estimated"
            AdValue.PrecisionType.PUBLISHER_PROVIDED -> "publisher_provided"
            else -> "unknown"
        }
        val source = runCatching { info?.loadedAdapterResponseInfo?.adSourceName }.getOrNull()
        Analytics.event(
            Analytics.Event.AD_REVENUE,
            "ad_platform" to "admob",
            "ad_format" to format,
            "placement" to placement,
            "ad_source" to (source ?: "unknown"),
            "value" to value.valueMicros / 1_000_000.0,
            "currency" to value.currencyCode,
            "precision" to precision,
        )
    }
}
