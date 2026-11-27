package com.radharani.app.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The user's favourite videos, saved on the device.
 * Exposed as a [StateFlow] of videoId → time added, so every screen updates instantly.
 */
class FavoritesStore(context: Context) {

    private val prefs = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
    private val _favorites = MutableStateFlow(load())
    val favorites: StateFlow<Map<String, Long>> = _favorites.asStateFlow()

    /** Adds or removes [videoId]. Returns true if it is now a favourite. */
    @Synchronized
    fun toggle(videoId: String): Boolean {
        val current = _favorites.value
        val updated = if (videoId in current) current - videoId
        else current + (videoId to System.currentTimeMillis())
        _favorites.value = updated
        prefs.edit()
            .putString(KEY, updated.entries.joinToString(",") { "${it.key}:${it.value}" })
            .apply()
        return videoId in updated
    }

    private fun load(): Map<String, Long> =
        prefs.getString(KEY, "").orEmpty()
            .split(',')
            .mapNotNull { entry ->
                val sep = entry.lastIndexOf(':')
                if (sep <= 0) null
                else entry.substring(0, sep) to (entry.substring(sep + 1).toLongOrNull() ?: 0L)
            }
            .toMap()

    private companion object {
        const val KEY = "ids"
    }
}
