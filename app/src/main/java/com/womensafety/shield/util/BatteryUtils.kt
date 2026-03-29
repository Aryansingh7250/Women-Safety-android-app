package com.womensafety.shield.util

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build

object BatteryUtils {
    
    data class BatteryInfo(
        val level: Int,
        val isCharging: Boolean,
        val temperature: Float,
        val voltage: Int,
        val health: String
    )
    
    fun getBatteryInfo(context: Context): BatteryInfo {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        
        val level = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } else {
            batteryIntent?.let {
                val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                if (level >= 0 && scale > 0) {
                    (level * 100 / scale)
                } else {
                    -1
                }
            } ?: -1
        }
        
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        
        val temperature = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)?.div(10f) ?: 0f
        val voltage = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        
        val healthStatus = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
        val health = when (healthStatus) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheating"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }
        
        return BatteryInfo(
            level = level,
            isCharging = isCharging,
            temperature = temperature,
            voltage = voltage,
            health = health
        )
    }
    
    fun getBatteryLevel(context: Context): Int {
        return getBatteryInfo(context).level
    }
    
    fun isCharging(context: Context): Boolean {
        return getBatteryInfo(context).isCharging
    }
    
    fun getBatteryColor(level: Int): androidx.compose.ui.graphics.Color {
        return when {
            level >= 80 -> androidx.compose.ui.graphics.Color(0xFF4CAF50) // Green
            level >= 50 -> androidx.compose.ui.graphics.Color(0xFF8BC34A) // Light Green
            level >= 30 -> androidx.compose.ui.graphics.Color(0xFFFFC107) // Amber
            level >= 15 -> androidx.compose.ui.graphics.Color(0xFFFF9800) // Orange
            else -> androidx.compose.ui.graphics.Color(0xFFF44336) // Red
        }
    }
    
    fun getBatteryIcon(level: Int, isCharging: Boolean): String {
        return when {
            isCharging -> "🔌"
            level >= 90 -> "🔋"
            level >= 60 -> "🔋"
            level >= 30 -> "🔋"
            level >= 15 -> "🪫"
            else -> "🪫"
        }
    }
}
