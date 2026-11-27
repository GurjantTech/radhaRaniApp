package com.radharani.app.data.repository

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.radharani.app.BuildConfig
import com.radharani.app.data.local.CachedVideos
import com.radharani.app.data.local.RefreshAvailability
import com.radharani.app.data.local.RefreshLimiter
import com.radharani.app.data.local.RefreshLockedException
import com.radharani.app.domian.repository.CheckResult
import com.radharani.app.data.local.VideoCache
import com.radharani.app.data.remote.ApiInterface
import com.radharani.app.data.remote.dto.IdDto
import com.radharani.app.data.remote.dto.ItemDto
import com.radharani.app.data.remote.dto.PlaylistItemDto
import com.radharani.app.data.remote.dto.SearchResponseDto
import com.radharani.app.data.remote.dto.SnippetDto
import com.radharani.app.data.remote.dto.ChannelStatsDto
import com.radharani.app.data.remote.dto.VideoStatsDto
import com.radharani.app.domian.repository.VideoRepository
import com.radharani.app.domian.repository.VideoResult
import com.radharani.app.domian.repository.VideoSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class VideoRepositoryImpl(
    private val api: ApiInterface,
    private val cache: VideoCache,
    private val limiter: RefreshLimiter,
    private val appContext: Context,
) : VideoRepository {

    private val refreshMutex = Mutex()

    private val _lastUpdated = MutableStateFlow(limiter.lastFetchMillis() ?: 0L)
    override val lastUpdated: StateFlow<Long> = _lastUpdated.asStateFlow()

    override fun autoRefreshAt(): Long = limiter.autoRefreshAt()

    override suspend fun autoRefreshIfDue(): Boolean = withContext(Dispatchers.IO) {
        refreshMutex.withLock {
            val now = System.currentTimeMillis()
            // Only when the user hasn't refreshed recently and the limit allows it.
            if (now < limiter.autoRefreshAt(now) || !limiter.availability(now).canRefresh) {
                return@withLock false
            }
            fetchAndSaveLocked()
            Log.i(TAG, "Automatic refresh done")
            true
        }
    }

    /**
     * Local-first: returns saved videos without touching the network.
     * Only a brand-new install (nothing saved yet) fetches once from YouTube.
     */
    override suspend fun getVideos(): VideoResult = withContext(Dispatchers.IO) {
        cache.read()?.let { return@withContext it.toResult(VideoSource.Cache) }

        try {
            fetchAndSave().toResult(VideoSource.Network)
        } catch (e: Exception) {
            Log.w(TAG, "First-run fetch failed, using bundled videos", e)
            loadBundled() ?: throw e
        }
    }

    override fun refreshAvailability(): RefreshAvailability = limiter.availability()

    override suspend fun checkForNewVideos(): CheckResult = withContext(Dispatchers.IO) {
        refreshMutex.withLock {
            val availability = limiter.availability()
            if (!availability.canRefresh) throw RefreshLockedException(availability)

            val before = cache.read()?.items.orEmpty().map { it.id.videoId }.toSet()
            val fresh = fetchAndSaveLocked()
            val newCount = if (before.isEmpty()) 0 else fresh.items.count { it.id.videoId !in before }
            CheckResult(fresh.toResult(VideoSource.Network), newCount)
        }
    }

    private suspend fun fetchAndSave(): CachedVideos = refreshMutex.withLock { fetchAndSaveLocked() }

    /** Calls YouTube, saves the result and records the fetch for the usage limit. Caller holds the lock. */
    private suspend fun fetchAndSaveLocked(): CachedVideos {
        val fresh = fetchAll()
        if (fresh.items.isEmpty()) error("YouTube returned no videos")
        cache.write(fresh)
        limiter.recordFetch()
        _lastUpdated.value = fresh.fetchedAtMillis
        Log.i(TAG, "Fetched ${fresh.items.size} videos from YouTube")
        return fresh
    }

    private suspend fun fetchAll(): CachedVideos {
        val key = BuildConfig.YOUTUBE_API_KEY
        val channelId = BuildConfig.YOUTUBE_CHANNEL_ID
        require(key.isNotBlank() && key != "null") { "YOU_TUBE_API_KEY missing in gradle.properties" }

        val channel = api.fetchChannel(channelId, key).items?.firstOrNull()
        val uploadsId = channel?.contentDetails?.relatedPlaylists?.uploads
            ?: error("Uploads playlist not found for channel")
        val channelStats = channel.statistics?.let {
            ChannelStatsDto(
                subscriberCount = it.subscriberCount?.toLongOrNull(),
                viewCount = it.viewCount?.toLongOrNull(),
                videoCount = it.videoCount?.toLongOrNull(),
                hiddenSubscriberCount = it.hiddenSubscriberCount,
            )
        }

        val result = mutableListOf<ItemDto>()
        var pageToken: String? = null
        var pages = 0
        do {
            val page = api.fetchPlaylistItems(uploadsId, key, pageToken)
            page.items.orEmpty().mapNotNullTo(result) { it.toItemDto() }
            pageToken = page.nextPageToken
            pages++
        } while (pageToken != null && pages < MAX_PAGES)
        val videos = result.distinctBy { it.id.videoId }
        return CachedVideos(
            fetchedAtMillis = System.currentTimeMillis(),
            items = attachStats(videos, key),
            channel = channelStats,
        )
    }

    /** Adds views, likes and duration (50 videos per request). Stats are optional: failures are ignored. */
    private suspend fun attachStats(videos: List<ItemDto>, key: String): List<ItemDto> {
        val stats = mutableMapOf<String, VideoStatsDto>()
        videos.map { it.id.videoId }.chunked(50).forEach { ids ->
            runCatching { api.fetchVideoDetails(ids.joinToString(","), key) }
                .onFailure { Log.w(TAG, "Video stats request failed", it) }
                .getOrNull()?.items.orEmpty().forEach { d ->
                    val id = d.id ?: return@forEach
                    stats[id] = VideoStatsDto(
                        viewCount = d.statistics?.viewCount?.toLongOrNull(),
                        likeCount = d.statistics?.likeCount?.toLongOrNull(),
                        commentCount = d.statistics?.commentCount?.toLongOrNull(),
                        durationSeconds = parseIsoDuration(d.contentDetails?.duration),
                    )
                }
        }
        return videos.map { it.copy(stats = stats[it.id.videoId]) }
    }

    private fun parseIsoDuration(value: String?): Long? {
        val m = value?.let { DURATION_REGEX.matchEntire(it) } ?: return null
        val (d, h, min, sec) = m.destructured
        return (d.toLongOrNull() ?: 0) * 86_400 + (h.toLongOrNull() ?: 0) * 3_600 +
            (min.toLongOrNull() ?: 0) * 60 + (sec.toLongOrNull() ?: 0)
    }

    private fun loadBundled(): VideoResult? = runCatching {
        val json = appContext.assets.open(BUNDLED_ASSET).bufferedReader().use { it.readText() }
        val items = Gson().fromJson(json, SearchResponseDto::class.java).items
        VideoResult(items, 0L, VideoSource.Bundled)
    }.getOrNull()?.takeIf { it.items.isNotEmpty() }

    private fun CachedVideos.toResult(source: VideoSource) =
        VideoResult(items, fetchedAtMillis, source, channel)

    private fun PlaylistItemDto.toItemDto(): ItemDto? {
        val s = snippet ?: return null
        val videoId = contentDetails?.videoId ?: s.resourceId?.videoId ?: return null
        // Private / deleted uploads still appear in the playlist without real content.
        if (s.title == "Private video" || s.title == "Deleted video") return null
        return ItemDto(
            id = IdDto(kind = "youtube#video", videoId = videoId),
            snippet = SnippetDto(
                title = s.title,
                description = s.description,
                thumbnails = s.thumbnails,
                channelTitle = s.channelTitle,
                channelId = s.channelId,
                publishedAt = contentDetails?.videoPublishedAt ?: s.publishedAt,
            )
        )
    }

    companion object {
        private const val TAG = "VideoRepository"
        private const val BUNDLED_ASSET = "YouTubeVideoListResponse.json"
        private const val MAX_PAGES = 10 // up to 500 videos
        private val DURATION_REGEX = Regex("P(?:(\\d+)D)?T?(?:(\\d+)H)?(?:(\\d+)M)?(?:(\\d+)S)?")

    }
}
