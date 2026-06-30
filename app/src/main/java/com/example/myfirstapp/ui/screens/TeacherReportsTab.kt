package com.example.myfirstapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myfirstapp.ui.components.AnalyticsRow
import com.example.myfirstapp.ui.state.PassHistoryUiState
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Separated tab contents into focused components.
 */
@Composable
fun TeacherReportsTab(
    navController: NavHostController,
    viewModel: PassViewModel
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Summary", "History", "Statistics")
    val teacherGreen = Color(0xFF1B5E20)
    val historyState by viewModel.passHistory.collectAsState()
    val activePasses by viewModel.activePasses.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        ReportsTabRow(selectedTab, tabs, teacherGreen) { selectedTab = it }

        when (selectedTab) {
            0 -> SummaryContent(activePasses, historyState, viewModel)
            1 -> HistoryContent(historyState, viewModel)
            2 -> StatisticsContent(historyState)
        }
    }
}

@Composable
private fun ReportsTabRow(selectedTab: Int, tabs: List<String>, color: Color, onTabSelected: (Int) -> Unit) {
    TabRow(
        selectedTabIndex = selectedTab,
        containerColor = Color.White,
        contentColor = color,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(tabPositions[selectedTab]), color = color)
        }
    ) {
        tabs.forEachIndexed { index, title ->
            Tab(selected = selectedTab == index, onClick = { onTabSelected(index) }, text = { Text(title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) })
        }
    }
}

@Composable
private fun SummaryContent(
    activePasses: List<com.example.myfirstapp.data.network.models.ActivePass>, 
    historyState: PassHistoryUiState,
    viewModel: PassViewModel
) {
    val allHistory = if (historyState is PassHistoryUiState.Success) historyState.passes else emptyList()
    val analytics = com.example.myfirstapp.ui.models.TeacherAnalytics.from(allHistory)

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Activity Statistics", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(16.dp))
            SummaryStatsGrid(analytics)
            Spacer(modifier = Modifier.height(24.dp))
            Text("Recent History", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        items(allHistory.take(10)) { record ->
            PassHistoryReportItem(
                record = record,
                onUpdate = { updatedRecord ->
                    viewModel.updatePass(updatedRecord)
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SummaryStatsGrid(analytics: com.example.myfirstapp.ui.models.TeacherAnalytics) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ReportStatBox(Modifier.weight(1f), analytics.onTimeCount.toString(), "On Time", Color(0xFF2E7D32))
            ReportStatBox(Modifier.weight(1f), analytics.lateCount.toString(), "Late", Color(0xFFF57C00))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ReportStatBox(Modifier.weight(1f), analytics.absentCount.toString(), "Absent", Color.Red)
            ReportStatBox(Modifier.weight(1f), analytics.totalPasses.toString(), "Total History", Color.Gray)
        }
    }
}

@Composable
fun ReportStatBox(modifier: Modifier, value: String, label: String, color: Color) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp), shape = RoundedCornerShape(8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 11.sp, color = Color.Gray, lineHeight = 13.sp)
        }
    }
}

@Composable
fun PassHistoryReportItem(
    record: com.example.myfirstapp.data.PassRecord,
    onUpdate: (com.example.myfirstapp.data.PassRecord) -> Unit
) {
    val isEditable = record.status.contains("Returned", ignoreCase = true) || record.status == "Absent" || record.status == "OVERDUE"
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    var showEditMenu by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf(record.notes ?: "") }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(1.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(36.dp), shape = CircleShape, color = Color.LightGray.copy(alpha = 0.2f)) {
                    Icon(Icons.Default.Person, null, tint = Color.Gray, modifier = Modifier.padding(8.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(record.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(record.reason, fontSize = 12.sp, color = Color.Gray)
                }
                Box {
                    StatusBadge(record.status, isEditable, onClick = { showEditMenu = true })
                    DropdownMenu(expanded = showEditMenu, onDismissRequest = { showEditMenu = false }) {
                        listOf("Returned On Time", "Returned Late", "Absent", "OVERDUE").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    onUpdate(record.copy(status = option))
                                    showEditMenu = false
                                }
                            )
                        }
                    }
                }
            }
            
            if (!record.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(color = Color(0xFFFFF9C4), shape = RoundedCornerShape(4.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Note: ${record.notes}", fontSize = 11.sp, color = Color.DarkGray, modifier = Modifier.padding(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row {
                    IconTextSmall(Icons.Default.CalendarToday, dateFormat.format(Date(record.startTime)))
                    Spacer(modifier = Modifier.width(16.dp))
                    IconTextSmall(Icons.Default.AccessTime, timeFormat.format(Date(record.startTime)))
                }
                
                TextButton(onClick = { showNoteDialog = true }, contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Default.NoteAdd, null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (record.notes.isNullOrBlank()) "Add Note" else "Edit Note", fontSize = 12.sp)
                }
            }
        }
    }

    if (showNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Add/Edit Pass Note") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text("Enter reason for delay or additional info...") },
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdate(record.copy(notes = noteText))
                    showNoteDialog = false
                }) { Text("Save Note") }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StatusBadge(status: String, isEditable: Boolean, onClick: () -> Unit = {}) {
    val isReturned = status.contains("Returned", ignoreCase = true) || status == "Absent"
    Surface(
        color = if (isReturned) Color(0xFFE8F5E9) else Color(0xFFFFEBEE), 
        shape = RoundedCornerShape(4.dp),
        onClick = onClick,
        enabled = isEditable
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) {
            Text(status.uppercase(), color = if (isReturned) Color(0xFF2E7D32) else Color.Red, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            if (isEditable) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.Edit, null, tint = if (isReturned) Color(0xFF2E7D32) else Color.Red, modifier = Modifier.size(10.dp))
            }
        }
    }
}

@Composable
fun IconTextSmall(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, fontSize = 11.sp, color = Color.Gray)
    }
}

@Composable
fun HistoryContent(historyState: PassHistoryUiState, viewModel: PassViewModel) {
    val allHistory = if (historyState is PassHistoryUiState.Success) historyState.passes else emptyList()
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        items(allHistory) { record ->
            PassHistoryReportItem(
                record = record,
                onUpdate = { updatedRecord ->
                    viewModel.updatePass(updatedRecord)
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun StatisticsContent(historyState: PassHistoryUiState) {
    val allHistory = if (historyState is PassHistoryUiState.Success) historyState.passes else emptyList()
    val analytics = com.example.myfirstapp.ui.models.TeacherAnalytics.from(allHistory)

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        item {
            Text("Detailed Statistics", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(24.dp))
            
            SummaryStatsGrid(analytics)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text("Performance Metrics", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            
            AnalyticsRow("Average Time Outside", analytics.averageMinutesOutside, Icons.Default.AccessTime, Color(0xFF1E88E5))
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.3f))
            AnalyticsRow("Boundary Violations", analytics.boundaryViolations.toString(), Icons.Default.GpsFixed, Color.Red)
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.3f))
            AnalyticsRow("Excused Leaves", analytics.excusedLeaves.toString(), Icons.Default.Verified, Color(0xFF2E7D32))
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.3f))
            AnalyticsRow("Most Frequent Reason", analytics.mostCommonReason, Icons.Default.TrendingUp, Color(0xFFF57C00))
        }
    }
}
