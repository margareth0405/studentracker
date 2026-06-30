package com.example.myfirstapp.util

object FirestoreCollections {
    const val USERS = "users"
    const val PASSES = "passes"
}

object FirestoreFields {
    const val ROLE = "role"
    const val STUDENT_ID = "studentId"
    const val STATUS = "status"
    const val PASS_ID = "passId"
    const val START_TIME = "startTime"
}

object PassStatus {
    const val STUDENT = "STUDENT"
    const val INSIDE_CAMPUS = "Inside Campus"
    const val OUTSIDE_PERIMETER = "Outside Perimeter"
    const val RETURNED = "Returned"
    const val RETURNED_LATE = "Returned Late"
    const val RETURNED_ON_TIME = "Returned On Time"
    const val ABSENT = "Absent"
}
