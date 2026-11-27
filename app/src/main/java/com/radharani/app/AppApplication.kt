package com.radharani.app

import com.radharani.app.analytics.Analytics

import android.app.Application
import com.google.firebase.crashlytics.FirebaseCrashlytics
import androidx.work.WorkManager
import com.radharani.app.ads.AppOpenAdManager
import com.radharani.app.data.local.OnboardingPrefs
import com.radharani.app.data.sync.AutoRefreshWorker
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AppApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firebase: Crashlytics collects crashes automatically; Analytics logs screens/events.
        FirebaseCrashlytics.getInstance().apply {
            isCrashlyticsCollectionEnabled = true
            setCustomKey("build_type", if (BuildConfig.DEBUG) "debug" else "release")
        }
        Analytics.init(this)
        // Remove the schedule used by an older build, then schedule the current one:
        // an automatic refresh twice a week unless the user already tapped "Check now".
        WorkManager.getInstance(this).cancelUniqueWork(LEGACY_SYNC_WORK)
        AutoRefreshWorker.schedule(this)

        // App open ads: never before the user has finished the welcome screens.
        val onboarding = OnboardingPrefs(this)
        AppOpenAdManager.shouldShow = { onboarding.completed }
        AppOpenAdManager.register(this)
    }

    private companion object {
        const val LEGACY_SYNC_WORK = "video-sync-twice-weekly"
    }
}
