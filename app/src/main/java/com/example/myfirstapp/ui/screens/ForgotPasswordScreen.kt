package com.example.myfirstapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.myfirstapp.R
import com.example.myfirstapp.ui.components.GradientButton
import com.example.myfirstapp.ui.viewmodel.AuthViewModel

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Refactored to handle recovery UI. Logic for reset is in ViewModel.
 */
@Composable
fun ForgotPasswordScreen(
    navController: NavHostController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var emailInput by remember { mutableStateOf("") }
    var isEmailSent by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        RecoveryBackground()

        Column(modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            RecoveryHeader(onBack = { navController.popBackStack() })

            Spacer(modifier = Modifier.height(40.dp))

            RecoveryIcon(isEmailSent)

            Spacer(modifier = Modifier.height(24.dp))

            RecoveryText(isEmailSent, emailInput)

            Spacer(modifier = Modifier.height(32.dp))

            if (!isEmailSent) {
                RecoveryCard(
                    email = emailInput,
                    onEmailChange = { emailInput = it },
                    isLoading = isLoading,
                    onSend = {
                        if (emailInput.isBlank()) Toast.makeText(context, "Email required", Toast.LENGTH_SHORT).show()
                        else {
                            isLoading = true
                            viewModel.resetPassword(emailInput)
                            isEmailSent = true // Simplification for UX
                            isLoading = false
                        }
                    }
                )
            } else {
                Button(
                    onClick = { navController.navigate("login") { popUpTo("login") { inclusive = true } } },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) { Text("BACK TO LOGIN", color = Color(0xFF1E88E5), fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun RecoveryBackground() {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(painter = painterResource(id = R.drawable.background), contentDescription = null, modifier = Modifier.fillMaxSize().background(Color.Black), contentScale = ContentScale.Fit)
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(Color(0xFF1E88E5).copy(alpha = 0.7f), Color.Black.copy(alpha = 0.9f)))))
    }
}

@Composable
private fun RecoveryHeader(onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        IconButton(onClick = onBack, colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.1f))) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
        }
    }
}

@Composable
private fun RecoveryIcon(isSent: Boolean) {
    Surface(modifier = Modifier.size(90.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(if (!isSent) Icons.Default.LockReset else Icons.Default.MarkEmailRead, null, tint = Color.White, modifier = Modifier.size(50.dp))
        }
    }
}

@Composable
private fun RecoveryText(isSent: Boolean, email: String) {
    Text(text = if (!isSent) "Account Recovery" else "Check Your Email", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color.White))
    Text(text = if (!isSent) "Enter your registered email to receive a password reset link" else "Sent to $email. Follow instructions in your inbox.", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.7f)), textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
private fun RecoveryCard(email: String, onEmailChange: (String) -> Unit, isLoading: Boolean, onSend: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f)), elevation = CardDefaults.cardElevation(16.dp)) {
        Column(modifier = Modifier.padding(28.dp)) {
            OutlinedTextField(value = email, onValueChange = onEmailChange, placeholder = { Text("Email Address") }, leadingIcon = { Icon(Icons.Default.Email, null, tint = Color(0xFF1E88E5)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
            Spacer(modifier = Modifier.height(32.dp))
            if (isLoading) CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            else GradientButton("SEND RESET LINK", onClick = onSend)
        }
    }
}
