package com.example.myfirstapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myfirstapp.data.network.models.StudentPass
import kotlinx.coroutines.delay

@Composable
fun StudentPassCard(
    pass: StudentPass
) {
    val remainingSeconds = remember {
        mutableIntStateOf(pass.allowedSeconds)
    }

    LaunchedEffect(Unit) {
        while (remainingSeconds.intValue > 0) {
            delay(1000)
            remainingSeconds.intValue--
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Reason: ${pass.reason}")
            Text("Status: ${pass.status}")
            Text("Teacher: ${pass.teacherId}")

            if (pass.campusExited) {
                Text(
                    text = "OUTSIDE CAMPUS",
                    color = MaterialTheme.colorScheme.error
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Time Left: ${remainingSeconds.intValue}s",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
