package com.radharani.app.data.remote.dto

// Fields are nullable because Gson can leave any field null when the API omits it.

/** Shape of the bundled asset (YouTube search response) and of the app's video items. */
data class SearchResponseDto(
    val nextPageToken: String? = null,
    val pageInfo: PageInfoDto? = null,
    val items: List<ItemDto> = emptyList(),
)
data class PageInfoDto(val totalResults: Int, val resultsPerPage: Int)
data class ItemDto(val id: IdDto, val snippet: SnippetDto, val stats: VideoStatsDto? = null)

/** Per-video numbers stored with each item (null when not fetched yet). */
data class VideoStatsDto(
    val viewCount: Long?,
    val likeCount: Long?,
    val commentCount: Long?,
    val durationSeconds: Long?,
)

/** Channel-level numbers shown in the home header. */
data class ChannelStatsDto(
    val subscriberCount: Long?,
    val viewCount: Long?,
    val videoCount: Long?,
    val hiddenSubscriberCount: Boolean?,
)
data class IdDto(val kind: String?, val videoId: String)
data class SnippetDto(
    val title: String?,
    val description: String?,
    val thumbnails: ThumbnailsDto?,
    val channelTitle: String?,
    val channelId: String?,
    val publishedAt: String?,
)
data class ThumbnailsDto(val medium: Medium?)
data class Medium(val url: String?)

// ── channels.list ──
data class ChannelsResponseDto(val items: List<ChannelDto>? = null)
data class ChannelDto(
    val contentDetails: ChannelContentDetailsDto?,
    val statistics: ChannelStatisticsDto?,
)
data class ChannelStatisticsDto(
    val viewCount: String?,
    val subscriberCount: String?,
    val hiddenSubscriberCount: Boolean?,
    val videoCount: String?,
)
data class ChannelContentDetailsDto(val relatedPlaylists: RelatedPlaylistsDto?)
data class RelatedPlaylistsDto(val uploads: String?)

// ── playlistItems.list ──
data class PlaylistItemsResponseDto(
    val nextPageToken: String? = null,
    val items: List<PlaylistItemDto>? = null,
)
data class PlaylistItemDto(
    val snippet: PlaylistSnippetDto?,
    val contentDetails: PlaylistContentDetailsDto?,
)
data class PlaylistSnippetDto(
    val title: String?,
    val description: String?,
    val channelTitle: String?,
    val channelId: String?,
    val publishedAt: String?,
    val thumbnails: ThumbnailsDto?,
    val resourceId: ResourceIdDto?,
)
data class PlaylistContentDetailsDto(val videoId: String?, val videoPublishedAt: String?)
data class ResourceIdDto(val kind: String?, val videoId: String?)

// ── videos.list ──
data class VideosResponseDto(val items: List<VideoDetailDto>? = null)
data class VideoDetailDto(
    val id: String?,
    val statistics: VideoStatisticsDto?,
    val contentDetails: VideoContentDetailsDto?,
)
data class VideoStatisticsDto(val viewCount: String?, val likeCount: String?, val commentCount: String?)
data class VideoContentDetailsDto(val duration: String?)
