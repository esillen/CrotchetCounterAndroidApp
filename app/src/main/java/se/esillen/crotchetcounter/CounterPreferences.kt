package se.esillen.crotchetcounter

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages persistence of counter values and settings using SharedPreferences.
 */
class CounterPreferences(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val PREFS_NAME = "crotchet_counter_prefs"
        private const val KEY_ROWS = "rows_count"
        private const val KEY_CROCHETS = "crochets_count"
        private const val KEY_DEADZONE = "deadzone"
        private const val KEY_DEBOUNCE = "debounce_ms"
        private const val KEY_CLICK_MODE = "click_mode"
        
        const val DEFAULT_DEADZONE = 0.5f
        const val DEFAULT_DEBOUNCE = 100L
        const val DEFAULT_CLICK_MODE = false
    }
    
    /**
     * Saves the current counter values to disk.
     */
    fun saveCounters(rows: Int, crochets: Int) {
        prefs.edit().apply {
            putInt(KEY_ROWS, rows)
            putInt(KEY_CROCHETS, crochets)
            apply()
        }
    }
    
    /**
     * Loads the saved rows counter value.
     */
    fun loadRows(): Int {
        return prefs.getInt(KEY_ROWS, 0)
    }
    
    /**
     * Loads the saved crochets counter value.
     */
    fun loadCrochets(): Int {
        return prefs.getInt(KEY_CROCHETS, 0)
    }
    
    /**
     * Saves the deadzone setting.
     */
    fun saveDeadzone(deadzone: Float) {
        prefs.edit().putFloat(KEY_DEADZONE, deadzone).apply()
    }
    
    /**
     * Loads the deadzone setting.
     */
    fun loadDeadzone(): Float {
        return prefs.getFloat(KEY_DEADZONE, DEFAULT_DEADZONE)
    }
    
    /**
     * Saves the debounce delay setting.
     */
    fun saveDebounce(debounceMs: Long) {
        prefs.edit().putLong(KEY_DEBOUNCE, debounceMs).apply()
    }
    
    /**
     * Loads the debounce delay setting.
     */
    fun loadDebounce(): Long {
        return prefs.getLong(KEY_DEBOUNCE, DEFAULT_DEBOUNCE)
    }
    
    /**
     * Saves the click mode setting.
     */
    fun saveClickMode(clickMode: Boolean) {
        prefs.edit().putBoolean(KEY_CLICK_MODE, clickMode).apply()
    }
    
    /**
     * Loads the click mode setting.
     */
    fun loadClickMode(): Boolean {
        return prefs.getBoolean(KEY_CLICK_MODE, DEFAULT_CLICK_MODE)
    }
}

