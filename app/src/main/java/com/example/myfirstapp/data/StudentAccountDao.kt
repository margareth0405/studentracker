package com.example.myfirstapp.data

import androidx.room.*

@Dao
interface StudentAccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentAccount)

    @Query("SELECT * FROM student_accounts WHERE studentId = :id")
    suspend fun getStudentById(id: String): StudentAccount?

    @Query("SELECT * FROM student_accounts WHERE email = :email OR schoolEmail = :email OR personalEmail = :email")
    suspend fun getStudentByEmail(email: String): StudentAccount?

    @Update
    suspend fun updateStudent(student: StudentAccount)

    @Query("DELETE FROM student_accounts WHERE studentId = :id")
    suspend fun deleteStudentById(id: String)
}
