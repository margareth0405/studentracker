package com.example.myfirstapp.data.network.models

data class StudentResponse(
    val studentId: String,
    val name: String,
    val level: String,
    val gradeOrYear: String,
    val courseOrSection: String,
    val nfcUid: String?,
    val photoUrl: String? = null
)