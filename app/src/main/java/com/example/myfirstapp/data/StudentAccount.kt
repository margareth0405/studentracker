package com.example.myfirstapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_accounts")
data class StudentAccount(
    @PrimaryKey
    val studentId: String = "",
    val name: String = "",
    val email: String = "",
    val personalEmail: String? = null,
    val schoolEmail: String? = null,
    val phoneNumber: String? = null,
    val password: String = "",
    val role: String = "STUDENT",
    val firebaseUid: String? = null,
    val deviceRegistered: Boolean = false,
    
    // Virtual ID extra fields
    val level: String? = null,
    val gradeOrYear: String? = null,
    val courseOrSection: String? = null,
    val photoUrl: String? = null
)
