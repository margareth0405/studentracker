package com.example.myfirstapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "passes")
data class PassRecord(

    @PrimaryKey(autoGenerate = true)
    val uid: Int = 0,

    var name: String,
    var id: String,
    var reason: String,
    var allowedTime: Int, // Stored in Seconds
    var startTime: Long,
    var returnTime: Long? = null,
    var status: String = "Ongoing",
    var notified: Boolean = false,
    var teacherId: String = "", // Associated teacher/user ID
    var teacherName: String = "",
    var notes: String? = null // Private teacher notes
)
