package com.womensafety.shield.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.telephony.SmsManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.womensafety.shield.MainActivity
import com.womensafety.shield.R
import com.womensafety.shield.data.local.AppDatabase
import com.womensafety.shield.data.model.SOSHistory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

class SOSService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var mediaRecorder: MediaRecorder? = null
    private var recordingFile: File? = null

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, createNotification())
        
        when (intent?.action) {
            ACTION_START_SOS -> startSOS()
            ACTION_STOP_SOS -> stopSOS()
        }
        
        return START_STICKY
    }

    private fun startSOS() {
        getCurrentLocation { location ->
            location?.let {
                sendSOSAlerts(it)
                startRecording()
                saveHistory(it)
            }
        }
    }

    private fun getCurrentLocation(callback: (Location?) -> Unit) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            android.util.Log.e("SOSService", "Location permission not granted")
            callback(null)
            return
        }

        try {
            // Try to get last known location first
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) {
                        android.util.Log.d("SOSService", "Got last known location: ${location.latitude}, ${location.longitude}")
                        callback(location)
                    } else {
                        // If no last location, request current location
                        android.util.Log.d("SOSService", "No last location, requesting current location")
                        requestCurrentLocation(callback)
                    }
                }
                .addOnFailureListener { e ->
                    android.util.Log.e("SOSService", "Failed to get location: ${e.message}", e)
                    requestCurrentLocation(callback)
                }
        } catch (e: Exception) {
            android.util.Log.e("SOSService", "Exception getting location: ${e.message}", e)
            callback(null)
        }
    }
    
    private fun requestCurrentLocation(callback: (Location?) -> Unit) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            callback(null)
            return
        }
        
        try {
            val locationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                1000L
            ).apply {
                setMaxUpdates(1)
                setWaitForAccurateLocation(false)
            }.build()
            
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                object : LocationCallback() {
                    override fun onLocationResult(result: LocationResult) {
                        val location = result.lastLocation
                        if (location != null) {
                            android.util.Log.d("SOSService", "Got current location: ${location.latitude}, ${location.longitude}")
                            callback(location)
                        } else {
                            android.util.Log.e("SOSService", "Location result is null")
                            callback(null)
                        }
                        fusedLocationClient.removeLocationUpdates(this)
                    }
                },
                null
            )
        } catch (e: Exception) {
            android.util.Log.e("SOSService", "Failed to request location updates: ${e.message}", e)
            callback(null)
        }
    }

    private fun sendSOSAlerts(location: Location) {
        serviceScope.launch {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                val contactsList = db.contactDao().getAllContactsList()
                
                android.util.Log.d("SOSService", "Found ${contactsList.size} contacts to notify")
                
                if (contactsList.isEmpty()) {
                    android.util.Log.e("SOSService", "No contacts found to send alerts")
                    return@launch
                }
                
                contactsList.forEachIndexed { index, contact ->
                    android.util.Log.d("SOSService", "Sending alerts to ${contact.name} (${contact.phoneNumber})")
                    
                    // Send SMS
                    sendSMS(contact.phoneNumber, location)
                    
                    // Send WhatsApp (only to first contact to avoid opening multiple WhatsApp windows)
                    if (index == 0) {
                        kotlinx.coroutines.delay(1000) // Wait a bit before opening WhatsApp
                        sendWhatsApp(contact.phoneNumber, location)
                    }
                    
                    // Add delay to avoid overwhelming the system
                    kotlinx.coroutines.delay(500)
                }
            } catch (e: Exception) {
                android.util.Log.e("SOSService", "Error sending SOS alerts: ${e.message}", e)
            }
        }
    }

    private fun sendSMS(phoneNumber: String, location: Location) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) 
            != PackageManager.PERMISSION_GRANTED) {
            android.util.Log.e("SOSService", "SMS permission not granted")
            return
        }

        // Clean phone number (remove spaces, dashes, etc.)
        val cleanNumber = phoneNumber.replace(Regex("[^0-9+]"), "")
        
        // Get battery level
        val batteryManager = getSystemService(Context.BATTERY_SERVICE) as android.os.BatteryManager
        val batteryLevel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            batteryManager.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } else {
            -1
        }
        
        val batteryText = if (batteryLevel > 0) " Battery: $batteryLevel%" else ""
        
        // Get custom message from preferences
        val preferencesManager = com.womensafety.shield.data.preferences.PreferencesManager(applicationContext)
        var customMessage = "🚨 EMERGENCY! I need help!"
        var useCustom = false
        
        // Try to get custom message synchronously
        try {
            val prefs = applicationContext.getSharedPreferences("settings.preferences_pb", Context.MODE_PRIVATE)
            useCustom = prefs.getBoolean("use_custom_message", false)
            if (useCustom) {
                customMessage = prefs.getString("custom_message", customMessage) ?: customMessage
            }
        } catch (e: Exception) {
            android.util.Log.e("SOSService", "Failed to load custom message: ${e.message}")
        }
        
        val message = "$customMessage$batteryText\nLocation: " +
                "https://maps.google.com/?q=${location.latitude},${location.longitude}"
        
        try {
            val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
            
            // Split message if it's too long
            val parts = smsManager.divideMessage(message)
            
            if (parts.size > 1) {
                android.util.Log.d("SOSService", "Sending multipart SMS to $cleanNumber")
                smsManager.sendMultipartTextMessage(cleanNumber, null, parts, null, null)
            } else {
                android.util.Log.d("SOSService", "Sending single SMS to $cleanNumber")
                smsManager.sendTextMessage(cleanNumber, null, message, null, null)
            }
            
            android.util.Log.d("SOSService", "SMS sent successfully to $cleanNumber")
        } catch (e: SecurityException) {
            android.util.Log.e("SOSService", "Security exception sending SMS: ${e.message}", e)
        } catch (e: IllegalArgumentException) {
            android.util.Log.e("SOSService", "Invalid phone number: $cleanNumber", e)
        } catch (e: Exception) {
            android.util.Log.e("SOSService", "Failed to send SMS: ${e.message}", e)
        }
    }

    private fun sendWhatsApp(phoneNumber: String, location: Location) {
        try {
            // Clean phone number - remove all non-digit characters except +
            val cleanNumber = phoneNumber.replace(Regex("[^0-9+]"), "")
            
            // For WhatsApp, we need country code without + sign
            // If number starts with +, remove it; if it starts with 0, replace with country code
            val whatsappNumber = when {
                cleanNumber.startsWith("+") -> cleanNumber.substring(1)
                cleanNumber.startsWith("0") -> "91${cleanNumber.substring(1)}" // Assuming India, change as needed
                else -> cleanNumber
            }
            
            val message = "🚨 EMERGENCY! I need help! My location: " +
                    "https://maps.google.com/?q=${location.latitude},${location.longitude}"
            
            // Try to send via WhatsApp app directly first
            val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage("com.whatsapp")
                putExtra(Intent.EXTRA_TEXT, message)
                putExtra("jid", "$whatsappNumber@s.whatsapp.net")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            
            try {
                startActivity(whatsappIntent)
                android.util.Log.d("SOSService", "WhatsApp app intent sent to $whatsappNumber")
            } catch (e: Exception) {
                // If WhatsApp app not found, try web link
                android.util.Log.d("SOSService", "WhatsApp app not found, trying web link")
                val webIntent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("https://wa.me/$whatsappNumber?text=${Uri.encode(message)}")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(webIntent)
                android.util.Log.d("SOSService", "WhatsApp web link opened for $whatsappNumber")
            }
        } catch (e: Exception) {
            android.util.Log.e("SOSService", "Failed to send WhatsApp: ${e.message}", e)
        }
    }

    private fun startRecording() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) 
            != PackageManager.PERMISSION_GRANTED) {
            android.util.Log.e("SOSService", "Audio recording permission not granted")
            return
        }

        try {
            val outputDir = getExternalFilesDir(null)
            recordingFile = File(outputDir, "sos_${System.currentTimeMillis()}.3gp")
            
            mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile(recordingFile?.absolutePath)
                prepare()
                start()
            }
            android.util.Log.d("SOSService", "Audio recording started: ${recordingFile?.absolutePath}")
        } catch (e: Exception) {
            android.util.Log.e("SOSService", "Failed to start recording: ${e.message}", e)
            recordingFile = null
        }
    }

    private fun saveHistory(location: Location) {
        serviceScope.launch {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                val contactsList = db.contactDao().getAllContactsList()
                val address = getAddressFromLocation(location)
                
                val contactNames = contactsList.joinToString(", ") { it.name }
                val history = SOSHistory(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    address = address,
                    contactsNotified = contactNames,
                    recordingPath = recordingFile?.absolutePath ?: ""
                )
                db.historyDao().insertHistory(history)
                android.util.Log.d("SOSService", "History saved successfully")
            } catch (e: Exception) {
                android.util.Log.e("SOSService", "Failed to save history: ${e.message}", e)
            }
        }
    }
    
    private fun getAddressFromLocation(location: Location): String {
        return try {
            val geocoder = android.location.Geocoder(this, java.util.Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                var addressText = ""
                geocoder.getFromLocation(location.latitude, location.longitude, 1) { addresses ->
                    if (addresses.isNotEmpty()) {
                        addressText = addresses[0].getAddressLine(0) ?: ""
                    }
                }
                addressText
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                addresses?.firstOrNull()?.getAddressLine(0) ?: ""
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    private fun stopSOS() {
        mediaRecorder?.apply {
            try {
                stop()
                release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        mediaRecorder = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SOS Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Emergency SOS notifications"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle(getString(R.string.sos_notification_title))
        .setContentText(getString(R.string.sos_notification_message))
        .setSmallIcon(R.drawable.ic_notification)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setOngoing(true)
        .setContentIntent(
            PendingIntent.getActivity(
                this, 0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE
            )
        )
        .build()

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START_SOS = "START_SOS"
        const val ACTION_STOP_SOS = "STOP_SOS"
        private const val CHANNEL_ID = "sos_channel"
        private const val NOTIFICATION_ID = 1
    }
}
