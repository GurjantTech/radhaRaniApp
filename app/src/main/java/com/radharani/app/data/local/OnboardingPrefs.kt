package com.radharani.app.data.local

import android.content.Context

/** Remembers whether the user has finished (or skipped) the intro screens. */
class OnboardingPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    var completed: Boolean
        get() = prefs.getBoolean(KEY, false)
        set(value) = prefs.edit().putBoolean(KEY, value).apply()

    private companion object {
        const val KEY = "onboarding_completed"
    }
}
