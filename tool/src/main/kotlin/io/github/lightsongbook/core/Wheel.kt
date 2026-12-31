package io.github.lightsongbook.core

/**
 * The Light Phone III's side wheel. Light doesn't document which key codes it sends to tools,
 * so every code a wheel or rocker commonly uses is treated as one wheel step.
 * Unknown keys are remembered so they can be shown on the VERSION screen.
 */
object Wheel {

    /** +1 = scroll down (further into the song), -1 = scroll up, null = not a wheel key. */
    fun direction(keyCode: Int): Int? = when (keyCode) {
        20, // DPAD_DOWN
        93, // PAGE_DOWN
        261, // NAVIGATE_NEXT
        281, // SYSTEM_NAVIGATION_DOWN
        220, // BRIGHTNESS_DOWN
        -> 1
        19, // DPAD_UP
        92, // PAGE_UP
        260, // NAVIGATE_PREVIOUS
        280, // SYSTEM_NAVIGATION_UP
        221, // BRIGHTNESS_UP
        -> -1
        else -> null
    }

    /** Wheel steps for list screens (the song screen has its own). */
    val steps = kotlinx.coroutines.flow.MutableSharedFlow<Int>(extraBufferCapacity = 32)

    /** Handles a key press on a list screen; false if it isn't a wheel key. */
    fun press(keyCode: Int): Boolean {
        val dir = direction(keyCode) ?: run {
            lastUnknownKey = keyCode
            return false
        }
        steps.tryEmit(dir)
        return true
    }

    /** Last key code no part of the tool used (shown on the VERSION screen). */
    @Volatile
    var lastUnknownKey: Int? = null
}
