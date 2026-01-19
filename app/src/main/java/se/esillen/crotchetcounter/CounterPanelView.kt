package se.esillen.crotchetcounter

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.DecelerateInterpolator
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
        
        // Enable hardware layer for ColorMatrix performance
        binding.contentContainer.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        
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
     * Plays a complementary color animation when counter increments.
     * Animates from inverted colors back to normal over 500ms.
     */
    private fun playIncrementAnimation() {
        // Create ColorMatrix for color inversion
        val colorMatrix = ColorMatrix()
        val paint = Paint()
        
        // Animate from inverted (1.0) to normal (0.0) colors
        ValueAnimator.ofFloat(1f, 0f).apply {
            duration =1000
            interpolator = DecelerateInterpolator()
            
            addUpdateListener { animator ->
                val value = animator.animatedValue as Float
                
                // Interpolate between inverted and normal colors
                // value = 1.0: fully inverted (complementary colors)
                // value = 0.0: normal colors
                colorMatrix.set(floatArrayOf(
                    1f - 2f * value,  0f,              0f,              0f, 255f * value,  // Red
                    0f,               1f - 2f * value, 0f,              0f, 255f * value,  // Green
                    0f,               0f,              1f - 2f * value, 0f, 255f * value,  // Blue
                    0f,               0f,              0f,              1f, 0f             // Alpha
                ))
                
                // Apply color filter to the entire view hierarchy
                if (value > 0.01f) {
                    paint.colorFilter = ColorMatrixColorFilter(colorMatrix)
                    binding.contentContainer.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
                } else {
                    // Remove filter when animation completes
                    binding.contentContainer.setLayerType(View.LAYER_TYPE_HARDWARE, null)
                }
            }
            
            start()
        }
    }
    
    /**
     * Gets the ViewModel associated with this panel.
     */
    fun getViewModel(): SingleCounterViewModel? = viewModel
}

