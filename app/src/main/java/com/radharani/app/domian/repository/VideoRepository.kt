package com.radharani.app.domian.repository

import com.radharani.app.data.local.RefreshAvailability
import kotlinx.coroutines.flow.StateFlow
import com.radharani.app.data.remote.dto.ChannelStatsDto
import com.radharani.app.data.remote.dto.ItemDto

/** Where the returned videos came from. */
enum class VideoSource { Network, Cache, Bundled }

data class VideoResult(
    val items: List<ItemDto>,
    /** When the data was fetched from YouTube; 0 for the bundled fallback. */
    val lastUpdatedMillis: Long,
    val source: VideoSource,
    val channel: ChannelStatsDto? = null,
)

/** Outcome of a user-initiated "check for new videos". */
data class CheckResult(val result: VideoResult, val newVideoCount: Int)

interface VideoRepository {
    /**
     * Returns saved videos without calling YouTube. Only when nothing has ever been
     * saved (first install) does it fetch once; on failure it falls back to the bundled list.
     */
    suspend fun getVideos(): VideoResult

    /** Whether the "check for new videos" button may be used now, and when it unlocks. */
    fun refreshAvailability(): RefreshAvailability

    /**
     * Calls YouTube for the latest videos. Allowed at most twice a week with a 3-day gap.
     * @throws com.radharani.app.data.local.RefreshLockedException if called too early.
     */
    suspend fun checkForNewVideos(): CheckResult

    /** Time of the last successful fetch; emits again whenever videos are refreshed. */
    val lastUpdated: StateFlow<Long>

    /** When the next automatic refresh will run (epoch millis; 0 = due now). */
    fun autoRefreshAt(): Long

    /**
     * Refreshes automatically if the user hasn't refreshed for 3.5 days and the
     * weekly limit allows it. Returns true if new data was fetched.
     */
    suspend fun autoRefreshIfDue(): Boolean
}
