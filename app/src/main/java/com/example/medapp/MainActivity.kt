package com.example.medapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.medapp.ui.theme.MedAppTheme
import kotlinx.coroutines.delay

data class Medication(val name: String, val dosage: String, val time: String)
data class FeatureItem(val title: String, val icon: ImageVector, val color: Color)
data class AlertItem(val medicationName: String, val time: String, val message: String, val isActive: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MedAppTheme {
                AppNavigator()
            }
        }
    }
}

@Composable
fun AppNavigator() {
    var currentScreen by remember { mutableStateOf("splash") }
    var loggedInUser by remember { mutableStateOf("") }
    var medicationToEdit by remember { mutableStateOf<Medication?>(null) }
    val medications = remember {
        mutableStateListOf(
            Medication("Paracetamol", "500mg", "8:00 AM"),
            Medication("Amoxicillin", "250mg", "12:00 PM"),
            Medication("Vitamin C", "1000mg", "6:00 PM"),
            Medication("Ibuprofen", "400mg", "9:00 PM")
        )
    }
    when (currentScreen) {
        "splash" -> SplashScreen(onFinished = { currentScreen = "login" })
        "login" -> LoginScreen(onLogin = { username ->
            loggedInUser = username
            currentScreen = "home"
        })
        "home" -> HomeScreen(
            medications = medications,
            username = loggedInUser,
            onNavigate = { currentScreen = it },
            onEditMedication = { medication ->
                medicationToEdit = medication
                currentScreen = "edit"
            }
        )
        "add" -> AddMedicationScreen(
            onBack = { currentScreen = "home" },
            onSave = { medication ->
                medications.add(medication)
                currentScreen = "home"
            }
        )
        "edit" -> medicationToEdit?.let { med ->
            EditMedicationScreen(
                medication = med,
                onBack = { currentScreen = "home" },
                onSave = { updated ->
                    val index = medications.indexOf(med)
                    if (index != -1) medications[index] = updated
                    currentScreen = "home"
                }
            )
        }
        "schedule" -> ScheduleScreen(medications = medications, onBack = { currentScreen = "home" })
        "alert" -> AlertScreen(medications = medications, onBack = { currentScreen = "home" })
        "settings" -> SettingsScreen(
            username = loggedInUser,
            onBack = { currentScreen = "home" },
            onLogout = { currentScreen = "login" },
            onClearMedications = { medications.clear() }
        )
    }
}

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var alpha by remember { mutableStateOf(0f) }
    val animatedAlpha by animateFloatAsState(
        targetValue = alpha,
        animationSpec = tween(durationMillis = 1500)
    )
    LaunchedEffect(Unit) {
        alpha = 1f
        delay(2500)
        onFinished()
    }
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFF4CAF50)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.alpha(animatedAlpha)) {
            Icon(imageVector = Icons.Filled.MedicalServices, contentDescription = null,
                tint = Color.White, modifier = Modifier.size(80.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("MedApp", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Your Medication Reminder", fontSize = 16.sp, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
fun LoginScreen(onLogin: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = Icons.Filled.MedicalServices, contentDescription = null,
                tint = Color(0xFF4CAF50), modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("MedApp", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Login to continue", fontSize = 14.sp, color = Color(0xFF757575))
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedTextField(
                value = username, onValueChange = { username = it },
                label = { Text("Username") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = Color(0xFF4CAF50)) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = password, onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFF4CAF50)) },
                trailingIcon = {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = null, tint = Color(0xFF757575),
                        modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                    )
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
            )
            if (errorMessage.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorMessage, color = Color(0xFFE53935), fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    when {
                        username.isBlank() -> errorMessage = "Please enter your username"
                        password.isBlank() -> errorMessage = "Please enter your password"
                        password.length < 4 -> errorMessage = "Password too short"
                        else -> onLogin(username)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun HomeScreen(
    medications: MutableList<Medication>,
    username: String,
    onNavigate: (String) -> Unit,
    onEditMedication: (Medication) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredMedications = medications.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }
    val featureItems = listOf(
        FeatureItem("Add Medication", Icons.Filled.Add, Color(0xFF4CAF50)),
        FeatureItem("Schedule", Icons.Filled.DateRange, Color(0xFF2196F3)),
        FeatureItem("Alert", Icons.Filled.Notifications, Color(0xFFFF9800)),
        FeatureItem("Settings", Icons.Filled.Settings, Color(0xFF9C27B0))
    )
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text("Good Morning, $username 👋", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Here are your medications today", fontSize = 16.sp, color = Color(0xFF757575))
        Spacer(modifier = Modifier.height(8.dp))
        Text("${medications.size} medication(s) today", fontSize = 13.sp,
            color = Color(0xFF2196F3), fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = searchQuery, onValueChange = { searchQuery = it },
            label = { Text("Search medications...") },
            leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = Color(0xFF4CAF50)) },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        if (filteredMedications.isEmpty()) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center) {
                Icon(imageVector = Icons.Filled.MedicalServices, contentDescription = null,
                    tint = Color(0xFFBDBDBD), modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (searchQuery.isNotBlank()) "No results for \"$searchQuery\"" else "No medications yet!",
                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9E9E9E)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Tap 'Add Medication' below\nto get started.", fontSize = 14.sp,
                    color = Color(0xFFBDBDBD), textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filteredMedications) { medication ->
                    MedicationCard(
                        medication = medication,
                        onDelete = { medications.remove(medication) },
                        onEdit = { onEditMedication(medication) }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Features", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121),
            modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            featureItems.forEach { feature ->
                FeatureBox(feature = feature, modifier = Modifier.weight(1f), onClick = {
                    when (feature.title) {
                        "Add Medication" -> onNavigate("add")
                        "Schedule" -> onNavigate("schedule")
                        "Alert" -> onNavigate("alert")
                        "Settings" -> onNavigate("settings")
                    }
                })
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun MedicationCard(medication: Medication, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(medication.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                Spacer(modifier = Modifier.height(4.dp))
                Text("Dosage: ${medication.dosage}", fontSize = 14.sp, color = Color(0xFF757575))
            }
            Text(medication.time, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2196F3))
            Spacer(modifier = Modifier.width(12.dp))
            Icon(imageVector = Icons.Filled.Edit, contentDescription = "Edit",
                tint = Color(0xFF4CAF50), modifier = Modifier.size(22.dp).clickable { onEdit() })
            Spacer(modifier = Modifier.width(8.dp))
            Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete",
                tint = Color(0xFFE53935), modifier = Modifier.size(22.dp).clickable { onDelete() })
        }
    }
}

@Composable
fun FeatureBox(feature: FeatureItem, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = feature.icon, contentDescription = feature.title, tint = feature.color,
                modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(feature.title, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF212121))
        }
    }
}

