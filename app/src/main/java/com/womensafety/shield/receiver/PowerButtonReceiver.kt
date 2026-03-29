package com.womensafety.shield.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import com.womensafety.shield.service.SOSService

class PowerButtonReceiver : BroadcastReceiver() {
    companion object {
        private var lastPressTime = 0L
        private var pressCount = 0
        private const val PRESS_THRESHOLD = 500L
        private const val REQUIRED_PRESSES = 3
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_SCREEN_OFF || intent.action == Intent.ACTION_SCREEN_ON) {
            val currentTime = SystemClock.elapsedRealtime()
            
            if (currentTime - lastPressTime < PRESS_THRESHOLD) {
                pressCount++
                if (pressCount >= REQUIRED_PRESSES) {
                    triggerSOS(context)
                    pressCount = 0
                }
            } else {
                pressCount = 1
            }
            
            lastPressTime = currentTime
        }
    }

    private fun triggerSOS(context: Context) {
        val intent = Intent(context, SOSService::class.java).apply {
            action = SOSService.ACTION_START_SOS
        }
        context.startForegroundService(intent)
    }
}
