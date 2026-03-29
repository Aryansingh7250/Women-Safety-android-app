package com.womensafety.shield.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.womensafety.shield.data.local.AppDatabase
import com.womensafety.shield.data.model.TrustedContact
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ContactViewModel(application: Application) : AndroidViewModel(application) {
    private val contactDao = AppDatabase.getDatabase(application).contactDao()

    val contacts = contactDao.getAllContacts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addContact(contact: TrustedContact) {
        viewModelScope.launch {
            contactDao.insertContact(contact)
        }
    }

    fun deleteContact(contact: TrustedContact) {
        viewModelScope.launch {
            contactDao.deleteContact(contact)
        }
    }

    fun updateContact(contact: TrustedContact) {
        viewModelScope.launch {
            contactDao.updateContact(contact)
        }
    }
}
