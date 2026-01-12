package se.esillen.crotchetcounter

import android.os.Bundle
import android.view.MotionEvent
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import se.esillen.crotchetcounter.databinding.ActivityMainBinding

/**
 * Main activity for the crochet counter app.
 * Coordinates two counter panels and handles controller input.
 */
class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var preferences: CounterPreferences
    private lateinit var rowsViewModel: SingleCounterViewModel
    private lateinit var crochetsViewModel: SingleCounterViewModel
    private lateinit var controllerInputHandler: ControllerInputHandler
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Keep screen always on
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        // Initialize view binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Enable immersive mode - hide system bars
        hideSystemUI()
        
        // Initialize preferences and load saved values
        preferences = CounterPreferences(this)
        val savedRows = preferences.loadRows()
        val savedCrochets = preferences.loadCrochets()
        
        // Initialize ViewModels with saved values
        rowsViewModel = SingleCounterViewModel(savedRows)
        crochetsViewModel = SingleCounterViewModel(savedCrochets)
        
        // Bind ViewModels to counter panels with coordination logic
        binding.rowsCounterPanel.bind(
            viewModel = rowsViewModel,
            lifecycleOwner = this,
            onIncrement = {
                rowsViewModel.increment()
                crochetsViewModel.reset() // Reset crochets when row increments
                saveCounters()
            },
            onDecrement = {
                rowsViewModel.decrement()
                saveCounters()
            }
        )
        
        binding.crochetsCounterPanel.bind(
            viewModel = crochetsViewModel,
            lifecycleOwner = this,
            onIncrement = {
                crochetsViewModel.increment()
                saveCounters()
            },
            onDecrement = {
                crochetsViewModel.decrement()
                saveCounters()
            }
        )
        
        // Initialize controller input handler with coordination logic
        controllerInputHandler = ControllerInputHandler(
            onRowIncrement = {
                rowsViewModel.increment()
                crochetsViewModel.reset() // Reset crochets when row increments
                saveCounters()
            },
            onCrochetIncrement = {
                crochetsViewModel.increment()
                saveCounters()
            }
        )
    }
    
    /**
     * Saves current counter values to persistent storage.
     */
    private fun saveCounters() {
        preferences.saveCounters(
            rows = rowsViewModel.getValue(),
            crochets = crochetsViewModel.getValue()
        )
    }
    
    /**
     * Hide system UI (navigation and status bars) for immersive mode.
     */
    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController?.let {
            // Hide both status bar and navigation bar
            it.hide(WindowInsetsCompat.Type.systemBars())
            
            // Make it sticky - bars won't reappear on swipe
            it.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
    
    /**
     * Re-hide system UI when window focus changes (handles cases where bars reappear).
     */
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUI()
        }
    }
    
    /**
     * Handle generic motion events (joystick movement).
     */
    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        return if (controllerInputHandler.handleMotionEvent(event)) {
            true
        } else {
            super.onGenericMotionEvent(event)
        }
    }
}
