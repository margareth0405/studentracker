package com.example.myfirstapp.data

data class Student(
    val studentId: String = "",
    val name: String = "",
    val level: String = "", // "Elementary", "High School", "College"
    val gradeOrYear: String = "", // Grade level or Year level
    val courseOrSection: String? = null, // Course for College, Section for others
    val nfcUid: String? = null,
    val photoUrl: String? = null
)
