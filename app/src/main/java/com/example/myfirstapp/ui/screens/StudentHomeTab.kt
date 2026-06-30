package com.example.myfirstapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.myfirstapp.R
import com.example.myfirstapp.data.User
import com.example.myfirstapp.ui.viewmodel.AuthViewModel
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import com.example.myfirstapp.utils.LocationHelper
import com.example.myfirstapp.utils.QrGenerator
import com.google.gson.Gson

/**
 * SOLID - Single Responsibility Principle (SRP):
 * StudentHomeTab is responsible for composing the home layout for students.
 */
@Composable
fun StudentHomeTab(
    studentId: String,
    passViewModel: PassViewModel,
    authViewModel: AuthViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val studentPass by passViewModel.studentPass.collectAsState()
    val distance by passViewModel.distanceFromSchool.collectAsState()
    val location by passViewModel.currentLocation.collectAsState()
    val studentGreen = Color(0xFF1B5E20)
    val context = LocalContext.current

    LaunchedEffect(studentId) {
        passViewModel.loadStudentPass(studentId)
        LocationHelper.startGeofence(context, studentId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StudentBriefProfile(currentUser, studentId)

        studentPass?.let { pass ->
            Spacer(modifier = Modifier.height(16.dp))
            ActivePassSummaryCard(pass, studentGreen)
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle("Virtual ID Card", studentGreen)
        Spacer(modifier = Modifier.height(12.dp))
        VerticalVirtualIdCard(currentUser, studentGreen)

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle("Real-time Status", Color.DarkGray)
        Spacer(modifier = Modifier.height(12.dp))

        val isInside = distance <= LocationHelper.GEOFENCE_RADIUS_METERS
        
        StatusIndicatorCard(
            isInside = isInside, 
            distance = distance.toInt(),
            latitude = location?.latitude,
            longitude = location?.longitude
        )
    }
}

@Composable
private fun ActivePassSummaryCard(pass: com.example.myfirstapp.data.network.models.StudentPass, themeColor: Color) {
    val isExcused = pass.reason.startsWith("EXCUSED:") || pass.status.contains("Excused", ignoreCase = true)
    
    if (isExcused) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = themeColor.copy(alpha = 0.2f)) {
                    Icon(Icons.Default.Verified, null, tint = themeColor, modifier = Modifier.padding(10.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("OFFICIALLY EXCUSED", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = themeColor)
                    Text("You are excused for the whole day.", style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                    Text("Reason: ${pass.reason.removePrefix("EXCUSED: ")}", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
        return
    }

    val remainingMins = remember(pass) {
        val elapsed = (System.currentTimeMillis() - pass.startTime) / 60000
        (pass.allowedSeconds / 60 - elapsed).coerceAtLeast(0).toInt()
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (remainingMins > 0) Color.White else Color(0xFFFFEBEE)
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (remainingMins > 0) Icons.Default.Timer else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (remainingMins > 0) themeColor else Color.Red
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (remainingMins > 0) "Ongoing Pass" else "PASS OVERDUE",
                    fontWeight = FontWeight.Bold,
                    color = if (remainingMins > 0) themeColor else Color.Red
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            Text("Reason: ${pass.reason}", fontSize = 14.sp)
            Text("Issued by: ${pass.teacherName.ifBlank { "Teacher " + pass.teacherId }}", fontSize = 13.sp, color = Color.Gray)
            
            val estReturn = remember(pass) {
                java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(java.util.Date(pass.startTime + pass.allowedSeconds * 1000L))
            }
            Text("Estimated Return: $estReturn", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = if (remainingMins > 0) Color.DarkGray else Color.Red)

            Spacer(modifier = Modifier.height(8.dp))
            
            val progress = remember(pass) {
                val total = pass.allowedSeconds.toFloat()
                val elapsed = (System.currentTimeMillis() - pass.startTime) / 1000f
                (1f - (elapsed / total)).coerceIn(0f, 1f)
            }
            
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = if (remainingMins > 0) themeColor else Color.Red,
                trackColor = Color.LightGray.copy(alpha = 0.3f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$remainingMins minutes remaining",
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
                color = if (remainingMins > 0) Color.Gray else Color.Red
            )
        }
    }
}

@Composable
private fun StatusIndicatorCard(isInside: Boolean, distance: Int, latitude: Double?, longitude: Double?) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF1A1A1A),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(if (isInside) Color(0xFF4ADE80) else Color(0xFFF87171), CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isInside) "Inside School Campus" else "Outside School Perimeter",
                    color = if (isInside) Color(0xFF4ADE80) else Color(0xFFF87171),
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Distance: ${distance}m from school center",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp
            )
            
            if (latitude != null && longitude != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Current: ${String.format("%.4f", latitude)}, ${String.format("%.4f", longitude)}",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, color: Color) {
    Text(
        text = title,
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = color
    )
}

@Composable
private fun StudentBriefProfile(user: User?, fallbackId: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(80.dp),
            shape = CircleShape,
            color = Color.LightGray.copy(alpha = 0.2f)
        ) {
            if (!user?.photoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = user?.photoUrl,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.clip(CircleShape).fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.padding(16.dp),
                    tint = Color.Gray
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = user?.name ?: "Student",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.DarkGray
            )
            Text(
                text = "${user?.courseOrSection ?: "N/A"} - ${user?.gradeOrYear ?: "N/A"}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Gray
            )
            Text(
                text = "Student ID: ${user?.studentId ?: fallbackId}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun VerticalVirtualIdCard(user: User?, themeColor: Color) {
    val qrData = remember(user) {
        val data = mapOf(
            "student_id" to (user?.studentId ?: ""),
            "name" to (user?.name ?: "Unknown"),
            "course" to (user?.courseOrSection ?: "N/A"),
            "status" to "ACTIVE"
        )
        Gson().toJson(data)
    }

    val qrBitmap = remember(qrData) {
        QrGenerator.generateQrCode(qrData, 500)
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().background(themeColor).padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(24.dp), shape = CircleShape, color = Color.White) {
                         Image(
                            painter = painterResource(id = R.drawable.background),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("STUDENT PASS TRACKER", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Surface(modifier = Modifier.size(100.dp), shape = CircleShape, color = Color(0xFFF0F0F0)) {
                if (!user?.photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = user?.photoUrl,
                        contentDescription = "Profile Picture",
                        modifier = Modifier.clip(CircleShape).fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.padding(20.dp), tint = Color.LightGray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = user?.name ?: "Student Name", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(text = "${user?.courseOrSection ?: "N/A"} - ${user?.gradeOrYear ?: "N/A"}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            Text(text = user?.studentId ?: "", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

            Spacer(modifier = Modifier.height(20.dp))

            Box(modifier = Modifier.size(160.dp).background(Color(0xFFF8F9FA), RoundedCornerShape(8.dp)).padding(8.dp), contentAlignment = Alignment.Center) {
                qrBitmap?.let {
                    Image(bitmap = it.asImageBitmap(), contentDescription = "QR Code", modifier = Modifier.fillMaxSize())
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { /* Download Logic */ },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save QR Code", fontWeight = FontWeight.Bold)
            }
        }
    }
}
