package com.radharani.app.ui.screens.jaap

import androidx.lifecycle.ViewModel
import com.radharani.app.data.local.JaapProgress
import com.radharani.app.data.local.JaapStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject

data class JaapUiState(
    val mantra: Mantra,
    val progress: JaapProgress,
    val vibrationEnabled: Boolean,
)

@HiltViewModel
class JaapViewModel @Inject constructor(
    private val store: JaapStore,
) : ViewModel() {

    private val initial = Mantras.firstOrNull { it.id == store.selectedMantraId } ?: Mantras.first()

    private val _state = MutableStateFlow(
        JaapUiState(initial, store.progress(initial.id), store.vibrationEnabled)
    )
    val state = _state.asStateFlow()

    /** Fires once each time a full mala (108) is completed. */
    private val _malaCompleted = Channel<Int>(Channel.CONFLATED)
    val malaCompleted = _malaCompleted.receiveAsFlow()

    fun selectMantra(mantra: Mantra) {
        store.selectedMantraId = mantra.id
        _state.value = _state.value.copy(mantra = mantra, progress = store.progress(mantra.id))
    }

    /** Counts one chant. Returns true when this tap completed a mala. */
    fun chant(): Boolean {
        val s = _state.value
        val p = s.progress
        val next = p.current + 1
        val completed = next >= JaapStore.MALA_SIZE
        val updated = p.copy(
            current = if (completed) 0 else next,
            malasCompleted = p.malasCompleted + if (completed) 1 else 0,
            today = p.today + 1,
            lifetime = p.lifetime + 1,
        )
        store.save(s.mantra.id, updated)
        store.addToTodayTotal()
        _state.value = s.copy(progress = updated)
        if (completed) _malaCompleted.trySend(updated.malasCompleted)
        return completed
    }

    /** Restarts the current mala only; totals are kept. */
    fun resetRound() {
        val s = _state.value
        val updated = s.progress.copy(current = 0)
        store.save(s.mantra.id, updated)
        _state.value = s.copy(progress = updated)
    }

    fun toggleVibration() {
        val enabled = !_state.value.vibrationEnabled
        store.vibrationEnabled = enabled
        _state.value = _state.value.copy(vibrationEnabled = enabled)
    }
}
