package com.womensafety.shield.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.womensafety.shield.ui.components.GradientBackground
import com.womensafety.shield.ui.theme.*
import com.womensafety.shield.util.DeviceUtils

data class TroubleshootingItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val isResolved: Boolean,
    val action: (() -> Unit)?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TroubleshootingScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    
    val troubleshootingItems = remember {
        mutableStateListOf(
            TroubleshootingItem(
                title = "Battery Optimization",
                description = "Disable battery optimization to ensure SOS works in background",
                icon = Icons.Default.BatteryChargingFull,
                isResolved = DeviceUtils.isBatteryOptimizationDisabled(context),
                action = { DeviceUtils.requestDisableBatteryOptimization(context) }
            ),
            TroubleshootingItem(
                title = "Location Services",
                description = "Enable location services for accurate emergency location",
                icon = Icons.Default.LocationOn,
                isResolved = DeviceUtils.isLocationEnabled(context),
                action = { DeviceUtils.openLocationSettings(context) }
            ),
            TroubleshootingItem(
                title = "Manufacturer Settings",
                description = "Some devices need additional settings for background apps",
                icon = Icons.Default.PhoneAndroid,
                isResolved = false,
                action = {
                    DeviceUtils.getManufacturerBatterySettingsIntent(context)?.let { intent ->
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Fallback to general settings
                            context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS))
                        }
                    }
                }
            )
        )
    }
    
    val manufacturer = remember { DeviceUtils.getManufacturer() }
    val hasAggressiveOptimization = remember { DeviceUtils.hasAggressiveBatteryOptimization() }
    
    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Troubleshooting",
                            fontWeight = FontWeight.Bold,
                            color = HotPink
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = HotPink)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    )
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    DeviceInfoCard(manufacturer)
                }
                
                if (hasAggressiveOptimization) {
                    item {
                        WarningCard()
                    }
                }
                
                item {
                    Text(
                        text = "System Checks",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkPurple,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                items(troubleshootingItems) { item ->
                    TroubleshootingCard(item)
                }
                
                item {
                    CommonIssuesCard()
                }
            }
        }
    }
}

@Composable
fun DeviceInfoCard(manufacturer: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Lavender.copy(alpha = 0.2f),
                            BabyPink.copy(alpha = 0.1f)
                        )
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.PhoneAndroid,
                contentDescription = null,
                tint = HotPink,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "Device: ${manufacturer.replaceFirstChar { it.uppercase() }}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Android ${android.os.Build.VERSION.RELEASE}",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun WarningCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            DeepPink.copy(alpha = 0.2f),
                            HotPink.copy(alpha = 0.1f)
                        )
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = DeepPink,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Important Notice",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DeepPink
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your device manufacturer uses aggressive battery optimization. " +
                            "Please complete all checks below to ensure SOS works reliably.",
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}

@Composable
fun TroubleshootingCard(item: TroubleshootingItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .then(
                if (item.action != null) {
                    Modifier.clickable { item.action.invoke() }
                } else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = if (item.isResolved) {
                            listOf(
                                Lavender.copy(alpha = 0.2f),
                                BabyPink.copy(alpha = 0.1f)
                            )
                        } else {
                            listOf(
                                BabyPink.copy(alpha = 0.3f),
                                Lavender.copy(alpha = 0.2f)
                            )
                        }
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (item.isResolved) Lavender else HotPink,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkPurple
                )
                Text(
                    text = item.description,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
            
            Icon(
                imageVector = if (item.isResolved) Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                contentDescription = null,
                tint = if (item.isResolved) Lavender else HotPink,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun CommonIssuesCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            BabyPink.copy(alpha = 0.1f),
                            Lavender.copy(alpha = 0.05f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Help,
                    contentDescription = null,
                    tint = HotPink,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Common Issues",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = DarkPurple
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            IssueItem(
                "SMS not sending",
                "Check SMS permission and ensure you have network coverage"
            )
            IssueItem(
                "Location not accurate",
                "Enable high accuracy mode in location settings"
            )
            IssueItem(
                "App stops in background",
                "Disable battery optimization and enable autostart"
            )
            IssueItem(
                "Power button not working",
                "Some devices restrict this feature for security"
            )
        }
    }
}

@Composable
fun IssueItem(title: String, solution: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Text("•", fontSize = 16.sp, color = HotPink)
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = DarkPurple
                )
                Text(
                    text = solution,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
