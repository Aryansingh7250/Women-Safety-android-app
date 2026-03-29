package com.womensafety.shield.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sos_history")
data class SOSHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double,
    val longitude: Double,
    val address: String = "",
    val contactsNotified: String, // Comma-separated contact names
    val recordingPath: String = "",
    val wasCancelled: Boolean = false
)
