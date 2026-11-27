package com.radharani.app.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.radharani.app.data.local.FavoritesStore
import com.radharani.app.domian.repository.VideoRepository
import com.radharani.app.ui.screens.model.VideoUi
import com.radharani.app.ui.screens.model.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Activity-scoped: shared by every screen so a heart tapped anywhere
 * updates all cards and the Favourites list at once.
 */
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val store: FavoritesStore,
    private val repository: VideoRepository,
) : ViewModel() {

    /** IDs of favourite videos (for hearts on cards). */
    val favoriteIds: StateFlow<Map<String, Long>> = store.favorites

    private val allVideos = MutableStateFlow<List<VideoUi>?>(null)

    /** Favourite videos, most recently added first. Null while loading. */
    val favoriteVideos: StateFlow<List<VideoUi>?> =
        combine(allVideos, store.favorites) { videos, favs ->
            videos?.filter { it.id in favs }?.sortedByDescending { favs[it.id] ?: 0L }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Reads saved videos (local only) so the list reflects the latest check. */
    fun loadVideos() {
        viewModelScope.launch {
            allVideos.value = runCatching {
                repository.getVideos().items.map { it.toUi() }
            }.getOrDefault(emptyList())
        }
    }

    fun toggle(video: VideoUi): Boolean = store.toggle(video.id)
}
