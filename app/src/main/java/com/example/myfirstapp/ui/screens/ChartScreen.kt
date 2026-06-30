package com.example.myfirstapp.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.example.myfirstapp.ui.components.GradientButton
import androidx.navigation.NavHostController
import com.example.myfirstapp.R
import com.example.myfirstapp.data.PassAnalytics
import com.example.myfirstapp.ui.components.PieChartView
import com.example.myfirstapp.ui.state.PassHistoryUiState
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Refactored to handle visualization UI.
 */
@Composable
fun ChartScreen(
    navController: NavHostController,
    viewModel: PassViewModel = hiltViewModel()
) {
    val historyState by viewModel.passHistory.collectAsState()
    val analytics = remember(historyState) {
        val passes = (historyState as? PassHistoryUiState.Success)?.passes ?: emptyList()
        PassAnalytics.from(passes)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ChartBackground()
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            ChartHeader(onBack = { navController.popBackStack() })
            Spacer(modifier = Modifier.height(16.dp))
            
            Box(modifier = Modifier.weight(1f)) {
                ChartContent(historyState, analytics)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            GradientButton("BACK TO DASHBOARD") { navController.navigate("home") }
        }
    }
}

@Composable
private fun ChartBackground() {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(painter = painterResource(id = R.drawable.background), contentDescription = null, modifier = Modifier.fillMaxSize().background(Color.Black), contentScale = ContentScale.Fit)
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(Color.Black.copy(alpha = 0.3f), Color(0xFF1E88E5).copy(alpha = 0.5f)))))
    }
}

@Composable
private fun ChartHeader(onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White) }
        Text("Performance Analytics", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = Color.White))
    }
}

@Composable
private fun ChartContent(state: PassHistoryUiState, analytics: PassAnalytics) {
    when (state) {
        is PassHistoryUiState.Loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color.White) }
        is PassHistoryUiState.Error -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Error: ${state.message}", color = Color.White) }
        else -> {
            Card(modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)), elevation = CardDefaults.cardElevation(12.dp)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("Return Status Distribution", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1E88E5)))
                    Text("Visual summary of student punctuality", style = MaterialTheme.typography.bodySmall, color = Color.Gray, modifier = Modifier.padding(bottom = 24.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        PieChartView(onTime = analytics.onTime, late = analytics.late, modifier = Modifier.fillMaxSize().padding(12.dp))
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        ChartStatusIndicator("On Time", analytics.onTime, Color(0xFF43A047))
                        ChartStatusIndicator("Late", analytics.late, Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartStatusIndicator(label: String, count: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(12.dp).background(color, shape = RoundedCornerShape(2.dp)))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Text("$count Passes", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    }
}
