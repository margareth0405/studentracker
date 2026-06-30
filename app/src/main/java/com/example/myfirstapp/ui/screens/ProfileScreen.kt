package com.example.myfirstapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.myfirstapp.ui.viewmodel.AuthViewModel

/**
 * SOLID - Single Responsibility Principle (SRP):
 * ProfileScreen focuses on rendering. Data handling and business rules 
 * (like email priority) are moved to AuthViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val updateStatus by viewModel.updateStatus.collectAsState()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var schoolEmail by remember { mutableStateOf("") }
    var personalEmail by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var teacherId by remember { mutableStateOf("") }

    LaunchedEffect(currentUser) {
        currentUser?.let {
            name = it.name
            schoolEmail = it.schoolEmail ?: it.email
            personalEmail = it.personalEmail ?: ""
            phone = it.phoneNumber ?: ""
            teacherId = it.teacherId
        }
    }

    LaunchedEffect(updateStatus) {
        updateStatus?.let { success ->
            if (success) {
                Toast.makeText(context, "Profile Updated Successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Failed to update profile", Toast.LENGTH_SHORT).show()
            }
            viewModel.resetUpdateStatus()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1E88E5))
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E88E5), Color(0xFF1565C0))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileHeaderIcon()

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Account Details",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E88E5)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        ProfileTextField("Teacher ID", teacherId, Icons.Default.Badge) { teacherId = it }
                        Spacer(modifier = Modifier.height(12.dp))
                        ProfileTextField("Full Name", name, Icons.Default.Person) { name = it }
                        Spacer(modifier = Modifier.height(12.dp))
                        ProfileTextField("School Email", schoolEmail, Icons.Default.School) { schoolEmail = it }
                        Spacer(modifier = Modifier.height(12.dp))
                        ProfileTextField("Personal Email", personalEmail, Icons.Default.Email) { personalEmail = it }
                        Spacer(modifier = Modifier.height(12.dp))
                        ProfileTextField("Phone Number", phone, Icons.Default.Phone) { phone = it }

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = {
                                val emailToSave = if (schoolEmail.isNotBlank()) schoolEmail else personalEmail
                                viewModel.updateProfile(
                                    name = name,
                                    email = if (emailToSave.isNotBlank()) emailToSave else (currentUser?.email ?: ""),
                                    phone = phone,
                                    yearLevel = currentUser?.gradeOrYear ?: "",
                                    course = currentUser?.courseOrSection ?: "",
                                    photoUrl = currentUser?.photoUrl ?: "",
                                    password = currentUser?.password ?: ""
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
                        ) {
                            Text("SAVE CHANGES", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileHeaderIcon() {
    Surface(
        modifier = Modifier.size(100.dp),
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.2f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color.White
            )
        }
    }
}

@Composable
private fun ProfileTextField(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        leadingIcon = { Icon(icon, contentDescription = null) }
    )
}
