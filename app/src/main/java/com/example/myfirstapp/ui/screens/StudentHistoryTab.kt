package com.example.myfirstapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    import com.example.myfirstapp.ui.components.IconText
import com.example.myfirstapp.ui.state.PassHistoryUiState
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Logic for transforming raw pass records into history view models is decoupled.
 */
@Composable
fun StudentHistoryTab(
    studentId: String,
    viewModel: PassViewModel
) {
    val historyState by viewModel.passHistory.collectAsState()
    var isAscending by remember { mutableStateOf(false) }
    
    val historyRecords = remember(historyState, isAscending) {
        if (historyState is PassHistoryUiState.Success) {
            val list = (historyState as PassHistoryUiState.Success).passes
                .filter { it.id == studentId }
                .map { mapToHistoryRecord(it) }
            if (isAscending) list.sortedBy { it.timestamp } else list.sortedByDescending { it.timestamp }
        } else emptyList()
    }

    LazyColumn(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)).padding(16.dp)) {
        item { HistoryHeader(isAscending) { isAscending = !isAscending } }

        if (historyRecords.isEmpty()) {
            item { EmptyHistoryView() }
        } else {
            items(historyRecords) { record ->
                HistoryCard(record)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HistoryHeader(isAscending: Boolean, onToggleSort: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Pass History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
        IconButton(onClick = onToggleSort) {
            Icon(if (isAscending) Icons.AutoMirrored.Filled.Sort else Icons.Default.SortByAlpha, "Sort", tint = Color.Gray)
        }
    }
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
private fun EmptyHistoryView() {
    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        Text("No records in history.", color = Color.Gray)
    }
}

private fun mapToHistoryRecord(it: com.example.myfirstapp.data.PassRecord): HistoryRecord {
    val df = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    val tf = SimpleDateFormat("h:mm a", Locale.getDefault())
    val durationMins = it.allowedTime / 60
    
    return HistoryRecord(
        title = if (it.reason.startsWith("EXCUSED:")) "Excused Leave" else it.reason,
        issuedBy = it.teacherName.ifBlank { "Teacher " + it.teacherId },
        date = df.format(Date(it.startTime)),
        time = tf.format(Date(it.startTime)),
        duration = "$durationMins mins",
        statusText = it.status,
        returnTime = it.returnTime?.let { rt -> tf.format(Date(rt)) },
        isReturned = it.returnTime != null,
        isInside = !it.status.contains("Outside", ignoreCase = true),
        timestamp = it.startTime
    )
}

data class HistoryRecord(
    val title: String,
    val issuedBy: String,
    val date: String,
    val time: String,
    val duration: String,
    val statusText: String,
    val returnTime: String?,
    val isReturned: Boolean,
    val isInside: Boolean,
    val timestamp: Long
)

@Composable
fun HistoryCard(record: HistoryRecord) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            HistoryCardHeader(record)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                IconText(Icons.Default.CalendarToday, record.date, Modifier.weight(1f), iconSize = 14)
                IconText(Icons.Default.AccessTime, record.time, Modifier.weight(1f), iconSize = 14)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                IconText(Icons.Default.Timer, "Issued for: ${record.duration}", Modifier.weight(1f), iconSize = 14)
                if (record.isReturned) {
                    IconText(Icons.Default.AssignmentTurnedIn, record.statusText, Modifier.weight(1f), iconSize = 14)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            HistoryStatusIndicator(record)
        }
    }
}

@Composable
private fun HistoryCardHeader(record: HistoryRecord) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (record.title.contains("Library")) Icons.AutoMirrored.Filled.MenuBook else Icons.AutoMirrored.Filled.Assignment,
                null, tint = if (record.isReturned) Color(0xFF2E7D32) else Color.Red, modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(record.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Teacher ID: ${record.issuedBy}", fontSize = 12.sp, color = Color.Gray)
            }
        }
        Surface(color = if (record.isReturned) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), shape = RoundedCornerShape(4.dp)) {
            Text(if (record.isReturned) record.statusText.uppercase() else "ONGOING", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = if (record.isReturned) Color(0xFF2E7D32) else Color.Red, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HistoryStatusIndicator(record: HistoryRecord) {
    Surface(modifier = Modifier.fillMaxWidth(), color = if (record.isInside) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), shape = RoundedCornerShape(8.dp)) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (record.isInside) Icons.Default.LocationOn else Icons.Default.LocationOff, null, tint = if (record.isInside) Color(0xFF2E7D32) else Color.Red, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = if (record.isReturned) "Returned: ${record.returnTime} | Inside" else "Not Returned | Outside", color = if (record.isInside) Color(0xFF2E7D32) else Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}
