package com.womensafety.shield.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.womensafety.shield.service.SOSService
import com.womensafety.shield.ui.components.GradientBackground
import com.womensafety.shield.ui.components.SOSButton
import com.womensafety.shield.ui.theme.*
import com.womensafety.shield.util.BatteryUtils
import com.womensafety.shield.viewmodel.SOSViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToContacts: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToEmergency: () -> Unit = {},
    viewModel: SOSViewModel = viewModel()
) {
    val context = LocalContext.current
    val isSOSActive by viewModel.isSOSActive.collectAsState()
    val showCancelDialog by viewModel.showCancelDialog.collectAsState()
    val countdown by viewModel.countdown.collectAsState()

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Safety Shield",
                            fontWeight = FontWeight.Bold,
                            color = HotPink
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    ),
                    actions = {
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = HotPink
                            )
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Status Card
                    StatusCard(isSOSActive = isSOSActive)
                    
                    // Battery Status Card
                    BatteryStatusCard()
                }
                
                // SOS Button
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    SOSButton(
                        onClick = {
                            if (isSOSActive) {
                                viewModel.stopSOS()
                                val intent = Intent(context, SOSService::class.java).apply {
                                    action = SOSService.ACTION_STOP_SOS
                                }
                                context.startService(intent)
                            } else {
                                viewModel.startCountdown()
                            }
                        },
                        isActive = isSOSActive
                    )
                }
                
                // Quick Actions
                QuickActionsGrid(
                    onContactsClick = onNavigateToContacts,
                    onHistoryClick = onNavigateToHistory,
                    onEmergencyClick = onNavigateToEmergency
                )
            }
        }
    }

    // Countdown Dialog
    if (showCancelDialog) {
        CountdownDialog(
            countdown = countdown,
            onCancel = { viewModel.cancelSOS() },
            onConfirm = {
                viewModel.confirmSOS()
                val intent = Intent(context, SOSService::class.java).apply {
                    action = SOSService.ACTION_START_SOS
                }
                context.startForegroundService(intent)
            }
        )
    }
}

@Composable
fun StatusCard(isSOSActive: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = if (isSOSActive) {
                            listOf(DeepPink.copy(alpha = 0.3f), HotPink.copy(alpha = 0.2f))
                        } else {
                            listOf(BabyPink.copy(alpha = 0.3f), Lavender.copy(alpha = 0.2f))
                        }
                    )
                )
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isSOSActive) Icons.Default.Warning else Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (isSOSActive) DeepPink else HotPink,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = if (isSOSActive) "SOS ACTIVE" else "You're Safe",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSOSActive) DeepPink else HotPink
                )
                Text(
                    text = if (isSOSActive) "Emergency alert sent" else "Ready to help when needed",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun QuickActionsGrid(
    onContactsClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onEmergencyClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionCard(
                icon = Icons.Default.Shield,
                title = "Guardians",
                onClick = onContactsClick,
                modifier = Modifier.weight(1f)
            )
            QuickActionCard(
                icon = Icons.Default.History,
                title = "History",
                onClick = onHistoryClick,
                modifier = Modifier.weight(1f)
            )
        }
        
        // Emergency Contacts - Full Width
        QuickActionCard(
            icon = Icons.Default.Emergency,
            title = "Emergency Helplines",
            onClick = onEmergencyClick,
            modifier = Modifier.fillMaxWidth(),
            isEmergency = true
        )
    }
}

@Composable
fun QuickActionCard(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEmergency: Boolean = false
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .height(if (isEmergency) 80.dp else 100.dp)
            .shadow(8.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = if (isEmergency) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFFF1744).copy(alpha = 0.2f),
                                DeepPink.copy(alpha = 0.15f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                BabyPink.copy(alpha = 0.2f),
                                Lavender.copy(alpha = 0.1f)
                            )
                        )
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isEmergency) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color(0xFFD32F2F),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD32F2F)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = HotPink,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkPurple
                    )
                }
            }
        }
    }
}

@Composable
fun CountdownDialog(
    countdown: Int,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    var currentCountdown by remember { mutableStateOf(countdown) }
    
    LaunchedEffect(Unit) {
        for (i in countdown downTo 1) {
            currentCountdown = i
            delay(1000)
        }
        onConfirm()
    }
    
    AlertDialog(
        onDismissRequest = onCancel,
        icon = {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = DeepPink,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                "Emergency Alert",
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Sending SOS in",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "$currentCountdown",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepPink
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "seconds",
                    fontSize = 16.sp,
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Send Now", color = DeepPink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel", color = TextSecondary)
            }
        },
        containerColor = Color.White
    )
}

@Composable
fun BatteryStatusCard() {
    val context = LocalContext.current
    var batteryInfo by remember { mutableStateOf(BatteryUtils.getBatteryInfo(context)) }
    
    // Update battery info every 30 seconds
    LaunchedEffect(Unit) {
        while (true) {
            batteryInfo = BatteryUtils.getBatteryInfo(context)
            delay(30000)
        }
    }
    
    val batteryColor = BatteryUtils.getBatteryColor(batteryInfo.level)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            batteryColor.copy(alpha = 0.2f),
                            BabyPink.copy(alpha = 0.1f)
                        )
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Battery Icon
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = batteryColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (batteryInfo.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                        contentDescription = "Battery",
                        tint = batteryColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Battery Info
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${batteryInfo.level}%",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = batteryColor
                        )
                        if (batteryInfo.isCharging) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Charging",
                                tint = batteryColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = if (batteryInfo.isCharging) "Charging" else "Battery Level",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
            
            // Battery Health Indicator
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = batteryInfo.health,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (batteryInfo.health == "Good") batteryColor else DeepPink
                )
                if (batteryInfo.level < 20 && !batteryInfo.isCharging) {
                    Text(
                        text = "Low Battery!",
                        fontSize = 11.sp,
                        color = DeepPink,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
