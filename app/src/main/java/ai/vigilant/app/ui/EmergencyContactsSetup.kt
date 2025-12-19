package ai.vigilant.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.vigilant.app.data.repo.SettingsRepository
import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch

data class ContactInfo(
    val name: String,
    val phoneNumber: String
)

@Composable
fun EmergencyContactsSetup(
    activity: ComponentActivity,
    settingsRepository: SettingsRepository,
    onSetupComplete: () -> Unit
) {
    val context = LocalContext.current
    var selectedContacts by remember { mutableStateOf<List<ContactInfo>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    
    // Check if we have READ_CONTACTS permission
    val hasContactsPermission = remember {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            errorMessage = "Contact permission is required to select contacts"
        }
    }
    
    // Contact picker launcher (using Intent.ACTION_PICK for better compatibility)
    val contactPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { uri ->
            val contactInfo = getContactInfo(context, uri)
            contactInfo?.let { info ->
                // Check if contact already exists
                if (selectedContacts.any { it.phoneNumber == info.phoneNumber }) {
                    errorMessage = "This contact is already added"
                } else {
                    selectedContacts = selectedContacts + info
                    errorMessage = null
                }
            } ?: run {
                errorMessage = "Could not retrieve contact information. Please ensure the contact has a phone number."
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        
        // Icon
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.error
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Title
        Text(
            text = "Emergency Contacts Setup",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Select contacts from your phone who will receive emergency alerts",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Add Contact Button
        Button(
            onClick = {
                if (!hasContactsPermission) {
                    permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                } else {
                    val intent = android.content.Intent(android.content.Intent.ACTION_PICK).apply {
                        type = ContactsContract.Contacts.CONTENT_TYPE
                    }
                    contactPickerLauncher.launch(intent)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Select Contact", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Error message
        if (errorMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        // Selected Contacts List
        if (selectedContacts.isNotEmpty()) {
            Text(
                text = "Selected Contacts (${selectedContacts.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(selectedContacts) { contact ->
                    ContactItem(
                        contact = contact,
                        onRemove = {
                            selectedContacts = selectedContacts - contact
                        }
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Info box
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Emergency Alerts",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Selected contacts will receive SMS alerts with your GPS location when an emergency is detected.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Continue button
        Button(
            onClick = {
                errorMessage = null
                
                if (selectedContacts.isEmpty()) {
                    errorMessage = "Please select at least one emergency contact"
                    return@Button
                }
                
                // Save contacts
                scope.launch {
                    try {
                        val phoneNumbers = selectedContacts.map { it.phoneNumber }
                        settingsRepository.setEmergencyContactsList(phoneNumbers)
                        onSetupComplete()
                    } catch (e: Exception) {
                        errorMessage = "Failed to save contacts: ${e.message}"
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            enabled = selectedContacts.isNotEmpty()
        ) {
            Icon(Icons.Default.Check, null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Continue", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun ContactItem(
    contact: ContactInfo,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = contact.phoneNumber,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun EditEmergencyContacts(
    activity: ComponentActivity,
    settingsRepository: SettingsRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedContacts by remember { mutableStateOf<List<ContactInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    
    // Check if we have READ_CONTACTS permission
    val hasContactsPermission = remember {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            errorMessage = "Contact permission is required to select contacts"
        }
    }
    
    // Contact picker launcher (using Intent.ACTION_PICK for better compatibility)
    val contactPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        result.data?.data?.let { uri ->
            val contactInfo = getContactInfo(context, uri)
            contactInfo?.let { info ->
                // Check if contact already exists
                if (selectedContacts.any { it.phoneNumber == info.phoneNumber }) {
                    errorMessage = "This contact is already added"
                } else {
                    selectedContacts = selectedContacts + info
                    errorMessage = null
                }
            } ?: run {
                errorMessage = "Could not retrieve contact information. Please ensure the contact has a phone number."
            }
        }
    }
    
    // Load existing contacts
    LaunchedEffect(Unit) {
        try {
            val phoneNumbers = settingsRepository.getEmergencyContactsSync()
            // Convert phone numbers to ContactInfo (we don't have names, so use phone number as name)
            selectedContacts = phoneNumbers.map { ContactInfo(name = it, phoneNumber = it) }
            isLoading = false
        } catch (e: Exception) {
            errorMessage = "Failed to load contacts"
            isLoading = false
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Edit Emergency Contacts",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            // Add Contact Button
            Button(
                onClick = {
                    if (!hasContactsPermission) {
                        permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    } else {
                        val intent = android.content.Intent(android.content.Intent.ACTION_PICK).apply {
                            type = ContactsContract.Contacts.CONTENT_TYPE
                        }
                        contactPickerLauncher.launch(intent)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Contact", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Error message
            if (errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Selected Contacts List
            if (selectedContacts.isNotEmpty()) {
                Text(
                    text = "Emergency Contacts (${selectedContacts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(selectedContacts) { contact ->
                        ContactItem(
                            contact = contact,
                            onRemove = {
                                selectedContacts = selectedContacts - contact
                            }
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Save button
            Button(
                onClick = {
                    errorMessage = null
                    
                    if (selectedContacts.isEmpty()) {
                        errorMessage = "Please select at least one emergency contact"
                        return@Button
                    }
                    
                    scope.launch {
                        try {
                            val phoneNumbers = selectedContacts.map { it.phoneNumber }
                            settingsRepository.setEmergencyContactsList(phoneNumbers)
                            onBack()
                        } catch (e: Exception) {
                            errorMessage = "Failed to save: ${e.message}"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = selectedContacts.isNotEmpty()
            ) {
                Icon(Icons.Default.Check, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Changes", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Helper function to extract contact information from URI
private fun getContactInfo(context: android.content.Context, contactUri: Uri): ContactInfo? {
    return try {
        val cursor = context.contentResolver.query(
            contactUri,
            arrayOf(
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME
            ),
            null,
            null,
            null
        )
        
        cursor?.use {
            if (it.moveToFirst()) {
                val contactId = it.getLong(it.getColumnIndexOrThrow(ContactsContract.Contacts._ID))
                val name = it.getString(it.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME)) ?: "Unknown"
                
                // Get phone number
                val phoneCursor = context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                    "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                    arrayOf(contactId.toString()),
                    null
                )
                
                phoneCursor?.use { pc ->
                    if (pc.moveToFirst()) {
                        val phoneNumber = pc.getString(
                            pc.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        ) ?: ""
                        
                        // Clean the phone number - remove spaces, dashes, parentheses
                        var cleaned = phoneNumber.replace(Regex("[^+\\d]"), "")
                        
                        // If number doesn't start with +, add it
                        // This is a simple approach - in production you might want to use libphonenumber
                        if (!cleaned.startsWith("+")) {
                            // If it starts with 1 and is 11 digits, assume US number with country code
                            if (cleaned.startsWith("1") && cleaned.length == 11) {
                                cleaned = "+$cleaned"
                            } else if (cleaned.length >= 10) {
                                // For other numbers, add + prefix
                                cleaned = "+$cleaned"
                            } else {
                                // Number too short, skip it
                                return@use null
                            }
                        }
                        
                        // Final validation - should have at least 10 digits after +
                        if (cleaned.length >= 11 && cleaned.substring(1).all { it.isDigit() }) {
                            ContactInfo(name = name, phoneNumber = cleaned)
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                } ?: null
            } else {
                null
            }
        } ?: null
    } catch (e: Exception) {
        android.util.Log.e("EmergencyContactsSetup", "Error getting contact info", e)
        null
    }
}
