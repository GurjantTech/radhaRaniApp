package com.radharani.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.radharani.app.data.local.RefreshAvailability
import com.radharani.app.data.local.RefreshLockedException
import com.radharani.app.domian.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Drives the fresh-content card on the Settings screen. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: VideoRepository,
) : ViewModel() {

    private val _availability = MutableStateFlow(repository.refreshAvailability())
    val availability: StateFlow<RefreshAvailability> = _availability.asStateFlow()

    private val _autoRefreshAt = MutableStateFlow(repository.autoRefreshAt())
    val autoRefreshAt: StateFlow<Long> = _autoRefreshAt.asStateFlow()

    val lastUpdated: StateFlow<Long> = repository.lastUpdated

    private val _isChecking = MutableStateFlow(false)
    val isChecking = _isChecking.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    /** Re-reads limits/timers; called when a countdown reaches zero. */
    fun refreshTimers() {
        _availability.value = repository.refreshAvailability()
        _autoRefreshAt.value = repository.autoRefreshAt()
        // If the automatic refresh is due while the user is here, run it now.
        if (_autoRefreshAt.value <= System.currentTimeMillis() && !_isChecking.value) {
            viewModelScope.launch {
                _isChecking.value = true
                runCatching { repository.autoRefreshIfDue() }
                _isChecking.value = false
                _availability.value = repository.refreshAvailability()
                _autoRefreshAt.value = repository.autoRefreshAt()
            }
        }
    }

    fun checkNow() {
        if (_isChecking.value) return
        _isChecking.value = true
        viewModelScope.launch {
            try {
                val result = repository.checkForNewVideos()
                _messages.send(
                    when (result.newVideoCount) {
                        0 -> "You're all caught up! No new videos yet 🙏"
                        1 -> "1 new video added ✨"
                        else -> "${result.newVideoCount} new videos added ✨"
                    }
                )
            } catch (e: RefreshLockedException) {
                _messages.send("You can check again a little later.")
            } catch (e: Exception) {
                _messages.send("Couldn't reach YouTube. Please check your internet and try again.")
            } finally {
                _isChecking.value = false
                _availability.value = repository.refreshAvailability()
                _autoRefreshAt.value = repository.autoRefreshAt()
            }
        }
    }
}
