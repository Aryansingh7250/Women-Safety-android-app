package com.womensafety.shield.ui.screens

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.womensafety.shield.data.model.TrustedContact
import com.womensafety.shield.ui.components.ContactCard
import com.womensafety.shield.ui.components.GradientBackground
import com.womensafety.shield.ui.theme.HotPink
import com.womensafety.shield.viewmodel.ContactViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    onNavigateBack: () -> Unit,
    viewModel: ContactViewModel = viewModel()
) {
    val contacts by viewModel.contacts.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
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
                        Text(
                            "Trusted Contacts",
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
            },
            floatingActionButton = {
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
                    Icon(Icons.Default.Add, "Add Contact")
                }
            }
        ) { padding ->
            if (contacts.isEmpty()) {
                EmptyContactsState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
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
                        InfoCard()
                    }
                    
                    items(contacts, key = { it.id }) { contact ->
                        ContactCard(
                            contact = contact,
                            onDelete = { viewModel.deleteContact(contact) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog && selectedContact != null) {
        AddContactDialog(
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
}

@Composable
fun EmptyContactsState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.PersonAdd,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = HotPink.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "No Trusted Contacts",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = HotPink
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Add contacts who will receive\nyour emergency alerts",
            fontSize = 16.sp,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 32.dp)
        )
    }
}

@Composable
fun InfoCard() {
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
                text = "These contacts will receive SMS and WhatsApp alerts during emergencies",
                fontSize = 14.sp,
                color = Color.DarkGray
            )
        }
    }
}

@Composable
fun AddContactDialog(
    contact: TrustedContact,
    onDismiss: () -> Unit,
    onConfirm: (Boolean) -> Unit
) {
    var isPrimary by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Default.Person, contentDescription = null, tint = HotPink)
        },
        title = {
            Text("Add Trusted Contact", fontWeight = FontWeight.Bold)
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
                    Text("Mark as primary contact")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(isPrimary) }) {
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
