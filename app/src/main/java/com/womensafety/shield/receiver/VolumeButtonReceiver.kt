package com.womensafety.shield.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import com.womensafety.shield.service.SOSService

class VolumeButtonReceiver : BroadcastReceiver() {
    companion object {
        private var lastPressTime = 0L
        private var pressCount = 0
        private const val PRESS_THRESHOLD = 1000L
        private const val REQUIRED_PRESSES = 5
        
        fun onVolumeButtonPressed() {
            val currentTime = SystemClock.elapsedRealtime()
            
            if (currentTime - lastPressTime < PRESS_THRESHOLD) {
                pressCount++
            } else {
                pressCount = 1
            }
            
            lastPressTime = currentTime
        }
        
        fun shouldTriggerSOS(): Boolean {
            return pressCount >= REQUIRED_PRESSES
        }
        
        fun reset() {
            pressCount = 0
        }
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        // This receiver is kept for future use
        // Volume button handling is done in MainActivity via KeyEvent
    }
}
