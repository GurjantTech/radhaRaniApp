package com.radharani.app.ui.screens.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.radharani.app.data.local.JaapStore
import com.radharani.app.domian.repository.VideoRepository
import com.radharani.app.domian.repository.VideoResult
import com.radharani.app.ui.screens.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeScreenVM @Inject constructor(
    private val videoRepository: VideoRepository,
    private val jaapStore: JaapStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeScreenUiState>(HomeScreenUiState.Loading)
    val uiState = _uiState.asStateFlow()

    /** Chants counted today across all mantras, for the Mantra Jaap card. */
    val todayJaap: StateFlow<Int> = jaapStore.todayTotal

    init {
        jaapStore.refreshTodayTotal() // resets after midnight
        fetchVideo()

        // Reload whenever videos are refreshed elsewhere (Settings, background job).
        viewModelScope.launch {
            videoRepository.lastUpdated.drop(1).distinctUntilChanged().collect { reloadSilently() }
        }
        // Automatic twice-a-week refresh, if one is due and the user hasn't refreshed.
        viewModelScope.launch {
            runCatching { videoRepository.autoRefreshIfDue() }
        }
    }

    /** Loads saved videos (no YouTube call, except once on a fresh install). */
    fun fetchVideo() {
        _uiState.value = HomeScreenUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                videoRepository.getVideos().toUiState()
            } catch (e: Exception) {
                HomeScreenUiState.Error("We couldn't load the videos. Please check your internet and try again.")
            }
        }
    }

    /** Swaps in freshly saved videos without showing the loading skeleton. */
    private suspend fun reloadSilently() {
        runCatching { videoRepository.getVideos().toUiState() }
            .onSuccess { _uiState.value = it }
    }

    private fun VideoResult.toUiState(): HomeScreenUiState {
        val videos = items.map { it.toUi() }.sortedByDescending { it.publishedAtMillis }
        return if (videos.isNotEmpty()) HomeScreenUiState.Success(videos, lastUpdatedMillis, source, channel)
        else HomeScreenUiState.Error("No videos found yet. Please check back soon!")
    }
}
