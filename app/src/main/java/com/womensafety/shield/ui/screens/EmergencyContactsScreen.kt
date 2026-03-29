package com.womensafety.shield.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.womensafety.shield.ui.components.GradientBackground
import com.womensafety.shield.ui.theme.*

data class EmergencyContact(
    val name: String,
    val number: String,
    val description: String,
    val icon: ImageVector,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyContactsScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    
    val emergencyContacts = remember {
        listOf(
            EmergencyContact(
                name = "Police Emergency",
                number = "100",
                description = "For immediate police assistance",
                icon = Icons.Default.LocalPolice,
                color = Color(0xFF1976D2) // Blue
            ),
            EmergencyContact(
                name = "Ambulance",
                number = "108",
                description = "Medical emergency services",
                icon = Icons.Default.LocalHospital,
                color = Color(0xFFD32F2F) // Red
            ),
            EmergencyContact(
                name = "Women Helpline",
                number = "1091",
                description = "24x7 women safety helpline",
                icon = Icons.Default.SupportAgent,
                color = HotPink
            ),
            EmergencyContact(
                name = "Fire Brigade",
                number = "101",
                description = "Fire emergency services",
                icon = Icons.Default.FireExtinguisher,
                color = Color(0xFFFF6F00) // Orange
            ),
            EmergencyContact(
                name = "Child Helpline",
                number = "1098",
                description = "Child protection services",
                icon = Icons.Default.ChildCare,
                color = Color(0xFF7B1FA2) // Purple
            ),
            EmergencyContact(
                name = "National Emergency",
                number = "112",
                description = "Universal emergency number",
                icon = Icons.Default.Emergency,
                color = Color(0xFFC62828) // Dark Red
            ),
            EmergencyContact(
                name = "Disaster Management",
                number = "108",
                description = "Natural disaster helpline",
                icon = Icons.Default.Warning,
                color = Color(0xFFF57C00) // Deep Orange
            ),
            EmergencyContact(
                name = "Senior Citizen Helpline",
                number = "14567",
                description = "Elderly care services",
                icon = Icons.Default.Elderly,
                color = Color(0xFF5E35B1) // Deep Purple
            )
        )
    }
    
    var showCallDialog by remember { mutableStateOf(false) }
    var selectedContact by remember { mutableStateOf<EmergencyContact?>(null) }
    
    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Emergency Contacts",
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    EmergencyInfoCard()
                }
                
                items(emergencyContacts) { contact ->
                    EmergencyContactCard(
                        contact = contact,
                        onCall = {
                            selectedContact = contact
                            showCallDialog = true
                        }
                    )
                }
                
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    DisclaimerCard()
                }
            }
        }
    }
    
    // Call Confirmation Dialog
    if (showCallDialog && selectedContact != null) {
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            icon = {
                Icon(
                    selectedContact!!.icon,
                    contentDescription = null,
                    tint = selectedContact!!.color,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    "Call ${selectedContact!!.name}?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text("You are about to call:")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        selectedContact!!.number,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = selectedContact!!.color
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        selectedContact!!.description,
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_CALL).apply {
                            data = Uri.parse("tel:${selectedContact!!.number}")
                        }
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Handle permission denied
                        }
                        showCallDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = selectedContact!!.color
                    )
                ) {
                    Icon(Icons.Default.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call Now", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallDialog = false }) {
                    Text("Cancel")
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
fun EmergencyContactCard(
    contact: EmergencyContact,
    onCall: () -> Unit
) {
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
                            contact.color.copy(alpha = 0.15f),
                            contact.color.copy(alpha = 0.05f)
                        )
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        color = contact.color.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = contact.icon,
                    contentDescription = null,
                    tint = contact.color,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Contact Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )
                Text(
                    text = contact.number,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = contact.color
                )
                Text(
                    text = contact.description,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
            
            // Call Button
            FloatingActionButton(
                onClick = onCall,
                containerColor = contact.color,
                contentColor = Color.White,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(
                    Icons.Default.Call,
                    contentDescription = "Call",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun EmergencyInfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = HotPink.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = HotPink,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Tap the call button to directly dial emergency services. These numbers are toll-free.",
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
fun DisclaimerCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Lavender.copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = DarkPurple,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Important Note",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPurple
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "• These are official emergency numbers for India\n" +
                "• All calls are toll-free and available 24/7\n" +
                "• Use responsibly - false calls are punishable\n" +
                "• Keep your location services ON for faster help",
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 20.sp
            )
        }
    }
}
