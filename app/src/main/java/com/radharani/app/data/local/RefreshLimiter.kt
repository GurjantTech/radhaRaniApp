package com.radharani.app.data.local

import android.content.Context
import java.util.concurrent.TimeUnit

/** Whether the user may check YouTube for new videos right now. */
data class RefreshAvailability(
    val canRefresh: Boolean,
    /** When the next check unlocks (epoch millis); 0 when available now. */
    val nextAvailableAtMillis: Long,
    /** Checks used in the current rolling 7-day window. */
    val usedThisWeek: Int,
    val maxPerWeek: Int,
)

/**
 * Enforces the API usage rule for YouTube fetches:
 *  • at most [MAX_PER_WEEK] fetches in any rolling 7 days, and
 *  • at least [MIN_GAP_MILLIS] (3 days) between two fetches.
 * Fetch times are stored in SharedPreferences so the rule survives restarts.
 */
class RefreshLimiter(context: Context) {

    private val prefs = context.getSharedPreferences("refresh_limiter", Context.MODE_PRIVATE)

    fun availability(now: Long = System.currentTimeMillis()): RefreshAvailability {
        // If the device clock moved backwards, treat future timestamps as "now".
        val history = history().map { minOf(it, now) }
        val inWindow = history.filter { now - it < WEEK_MILLIS }.sorted()

        val gapUnlock = history.maxOrNull()?.plus(MIN_GAP_MILLIS) ?: 0L
        val weeklyUnlock = if (inWindow.size >= MAX_PER_WEEK) {
            // The oldest fetch in the window must age out first.
            inWindow[inWindow.size - MAX_PER_WEEK] + WEEK_MILLIS
        } else 0L
        val unlockAt = maxOf(gapUnlock, weeklyUnlock)

        return RefreshAvailability(
            canRefresh = now >= unlockAt,
            nextAvailableAtMillis = if (now >= unlockAt) 0L else unlockAt,
            usedThisWeek = inWindow.size,
            maxPerWeek = MAX_PER_WEEK,
        )
    }

    /** Time of the most recent fetch (manual or automatic), or null if never fetched. */
    fun lastFetchMillis(now: Long = System.currentTimeMillis()): Long? =
        history().maxOrNull()?.let { minOf(it, now) }

    /**
     * When the next automatic refresh should run: 3.5 days after the last fetch,
     * but never earlier than the usage limit allows. 0 = due now.
     */
    fun autoRefreshAt(now: Long = System.currentTimeMillis()): Long {
        val last = lastFetchMillis(now) ?: return 0L
        return maxOf(last + AUTO_INTERVAL_MILLIS, availability(now).nextAvailableAtMillis)
    }

    fun recordFetch(now: Long = System.currentTimeMillis()) {
        val kept = history().filter { now - it < WEEK_MILLIS * 2 } + now
        prefs.edit().putString(KEY, kept.joinToString(",")).apply()
    }

    private fun history(): List<Long> =
        prefs.getString(KEY, "").orEmpty()
            .split(',')
            .mapNotNull { it.trim().toLongOrNull() }

    companion object {
        private const val KEY = "fetch_times"
        const val MAX_PER_WEEK = 2
        val MIN_GAP_MILLIS: Long = TimeUnit.DAYS.toMillis(3)
        val WEEK_MILLIS: Long = TimeUnit.DAYS.toMillis(7)
        /** Automatic refresh spacing: twice a week. */
        val AUTO_INTERVAL_MILLIS: Long = TimeUnit.HOURS.toMillis(84)
    }
}

/** Thrown when a check is attempted before it is allowed. */
class RefreshLockedException(val availability: RefreshAvailability) :
    IllegalStateException("Refresh not available until ${availability.nextAvailableAtMillis}")
