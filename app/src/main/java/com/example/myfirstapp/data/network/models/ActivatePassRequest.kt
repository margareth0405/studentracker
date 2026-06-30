package com.example.myfirstapp.data.network.models

data class ActivatePassRequest(
    val studentId: String,
    val teacherId: String,
    val teacherName: String,
    val reason: String,
    val allowedSeconds: Int,
    val studentName: String = ""
)
