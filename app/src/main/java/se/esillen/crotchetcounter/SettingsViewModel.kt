package se.esillen.crotchetcounter

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel for managing settings state.
 */
class SettingsViewModel : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    /**
     * Initializes the ViewModel with saved settings.
     */
    fun loadSettings(deadzone: Float, debounceMs: Long, clickMode: Boolean) {
        _uiState.update {
            it.copy(
                deadzone = deadzone,
                debounceMs = debounceMs,
                clickMode = clickMode
            )
        }
    }
    
    /**
     * Updates the deadzone value.
     */
    fun setDeadzone(deadzone: Float) {
        _uiState.update { it.copy(deadzone = deadzone) }
    }
    
    /**
     * Updates the debounce delay value.
     */
    fun setDebounce(debounceMs: Long) {
        _uiState.update { it.copy(debounceMs = debounceMs) }
    }
    
    /**
     * Toggles between movement mode and click mode.
     */
    fun setClickMode(clickMode: Boolean) {
        _uiState.update { it.copy(clickMode = clickMode) }
    }
}

/**
 * UI state for settings screen.
 */
data class SettingsUiState(
    val deadzone: Float = CounterPreferences.DEFAULT_DEADZONE,
    val debounceMs: Long = CounterPreferences.DEFAULT_DEBOUNCE,
    val clickMode: Boolean = CounterPreferences.DEFAULT_CLICK_MODE
)
