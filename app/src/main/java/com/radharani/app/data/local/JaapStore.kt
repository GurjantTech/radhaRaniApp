package com.radharani.app.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Saved progress for one mantra. */
data class JaapProgress(
    /** Beads counted in the current mala (0 until [JaapStore.MALA_SIZE]). */
    val current: Int = 0,
    val malasCompleted: Int = 0,
    val today: Int = 0,
    val lifetime: Long = 0,
)

/** Persists jaap counts per mantra on the device (SharedPreferences). */
class JaapStore(context: Context) {

    private val prefs = context.getSharedPreferences("jaap", Context.MODE_PRIVATE)

    init {
        // First run of the "today total": seed it from the per-mantra counts and save it
        // immediately, so later chants simply add one (no double counting).
        if (prefs.getString("all_today_day", null) == null) {
            prefs.edit()
                .putInt("all_today", readTodayTotal())
                .putString("all_today_day", todayKey())
                .apply()
        }
    }

    private val _todayTotal = MutableStateFlow(readTodayTotal())
    /** Chants counted today across all mantras (resets each day). */
    val todayTotal: StateFlow<Int> = _todayTotal.asStateFlow()

    /** Call once per chant, for the "today" total shown on Home. */
    fun addToTodayTotal() {
        val updated = readTodayTotal() + 1
        prefs.edit()
            .putInt("all_today", updated)
            .putString("all_today_day", todayKey())
            .apply()
        _todayTotal.value = updated
    }

    /** Re-reads the total (e.g. after midnight) and publishes it. */
    fun refreshTodayTotal() {
        _todayTotal.value = readTodayTotal()
    }

    private fun readTodayTotal(): Int {
        val today = todayKey()
        return when (prefs.getString("all_today_day", null)) {
            today -> prefs.getInt("all_today", 0)
            null -> {
                // First run of this feature: include chants already counted today per mantra.
                prefs.all.keys
                    .filter { it.startsWith("today_") }
                    .map { it.removePrefix("today_") }
                    .filter { prefs.getString("day_$it", null) == today }
                    .sumOf { prefs.getInt("today_$it", 0) }
            }
            else -> 0
        }
    }

    fun progress(mantraId: String): JaapProgress {
        val sameDay = prefs.getString("day_$mantraId", null) == todayKey()
        return JaapProgress(
            current = prefs.getInt("current_$mantraId", 0),
            malasCompleted = prefs.getInt("malas_$mantraId", 0),
            today = if (sameDay) prefs.getInt("today_$mantraId", 0) else 0,
            lifetime = prefs.getLong("lifetime_$mantraId", 0L),
        )
    }

    fun save(mantraId: String, progress: JaapProgress) {
        prefs.edit()
            .putInt("current_$mantraId", progress.current)
            .putInt("malas_$mantraId", progress.malasCompleted)
            .putInt("today_$mantraId", progress.today)
            .putString("day_$mantraId", todayKey())
            .putLong("lifetime_$mantraId", progress.lifetime)
            .apply()
    }

    var selectedMantraId: String?
        get() = prefs.getString("selected", null)
        set(value) = prefs.edit().putString("selected", value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration", true)
        set(value) = prefs.edit().putBoolean("vibration", value).apply()

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    companion object {
        const val MALA_SIZE = 108
    }
}
