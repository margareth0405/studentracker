package com.example.myfirstapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AssignmentReturn
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * SOLID - Open/Closed Principle:
 * Reusable UI components that are decoupled from business logic.
 */

@Composable
fun DashboardStatCard(
    modifier: Modifier,
    value: String,
    label: String,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun AnalyticsRow(label: String, value: String, icon: ImageVector, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, color = Color.Gray, fontSize = 14.sp)
        }
        Text(value, fontWeight = FontWeight.Bold, color = Color.DarkGray, fontSize = 14.sp)
    }
}

@Composable
fun RecentScanListItem(
    name: String, 
    course: String, 
    status: String,
    isInside: Boolean,
    startTime: Long = 0L,
    allowedSeconds: Int = 0,
    notes: String? = null,
    onReturn: () -> Unit
) {
    val remaining = remember(startTime, allowedSeconds) {
        val elapsed = (System.currentTimeMillis() - startTime) / 1000
        (allowedSeconds - elapsed).coerceAtLeast(0).toInt()
    }

    var showDetails by remember { mutableStateOf(false) }

    if (showDetails) {
        AlertDialog(
            onDismissRequest = { showDetails = false },
            title = { Text("Pass Details") },
            text = {
                Column {
                    LabelValue("Student", name)
                    LabelValue("Reason", course.removePrefix("Reason: "))
                    LabelValue("Started", java.text.SimpleDateFormat("MMM d, h:mm a", java.util.Locale.getDefault()).format(java.util.Date(startTime)))
                    LabelValue("Allowed", "${allowedSeconds / 60} minutes")
                    LabelValue("Status", if (startTime > 0 && (System.currentTimeMillis() - startTime) > (allowedSeconds * 1000)) "OVERDUE" else status)
                    if (!notes.isNullOrBlank()) {
                        LabelValue("Teacher Note", notes)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { 
                            onReturn()
                            showDetails = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text("Mark as Returned")
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showDetails = false }) { Text("Close") } }
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDetails = true }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = Color.LightGray.copy(alpha = 0.2f)
        ) {
             Icon(
                Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.padding(8.dp),
                tint = Color.Gray
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(course, fontSize = 12.sp, color = Color.Gray)
            if (startTime > 0) {
                val timeStr = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(java.util.Date(startTime))
                val estReturn = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(java.util.Date(startTime + allowedSeconds * 1000L))
                val remMins = (remaining / 60)
                Text("Issued: $timeStr | Est. Return: $estReturn", fontSize = 11.sp, color = if (remaining <= 0) Color.Red else Color.LightGray)
                Text(if (remaining <= 0) "Expired" else "$remMins m left", fontSize = 11.sp, color = if (remaining <= 0) Color.Red else Color.Gray)
            }
        }
        
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
            val isLate = startTime > 0 && (System.currentTimeMillis() - startTime) > (allowedSeconds * 1000)
            val statusColor = if (status == "Returned" || (isInside && !isLate)) Color(0xFF4ADE80) else Color(0xFFF87171)
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(statusColor, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isLate && status != "Returned") "OVERDUE" else status,
                fontSize = 12.sp,
                color = statusColor,
                fontWeight = FontWeight.Medium
            )
        }

        IconButton(
            onClick = onReturn,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                Icons.AutoMirrored.Filled.AssignmentReturn,
                contentDescription = "Return",
                tint = if (isInside) Color(0xFF1B5E20) else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun IconText(icon: ImageVector, text: String, modifier: Modifier = Modifier, iconSize: Int = 18) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(iconSize.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, fontSize = 13.sp, color = Color.DarkGray)
    }
}

@Composable
fun LabelValue(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
