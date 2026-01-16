package se.esillen.crotchetcounter

import android.view.InputDevice
import android.view.MotionEvent

/**
 * Handles game controller input with configurable deadzone and debounce.
 * Supports both movement mode and click mode.
 * Supports Xbox 360 controllers and most standard game controllers.
 */
class ControllerInputHandler(
    private val deadzone: Float,
    private val debounceMs: Long,
    private val clickMode: Boolean,
    private val onRowIncrement: () -> Unit,
    private val onCrochetIncrement: () -> Unit
) {
    
    // Track whether joystick is currently outside deadzone (movement mode only)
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
        
        // In click mode, motion events are ignored
        if (clickMode) {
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
            if (currentTime - lastLeftTriggerTime > debounceMs) {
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
            if (currentTime - lastRightTriggerTime > debounceMs) {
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
     * Handles key events from game controllers (joystick button clicks).
     * Returns true if the event was handled.
     */
    fun handleKeyEvent(event: android.view.KeyEvent): Boolean {
        // Only handle events from game controllers in click mode
        if (!clickMode || !isGameController(event.device)) {
            return false
        }
        
        // Only handle key down events and prevent key repeat
        if (event.action != android.view.KeyEvent.ACTION_DOWN || event.repeatCount > 0) {
            return false
        }
        
        val currentTime = System.currentTimeMillis()
        
        // Left stick click (L3) increments rows
        if (event.keyCode == android.view.KeyEvent.KEYCODE_BUTTON_THUMBL) {
            if (currentTime - lastLeftTriggerTime > debounceMs) {
                onRowIncrement()
                lastLeftTriggerTime = currentTime
            }
            return true
        }
        
        // Right stick click (R3) increments crochets
        if (event.keyCode == android.view.KeyEvent.KEYCODE_BUTTON_THUMBR) {
            if (currentTime - lastRightTriggerTime > debounceMs) {
                onCrochetIncrement()
                lastRightTriggerTime = currentTime
            }
            return true
        }
        
        return false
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
        return magnitude > deadzone
    }
}

