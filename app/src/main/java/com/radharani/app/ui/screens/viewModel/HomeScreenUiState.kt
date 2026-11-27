package com.radharani.app.ui.screens.viewModel

import com.radharani.app.data.remote.dto.ChannelStatsDto
import com.radharani.app.domian.repository.VideoSource
import com.radharani.app.ui.screens.model.VideoUi

sealed class HomeScreenUiState {
    object Loading : HomeScreenUiState()
    data class Success(
        val videoList: List<VideoUi>,
        val lastUpdatedMillis: Long,
        val source: VideoSource,
        val channel: ChannelStatsDto? = null,
    ) : HomeScreenUiState()
    data class Error(val message: String) : HomeScreenUiState()
}
