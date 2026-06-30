package com.example.myfirstapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapp.data.Student
import com.example.myfirstapp.utils.QrGenerator
import com.google.gson.Gson

/**
 * SOLID - Open/Closed Principle:
 * A reusable ID card component that can be extended or styled.
 */
@Composable
fun VirtualIdCard(student: Student, accentColor: Color = Color(0xFF1B5E20)) {
    val qrData = remember(student) {
        val data = mapOf(
            "student_id" to student.studentId,
            "name" to student.name,
            "course" to (student.courseOrSection ?: "N/A"),
            "status" to "ACTIVE"
        )
        Gson().toJson(data)
    }

    val qrBitmap = remember(qrData) { QrGenerator.generateQrCode(qrData, 400) }

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(120.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                qrBitmap?.let { Image(bitmap = it.asImageBitmap(), contentDescription = "QR", modifier = Modifier.size(100.dp)) }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Student ID", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text(text = student.studentId, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accentColor)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Scan for verification", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                SaveQrButton(accentColor)
            }
        }
    }
}

@Composable
private fun SaveQrButton(color: Color) {
    Button(onClick = { }, colors = ButtonDefaults.buttonColors(containerColor = color), shape = RoundedCornerShape(8.dp), modifier = Modifier.height(36.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)) {
        Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Save QR", fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
