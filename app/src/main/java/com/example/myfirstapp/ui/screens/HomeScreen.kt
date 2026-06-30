package com.example.myfirstapp.ui.screens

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.myfirstapp.ui.viewmodel.AuthViewModel
import com.example.myfirstapp.ui.viewmodel.PassViewModel

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Refactored HomeScreen to be purely a UI component.
 * Notifications and state logic are handled by the ViewModels.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: PassViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val activePasses by viewModel.activePasses.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    
    val teacherBlue = Color(0xFF0D47A1)
    var showNotifications by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadActivePasses()
    }

    Scaffold(
        topBar = {
            DashboardTopBar(
                title = "Teacher Dashboard",
                notificationCount = notifications.size,
                onNotificationClick = { showNotifications = true },
                backgroundColor = teacherBlue
            )
        },
        bottomBar = {
            DashboardBottomBar(
                onScanClick = { navController.navigate("scanner") },
                accentColor = teacherBlue
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8F9FA))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            WelcomeSection(
                name = currentUser?.name ?: "Teacher",
                accentColor = teacherBlue
            )

            if (showNotifications) {
                NotificationDialog(
                    notifications = notifications,
                    onDismiss = { showNotifications = false }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            StatsRow()

            Spacer(modifier = Modifier.height(24.dp))

            ScanButton(
                onClick = { navController.navigate("scanner") },
                accentColor = teacherBlue
            )

            Spacer(modifier = Modifier.height(24.dp))

            ActivePassesSection(
                activePasses = activePasses,
                accentColor = teacherBlue,
                onViewAll = { /* Navigation to full list */ }
            )

            Spacer(modifier = Modifier.height(24.dp))

            AttendanceSummaryCard()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardTopBar(
    title: String,
    notificationCount: Int,
    onNotificationClick: () -> Unit,
    backgroundColor: Color
) {
    TopAppBar(
        title = { Text(title, color = Color.White, fontSize = 18.sp) },
        navigationIcon = {
            IconButton(onClick = { }) {
                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
            }
        },
        actions = {
            BadgedBox(
                badge = {
                    if (notificationCount > 0) {
                        Badge { Text(notificationCount.toString()) }
                    }
                },
                modifier = Modifier.padding(end = 16.dp)
            ) {
                IconButton(onClick = onNotificationClick) {
                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = backgroundColor)
    )
}

@Composable
private fun DashboardBottomBar(
    onScanClick: () -> Unit,
    accentColor: Color
) {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
            label = { Text("Dashboard") },
            selected = true,
            onClick = { }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.People, contentDescription = null) },
            label = { Text("Students") },
            selected = false,
            onClick = { }
        )
        
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            FloatingActionButton(
                onClick = onScanClick,
                containerColor = accentColor,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(56.dp).offset(y = (-20).dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan")
            }
        }

        NavigationBarItem(
            icon = { Icon(Icons.Default.EventAvailable, contentDescription = null) },
            label = { Text("Attendance") },
            selected = false,
            onClick = { }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
            label = { Text("Reports") },
            selected = false,
            onClick = { }
        )
    }
}

@Composable
private fun WelcomeSection(name: String, accentColor: Color) {
    Column {
        Text(
            name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
        Text(
            "Authorized Faculty Access",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
private fun NotificationDialog(notifications: List<String>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Alerts & Notifications") },
        text = {
            Column {
                if (notifications.isEmpty()) {
                    Text("No new alerts.")
                } else {
                    notifications.forEach { msg ->
                        Text("• $msg", modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun StatsRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(Modifier.weight(1f), "32", "Total Students", Icons.Default.Group, Color(0xFF2196F3))
        StatCard(Modifier.weight(1f), "28", "Present Today", Icons.Default.CheckCircle, Color(0xFF4CAF50))
        StatCard(Modifier.weight(1f), "2", "Late", Icons.Default.Schedule, Color(0xFFFF9800))
        StatCard(Modifier.weight(1f), "2", "Absent", Icons.Default.Cancel, Color(0xFFF44336))
    }
}

@Composable
private fun ScanButton(onClick: () -> Unit, accentColor: Color) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accentColor)
    ) {
        Icon(Icons.Default.QrCodeScanner, contentDescription = null)
        Spacer(modifier = Modifier.width(12.dp))
        Text("Scan Student QR Code", fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun ActivePassesSection(
    activePasses: List<com.example.myfirstapp.data.network.models.ActivePass>,
    accentColor: Color,
    onViewAll: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Active Passes", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = onViewAll) {
            Text("View All", color = accentColor, fontWeight = FontWeight.Bold)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            if (activePasses.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("No active passes", color = Color.Gray)
                }
            } else {
                activePasses.take(5).forEachIndexed { index, pass ->
                    PassListItem(
                        name = pass.studentId, // In real app, name should be resolved
                        id = pass.studentId,
                        time = "Ongoing", // Real app should calculate elapsed
                        isInside = !pass.campusExited
                    )
                    if (index < activePasses.size - 1 && index < 4) {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 8.dp), color = Color.LightGray.copy(alpha = 0.3f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceSummaryCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Daily Attendance Progress", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { 0.875f },
                modifier = Modifier.fillMaxWidth().height(12.dp).clip(CircleShape),
                color = Color(0xFF4CAF50),
                trackColor = Color(0xFFF5F5F5)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("28 / 32 Students Present", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, value: String, label: String, icon: ImageVector, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, fontSize = 8.sp, color = Color.Gray, lineHeight = 10.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun PassListItem(name: String, id: String, time: String, isInside: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color.LightGray.copy(alpha = 0.2f)) {
            Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.padding(8.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("ID: $id", fontSize = 11.sp, color = Color.Gray)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(time, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(6.dp).background(if (isInside) Color(0xFF4CAF50) else Color.Red, CircleShape))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    if (isInside) "Inside" else "Outside",
                    fontSize = 10.sp,
                    color = if (isInside) Color(0xFF4CAF50) else Color.Red
                )
            }
        }
    }
}
