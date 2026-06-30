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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myfirstapp.R
import com.example.myfirstapp.data.Student
import com.example.myfirstapp.ui.components.VirtualIdCard
import com.example.myfirstapp.ui.viewmodel.PassViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHomeScreen(
    studentId: String,
    viewModel: PassViewModel = hiltViewModel()
) {
    val currentStudent by viewModel.currentStudent.collectAsState()
    val scrollState = rememberScrollState()

    val studentGreen = Color(0xFF1B5E20)

    LaunchedEffect(Unit) {
        viewModel.loadStudentPass(studentId)
    }

    val studentPassState by viewModel.studentPass.collectAsState()
    var showNotifications by remember { mutableStateOf(false) }
    val notifications = remember(studentPassState) {
        val list = mutableListOf<String>()
        studentPassState?.let { pass ->
            list.add("Active Pass: ${pass.reason} is now active.")
            if (pass.campusExited) {
                list.add("WARNING: You have left the school boundary!")
            }
        }
        list
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Pass Tracker", color = Color.White, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.White)
                    }
                },
                actions = {
                    BadgedBox(
                        badge = {
                            if (notifications.isNotEmpty()) {
                                Badge { Text(notifications.size.toString()) }
                            }
                        },
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        IconButton(onClick = { showNotifications = true }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = studentGreen)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Home") },
                    selected = true,
                    onClick = { },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = studentGreen, selectedTextColor = studentGreen, indicatorColor = Color(0xFFE8F5E9))
                )
                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null) },
                    label = { Text("Passes") },
                    selected = false,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
                    label = { Text("Scan") },
                    selected = false,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("History") },
                    selected = false,
                    onClick = { }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                    label = { Text("Account") },
                    selected = false,
                    onClick = { }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Header Profile Card
            currentStudent?.let { student ->
                HeaderProfileCard(student)
            }

            if (showNotifications) {
                AlertDialog(
                    onDismissRequest = { showNotifications = false },
                    title = { Text("Notifications") },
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
                        TextButton(onClick = { showNotifications = false }) {
                            Text("Close")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // MY VIRTUAL ID
            Text(
                "MY VIRTUAL ID",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            currentStudent?.let { student ->
                VirtualIdCard(student)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Quick Actions
            Text(
                "Quick Actions",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                QuickActionItem(Icons.Default.Description, "Request Pass", Color(0xFF2196F3))
                QuickActionItem(Icons.Default.History, "Pass History", Color(0xFF9C27B0))
                QuickActionItem(Icons.Default.Notifications, "Alerts", Color(0xFFFF9800))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Current Status
            Text(
                "Current Status",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            StatusCard()
        }
    }
}

@Composable
fun HeaderProfileCard(student: Student) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Image
            Surface(
                modifier = Modifier.size(70.dp),
                shape = CircleShape,
                color = Color.LightGray.copy(alpha = 0.3f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.background), // Placeholder
                    contentDescription = null,
                    modifier = Modifier.clip(CircleShape).background(Color.Black),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B5E20)
                )
                Text(
                    text = "Student ID: ${student.studentId}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFF4CAF50), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Active",
                            color = Color(0xFF4CAF50),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionItem(icon: ImageVector, label: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp)
    ) {
        Surface(
            modifier = Modifier.size(50.dp),
            shape = CircleShape,
            color = color.copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium,
            lineHeight = 12.sp
        )
    }
}

@Composable
fun StatusCard(viewModel: PassViewModel = hiltViewModel()) {
    val studentPassState by viewModel.studentPass.collectAsState()
    val studentGreen = Color(0xFF1B5E20)
    val isInside = studentPassState?.campusExited != true
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = if (isInside) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isInside) Icons.Default.LocationOn else Icons.Default.LocationOff, 
                            contentDescription = null, 
                            tint = if (isInside) studentGreen else Color.Red
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isInside) "Inside School Perimeter" else "Outside School Perimeter",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isInside) studentGreen else Color.Red
                    )
                    studentPassState?.let {
                        Text(
                            "Issued by: ${it.teacherName.ifBlank { it.teacherId }} (${it.reason})",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val remainingMins = studentPassState?.let { 
                    val elapsed = (System.currentTimeMillis() - it.startTime) / 60000
                    (it.allowedSeconds / 60 - elapsed).coerceAtLeast(0).toInt()
                } ?: 0
                
                LocationInfoItem("Remaining", "${remainingMins}m", Icons.Default.Timer)
                LocationInfoItem("Duration", "${(studentPassState?.allowedSeconds ?: 0) / 60}m", Icons.Default.Schedule)
                LocationInfoItem("Status", if (studentPassState != null) "Active" else "None", Icons.Default.SignalCellularAlt)
            }
        }
    }
}

@Composable
fun LocationInfoItem(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, fontSize = 10.sp, color = Color.Gray)
        }
        Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.DarkGray)
    }
}
