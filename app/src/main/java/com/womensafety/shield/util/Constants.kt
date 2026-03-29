package com.womensafety.shield.util

object Constants {
    // SOS Settings
    const val DEFAULT_COUNTDOWN_SECONDS = 10
    const val MIN_COUNTDOWN_SECONDS = 5
    const val MAX_COUNTDOWN_SECONDS = 30
    
    // Trigger Settings
    const val POWER_BUTTON_PRESS_COUNT = 3
    const val VOLUME_BUTTON_PRESS_COUNT = 5
    const val BUTTON_PRESS_THRESHOLD_MS = 1000L
    
    // Service
    const val SOS_NOTIFICATION_CHANNEL_ID = "sos_channel"
    const val SOS_NOTIFICATION_ID = 1
    
    // DataStore Keys
    const val PREFS_NAME = "women_safety_prefs"
    const val KEY_POWER_BUTTON_ENABLED = "power_button_enabled"
    const val KEY_VOLUME_BUTTON_ENABLED = "volume_button_enabled"
    const val KEY_COUNTDOWN_SECONDS = "countdown_seconds"
    const val KEY_AUTO_RECORDING = "auto_recording"
    const val KEY_HAS_SEEN_PERMISSIONS = "has_seen_permissions"
    
    // Emergency Message
    const val EMERGENCY_MESSAGE_TEMPLATE = "🚨 EMERGENCY! I need help! My location: %s"
    const val MAPS_URL_TEMPLATE = "https://maps.google.com/?q=%f,%f"
    
    // Recording
    const val RECORDING_FILE_PREFIX = "sos_"
    const val RECORDING_FILE_EXTENSION = ".3gp"
    
    // App Info
    const val APP_VERSION = "1.0.0"
    const val SUPPORT_EMAIL = "support@womensafetyshield.com"
}
