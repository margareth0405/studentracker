package com.example.myfirstapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.myfirstapp.data.network.models.ActivatePassRequest
import com.example.myfirstapp.ui.viewmodel.AuthViewModel
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Refactored to separate the camera preview, scan logic, and action UI.
 * This ensures the camera is fully operational and the "Enable" logic works correctly.
 */
@Composable
fun TeacherScanTab(
    navController: NavHostController,
    viewModel: PassViewModel,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val currentUser by authViewModel.currentUser.collectAsState()
    
    var isProcessing by remember { mutableStateOf(false) }
    var currentScannedStudentId by remember { mutableStateOf("") }
    var currentScannedStudentName by remember { mutableStateOf("") }
    var showExcuseDialog by remember { mutableStateOf(false) }
    var excuseReason by remember { mutableStateOf("") }
    var selectedDurationMinutes by remember { mutableIntStateOf(60) }

    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    // Automatically request permission if not granted
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    if (showExcuseDialog) {
        ExcuseStudentDialog(
            name = currentScannedStudentName,
            reason = excuseReason,
            onReasonChange = { excuseReason = it },
            onConfirm = {
                if (excuseReason.isNotBlank()) {
                    currentUser?.let {
                        viewModel.activatePass(
                            ActivatePassRequest(
                                studentId = currentScannedStudentId,
                                teacherId = it.teacherId,
                                teacherName = it.name,
                                reason = "EXCUSED: $excuseReason",
                                allowedSeconds = 0, // No timer for excused all day
                                studentName = currentScannedStudentName
                            )
                        )
                        Toast.makeText(context, "Excused pass issued for $currentScannedStudentName", Toast.LENGTH_SHORT).show()
                        showExcuseDialog = false
                        navController.navigate("home")
                    }
                } else {
                    Toast.makeText(context, "Please enter a reason", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { showExcuseDialog = false }
        )
    }

    if (hasCameraPermission) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            // Camera Preview Layer
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                        val imageAnalysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()

                        imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                            if (!isProcessing) {
                                processImage(imageProxy) { result ->
                                    try {
                                        val data = Gson().fromJson(result, JsonObject::class.java)
                                        currentScannedStudentId = data.get("student_id").asString
                                        currentScannedStudentName = data.get("name").asString
                                        isProcessing = true
                                        // Sound/Vibration could be added here
                                    } catch (e: Exception) {
                                        imageProxy.close()
                                    }
                                }
                            } else {
                                imageProxy.close()
                            }
                        }

                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalysis)
                        } catch (e: Exception) {
                            Log.e("Scan", "Camera binding failed", e)
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
            
            // UI Overlay Layer
            ScanOverlay(
                scannedId = currentScannedStudentId,
                scannedName = currentScannedStudentName,
                durationMinutes = selectedDurationMinutes,
                onDurationChange = { selectedDurationMinutes = it },
                onIssuePass = {
                    if (currentScannedStudentId.isNotBlank()) {
                        currentUser?.let {
                            viewModel.activatePass(
                                ActivatePassRequest(
                                    studentId = currentScannedStudentId,
                                    teacherId = it.teacherId,
                                    teacherName = it.name,
                                    reason = "Standard Pass",
                                    allowedSeconds = selectedDurationMinutes * 60,
                                    studentName = currentScannedStudentName
                                )
                            )
                            Toast.makeText(context, "Pass issued for $currentScannedStudentName ($selectedDurationMinutes mins)", Toast.LENGTH_SHORT).show()
                            navController.navigate("home")
                        }
                    }
                },
                onExcuse = { 
                    if (currentScannedStudentId.isNotBlank()) {
                        showExcuseDialog = true 
                    }
                },
                onReturnPass = { passId ->
                    viewModel.returnPass(passId)
                    Toast.makeText(context, "Pass returned for $currentScannedStudentName", Toast.LENGTH_SHORT).show()
                    currentScannedStudentId = ""
                    isProcessing = false
                    navController.navigate("home")
                },
                scanResult = viewModel.scanResult.collectAsState().value,
                onCancel = { 
                    currentScannedStudentId = ""
                    isProcessing = false 
                    viewModel.resetScanResult()
                }
            )
        }
    } else {
        PermissionRequestView { launcher.launch(Manifest.permission.CAMERA) }
    }
}

