package com.example.myfirstapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapp.data.PassRecord
import com.example.myfirstapp.data.network.models.StudentPass
import com.example.myfirstapp.ui.components.IconText
import com.example.myfirstapp.ui.components.LabelValue
import com.example.myfirstapp.ui.models.PassInfo
import com.example.myfirstapp.ui.models.PassStatusType
import com.example.myfirstapp.ui.models.RecentPass
import com.example.myfirstapp.ui.state.PassHistoryUiState
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * SOLID - Single Responsibility Principle (SRP): 
 * Data transformation logic is separated from UI rendering.
 */
object PassUiMapper {
    private val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

    fun mapToActivePassInfo(pass: StudentPass): PassInfo {
        val startTime = Date(pass.startTime)
        val expiryTime = Date(pass.startTime + (pass.allowedSeconds * 1000))
        
        return PassInfo(
            passId = pass.passId,
            title = if (pass.reason.startsWith("EXCUSED:")) "Excused Leave" else "Current Pass",
            purpose = pass.reason,
            issuedBy = "Teacher: ${pass.teacherName.ifBlank { pass.teacherId }}",
            date = dateFormat.format(startTime),
            time = timeFormat.format(startTime),
            validUntil = timeFormat.format(expiryTime),
            status = PassStatusType.from(pass.campusExited)
        )
    }

    fun mapToRecentPass(record: PassRecord): RecentPass {
        return RecentPass(
            title = record.reason,
            issuedBy = record.teacherName.ifBlank { "Teacher " + record.teacherId },
            date = dateFormat.format(Date(record.startTime)),
            time = timeFormat.format(Date(record.startTime))
        )
    }
}

@Composable
fun StudentPassesTab(
    studentId: String,
    viewModel: PassViewModel
) {
    val brandGreen = Color(0xFF1B5E20)
    val studentPass by viewModel.studentPass.collectAsState()
    val historyState by viewModel.passHistory.collectAsState()
    val currentStudent by viewModel.currentStudent.collectAsState()

    LaunchedEffect(studentId) {
        viewModel.loadStudentPass(studentId)
    }

    val activePass = remember(studentPass) { 
        studentPass?.let { PassUiMapper.mapToActivePassInfo(it) } 
    }

    val studentHistory = remember(historyState, studentId) {
        if (historyState is PassHistoryUiState.Success) {
            (historyState as PassHistoryUiState.Success).passes
                .filter { it.id == studentId }
                .map { PassUiMapper.mapToRecentPass(it) }
        } else emptyList()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .padding(16.dp)
    ) {
        item {
            StudentProfileHeader(currentStudent?.name, studentId, brandGreen)
            
            SectionHeader("Active Pass")
            
            if (activePass != null) {
                ActivePassCard(
                    pass = activePass, 
                    themeColor = brandGreen
                )
            } else {
                EmptyStateCard("No active pass currently.")
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader("Recent Passes")
        }

        handleHistoryStates(historyState, studentHistory, brandGreen)
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color.DarkGray,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun StudentProfileHeader(name: String?, id: String, brandColor: Color) {
    name?.let {
        Text(text = it, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = brandColor)
        Text(text = "ID: $id", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun EmptyStateCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.5f))
    ) {
        Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
            Text(message, color = Color.Gray)
        }
    }
}

private fun LazyListScope.handleHistoryStates(
    state: PassHistoryUiState,
    history: List<RecentPass>,
    brandColor: Color
) {
    when (state) {
        is PassHistoryUiState.Loading -> {
            item { 
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { 
                    CircularProgressIndicator(modifier = Modifier.size(24.dp)) 
                } 
            }
        }
        is PassHistoryUiState.Error -> {
            item { Text("Error: ${state.message}", color = Color.Red, fontSize = 13.sp) }
        }
        else -> {
            if (history.isEmpty()) {
                item { Text("No past history found.", color = Color.Gray, fontSize = 13.sp) }
            } else {
                items(history.take(5)) { pass ->
                    RecentPassItem(pass)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun ActivePassCard(pass: PassInfo, themeColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            PassHeader(pass.title, themeColor)
            Spacer(modifier = Modifier.height(16.dp))
            
            LabelValue("Purpose:", pass.purpose)
            LabelValue("Issued by:", pass.issuedBy)
            
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                IconText(Icons.Default.CalendarToday, pass.date, Modifier.weight(1f))
                IconText(Icons.Default.AccessTime, pass.time, Modifier.weight(1f))
            }
            
            StatusIndicator(pass.status)
        }
    }
}

@Composable
fun PassHeader(title: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
        Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(4.dp)) {
            Text("ACTIVE", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = Color(0xFF2E7D32), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * SOLID - Open/Closed Principle:
 * This component is open to new status types without modification. 
 * It just consumes the properties defined in PassStatusType.
 */
@Composable
fun StatusIndicator(status: PassStatusType) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp), 
        color = status.bgColor, 
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = status.icon, 
                contentDescription = null, 
                tint = status.color, 
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Status: ${status.label}", 
                color = status.color, 
                fontWeight = FontWeight.Medium, 
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun RecentPassItem(pass: RecentPass) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(pass.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
                Text("Issued by: ${pass.issuedBy}", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    IconText(Icons.Default.CalendarToday, pass.date, iconSize = 14)
                    Spacer(modifier = Modifier.width(16.dp))
                    IconText(Icons.Default.AccessTime, pass.time, iconSize = 14)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}
