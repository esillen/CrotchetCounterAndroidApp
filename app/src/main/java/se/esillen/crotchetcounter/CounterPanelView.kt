package se.esillen.crotchetcounter

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.FrameLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import se.esillen.crotchetcounter.databinding.CounterPanelBinding

/**
 * Custom view that displays a single counter with title, value, and increment/decrement buttons.
 * Binds a SingleCounterViewModel to the counter_panel.xml layout.
 */
class CounterPanelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {
    
    private val binding: CounterPanelBinding
    private var viewModel: SingleCounterViewModel? = null
    private var lifecycleOwner: LifecycleOwner? = null
    private var onIncrementCallback: (() -> Unit)? = null
    private var onDecrementCallback: (() -> Unit)? = null
    
    init {
        binding = CounterPanelBinding.inflate(LayoutInflater.from(context), this, true)
        
        // Read custom attributes
        context.theme.obtainStyledAttributes(
            attrs,
            R.styleable.CounterPanelView,
            0, 0
        ).apply {
            try {
                val title = getString(R.styleable.CounterPanelView_counterPanelTitle) ?: "COUNTER"
                val textColor = getColor(R.styleable.CounterPanelView_counterPanelTextColor, 0xFF000000.toInt())
                val backgroundColor = getColor(R.styleable.CounterPanelView_counterPanelBackgroundColor, 0xFFFFFFFF.toInt())
                
                binding.counterTitle.text = title
                binding.counterTitle.setTextColor(textColor)
                binding.counterValue.setTextColor(textColor)
                binding.contentContainer.setBackgroundColor(backgroundColor)
            } finally {
                recycle()
            }
        }
    }
    
    
    /**
     * Binds the view to a ViewModel and LifecycleOwner.
     * Optional callbacks allow parent to coordinate actions between multiple counters.
     */
    fun bind(
        viewModel: SingleCounterViewModel, 
        lifecycleOwner: LifecycleOwner,
        onIncrement: (() -> Unit)? = null,
        onDecrement: (() -> Unit)? = null
    ) {
        this.viewModel = viewModel
        this.lifecycleOwner = lifecycleOwner
        this.onIncrementCallback = onIncrement
        this.onDecrementCallback = onDecrement
        
        // Set up button listeners
        binding.incrementButton.setOnClickListener {
            if (onIncrementCallback != null) {
                onIncrementCallback?.invoke()
            } else {
                viewModel.increment()
            }
        }
        
        binding.decrementButton.setOnClickListener {
            if (onDecrementCallback != null) {
                onDecrementCallback?.invoke()
            } else {
                viewModel.decrement()
            }
        }
        
        // Observe ViewModel state
        lifecycleOwner.lifecycleScope.launch {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.value.collect { value ->
                    updateValue(value)
                }
            }
        }
    }
    
    /**
     * Updates the displayed counter value and plays animation.
     */
    private fun updateValue(value: Int) {
        binding.counterValue.text = String.format("%03d", value)
        playIncrementAnimation()
    }
    
    /**
     * Plays a white flash animation when counter increments.
     */
    private fun playIncrementAnimation() {
        // Load fade animation from XML
        val fadeAnimation = AnimationUtils.loadAnimation(context, R.anim.flash_fade)
        
        // Show white overlay and start fade animation
        binding.flashOverlay.apply {
            visibility = View.VISIBLE
            alpha = 1.0f
            startAnimation(fadeAnimation)
        }
        
        // Hide overlay after animation completes
        fadeAnimation.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
            override fun onAnimationStart(animation: android.view.animation.Animation?) {}
            
            override fun onAnimationEnd(animation: android.view.animation.Animation?) {
                binding.flashOverlay.visibility = View.GONE
            }
            
            override fun onAnimationRepeat(animation: android.view.animation.Animation?) {}
        })
    }
    
    /**
     * Gets the ViewModel associated with this panel.
     */
    fun getViewModel(): SingleCounterViewModel? = viewModel
}

