package com.radharani.app.data.local

import android.content.Context
import com.google.gson.Gson
import com.radharani.app.data.remote.dto.ChannelStatsDto
import com.radharani.app.data.remote.dto.ItemDto
import java.io.File

/** What is stored on disk: the video list, channel stats and when they were fetched. */
data class CachedVideos(
    val fetchedAtMillis: Long,
    val items: List<ItemDto>,
    val channel: ChannelStatsDto? = null,
    /** Bumped when the stored format changes; older caches are treated as stale. */
    val schemaVersion: Int = CURRENT_SCHEMA,
) {
    companion object {
        const val CURRENT_SCHEMA = 2
    }
}

/**
 * Stores the latest video list as a JSON file in the app's private storage.
 * Writes go to a temp file first so a crash can never leave a half-written cache.
 */
class VideoCache(context: Context, private val gson: Gson = Gson()) {

    private val file = File(context.filesDir, "videos_cache.json")
    private val lock = Any()

    fun read(): CachedVideos? = synchronized(lock) {
        if (!file.exists()) return null
        runCatching { gson.fromJson(file.readText(), CachedVideos::class.java) }
            .getOrNull()
            ?.takeIf { it.items.isNotEmpty() }
    }

    fun write(data: CachedVideos) = synchronized(lock) {
        val tmp = File(file.parentFile, "${file.name}.tmp")
        tmp.writeText(gson.toJson(data))
        if (!tmp.renameTo(file)) {
            file.delete()
            tmp.renameTo(file)
        }
    }
}
