/*
 * Copyright (c) 2024 Chandrakant Singh
 * 
 * Licensed under the MIT License.
 * See LICENSE file in the project root for full license information.
 * 
 * Women Safety Shield - Main Activity
 */

package com.womensafety.shield

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.womensafety.shield.receiver.VolumeButtonReceiver
import com.womensafety.shield.service.SOSService
import com.womensafety.shield.ui.screens.*
import com.womensafety.shield.ui.theme.WomenSafetyShieldTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WomenSafetyShieldTheme {
                AppNavigation()
            }
        }
    }
    
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN -> {
                VolumeButtonReceiver.onVolumeButtonPressed()
                if (VolumeButtonReceiver.shouldTriggerSOS()) {
                    triggerSOS()
                    VolumeButtonReceiver.reset()
                }
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
    
    private fun triggerSOS() {
        val intent = Intent(this, SOSService::class.java).apply {
            action = SOSService.ACTION_START_SOS
        }
        startForegroundService(intent)
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val authViewModel: com.womensafety.shield.viewmodel.AuthViewModel = viewModel()
    val currentUser by authViewModel.currentUser.collectAsState()
    
    var hasSeenPermissions by remember { mutableStateOf(false) }
    var isCheckingSession by remember { mutableStateOf(true) }
    
    // Check for existing session
    LaunchedEffect(Unit) {
        authViewModel.checkSession()
        kotlinx.coroutines.delay(500)
        isCheckingSession = false
    }
    
    val startDestination = if (isCheckingSession) {
        "welcome"
    } else if (currentUser != null) {
        "dashboard"
    } else {
        "login"
    }
    
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("permissions") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate("register")
                }
            )
        }
        
        composable("register") {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate("permissions") {
                        popUpTo("register") { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        
        composable("welcome") {
            WelcomeScreen(
                onNavigateToMain = {
                    if (currentUser == null) {
                        navController.navigate("login") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    } else if (!hasSeenPermissions) {
                        navController.navigate("permissions") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    } else {
                        navController.navigate("dashboard") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    }
                }
            )
        }
        
        composable("permissions") {
            PermissionsScreen(
                onAllPermissionsGranted = {
                    hasSeenPermissions = true
                    navController.navigate("dashboard") {
                        popUpTo("permissions") { inclusive = true }
                    }
                }
            )
        }
        
        composable("dashboard") {
            DashboardScreen(
                onNavigateToContacts = { navController.navigate("contacts") },
                onNavigateToHistory = { navController.navigate("history") },
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToEmergency = { navController.navigate("emergency") }
            )
        }
        
        composable("contacts") {
            GuardiansScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable("history") {
            HistoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable("settings") {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToTroubleshooting = { navController.navigate("troubleshooting") }
            )
        }
        
        composable("troubleshooting") {
            TroubleshootingScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable("emergency") {
            EmergencyContactsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
