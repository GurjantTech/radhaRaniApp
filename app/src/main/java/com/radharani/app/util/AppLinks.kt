package com.radharani.app.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.radharani.app.BuildConfig

/**
 * External links used by the Settings screen.
 * Update the constants below — everything else is derived automatically.
 */
object AppLinks {

    /** Email address that receives "Send feedback". Leave blank to let the user pick a recipient. */
    const val FEEDBACK_EMAIL = ""

    /**
     * Your Play Store developer page, e.g. "https://play.google.com/store/apps/dev?id=1234567890".
     * Leave blank to fall back to a Play Store search for [DEVELOPER_NAME].
     */
    const val DEVELOPER_PAGE_URL = ""

    /** Developer name exactly as shown on Google Play (used for the "More apps" fallback). */
    const val DEVELOPER_NAME = "Radha Rani Kids"

    const val APP_NAME = "Radha Rani"

    private const val PACKAGE = BuildConfig.APPLICATION_ID

    val playStoreWebUrl = "https://play.google.com/store/apps/details?id=$PACKAGE"
    val versionLabel = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"

    /** Opens this app's Play Store page (where users can rate it). */
    fun rateApp(context: Context) = openMarketOrWeb(
        context,
        market = "market://details?id=$PACKAGE",
        web = playStoreWebUrl,
    )

    fun shareApp(context: Context) {
        val text = "🙏 Radhe Radhe! I'm loving $APP_NAME — Krishna stories, bhajans & moral lessons for kids.\n\n" +
            "Download free: $playStoreWebUrl"
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, APP_NAME)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        start(context, Intent.createChooser(send, "Share $APP_NAME"))
    }

    fun moreApps(context: Context) {
        if (DEVELOPER_PAGE_URL.isNotBlank()) {
            start(context, Intent(Intent.ACTION_VIEW, Uri.parse(DEVELOPER_PAGE_URL)))
        } else {
            val query = Uri.encode("pub:\"$DEVELOPER_NAME\"")
            openMarketOrWeb(
                context,
                market = "market://search?q=$query&c=apps",
                web = "https://play.google.com/store/search?q=$query&c=apps",
            )
        }
    }

    fun sendFeedback(context: Context) {
        val body = buildString {
            appendLine()
            appendLine()
            appendLine("———")
            appendLine("$APP_NAME $versionLabel")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
            if (FEEDBACK_EMAIL.isNotBlank()) putExtra(Intent.EXTRA_EMAIL, arrayOf(FEEDBACK_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, "Feedback — $APP_NAME ${BuildConfig.VERSION_NAME}")
            putExtra(Intent.EXTRA_TEXT, body)
        }
        // No email app installed → let them review on Play Store instead.
        if (!start(context, intent)) rateApp(context)
    }

    fun openYouTubeChannel(context: Context) {
        start(
            context,
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/channel/${BuildConfig.YOUTUBE_CHANNEL_ID}?sub_confirmation=1"))
        )
    }

    private fun openMarketOrWeb(context: Context, market: String, web: String) {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse(market))
            .addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        if (!start(context, marketIntent)) start(context, Intent(Intent.ACTION_VIEW, Uri.parse(web)))
    }

    private fun start(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
