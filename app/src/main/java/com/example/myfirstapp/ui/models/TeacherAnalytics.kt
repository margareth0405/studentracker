package com.example.myfirstapp.ui.models

import com.example.myfirstapp.data.PassRecord
import java.util.Calendar

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Encapsulates the calculation logic for Teacher Dashboard analytics.
 */
data class TeacherAnalytics(
    val totalPasses: Int,
    val returnedToday: Int,
    val onTimeCount: Int,
    val lateCount: Int,
    val absentCount: Int,
    val excusedLeaves: Int,
    val boundaryViolations: Int,
    val mostCommonReason: String,
    val averageMinutesOutside: String
) {
    companion object {
        fun from(history: List<PassRecord>): TeacherAnalytics {
            val today = Calendar.getInstance()
            
            val returnedTodayCount = history.count { 
                val passDate = Calendar.getInstance().apply { timeInMillis = it.startTime }
                passDate.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                passDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) &&
                it.returnTime != null
            }

            val onTimeCount = history.count { it.status == "Returned On Time" }
            val lateCount = history.count { it.status == "Returned Late" }
            val absentCount = history.count { it.status == "Absent" }

            val excusedCount = history.count { it.reason.startsWith("EXCUSED:") || it.status.contains("Excused", ignoreCase = true) }
            
            val boundaryAlerts = history.count { it.status.contains("Outside", ignoreCase = true) }
            
            val mostCommon = history.groupBy { it.reason }
                .maxByOrNull { it.value.size }?.key ?: "None"
            
            val outsideTime = history.filter { it.returnTime != null }
                .map { it.returnTime!! - it.startTime }
            
            val avgTime = if (outsideTime.isNotEmpty()) {
                "${(outsideTime.average() / 60000).toInt()} mins"
            } else "N/A"

            return TeacherAnalytics(
                totalPasses = history.size,
                returnedToday = returnedTodayCount,
                onTimeCount = onTimeCount,
                lateCount = lateCount,
                absentCount = absentCount,
                excusedLeaves = excusedCount,
                boundaryViolations = boundaryAlerts,
                mostCommonReason = mostCommon,
                averageMinutesOutside = avgTime
            )
        }
    }
}
