package com.example.myfirstapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PassDao {

    @Insert
    suspend fun insert(pass: PassRecord)

    @Update
    suspend fun update(pass: PassRecord)

    @Delete
    suspend fun delete(pass: PassRecord)

    @Query("SELECT * FROM passes WHERE uid = :uid")
    suspend fun getPassByUid(uid: Int): PassRecord?

    @Query("SELECT * FROM passes WHERE id = :studentId")
    suspend fun getPassesByStudentId(studentId: String): List<PassRecord>

    // 🔥 REAL-TIME FLOW - FOR A SPECIFIC USER
    @Query("SELECT * FROM passes WHERE teacherId = :teacherId ORDER BY startTime DESC")
    fun getPassesByTeacher(teacherId: String): Flow<List<PassRecord>>

    @Query("DELETE FROM passes WHERE teacherId = :teacherId")
    suspend fun deletePassesByTeacher(teacherId: String)

    @Query("SELECT * FROM passes ORDER BY startTime DESC")
    fun getAll(): Flow<List<PassRecord>>
}