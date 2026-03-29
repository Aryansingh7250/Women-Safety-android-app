package com.womensafety.shield.ui.screens

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.womensafety.shield.data.model.TrustedContact
import com.womensafety.shield.ui.components.GradientBackground
import com.womensafety.shield.ui.theme.*
import com.womensafety.shield.viewmodel.ContactViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuardiansScreen(
    onNavigateBack: () -> Unit,
    viewModel: ContactViewModel = viewModel()
) {
    val contacts by viewModel.contacts.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showManualAddDialog by remember { mutableStateOf(false) }
    var selectedContact by remember { mutableStateOf<TrustedContact?>(null) }
    
    val context = LocalContext.current
    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                        val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        
                        if (nameIndex >= 0 && numberIndex >= 0) {
                            val name = it.getString(nameIndex)
                            val number = it.getString(numberIndex)
                            selectedContact = TrustedContact(
                                name = name,
                                phoneNumber = number.replace("\\s".toRegex(), "")
                            )
                            showAddDialog = true
                        }
                    }
                }
            }
        }
    }

    GradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "My Guardians",
                                fontWeight = FontWeight.Bold,
                                color = HotPink,
                                fontSize = 20.sp
                            )
                            Text(
                                "${contacts.size} guardian${if (contacts.size != 1) "s" else ""}",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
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
            },
            floatingActionButton = {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Manual Add FAB
                    SmallFloatingActionButton(
                        onClick = { showManualAddDialog = true },
                        containerColor = Lavender,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.Edit, "Add Manually")
                    }
                    
                    // Contact Picker FAB
                    FloatingActionButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_PICK).apply {
                                type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE
                            }
                            contactPickerLauncher.launch(intent)
                        },
                        containerColor = HotPink,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.PersonAdd, "Add from Contacts")
                    }
                }
            }
        ) { padding ->
            if (contacts.isEmpty()) {
                EmptyGuardiansState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    onAddClick = {
                        val intent = Intent(Intent.ACTION_PICK).apply {
                            type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE
                        }
                        contactPickerLauncher.launch(intent)
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GuardianInfoCard()
                    }
                    
                    // Primary Guardians
                    val primaryContacts = contacts.filter { it.isPrimary }
                    if (primaryContacts.isNotEmpty()) {
                        item {
                            Text(
                                "Primary Guardians",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPurple,
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                            )
                        }
                        items(primaryContacts, key = { it.id }) { contact ->
                            GuardianCard(
                                contact = contact,
                                onDelete = { viewModel.deleteContact(contact) },
                                onTogglePrimary = {
                                    viewModel.updateContact(contact.copy(isPrimary = !contact.isPrimary))
                                }
                            )
                        }
                    }
                    
                    // Other Guardians
                    val otherContacts = contacts.filter { !it.isPrimary }
                    if (otherContacts.isNotEmpty()) {
                        item {
                            Text(
                                "Other Guardians",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkPurple,
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                            )
                        }
                        items(otherContacts, key = { it.id }) { contact ->
                            GuardianCard(
                                contact = contact,
                                onDelete = { viewModel.deleteContact(contact) },
                                onTogglePrimary = {
                                    viewModel.updateContact(contact.copy(isPrimary = !contact.isPrimary))
                                }
                            )
                        }
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    // Add from Contacts Dialog
    if (showAddDialog && selectedContact != null) {
        AddGuardianDialog(
            contact = selectedContact!!,
            onDismiss = {
                showAddDialog = false
                selectedContact = null
            },
            onConfirm = { isPrimary ->
                viewModel.addContact(selectedContact!!.copy(isPrimary = isPrimary))
                showAddDialog = false
                selectedContact = null
            }
        )
    }
    
    // Manual Add Dialog
    if (showManualAddDialog) {
        ManualAddGuardianDialog(
            onDismiss = { showManualAddDialog = false },
            onConfirm = { name, phone, isPrimary ->
                viewModel.addContact(
                    TrustedContact(
                        name = name,
                        phoneNumber = phone,
                        isPrimary = isPrimary
                    )
                )
                showManualAddDialog = false
            }
        )
    }
}

@Composable
fun EmptyGuardiansState(
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.SupervisedUserCircle,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = HotPink.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "No Guardians Added",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = HotPink
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Add trusted people who will\nreceive your emergency alerts",
            fontSize = 16.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onAddClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = HotPink
            ),
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .height(56.dp)
        ) {
            Icon(Icons.Default.PersonAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Your First Guardian", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GuardianInfoCard() {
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
                Icons.Default.Shield,
                contentDescription = null,
                tint = HotPink,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Your Safety Network",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = HotPink
                )
                Text(
                    text = "These guardians will receive SMS and WhatsApp alerts during emergencies",
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}

@Composable
fun GuardianCard(
    contact: TrustedContact,
    onDelete: () -> Unit,
    onTogglePrimary: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = if (contact.isPrimary) {
                            listOf(
                                HotPink.copy(alpha = 0.3f),
                                Lavender.copy(alpha = 0.2f)
                            )
                        } else {
                            listOf(
                                BabyPink.copy(alpha = 0.3f),
                                Lavender.copy(alpha = 0.2f)
                            )
                        }
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = if (contact.isPrimary) {
                                    listOf(HotPink, DeepPink)
                                } else {
                                    listOf(Lavender, SoftPurple)
                                }
                            ),
                            shape = RoundedCornerShape(15.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (contact.isPrimary) Icons.Default.Shield else Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Contact Info
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (contact.isPrimary) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = HotPink,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    "PRIMARY",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = contact.phoneNumber,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Menu Button
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = HotPink
                        )
                    }
                    
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (contact.isPrimary) Icons.Default.StarBorder else Icons.Default.Star,
                                        contentDescription = null,
                                        tint = HotPink,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (contact.isPrimary) "Remove Primary" else "Make Primary")
                                }
                            },
                            onClick = {
                                onTogglePrimary()
                                showMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = DeepPink,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Delete", color = DeepPink)
                                }
                            },
                            onClick = {
                                showDeleteDialog = true
                                showMenu = false
                            }
                        )
                    }
                }
            }
        }
    }
    
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = {
                Icon(Icons.Default.Delete, contentDescription = null, tint = DeepPink)
            },
            title = {
                Text("Remove Guardian?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("Are you sure you want to remove ${contact.name} from your guardians?")
            },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteDialog = false
                }) {
                    Text("Remove", color = DeepPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
fun AddGuardianDialog(
    contact: TrustedContact,
    onDismiss: () -> Unit,
    onConfirm: (Boolean) -> Unit
) {
    var isPrimary by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Default.Shield, contentDescription = null, tint = HotPink)
        },
        title = {
            Text("Add Guardian", fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                Text("Name: ${contact.name}", fontWeight = FontWeight.SemiBold)
                Text("Phone: ${contact.phoneNumber}")
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isPrimary,
                        onCheckedChange = { isPrimary = it },
                        colors = CheckboxDefaults.colors(checkedColor = HotPink)
                    )
                    Text("Mark as primary guardian")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Primary guardians are notified first during emergencies",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(isPrimary) }) {
                Text("Add Guardian", color = HotPink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = Color.White
    )
}

@Composable
fun ManualAddGuardianDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var isPrimary by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Default.Edit, contentDescription = null, tint = HotPink)
        },
        title = {
            Text("Add Guardian Manually", fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HotPink,
                        focusedLabelColor = HotPink,
                        cursorColor = HotPink
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HotPink,
                        focusedLabelColor = HotPink,
                        cursorColor = HotPink
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isPrimary,
                        onCheckedChange = { isPrimary = it },
                        colors = CheckboxDefaults.colors(checkedColor = HotPink)
                    )
                    Text("Mark as primary guardian")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, phone, isPrimary) },
                enabled = name.isNotBlank() && phone.isNotBlank()
            ) {
                Text("Add", color = HotPink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = Color.White
    )
}
