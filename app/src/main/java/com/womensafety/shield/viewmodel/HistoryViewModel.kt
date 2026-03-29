package com.womensafety.shield.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.womensafety.shield.data.local.AppDatabase
import com.womensafety.shield.data.model.SOSHistory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val historyDao = AppDatabase.getDatabase(application).historyDao()

    val history = historyDao.getAllHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addHistory(history: SOSHistory) {
        viewModelScope.launch {
            historyDao.insertHistory(history)
        }
    }

    fun deleteHistory(history: SOSHistory) {
        viewModelScope.launch {
            historyDao.deleteHistory(history)
        }
    }
}
