package com.womensafety.shield.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.womensafety.shield.data.local.AppDatabase
import com.womensafety.shield.data.model.User
import com.womensafety.shield.util.AuthUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val userDao = AppDatabase.getDatabase(application).userDao()
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()
    
    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val user: User) : AuthState()
        data class Error(val message: String) : AuthState()
    }
    
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            try {
                val user = userDao.getUserByEmail(email.trim().lowercase())
                
                if (user == null) {
                    _authState.value = AuthState.Error("User not found")
                    return@launch
                }
                
                if (!AuthUtils.verifyPassword(password, user.passwordHash)) {
                    _authState.value = AuthState.Error("Invalid password")
                    return@launch
                }
                
                // Update last login
                userDao.updateLastLogin(user.id, System.currentTimeMillis())
                
                _currentUser.value = user
                _authState.value = AuthState.Success(user)
                
                // Save to preferences
                saveUserSession(user.id)
                
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Login failed: ${e.message}")
            }
        }
    }
    
    fun register(
        name: String,
        email: String,
        phoneNumber: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            try {
                // Validation
                if (name.isBlank()) {
                    _authState.value = AuthState.Error("Name is required")
                    return@launch
                }
                
                if (!AuthUtils.isValidEmail(email)) {
                    _authState.value = AuthState.Error("Invalid email address")
                    return@launch
                }
                
                if (!AuthUtils.isValidPhoneNumber(phoneNumber)) {
                    _authState.value = AuthState.Error("Invalid phone number")
                    return@launch
                }
                
                if (!AuthUtils.isValidPassword(password)) {
                    _authState.value = AuthState.Error("Password must be at least 6 characters")
                    return@launch
                }
                
                if (password != confirmPassword) {
                    _authState.value = AuthState.Error("Passwords do not match")
                    return@launch
                }
                
                // Check if user exists
                val existingUser = userDao.getUserByEmail(email.trim().lowercase())
                if (existingUser != null) {
                    _authState.value = AuthState.Error("Email already registered")
                    return@launch
                }
                
                // Create user
                val passwordHash = AuthUtils.hashPassword(password)
                val user = User(
                    name = name.trim(),
                    email = email.trim().lowercase(),
                    phoneNumber = phoneNumber.trim(),
                    passwordHash = passwordHash
                )
                
                val userId = userDao.insertUser(user)
                val newUser = user.copy(id = userId.toInt())
                
                _currentUser.value = newUser
                _authState.value = AuthState.Success(newUser)
                
                // Save to preferences
                saveUserSession(userId.toInt())
                
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Registration failed: ${e.message}")
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            _currentUser.value = null
            _authState.value = AuthState.Idle
            clearUserSession()
        }
    }
    
    fun checkSession() {
        viewModelScope.launch {
            try {
                val userId = getUserSession()
                if (userId != -1) {
                    val user = userDao.getUserById(userId)
                    if (user != null) {
                        _currentUser.value = user
                        _authState.value = AuthState.Success(user)
                    }
                }
            } catch (e: Exception) {
                // Session check failed, user needs to login
            }
        }
    }
    
    fun resetState() {
        _authState.value = AuthState.Idle
    }
    
    private fun saveUserSession(userId: Int) {
        val prefs = getApplication<Application>().getSharedPreferences("auth_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().putInt("user_id", userId).apply()
    }
    
    private fun getUserSession(): Int {
        val prefs = getApplication<Application>().getSharedPreferences("auth_prefs", android.content.Context.MODE_PRIVATE)
        return prefs.getInt("user_id", -1)
    }
    
    private fun clearUserSession() {
        val prefs = getApplication<Application>().getSharedPreferences("auth_prefs", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}
