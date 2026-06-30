package com.example.myfirstapp.data.network.models

data class StudentPass(
    val passId: Long = 0L,
    val studentId: String = "",
    val studentName: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val reason: String = "",
    val startTime: Long = 0L,
    val allowedSeconds: Int = 0,
    val status: String = "",
    val campusExited: Boolean = false
)
