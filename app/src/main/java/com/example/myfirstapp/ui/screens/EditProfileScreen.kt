package com.example.myfirstapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.myfirstapp.R
import com.example.myfirstapp.ui.viewmodel.AuthViewModel
import java.io.File

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Refactored for modular UI components and centralized logic in AuthViewModel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavHostController,
    readOnly: Boolean = false,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val updateStatus by viewModel.updateStatus.collectAsState()
    val context = LocalContext.current
    
    var name by remember { mutableStateOf("") }
    var yearLevel by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val isStudent = currentUser?.role == "STUDENT"
    val themeColor = if (isStudent) Color(0xFF1B5E20) else Color(0xFF0D47A1)
    
    var showImageSourceDialog by remember { mutableStateOf(false) }
    
    val uri = remember(context) {
        try {
            val tempFile = File(context.cacheDir, "temp_image.jpg")
            if (!tempFile.exists()) tempFile.createNewFile()
            FileProvider.getUriForFile(context, "com.example.myfirstapp.fileprovider", tempFile)
        } catch (e: Exception) {
            android.util.Log.e("EditProfile", "FileProvider error", e)
            Uri.EMPTY
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success -> 
        if (success && (uri != Uri.EMPTY)) {
            // Append timestamp to force Coil to refresh image cache
            photoUrl = "$uri?t=${System.currentTimeMillis()}"
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { resultUri -> 
            resultUri?.let { photoUrl = it.toString() } 
        }
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(currentUser) {
        currentUser?.let {
            name = it.name
            yearLevel = it.gradeOrYear ?: ""
            course = it.courseOrSection ?: ""
            email = it.email
            phoneNumber = it.phoneNumber ?: ""
            photoUrl = it.photoUrl ?: ""
            password = it.password
        }
    }

    LaunchedEffect(updateStatus) {
        updateStatus?.let { success ->
            if (success) {
                Toast.makeText(context, "Profile Saved", Toast.LENGTH_SHORT).show()
                navController.popBackStack()
            } else {
                Toast.makeText(context, "Update failed. Re-authentication may be required for sensitive changes.", Toast.LENGTH_LONG).show()
            }
            viewModel.resetUpdateStatus()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (readOnly) "Profile" else "Edit Profile", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = themeColor)
            )
        }
    ) { padding ->
        if (currentUser == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = themeColor)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileImageSection(photoUrl, isStudent, readOnly, themeColor) {
                    if (isStudent) {
                        galleryLauncher.launch("image/*")
                    } else {
                        showImageSourceDialog = true 
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                ProfileFields(
                    name, { name = it },
                    email, { email = it },
                    phoneNumber, { phoneNumber = it },
                    yearLevel, { yearLevel = it },
                    course, { course = it },
                    password, { password = it },
                    isStudent, readOnly
                )

                if (!readOnly) {
                    Spacer(modifier = Modifier.height(40.dp))
                    Button(
                        onClick = {
                            viewModel.updateProfile(name, email, phoneNumber, yearLevel, course, photoUrl, password)
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = themeColor)
                    ) {
                        Text("SAVE CHANGES", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showImageSourceDialog) {
        ImageSourceDialog(
            onDismiss = { showImageSourceDialog = false },
            onGallery = {
                showImageSourceDialog = false
                galleryLauncher.launch("image/*")
            },
            onCamera = {
                showImageSourceDialog = false
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    cameraLauncher.launch(uri)
                } else {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
        )
    }
}

@Composable
private fun ProfileImageSection(url: String, isStudent: Boolean, readOnly: Boolean, color: Color, onAddClick: () -> Unit) {
    Box(contentAlignment = Alignment.BottomEnd) {
        Surface(modifier = Modifier.size(120.dp), shape = CircleShape, color = Color.LightGray.copy(alpha = 0.3f)) {
            if (url.isNotEmpty()) {
                AsyncImage(
                    model = url,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.clip(CircleShape).fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    error = painterResource(id = R.drawable.ic_launcher_foreground),
                    placeholder = painterResource(id = R.drawable.ic_launcher_foreground)
                )
            } else {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.padding(24.dp), tint = Color.Gray)
            }
        }
        if (!readOnly) {
            FloatingActionButton(onClick = onAddClick, modifier = Modifier.size(40.dp), shape = CircleShape, containerColor = color, contentColor = Color.White) {
                Icon(
                    if (isStudent) Icons.Default.PhotoLibrary else Icons.Default.CameraAlt, 
                    contentDescription = null, 
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileFields(
    name: String, onNameChange: (String) -> Unit,
    email: String, onEmailChange: (String) -> Unit,
    phone: String, onPhoneChange: (String) -> Unit,
    year: String, onYearChange: (String) -> Unit,
    course: String, onCourseChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    isStudent: Boolean, readOnly: Boolean
) {
    OutlinedTextField(value = name, onValueChange = onNameChange, label = { Text("Full Name") }, readOnly = readOnly, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Person, null) })
    
    if (isStudent) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(value = year, onValueChange = onYearChange, label = { Text("Year") }, readOnly = readOnly, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp))
            OutlinedTextField(value = course, onValueChange = onCourseChange, label = { Text("Section") }, readOnly = readOnly, modifier = Modifier.weight(1.5f), shape = RoundedCornerShape(12.dp))
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(value = email, onValueChange = onEmailChange, label = { Text("Email") }, readOnly = readOnly, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Email, null) })
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(value = phone, onValueChange = onPhoneChange, label = { Text("Phone") }, readOnly = readOnly, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Phone, null) })
    Spacer(modifier = Modifier.height(16.dp))
    
    var passwordVisible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = password, 
        onValueChange = onPasswordChange, 
        label = { Text("Password") }, 
        readOnly = readOnly,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            if (!readOnly) {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null)
                }
            }
        },
        modifier = Modifier.fillMaxWidth(), 
        shape = RoundedCornerShape(12.dp), 
        leadingIcon = { Icon(Icons.Default.Lock, null) }
    )
}

@Composable
fun ImageSourceDialog(onDismiss: () -> Unit, onGallery: () -> Unit, onCamera: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Profile Picture") },
        text = { Text("Choose a source for your new profile picture.") },
        confirmButton = {
            TextButton(onClick = onGallery) { Text("Gallery") }
        },
        dismissButton = {
            TextButton(onClick = onCamera) { Text("Camera") }
        }
    )
}
