package com.example.myfirstapp.data

import androidx.room.*

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE teacherId = :id")
    suspend fun getUserById(id: String): User?

    @Query("SELECT * FROM users WHERE email = :email OR schoolEmail = :email OR personalEmail = :email")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE phoneNumber = :phone")
    suspend fun getUserByPhone(phone: String?): User?

    @Query("SELECT * FROM users WHERE teacherId = :id AND password = :pass")
    suspend fun login(id: String, pass: String): User?

    @Query("SELECT * FROM users WHERE (teacherId = :loginId OR name = :loginId OR email = :loginId OR schoolEmail = :loginId OR personalEmail = :loginId) AND password = :pass")
    suspend fun loginWithIdOrName(loginId: String, pass: String): User?

    @Update
    suspend fun updateUser(user: User)

    @Query("DELETE FROM users WHERE teacherId = :id")
    suspend fun deleteUserById(id: String)
}
