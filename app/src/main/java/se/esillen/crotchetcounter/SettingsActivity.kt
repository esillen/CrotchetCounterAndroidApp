package se.esillen.crotchetcounter

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import se.esillen.crotchetcounter.databinding.ActivitySettingsBinding

/**
 * Settings activity for configuring controller input parameters.
 */
class SettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var preferences: CounterPreferences
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        preferences = CounterPreferences(this)
        
        // Load saved settings
        viewModel.loadSettings(
            deadzone = preferences.loadDeadzone(),
            debounceMs = preferences.loadDebounce(),
            clickMode = preferences.loadClickMode()
        )
        
        setupListeners()
        observeViewModel()
    }
    
    /**
     * Set up UI listeners.
     */
    private fun setupListeners() {
        binding.backButton.setOnClickListener {
            finish()
        }
        
        binding.deadzoneSlider.addOnChangeListener { _, value, _ ->
            viewModel.setDeadzone(value)
            preferences.saveDeadzone(value)
        }
        
        binding.debounceSlider.addOnChangeListener { _, value, _ ->
            val debounceMs = value.toLong()
            viewModel.setDebounce(debounceMs)
            preferences.saveDebounce(debounceMs)
        }
        
        binding.clickModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setClickMode(isChecked)
            preferences.saveClickMode(isChecked)
        }
    }
    
    /**
     * Observe ViewModel state and update UI.
     */
    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    updateUI(state)
                }
            }
        }
    }
    
    /**
     * Update UI with current settings state.
     */
    private fun updateUI(state: SettingsUiState) {
        // Update deadzone
        binding.deadzoneSlider.value = state.deadzone
        binding.deadzoneLabel.text = String.format("Deadzone: %.2f", state.deadzone)
        
        // Update debounce
        binding.debounceSlider.value = state.debounceMs.toFloat()
        binding.debounceLabel.text = String.format("Debounce Delay: %dms", state.debounceMs)
        
        // Update click mode
        binding.clickModeSwitch.isChecked = state.clickMode
        
        // Disable deadzone slider when in click mode
        binding.deadzoneSlider.isEnabled = !state.clickMode
        binding.deadzoneLabel.isEnabled = !state.clickMode
        binding.deadzoneDescription.isEnabled = !state.clickMode
        binding.deadzoneLabel.alpha = if (state.clickMode) 0.5f else 1.0f
        binding.deadzoneDescription.alpha = if (state.clickMode) 0.35f else 0.7f
    }
    
    override fun finish() {
        super.finish()
        // Apply exit animation
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
