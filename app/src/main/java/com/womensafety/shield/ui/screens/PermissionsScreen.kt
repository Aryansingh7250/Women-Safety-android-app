package com.womensafety.shield.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.*
import com.womensafety.shield.ui.components.GradientBackground
import com.womensafety.shield.ui.theme.*

data class PermissionInfo(
    val permission: String,
    val title: String,
    val description: String,
    val icon: ImageVector
)

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionsScreen(
    onAllPermissionsGranted: () -> Unit
) {
    val context = LocalContext.current
    
    val permissionsList = remember {
        buildList {
            add(
                PermissionInfo(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    "Location",
                    "Share your location in emergencies",
                    Icons.Default.LocationOn
                )
            )
            add(
                PermissionInfo(
                    Manifest.permission.SEND_SMS,
                    "SMS",
                    "Send emergency alerts via SMS",
                    Icons.Default.Message
                )
            )
            add(
                PermissionInfo(
                    Manifest.permission.CALL_PHONE,
                    "Phone",
                    "Make emergency calls",
                    Icons.Default.Phone
                )
            )
            add(
                PermissionInfo(
                    Manifest.permission.RECORD_AUDIO,
                    "Microphone",
                    "Record audio during emergencies",
                    Icons.Default.Mic
                )
            )
            add(
                PermissionInfo(
                    Manifest.permission.CAMERA,
                    "Camera",
                    "Capture photos/videos if needed",
                    Icons.Default.Camera
                )
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(
                    PermissionInfo(
                        Manifest.permission.POST_NOTIFICATIONS,
                        "Notifications",
                        "Show emergency alerts",
                        Icons.Default.Notifications
                    )
                )
            }
        }
    }
    
    val permissionsState = rememberMultiplePermissionsState(
        permissions = permissionsList.map { it.permission }
    )
    
    LaunchedEffect(permissionsState.allPermissionsGranted) {
        if (permissionsState.allPermissionsGranted) {
            onAllPermissionsGranted()
        }
    }
    
    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = HotPink
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Permissions Required",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = HotPink,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "We need these permissions to keep you safe",
                fontSize = 16.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(permissionsList) { permInfo ->
                    val isGranted = permissionsState.permissions
                        .find { it.permission == permInfo.permission }
                        ?.status?.isGranted ?: false
                    
                    PermissionCard(
                        permissionInfo = permInfo,
                        isGranted = isGranted
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = {
                    if (permissionsState.allPermissionsGranted) {
                        onAllPermissionsGranted()
                    } else if (permissionsState.shouldShowRationale) {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    } else {
                        permissionsState.launchMultiplePermissionRequest()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HotPink
                )
            ) {
                Text(
                    text = when {
                        permissionsState.allPermissionsGranted -> "Continue"
                        permissionsState.shouldShowRationale -> "Open Settings"
                        else -> "Grant Permissions"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (!permissionsState.allPermissionsGranted) {
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = onAllPermissionsGranted) {
                    Text(
                        "Skip for now",
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionCard(
    permissionInfo: PermissionInfo,
    isGranted: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = if (isGranted) {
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
                        color = if (isGranted) Lavender else HotPink,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = permissionInfo.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = permissionInfo.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = DarkPurple
                )
                Text(
                    text = permissionInfo.description,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
            
            Icon(
                imageVector = if (isGranted) Icons.Default.CheckCircle else Icons.Default.Circle,
                contentDescription = null,
                tint = if (isGranted) Lavender else Color.Gray.copy(alpha = 0.3f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
