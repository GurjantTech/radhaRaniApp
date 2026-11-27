package com.radharani.app.data.remote

import com.radharani.app.data.remote.dto.ChannelsResponseDto
import com.radharani.app.data.remote.dto.PlaylistItemsResponseDto
import com.radharani.app.data.remote.dto.VideosResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiInterface {

    /** Channel "uploads" playlist id and statistics (1 quota unit). */
    @GET("channels")
    suspend fun fetchChannel(
        @Query("id") channelId: String,
        @Query("key") apiKey: String,
        @Query("part") part: String = "contentDetails,statistics",
    ): ChannelsResponseDto

    /** One page (max 50) of a playlist (1 quota unit per page). */
    @GET("playlistItems")
    suspend fun fetchPlaylistItems(
        @Query("playlistId") playlistId: String,
        @Query("key") apiKey: String,
        @Query("pageToken") pageToken: String? = null,
        @Query("maxResults") maxResults: Int = 50,
        @Query("part") part: String = "snippet,contentDetails",
    ): PlaylistItemsResponseDto

    /** Statistics + duration for up to 50 comma-separated video ids (1 quota unit). */
    @GET("videos")
    suspend fun fetchVideoDetails(
        @Query("id") ids: String,
        @Query("key") apiKey: String,
        @Query("part") part: String = "statistics,contentDetails",
        @Query("maxResults") maxResults: Int = 50,
    ): VideosResponseDto
}
