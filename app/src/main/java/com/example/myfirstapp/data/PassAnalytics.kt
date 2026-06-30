package com.example.myfirstapp.data

data class PassAnalytics(
    val onTime: Int,
    val late: Int
) {
    companion object {
        fun from(passHistory: List<PassRecord>): PassAnalytics {
            val lateCount = passHistory.count { it.status.contains("Late") }
            val onTimeCount = passHistory.count { it.status.contains("On Time") }

            return PassAnalytics(
                onTime = onTimeCount,
                late = lateCount
            )
        }
    }
}