@Composable
private fun ScanOverlay(
    scannedId: String, 
    scannedName: String, 
    durationMinutes: Int,
    onDurationChange: (Int) -> Unit,
    onIssuePass: () -> Unit, 
    onExcuse: () -> Unit, 
    onReturnPass: (Long) -> Unit,
    scanResult: com.example.myfirstapp.domain.usecase.ProcessQrScanUseCase.Result?,
    onCancel: () -> Unit
) {
    if (scannedId.isEmpty()) {
        // ... (Scanning Frame) ...
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(240.dp)) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.5f), 
                    style = Stroke(width = 2.dp.toPx()), 
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f)
                )
            }
            HorizontalDivider(color = Color.Green, modifier = Modifier.width(200.dp).height(2.dp))
            Text(
                "Align QR Code to scan", 
                color = Color.White, 
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 100.dp),
                fontSize = 14.sp
            )
        }
    } else {
        // Action Dialog Overlay
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)), 
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.padding(24.dp).fillMaxWidth(), 
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Student Identified", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
                    Text(scannedName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("ID: $scannedId", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    
                    if (scanResult is com.example.myfirstapp.domain.usecase.ProcessQrScanUseCase.Result.AlreadyActive) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("STUDENT ALREADY HAS AN ACTIVE PASS", color = Color.Red, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onReturnPass(scanResult.passId) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                        ) {
                            Icon(Icons.Default.CheckCircle, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Mark as Returned (Now)")
                        }
                    } else {
                        // ... (Issue Pass UI) ...
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        var isHours by remember { mutableStateOf(false) }
                        var timeInput by remember { mutableStateOf(durationMinutes.toString()) }

                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Duration", fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Mins", fontSize = 12.sp, color = if (!isHours) Color(0xFF0D47A1) else Color.Gray)
                                Switch(checked = isHours, onCheckedChange = { 
                                    isHours = it 
                                    val currentVal = timeInput.toIntOrNull() ?: 0
                                    if (isHours) onDurationChange(currentVal * 60) else onDurationChange(currentVal)
                                }, colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF0D47A1)))
                                Text("Hrs", fontSize = 12.sp, color = if (isHours) Color(0xFF0D47A1) else Color.Gray)
                            }
                        }

                        OutlinedTextField(
                            value = timeInput,
                            onValueChange = { 
                                if (it.all { char -> char.isDigit() } && it.length < 4) {
                                    timeInput = it
                                    val num = it.toIntOrNull() ?: 0
                                    onDurationChange(if (isHours) num * 60 else num)
                                }
                            },
                            label = { Text(if (isHours) "Enter Hours" else "Enter Minutes") },
                            modifier = Modifier.fillMaxWidth(),
                            suffix = { Text(if (isHours) "hrs" else "mins") },
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Button(onClick = onIssuePass, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Timer, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            val displayTime = if (durationMinutes >= 60) "${durationMinutes / 60}h ${durationMinutes % 60}m" else "$durationMinutes mins"
                            Text("Issue $displayTime Pass")
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        OutlinedButton(onClick = onExcuse, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Verified, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Excuse (All Day)")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    TextButton(onClick = onCancel) {
                        Text("Cancel", color = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRequestView(onRequest: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(modifier = Modifier.size(80.dp), shape = CircleShape, color = Color.Red.copy(alpha = 0.1f)) {
            Icon(Icons.Default.CameraAlt, null, tint = Color.Red, modifier = Modifier.padding(20.dp))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Camera Access Required", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "We need camera access to scan student QR codes for pass verification.", 
            textAlign = TextAlign.Center,
            color = Color.Gray,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        Button(onClick = onRequest, shape = RoundedCornerShape(8.dp)) {
            Text("Enable Camera Use")
        }
    }
}

@Composable
private fun ExcuseStudentDialog(
    name: String, 
    reason: String, 
    onReasonChange: (String) -> Unit, 
    onConfirm: () -> Unit, 
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Excuse Student: $name") },
        text = { 
            OutlinedTextField(
                value = reason, 
                onValueChange = onReasonChange, 
                label = { Text("Reason (e.g. Clinic, Event)") }, 
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) 
        },
        confirmButton = { Button(onClick = onConfirm) { Text("Confirm Excuse") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun processImage(imageProxy: ImageProxy, onScanned: (String) -> Unit) {
    val mediaImage = imageProxy.image ?: return imageProxy.close()
    val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    BarcodeScanning.getClient().process(image)
        .addOnSuccessListener { codes ->
            codes.firstOrNull()?.rawValue?.let { onScanned(it) }
        }
        .addOnCompleteListener {
            imageProxy.close()
        }
}
