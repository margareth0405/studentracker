package com.example.myfirstapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.myfirstapp.R
import com.example.myfirstapp.data.PassRecord
import com.example.myfirstapp.ui.components.GradientButton
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import java.util.Locale

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Refactored to handle pass issuance UI.
 * Business logic for adding pass is in PassViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassTrackingScreen(
    navController: NavHostController,
    viewModel: PassViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val suggestions by viewModel.suggestions.collectAsState()

    var name by remember { mutableStateOf("") }
    var id by remember { mutableStateOf("") }
    var showSuggestions by remember { mutableStateOf(false) }
    var hourInput by remember { mutableStateOf("") }
    var minuteInput by remember { mutableStateOf("") }
    var secondInput by remember { mutableStateOf("") }

    val reasons = listOf("Bathroom", "Clinic", "Office", "Library", "Other")
    var selectedReason by remember { mutableStateOf(reasons[0]) }
    var customReason by remember { mutableStateOf("") }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var pendingTotalSeconds by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        TrackingBackground()

        Column(modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            TrackingHeader(onBack = { navController.popBackStack() })

            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)), elevation = CardDefaults.cardElevation(12.dp)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    StudentInfoForm(
                        name = name, onNameChange = { name = it; viewModel.searchStudents(it); showSuggestions = it.isNotEmpty() },
                        id = id, onIdChange = { id = it; viewModel.searchStudents(it); showSuggestions = it.isNotEmpty() },
                        suggestions = suggestions, showSuggestions = showSuggestions,
                        onSuggestionSelected = { s -> name = s.name; id = s.studentId; showSuggestions = false }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    ReasonSelection(selectedReason, { selectedReason = it }, customReason, { customReason = it })

                    Spacer(modifier = Modifier.height(24.dp))

                    DurationForm(hourInput, { hourInput = it }, minuteInput, { minuteInput = it }, secondInput, { secondInput = it })

                    Spacer(modifier = Modifier.height(32.dp))

                    GradientButton("INITIALIZE PASS") {
                        val total = calculateSeconds(hourInput, minuteInput, secondInput)
                        if (total < 30) { Toast.makeText(context, "Min 30s required", Toast.LENGTH_SHORT).show() }
                        else if (name.isBlank() || id.isBlank()) { Toast.makeText(context, "Details required", Toast.LENGTH_SHORT).show() }
                        else { pendingTotalSeconds = total; showConfirmDialog = true }
                    }
                }
            }
        }
    }

    if (showConfirmDialog) {
        ConfirmPassDialog(
            seconds = pendingTotalSeconds,
            onConfirm = {
                val reason = if (selectedReason == "Other") customReason else selectedReason
                viewModel.addPass(PassRecord(name = name, id = id, reason = reason, allowedTime = pendingTotalSeconds, startTime = System.currentTimeMillis()))
                navController.navigate("home") { popUpTo("pass") { inclusive = true } }
            },
            onDismiss = { showConfirmDialog = false }
        )
    }
}

@Composable
private fun TrackingBackground() {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(painter = painterResource(id = R.drawable.background), contentDescription = null, modifier = Modifier.fillMaxSize().background(Color.Black), contentScale = ContentScale.Fit)
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(Color.Black.copy(alpha = 0.3f), Color(0xFF1E88E5).copy(alpha = 0.5f)))))
    }
}

@Composable
private fun TrackingHeader(onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White) }
        Text("Issue New Pass", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = Color.White))
    }
}

@Composable
private fun StudentInfoForm(name: String, onNameChange: (String) -> Unit, id: String, onIdChange: (String) -> Unit, suggestions: List<com.example.myfirstapp.data.Student>, showSuggestions: Boolean, onSuggestionSelected: (com.example.myfirstapp.data.Student) -> Unit) {
    Text("Student Information", style = MaterialTheme.typography.titleMedium, color = Color(0xFF1E88E5))
    Spacer(modifier = Modifier.height(16.dp))
    Box {
        OutlinedTextField(value = name, onValueChange = onNameChange, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        if (showSuggestions && suggestions.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth().padding(top = 65.dp), elevation = CardDefaults.cardElevation(8.dp)) {
                Column { suggestions.take(5).forEach { s -> DropdownMenuItem(text = { Text(s.name) }, onClick = { onSuggestionSelected(s) }) } }
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(value = id, onValueChange = onIdChange, label = { Text("Student ID") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReasonSelection(selected: String, onSelected: (String) -> Unit, custom: String, onCustomChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val reasons = listOf("Bathroom", "Clinic", "Office", "Library", "Other")
    
    Text("Authorized Reason", style = MaterialTheme.typography.titleMedium, color = Color(0xFF1E88E5))
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = Modifier.padding(vertical = 12.dp)) {
        OutlinedTextField(value = selected, onValueChange = {}, readOnly = true, label = { Text("Select Reason") }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.Assignment, null) }, modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(12.dp))
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            reasons.forEach { r -> DropdownMenuItem(text = { Text(r) }, onClick = { onSelected(r); expanded = false }) }
        }
    }
    if (selected == "Other") {
        OutlinedTextField(value = custom, onValueChange = onCustomChange, label = { Text("Specify Reason") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
    }
}

@Composable
private fun DurationForm(h: String, onH: (String) -> Unit, m: String, onM: (String) -> Unit, s: String, onS: (String) -> Unit) {
    Text("Duration Limit", style = MaterialTheme.typography.titleMedium, color = Color(0xFF1E88E5))
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = h, onValueChange = { if(it.length <= 2) onH(it) }, label = { Text("Hr") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = m, onValueChange = { if(it.length <= 2) onM(it) }, label = { Text("Min") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
        OutlinedTextField(value = s, onValueChange = { if(it.length <= 2) onS(it) }, label = { Text("Sec") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
    }
}

@Composable
private fun ConfirmPassDialog(seconds: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    val time = String.format(Locale.getDefault(), "%02dH : %02dM : %02dS", h, m, s)
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Confirm Deployment") }, text = { Text("Deploy timer for $time?") }, confirmButton = { TextButton(onClick = onConfirm) { Text("Confirm") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

private fun calculateSeconds(h: String, m: String, s: String): Int {
    return (h.toIntOrNull() ?: 0) * 3600 + (m.toIntOrNull() ?: 0) * 60 + (s.toIntOrNull() ?: 0)
}
