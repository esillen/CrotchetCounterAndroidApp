package se.esillen.crotchetcounter

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages persistence of counter values using SharedPreferences.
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
}

