package com.womensafety.shield.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SOSViewModel(application: Application) : AndroidViewModel(application) {
    private val _isSOSActive = MutableStateFlow(false)
    val isSOSActive = _isSOSActive.asStateFlow()

    private val _countdown = MutableStateFlow(10)
    val countdown = _countdown.asStateFlow()

    private val _showCancelDialog = MutableStateFlow(false)
    val showCancelDialog = _showCancelDialog.asStateFlow()

    fun startCountdown() {
        _showCancelDialog.value = true
        _countdown.value = 10
    }

    fun cancelSOS() {
        _showCancelDialog.value = false
        _isSOSActive.value = false
        _countdown.value = 10
    }

    fun confirmSOS() {
        _showCancelDialog.value = false
        _isSOSActive.value = true
    }

    fun stopSOS() {
        _isSOSActive.value = false
    }
}
