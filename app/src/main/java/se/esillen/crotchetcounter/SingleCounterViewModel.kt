package se.esillen.crotchetcounter

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Generic ViewModel for a single counter.
 * Can be reused for both rows and crochets counters.
 */
class SingleCounterViewModel(initialValue: Int = 0) : ViewModel() {
    
    private val _value = MutableStateFlow(initialValue.coerceIn(MIN_VALUE, MAX_VALUE))
    val value: StateFlow<Int> = _value.asStateFlow()
    
    companion object {
        private const val MIN_VALUE = 0
        private const val MAX_VALUE = 999
    }
    
    /**
     * Increments the counter (maximum 999).
     */
    fun increment() {
        if (_value.value < MAX_VALUE) {
            _value.value += 1
        }
    }
    
    /**
     * Decrements the counter (minimum 0).
     */
    fun decrement() {
        if (_value.value > MIN_VALUE) {
            _value.value -= 1
        }
    }
    
    /**
     * Resets the counter to 0.
     */
    fun reset() {
        _value.value = 0
    }
    
    /**
     * Sets the counter to a specific value.
     */
    fun setValue(newValue: Int) {
        _value.value = newValue.coerceIn(MIN_VALUE, MAX_VALUE)
    }
    
    /**
     * Gets the current counter value.
     */
    fun getValue(): Int = _value.value
}