@Composable
fun AddMedicationScreen(onBack: () -> Unit, onSave: (Medication) -> Unit) {
    var medicationName by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp)) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF4CAF50),
                modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(modifier = Modifier.width(12.dp))
            Text("Add Medication", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = medicationName, onValueChange = { medicationName = it },
            label = { Text("Medication Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = dosage, onValueChange = { dosage = it },
            label = { Text("Dosage (e.g. 500mg)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = time, onValueChange = { time = it },
            label = { Text("Time (e.g. 8:00 AM)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                if (medicationName.isNotBlank() && dosage.isNotBlank() && time.isNotBlank()) {
                    onSave(Medication(medicationName, dosage, time))
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
        ) {
            Text("Save Medication", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun EditMedicationScreen(medication: Medication, onBack: () -> Unit, onSave: (Medication) -> Unit) {
    var medicationName by remember { mutableStateOf(medication.name) }
    var dosage by remember { mutableStateOf(medication.dosage) }
    var time by remember { mutableStateOf(medication.time) }
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp)) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF4CAF50),
                modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(modifier = Modifier.width(12.dp))
            Text("Edit Medication", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = medicationName, onValueChange = { medicationName = it },
            label = { Text("Medication Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = dosage, onValueChange = { dosage = it },
            label = { Text("Dosage (e.g. 500mg)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = time, onValueChange = { time = it },
            label = { Text("Time (e.g. 8:00 AM)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = {
                if (medicationName.isNotBlank() && dosage.isNotBlank() && time.isNotBlank()) {
                    onSave(Medication(medicationName, dosage, time))
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
        ) {
            Text("Update Medication", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun ScheduleScreen(medications: List<Medication>, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp)) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF2196F3),
                modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(modifier = Modifier.width(12.dp))
            Text("Schedule", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Today's Medication Schedule", fontSize = 16.sp, color = Color(0xFF757575))
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(medications) { medication ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.DateRange, contentDescription = null,
                            tint = Color(0xFF2196F3), modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(medication.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                            Text(medication.dosage, fontSize = 13.sp, color = Color(0xFF757575))
                        }
                        Text(medication.time, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2196F3))
                    }
                }
            }
        }
    }
}

@Composable
fun AlertScreen(medications: List<Medication>, onBack: () -> Unit) {
    val alerts = remember(medications) {
        mutableStateListOf(*medications.mapIndexed { _, med ->
            AlertItem(med.name, med.time, "Time to take ${med.name}", true)
        }.toTypedArray())
    }
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp)) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFFF9800),
                modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(modifier = Modifier.width(12.dp))
            Text("Alerts", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Manage your medication reminders", fontSize = 14.sp, color = Color(0xFF757575))
        Spacer(modifier = Modifier.height(24.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(alerts.size) { index ->
                val alert = alerts[index]
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Notifications, contentDescription = null,
                            tint = if (alert.isActive) Color(0xFFFF9800) else Color(0xFFBDBDBD),
                            modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(alert.medicationName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                            Text(alert.message, fontSize = 12.sp, color = Color(0xFF757575))
                            Text(alert.time, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFFF9800))
                        }
                        Switch(
                            checked = alert.isActive,
                            onCheckedChange = { alerts[index] = alert.copy(isActive = it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFFF9800))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    username: String,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onClearMedications: () -> Unit
) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    var soundEnabled by remember { mutableStateOf(true) }
    var vibrationEnabled by remember { mutableStateOf(false) }
    var darkMode by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("English") }
    var showClearDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear All Medications") },
            text = { Text("Are you sure you want to delete all medications?") },
            confirmButton = {
                TextButton(onClick = { onClearMedications(); showClearDialog = false }) {
                    Text("Yes, Clear", color = Color(0xFFE53935))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Logout", color = Color(0xFFE53935))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp)) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF9C27B0),
                modifier = Modifier.size(28.dp).clickable { onBack() })
            Spacer(modifier = Modifier.width(12.dp))
            Text("Settings", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
        }
        Spacer(modifier = Modifier.height(24.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Account", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9C27B0))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = Color(0xFF9C27B0),
                                modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Logged in as", fontSize = 12.sp, color = Color(0xFF757575))
                                Text(username, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                            }
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Notifications", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingRow("Enable Notifications", notificationsEnabled) { notificationsEnabled = it }
                        HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                        SettingRow("Sound", soundEnabled) { soundEnabled = it }
                        HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                        SettingRow("Vibration", vibrationEnabled) { vibrationEnabled = it }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Appearance", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2196F3))
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingRow("Dark Mode", darkMode) { darkMode = it }
                        HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Language", fontSize = 16.sp, color = Color(0xFF212121))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("English", "French", "Spanish").forEach { lang ->
                                FilterChip(
                                    selected = selectedLanguage == lang,
                                    onClick = { selectedLanguage = lang },
                                    label = { Text(lang, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF2196F3),
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Data", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF9800))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth().clickable { showClearDialog = true }.padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Delete, contentDescription = null, tint = Color(0xFFE53935),
                                modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Clear All Medications", fontSize = 16.sp, color = Color(0xFFE53935))
                        }
                    }
                }
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("About", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF757575))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("MedApp v1.0", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF212121))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Your personal medication reminder app.", fontSize = 13.sp, color = Color(0xFF757575))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Support: medapp@support.com", fontSize = 13.sp, color = Color(0xFF2196F3))
                    }
                }
            }
            item {
                Button(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun SettingRow(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 16.sp, color = Color(0xFF212121), modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF9C27B0))
        )
    }
}