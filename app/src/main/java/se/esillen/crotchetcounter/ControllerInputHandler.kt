package se.esillen.crotchetcounter

import android.view.InputDevice
import android.view.MotionEvent

/**
 * Handles game controller input with deadzone and delay to prevent accidental multiple inputs.
 * Supports Xbox 360 controllers and most standard game controllers.
 */
class ControllerInputHandler(
    private val onRowIncrement: () -> Unit,
    private val onCrochetIncrement: () -> Unit
) {
    
    companion object {
        // Deadzone threshold - joystick must move beyond this to register
        private const val DEADZONE = 0.5f
        
        // Debounce delay to prevent accidental triggers when crossing deadzone
        private const val DEBOUNCE_DELAY_MS = 100L
    }
    
    // Track whether joystick is currently outside deadzone
    private var leftStickActive = false
    private var rightStickActive = false
    
    // Track last trigger time for debouncing
    private var lastLeftTriggerTime = 0L
    private var lastRightTriggerTime = 0L
    
    /**
     * Handles motion events from game controllers.
     * Returns true if the event was handled.
     */
    fun handleMotionEvent(event: MotionEvent): Boolean {
        // Only handle events from game controllers
        if (!isGameController(event.device)) {
            return false
        }
        
        val currentTime = System.currentTimeMillis()
        
        // Handle left stick (row counter)
        // Check both X and Y axis - any movement in any direction increments
        val leftX = getCenteredAxis(event, MotionEvent.AXIS_X)
        val leftY = getCenteredAxis(event, MotionEvent.AXIS_Y)
        val leftMoved = hasMovedBeyondDeadzone(leftX, leftY)
        
        if (leftMoved && !leftStickActive) {
            // Joystick moved from neutral to active - check debounce delay
            if (currentTime - lastLeftTriggerTime > DEBOUNCE_DELAY_MS) {
                onRowIncrement()
                lastLeftTriggerTime = currentTime
            }
            leftStickActive = true
        } else if (!leftMoved && leftStickActive) {
            // Joystick returned to neutral - reset state
            leftStickActive = false
        }
        
        // Handle right stick (crochet counter)
        // Use Z and RZ for right stick
        val rightX = getCenteredAxis(event, MotionEvent.AXIS_Z)
        val rightY = getCenteredAxis(event, MotionEvent.AXIS_RZ)
        val rightMoved = hasMovedBeyondDeadzone(rightX, rightY)
        
        if (rightMoved && !rightStickActive) {
            // Joystick moved from neutral to active - check debounce delay
            if (currentTime - lastRightTriggerTime > DEBOUNCE_DELAY_MS) {
                onCrochetIncrement()
                lastRightTriggerTime = currentTime
            }
            rightStickActive = true
        } else if (!rightMoved && rightStickActive) {
            // Joystick returned to neutral - reset state
            rightStickActive = false
        }
        
        return true
    }
    
    /**
     * Checks if the device is a game controller.
     */
    private fun isGameController(device: InputDevice?): Boolean {
        if (device == null) return false
        
        val sources = device.sources
        
        // Check if device has gamepad or joystick capabilities
        return (sources and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD) ||
               (sources and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK)
    }
    
    /**
     * Gets axis value centered around zero with flat area removed.
     */
    private fun getCenteredAxis(event: MotionEvent, axis: Int): Float {
        val device = event.device
        val range = device?.getMotionRange(axis, event.source)
        
        range?.let {
            val flat = it.flat
            val value = event.getAxisValue(axis)
            
            // Apply flat/deadzone from the device
            return if (Math.abs(value) > flat) {
                value
            } else {
                0f
            }
        }
        
        return 0f
    }
    
    /**
     * Checks if joystick has moved beyond the deadzone threshold.
     */
    private fun hasMovedBeyondDeadzone(x: Float, y: Float): Boolean {
        val magnitude = Math.sqrt((x * x + y * y).toDouble()).toFloat()
        return magnitude > DEADZONE
    }
}

