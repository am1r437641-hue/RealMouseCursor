
package com.realmousecursor

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Build
import android.util.Log
import android.view.InputDevice
import android.view.MotionEvent

class CursorAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "RealMouseCursor"
        const val PREFS_NAME = "cursor_accessibility"
        const val KEY_SERVICE_CONNECTED = "service_connected"
        const val KEY_MOUSE_DETECTED = "mouse_detected"
        const val KEY_MOUSE_X = "mouse_x"
        const val KEY_MOUSE_Y = "mouse_y"
        const val KEY_MOUSE_ACTION = "mouse_action"
    }

    override fun onServiceConnected() {
        super.onServiceConnected()

        if (Build.VERSION.SDK_INT < 34) {
            Log.e(TAG, "Motion event monitoring requires Android 14+")
            return
        }

        try {
            val info = serviceInfo

            info.setMotionEventSources(
                InputDevice.SOURCE_MOUSE
            )

            setServiceInfo(info)

            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_SERVICE_CONNECTED, true)
                .apply()

            Log.i(TAG, "Accessibility service connected")
            Log.i(TAG, "Mouse motion monitoring requested")

        } catch (e: Exception) {
            Log.e(TAG, "Service configuration failed", e)
        }
    }

    override fun onMotionEvent(event: MotionEvent) {
        if (!event.isFromSource(InputDevice.SOURCE_MOUSE)) {
            return
        }

        val actionName = when (event.actionMasked) {
            MotionEvent.ACTION_HOVER_MOVE -> "HOVER_MOVE"
            MotionEvent.ACTION_MOVE -> "MOVE"
            MotionEvent.ACTION_HOVER_ENTER -> "HOVER_ENTER"
            MotionEvent.ACTION_HOVER_EXIT -> "HOVER_EXIT"
            MotionEvent.ACTION_DOWN -> "DOWN"
            MotionEvent.ACTION_UP -> "UP"
            else -> "OTHER"
        }

        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_MOUSE_DETECTED, true)
            .putFloat(KEY_MOUSE_X, event.rawX)
            .putFloat(KEY_MOUSE_Y, event.rawY)
            .putString(KEY_MOUSE_ACTION, actionName)
            .apply()

        Log.d(
            TAG,
            "Mouse: $actionName | X=${event.rawX} | Y=${event.rawY}"
        )
    }

override fun onAccessibilityEvent(
    event: android.view.accessibility.AccessibilityEvent?
) {
    // No accessibility events are required for mouse tracking.
}

    override fun onInterrupt() {
        Log.w(TAG, "Accessibility service interrupted")
    }

    override fun onUnbind(intent: android.content.Intent?): Boolean {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SERVICE_CONNECTED, false)
            .apply()

        Log.w(TAG, "Accessibility service disconnected")

        return super.onUnbind(intent)
    }
}
