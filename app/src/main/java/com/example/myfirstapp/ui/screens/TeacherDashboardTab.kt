package com.example.myfirstapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.myfirstapp.R
import com.example.myfirstapp.ui.components.AnalyticsRow
import com.example.myfirstapp.ui.components.DashboardStatCard
import com.example.myfirstapp.ui.components.RecentScanListItem
import com.example.myfirstapp.ui.models.TeacherAnalytics
import com.example.myfirstapp.ui.viewmodel.AuthViewModel
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Refactored to separate analytics calculation from UI.
 * Now includes a prominent Action Section to trigger the Camera/Scan functionality.
 */
@Composable
fun TeacherDashboardTab(
    passViewModel: PassViewModel,
    authViewModel: AuthViewModel,
    onNavigateToScan: () -> Unit // Callback to trigger tab switch or navigation
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val activePasses by passViewModel.activePasses.collectAsState()
    val analytics by passViewModel.teacherAnalytics.collectAsState()
    
    val teacherBlue = Color(0xFF0D47A1)
    Color(0xFF1B5E20)

    LaunchedEffect(Unit) {
        passViewModel.loadActivePasses()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        var showClearConfirm by remember { mutableStateOf(false) }

        TeacherHeader(
            name = currentUser?.name ?: "Teacher", 
            photoUrl = currentUser?.photoUrl,
            onClearAll = { showClearConfirm = true }
        )

        if (showClearConfirm) {
            AlertDialog(
                onDismissRequest = { showClearConfirm = false },
                title = { Text("Clear All Active Passes?") },
                text = { Text("This will remove all currently active passes from the system. This action cannot be undone.") },
                confirmButton = {
                    Button(onClick = { 
                        passViewModel.clearAllActivePasses()
                        showClearConfirm = false 
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                        Text("Clear All")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- NEW: PROMINENT SCAN ACTION ---
        ScanActionCard(onScanClick = onNavigateToScan, accentColor = teacherBlue)

        Spacer(modifier = Modifier.height(24.dp))

        DashboardStatsGrid(analytics)

        Spacer(modifier = Modifier.height(24.dp))

        AnalyticsOverviewSection(analytics, teacherBlue)

        Spacer(modifier = Modifier.height(24.dp))

        OngoingPassesSection(
            activePasses = activePasses,
            onReturn = { passViewModel.returnPass(it) },
            accentColor = teacherBlue
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun OngoingPassesSection(
    activePasses: List<com.example.myfirstapp.data.network.models.ActivePass>, 
    onReturn: (Long) -> Unit,
    accentColor: Color
) {
    Text("Ongoing Passes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
    Spacer(modifier = Modifier.height(12.dp))
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp)) {
        Column(modifier = Modifier.padding(8.dp)) {
            if (activePasses.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { 
                    Text("No students currently out.", color = Color.Gray) 
                }
            } else {
                activePasses.forEach { pass ->
                    val isExcused = pass.reason.startsWith("EXCUSED:") || pass.allowedSeconds == 0
                    RecentScanListItem(
                        name = pass.studentName.ifBlank { "Student ${pass.studentId}" },
                        course = "Reason: ${pass.reason.removePrefix("EXCUSED: ")}",
                        status = when {
                            isExcused -> "EXCUSED"
                            pass.campusExited -> "OUTSIDE"
                            else -> "Inside"
                        },
                        isInside = !pass.campusExited || isExcused,
                        startTime = pass.startTime,
                        allowedSeconds = pass.allowedSeconds,
                        notes = null,
                        onReturn = { onReturn(pass.passId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TeacherHeader(name: String, photoUrl: String?, onClearAll: () -> Unit = {}) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(modifier = Modifier.size(60.dp), shape = CircleShape, color = Color.LightGray.copy(alpha = 0.2f)) {
                if (!photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = "Profile Picture",
                        modifier = Modifier.clip(CircleShape).fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(painter = painterResource(id = R.drawable.background), contentDescription = null, modifier = Modifier.clip(CircleShape).background(Color.Black), contentScale = ContentScale.Fit)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("Welcome Back,", color = Color.Gray, fontSize = 14.sp)
                Text(name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.DarkGray)
            }
        }
        IconButton(onClick = onClearAll) {
            Icon(Icons.Default.DeleteSweep, "Clear All", tint = Color.Red)
        }
    }
}

@Composable
private fun ScanActionCard(onScanClick: () -> Unit, accentColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = accentColor),
        elevation = CardDefaults.cardElevation(4.dp),
        onClick = onScanClick
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.2f)
            ) {
                Icon(Icons.Default.QrCodeScanner, null, tint = Color.White, modifier = Modifier.padding(12.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("Ready to Scan", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Tap here to start scanning student IDs", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun DashboardStatsGrid(analytics: TeacherAnalytics?) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DashboardStatCard(Modifier.weight(1f), (analytics?.totalPasses ?: 0).toString(), "Total History", Icons.Default.History, Color(0xFF0D47A1))
            DashboardStatCard(Modifier.weight(1f), (analytics?.returnedToday ?: 0).toString(), "Returned Today", Icons.Default.CheckCircle, Color(0xFF2E7D32))
        }
    }
}

@Composable
private fun AnalyticsOverviewSection(analytics: TeacherAnalytics?, accentColor: Color) {
    Text("Analytics Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
    Spacer(modifier = Modifier.height(12.dp))
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            AnalyticsRow("Total History", (analytics?.totalPasses ?: 0).toString(), Icons.Default.History, accentColor)
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.3f))
            AnalyticsRow("Excused Leaves", (analytics?.excusedLeaves ?: 0).toString(), Icons.Default.Verified, Color(0xFF2E7D32))
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.3f))
            AnalyticsRow("Common Reason", analytics?.mostCommonReason ?: "N/A", Icons.Default.TrendingUp, Color(0xFFF57C00))
        }
    }
}
