package com.example.myfirstapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.myfirstapp.R
import com.example.myfirstapp.data.PassRecord
import com.example.myfirstapp.ui.state.PassHistoryUiState
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * SOLID - Single Responsibility Principle (SRP):
 * This screen is composed of small, focused components. 
 * Business logic and filtering state are delegated to PassViewModel.
 */
@Composable
fun HistoryScreen(
    navController: NavHostController,
    viewModel: PassViewModel = hiltViewModel(),
) {
    val historyState by viewModel.passHistory.collectAsState()
    val filteredHistory by viewModel.filteredHistory.collectAsState()
    val searchQuery by viewModel.historySearchQuery.collectAsState()
    val selectedFilter by viewModel.historyFilter.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        BackgroundOverlay()

        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            HistoryHeader(onBack = { navController.popBackStack() })

            SearchAndFilterCard(
                searchQuery = searchQuery,
                onSearchChange = { viewModel.updateHistorySearch(it) },
                selectedFilter = selectedFilter,
                onFilterChange = { viewModel.updateHistoryFilter(it) }
            )

            HistoryContent(
                state = historyState,
                records = filteredHistory,
                onDelete = { viewModel.deletePass(it) }
            )
        }
    }
}

@Composable
private fun BackgroundOverlay() {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().background(Color.Black),
            contentScale = ContentScale.Fit
        )
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.3f),
                        Color(0xFF1E88E5).copy(alpha = 0.5f)
                    )
                )
            )
        )
    }
}

@Composable
private fun HistoryHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Text(
            "Archive & History",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchAndFilterCard(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedFilter: String,
    onFilterChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val filters = listOf("All", "Returned Late", "Returned On Time")

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text("Search Name or ID") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF1E88E5)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedFilter,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Filter Status") },
                    leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null, tint = Color(0xFF1E88E5)) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    filters.forEach { filter ->
                        DropdownMenuItem(
                            text = { Text(filter) },
                            onClick = {
                                onFilterChange(filter)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryContent(
    state: PassHistoryUiState,
    records: List<PassRecord>,
    onDelete: (PassRecord) -> Unit
) {
    when (state) {
        is PassHistoryUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        }
        is PassHistoryUiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Error: ${state.message}", color = Color.White)
            }
        }
        else -> {
            if (records.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No matching records found.", color = Color.White.copy(alpha = 0.7f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(records) { record ->
                        HistoryRecordCard(record, onDelete)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRecordCard(record: PassRecord, onDelete: (PassRecord) -> Unit) {
    val timeFormatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val dateFormatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(record.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text("Student ID: ${record.id}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.LightGray.copy(alpha = 0.3f))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TimeColumn("STARTED", timeFormatter.format(Date(record.startTime)))
                    TimeColumn("RETURNED", record.returnTime?.let { timeFormatter.format(Date(it)) } ?: "N/A")
                    StatusColumn(record.status)
                }
                
                Text(
                    dateFormatter.format(Date(record.startTime)),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.LightGray,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            IconButton(onClick = { onDelete(record) }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
private fun TimeColumn(label: String, time: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(time, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun StatusColumn(status: String) {
    val color = if (status == "Returned On Time") Color(0xFF43A047) else Color.Red
    Column(horizontalAlignment = Alignment.End) {
        Text("STATUS", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(status, color = color, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
