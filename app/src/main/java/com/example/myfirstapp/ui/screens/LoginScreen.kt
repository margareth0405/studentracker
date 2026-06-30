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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.myfirstapp.R
import com.example.myfirstapp.ui.components.GradientButton
import com.example.myfirstapp.ui.state.AuthUiState
import com.example.myfirstapp.ui.viewmodel.AuthViewModel

/**
 * SOLID - Single Responsibility Principle (SRP):
 * LoginScreen is now focused on UI composition. Logic for navigation and 
 * authentication handling is clearly separated.
 */
@Composable
fun LoginScreen(
    navController: NavHostController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsState()

    var loginId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Handle Authentication State Transitions
    LaunchedEffect(authState) {
        when (authState) {
            is AuthUiState.Success -> {
                val user = (authState as AuthUiState.Success).user
                val route = if (user.role == "TEACHER") "home" else "student_home/${user.studentId}"
                navController.navigate(route) {
                    popUpTo("login") { inclusive = true }
                }
            }
            is AuthUiState.Error -> {
                Toast.makeText(context, (authState as AuthUiState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BackgroundOverlay()

        if (authState is AuthUiState.Loading) {
            LoadingDialog()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LoginBranding()

            LoginCard(
                loginId = loginId,
                onIdChange = { loginId = it },
                password = password,
                onPasswordChange = { password = it },
                onSignIn = {
                    if (loginId.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Please enter credentials", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.login(loginId, password)
                    }
                },
                onForgotPassword = { navController.navigate("forgot_password") },
                onSignUp = { navController.navigate("register") }
            )
        }
    }
}

@Composable
private fun BackgroundOverlay() {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().background(Color.Black),
            contentScale = ContentScale.Fit
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.3f),
                        Color(0xFF1E88E5).copy(alpha = 0.5f)
                    )
                )
            )
        )
    }
}

@Composable
private fun LoadingDialog() {
    AlertDialog(
        onDismissRequest = { },
        confirmButton = { },
        title = {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color(0xFF1E88E5))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Authenticating", fontWeight = FontWeight.Bold)
            }
        },
        text = { Text("Please wait while we verify your account...", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White
    )
}

@Composable
private fun LoginBranding() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 32.dp)) {
        Surface(
            modifier = Modifier.size(100.dp).padding(8.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Image(
                painter = painterResource(id = R.drawable.background),
                contentDescription = "Logo",
                modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color.Black),
                contentScale = ContentScale.Fit
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Student Pass Tracker", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 1.sp))
        Text("Teacher & Student Portal", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f), letterSpacing = 2.sp))
    }
}

@Composable
private fun LoginCard(
    loginId: String,
    onIdChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onForgotPassword: () -> Unit,
    onSignUp: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Authorized Login", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFF1E88E5)))
            
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = loginId,
                onValueChange = onIdChange,
                label = { Text("Email or User ID") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1E88E5)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF1E88E5)) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null)
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            GradientButton(text = "SIGN IN", onClick = onSignIn)

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onForgotPassword) {
                Text("Forgot Password?", color = Color(0xFF1E88E5), fontWeight = FontWeight.Medium)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray.copy(alpha = 0.5f))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account?", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                TextButton(onClick = onSignUp) {
                    Text("Sign Up", color = Color(0xFF1E88E5), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
