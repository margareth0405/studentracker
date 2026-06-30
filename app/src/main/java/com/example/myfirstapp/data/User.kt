package com.example.myfirstapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val teacherId: String = "",
    val name: String = "",
    val email: String = "", // Firebase Login Email (Primary)
    val personalEmail: String? = null,
    val schoolEmail: String? = null,
    val phoneNumber: String? = null,
    val password: String = "",
    val role: String = "TEACHER",
    val studentId: String? = null,
    
    // Virtual ID extra fields
    val level: String? = null,
    val gradeOrYear: String? = null,
    val courseOrSection: String? = null,
    val photoUrl: String? = null
)
