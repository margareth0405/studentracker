package com.example.myfirstapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.myfirstapp.data.User
import com.example.myfirstapp.ui.components.GradientButton
import com.example.myfirstapp.ui.state.AuthUiState
import com.example.myfirstapp.ui.viewmodel.AuthViewModel

/**
 * SOLID - Single Responsibility Principle (SRP):
 * RegisterScreen handles the registration UI. Complex sub-forms are extracted 
 * into smaller components.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navController: NavHostController,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsState()

    // Form State
    var role by remember { mutableStateOf("TEACHER") }
    var teacherId by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var schoolEmail by remember { mutableStateOf("") }
    var personalEmail by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("High School") }
    var yearLevel by remember { mutableStateOf("") }
    var courseOrSection by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPrivacyAgreed by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var attemptedSubmit by remember { mutableStateOf(false) }

    // State Transitions
    LaunchedEffect(authState) {
        when (authState) {
            is AuthUiState.Success -> {
                Toast.makeText(context, "Account Created Successfully", Toast.LENGTH_SHORT).show()
                navController.navigate("login") { popUpTo("register") { inclusive = true } }
            }
            is AuthUiState.Error -> {
                Toast.makeText(context, (authState as AuthUiState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RegisterBackground()

        if (authState is AuthUiState.Loading) {
            RegisterLoadingDialog()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RegisterHeader(onBack = { navController.popBackStack() })

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(12.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    RoleSelector(role = role, onRoleChange = { role = it })

                    Spacer(modifier = Modifier.height(16.dp))

                    RegistrationForm(
                        role = role,
                        teacherId = teacherId, onTeacherIdChange = { teacherId = it },
                        studentId = studentId, onStudentIdChange = { studentId = it },
                        name = name, onNameChange = { name = it },
                        schoolEmail = schoolEmail, onSchoolEmailChange = { schoolEmail = it },
                        personalEmail = personalEmail, onPersonalEmailChange = { personalEmail = it },
                        phoneNumber = phoneNumber, onPhoneChange = { phoneNumber = it },
                        level = level, onLevelChange = { level = it },
                        yearLevel = yearLevel, onYearChange = { yearLevel = it },
                        courseOrSection = courseOrSection, onCourseChange = { courseOrSection = it },
                        password = password, onPasswordChange = { password = it },
                        confirmPassword = confirmPassword, onConfirmChange = { confirmPassword = it },
                        isPrivacyAgreed = isPrivacyAgreed, onPrivacyChange = { isPrivacyAgreed = it },
                        showPrivacyPolicy = { showPrivacyDialog = true },
                        attemptedSubmit = attemptedSubmit
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    GradientButton("COMPLETE REGISTRATION") {
                        attemptedSubmit = true
                        val validationError = validateRegistration(
                            role, teacherId, studentId, name, schoolEmail, personalEmail, 
                            phoneNumber, password, confirmPassword, isPrivacyAgreed, courseOrSection
                        )
                        
                        if (validationError != null) {
                            Toast.makeText(context, validationError, Toast.LENGTH_LONG).show()
                        } else {
                            val primaryEmail = if (schoolEmail.isNotBlank()) schoolEmail else personalEmail
                            viewModel.register(
                                User(
                                    teacherId = if (role == "TEACHER") teacherId else studentId,
                                    studentId = if (role == "STUDENT") studentId else null,
                                    name = name,
                                    email = primaryEmail,
                                    schoolEmail = schoolEmail.ifBlank { null },
                                    personalEmail = personalEmail.ifBlank { null },
                                    phoneNumber = phoneNumber,
                                    password = password,
                                    role = role,
                                    level = if (role == "STUDENT") level else null,
                                    gradeOrYear = if (role == "STUDENT") yearLevel else null,
                                    courseOrSection = if (role == "STUDENT") courseOrSection else null
                                )
                            )
                        }
                    }

                    TextButton(
                        onClick = { navController.navigate("login") },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Already have an account? Sign In", color = Color(0xFF1E88E5))
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
    }
}

@Composable
private fun RegisterBackground() {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().background(Color.Black),
            contentScale = ContentScale.Fit,
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.3f), Color(0xFF1E88E5).copy(alpha = 0.5f))
                )
            )
        )
    }
}

@Composable
private fun RegisterHeader(onBack: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
            IconButton(onClick = onBack, colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.2f))) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
        }
        Text("Create Account", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color.White))
        Text("Join our Community", style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f)), modifier = Modifier.padding(bottom = 32.dp))
    }
}

@Composable
private fun RoleSelector(role: String, onRoleChange: (String) -> Unit) {
    Text("Register as:", style = MaterialTheme.typography.labelLarge, color = Color.Gray)
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = role == "TEACHER", onClick = { onRoleChange("TEACHER") }, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF1E88E5)))
        Text("Teacher", modifier = Modifier.padding(end = 16.dp))
        RadioButton(selected = role == "STUDENT", onClick = { onRoleChange("STUDENT") }, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF1E88E5)))
        Text("Student")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RegistrationForm(
    role: String,
    teacherId: String, onTeacherIdChange: (String) -> Unit,
    studentId: String, onStudentIdChange: (String) -> Unit,
    name: String, onNameChange: (String) -> Unit,
    schoolEmail: String, onSchoolEmailChange: (String) -> Unit,
    personalEmail: String, onPersonalEmailChange: (String) -> Unit,
    phoneNumber: String, onPhoneChange: (String) -> Unit,
    level: String, onLevelChange: (String) -> Unit,
    yearLevel: String, onYearChange: (String) -> Unit,
    courseOrSection: String, onCourseChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    confirmPassword: String, onConfirmChange: (String) -> Unit,
    isPrivacyAgreed: Boolean, onPrivacyChange: (Boolean) -> Unit,
    showPrivacyPolicy: () -> Unit,
    attemptedSubmit: Boolean
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    if (role == "TEACHER") {
        OutlinedTextField(
            value = teacherId, onValueChange = onTeacherIdChange,
            label = { Text("Teacher ID") },
            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = Color(0xFF1E88E5)) },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
        )
    } else {
        OutlinedTextField(
            value = studentId, onValueChange = onStudentIdChange,
            label = { Text("Student ID") },
            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null, tint = Color(0xFF1E88E5)) },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        // Simplified Level/Year selection for brevity in refactor, ideally use dropdowns
        // Level Dropdown
        var levelExpanded by remember { mutableStateOf(false) }
        val levels = listOf("Elementary", "High School", "College")
        
        ExposedDropdownMenuBox(
            expanded = levelExpanded,
            onExpandedChange = { levelExpanded = !levelExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = level,
                onValueChange = {},
                readOnly = true,
                label = { Text("Level") },
                leadingIcon = { Icon(Icons.Default.School, contentDescription = null, tint = Color(0xFF1E88E5)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = levelExpanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(
                expanded = levelExpanded,
                onDismissRequest = { levelExpanded = false }
            ) {
                levels.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text(selectionOption) },
                        onClick = {
                            onLevelChange(selectionOption)
                            onYearChange("") // Reset year when level changes
                            levelExpanded = false
                        }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))

        val isCollege = level.contains("College", ignoreCase = true)
        val sectionPlaceholder = if (isCollege) "e.g., BSIT, BSED-ENG" else "e.g., Narra"
        val guideText = if (isCollege) "Use Course (BSIT) and Year (1yr)" else "Use Grade and Section Name (e.g., Narra)"

        // Year/Grade Dropdown
        var yearExpanded by remember { mutableStateOf(false) }
        val yearOptions = when (level) {
            "Elementary" -> listOf("Kinder") + (1..6).map { "Grade $it" }
            "High School" -> (7..12).map { "Grade $it" }
            "College" -> listOf("1yr", "2yr", "3yr", "4yr", "Irregular")
            else -> emptyList()
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                ExposedDropdownMenuBox(
                    expanded = yearExpanded,
                    onExpandedChange = { if (level.isNotBlank()) yearExpanded = !yearExpanded },
                ) {
                    OutlinedTextField(
                        value = yearLevel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Year/Grade") },
                        placeholder = { Text("Select", fontSize = 12.sp) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = yearExpanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    if (yearOptions.isNotEmpty()) {
                        ExposedDropdownMenu(
                            expanded = yearExpanded,
                            onDismissRequest = { yearExpanded = false }
                        ) {
                            yearOptions.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption) },
                                    onClick = {
                                        onYearChange(selectionOption)
                                        yearExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = courseOrSection, 
                onValueChange = onCourseChange, 
                label = { Text("Section/Course") },
                placeholder = { Text(sectionPlaceholder, fontSize = 12.sp) },
                modifier = Modifier.weight(1f), 
                shape = RoundedCornerShape(12.dp)
            )
        }
        Text(
            text = guideText,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )
    }

    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(value = name, onValueChange = onNameChange, label = { Text("Full Name") }, leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF1E88E5)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(value = schoolEmail, onValueChange = onSchoolEmailChange, label = { Text("School Email (Optional)") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(value = personalEmail, onValueChange = onPersonalEmailChange, label = { Text("Personal Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(value = phoneNumber, onValueChange = onPhoneChange, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
    Spacer(modifier = Modifier.height(12.dp))
    
    OutlinedTextField(
        value = password, onValueChange = onPasswordChange,
        label = { Text("Password") },
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null) } },
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
    )
    Spacer(modifier = Modifier.height(12.dp))
    OutlinedTextField(
        value = confirmPassword, onValueChange = onConfirmChange,
        label = { Text("Confirm Password") },
        visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = { IconButton(onClick = { confirmVisible = !confirmVisible }) { Icon(if (confirmVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null) } },
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
    )
    
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = isPrivacyAgreed, onCheckedChange = onPrivacyChange, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF1E88E5)))
        TextButton(onClick = showPrivacyPolicy, contentPadding = PaddingValues(0.dp)) {
            Text("I agree to the Data Privacy Policy", color = Color(0xFF1E88E5), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun RegisterLoadingDialog() {
    AlertDialog(
        onDismissRequest = { }, confirmButton = { },
        title = { Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) { CircularProgressIndicator(); Text("Creating Account") } },
        text = { Text("Setting up your profile...", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
    )
}

@Composable
private fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Data Privacy Agreement") },
        text = { Text("Your information will be used solely for the Student Pass Tracker. By registering, you consent to this usage.") },
        confirmButton = { TextButton(onClick = onDismiss) { Text("I Understand") } }
    )
}

private fun validateRegistration(
    role: String, tId: String, sId: String, name: String, sEmail: String, pEmail: String, 
    phone: String, pass: String, confirm: String, agreed: Boolean, section: String
): String? {
    val id = if (role == "TEACHER") tId else sId
    if (id.isBlank() || name.isBlank() || (sEmail.isBlank() && pEmail.isBlank()) || phone.isBlank()) return "Please fill required fields"
    if (role == "STUDENT" && section.isBlank()) return "Please enter section"
    if (pass.length < 6) return "Password too short"
    if (pass != confirm) return "Passwords do not match"
    if (!agreed) return "Please agree to privacy policy"
    return null
}
