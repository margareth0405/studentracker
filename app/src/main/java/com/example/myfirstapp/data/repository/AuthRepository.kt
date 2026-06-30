package com.example.myfirstapp.data.repository

import android.util.Log
import com.example.myfirstapp.data.User
import com.example.myfirstapp.data.UserDao
import com.example.myfirstapp.data.StudentAccount
import com.example.myfirstapp.data.StudentAccountDao
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface AuthRepository {
    suspend fun login(loginId: String, password: String): Boolean
    suspend fun register(user: User): Boolean
    suspend fun getUser(teacherId: String): User?
    suspend fun getUserByEmail(email: String): User?
    suspend fun getUserByPhone(phone: String?): User?
    suspend fun getCurrentUser(forceRefresh: Boolean = false): User?
    fun getCurrentUserFlow(): Flow<User?>
    suspend fun updateUser(oldId: String, user: User): Boolean
    suspend fun resetPassword(email: String): Boolean
    fun logout()
}

class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val studentAccountDao: StudentAccountDao,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {
    private val TAG = "AuthRepository"
    private val _currentUserFlow = MutableStateFlow<User?>(null)

    override fun getCurrentUserFlow(): Flow<User?> = _currentUserFlow

    private var cachedUser: User?
        get() = _currentUserFlow.value
        set(value) {
            _currentUserFlow.value = value
        }

    override suspend fun login(loginId: String, password: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val input = loginId.trim()
            var email = input
            var resolvedDocId: String? = null
            Log.d(TAG, "Attempting login for: $input")
            
            // Check if input is an ID or Email
            if (!input.contains("@")) {
                val formattedId = input.uppercase()
                Log.d(TAG, "Login input looks like an ID: $formattedId")
                
                // Try to find docId by searching studentId/teacherId fields
                val teacherQuery = firestore.collection("users")
                    .whereEqualTo("teacherId", formattedId)
                    .get().await()
                
                val studentQuery = firestore.collection("users")
                    .whereEqualTo("studentId", formattedId)
                    .get().await()
                
                val userDoc = teacherQuery.documents.firstOrNull() ?: studentQuery.documents.firstOrNull()
                
                if (userDoc != null) {
                    resolvedDocId = userDoc.id
                    email = userDoc.getString("email") ?: input
                } else {
                    Log.e(TAG, "No user found in Firestore with ID: $formattedId")
                    return@withContext false
                }
            } else {
                // Input is email, find docId
                val emailQuery = firestore.collection("users")
                    .whereEqualTo("email", email)
                    .get().await()
                resolvedDocId = emailQuery.documents.firstOrNull()?.id
            }

            // 1. Authenticate with Firebase Auth (Must use Email)
            if (!email.contains("@")) {
                Log.e(TAG, "Cannot sign in: Resolved email is invalid: $email")
                return@withContext false
            }
            
            firebaseAuth.signInWithEmailAndPassword(email, password).await()
            
            // 2. Fetch Profile from Firestore
            val finalDocId = resolvedDocId ?: email
            val userDoc = firestore.collection("users").document(finalDocId).get().await()
            val user = userDoc.toObject(User::class.java)
            
            if (user != null) {
                // Sync to local Room
                if (user.role == "STUDENT") {
                    studentAccountDao.insertStudent(mapToStudentAccount(user.studentId ?: user.teacherId, user, password))
                } else {
                    userDao.insertUser(user.copy(password = password))
                }
                cachedUser = user
                true
            } else {
                Log.e(TAG, "User profile not found in Firestore after Auth success")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Login failed: ${e.message}")
            false
        }
    }

    override suspend fun register(user: User): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            Log.d(TAG, "Registering user: ${user.email} with ID: ${user.studentId ?: user.teacherId}")
            
            // 1. Create/Check Firebase Auth Account
            try {
                firebaseAuth.createUserWithEmailAndPassword(user.email, user.password).await()
            } catch (e: com.google.firebase.auth.FirebaseAuthUserCollisionException) {
                Log.d(TAG, "User already exists in Auth, updating Firestore and Room")
                firebaseAuth.signInWithEmailAndPassword(user.email, user.password).await()
            }
            
            // 2. Save to Firestore (Use teacherId/studentId as doc ID for consistency)
            val docId = (user.studentId ?: user.teacherId).uppercase()
            firestore.collection("users").document(docId).set(user).await()
            
            // 3. Save to Room
            if (user.role == "STUDENT") {
                studentAccountDao.insertStudent(mapToStudentAccount(docId, user))
            } else {
                userDao.insertUser(user)
            }
            
            cachedUser = user
            true
        } catch (e: Exception) {
            Log.e(TAG, "Registration failed: ${e.message}")
            throw e
        }
    }

    private fun mapToStudentAccount(studentId: String, user: User, passwordOverride: String? = null): StudentAccount {
        return StudentAccount(
            studentId = studentId,
            name = user.name,
            email = user.email,
            password = passwordOverride ?: user.password,
            role = "STUDENT",
            level = user.level,
            gradeOrYear = user.gradeOrYear,
            courseOrSection = user.courseOrSection,
            photoUrl = user.photoUrl
        )
    }

    override suspend fun getCurrentUser(forceRefresh: Boolean): User? = withContext(Dispatchers.IO) {
        if (!forceRefresh && cachedUser != null) return@withContext cachedUser
        
        val fbUser = firebaseAuth.currentUser
        if (fbUser != null && fbUser.email != null) {
            val email = fbUser.email!!
            
            // 1. Try local cache/DB first unless forcing refresh
            if (!forceRefresh) {
                val localTeacher = userDao.getUserByEmail(email)
                if (localTeacher != null) {
                    cachedUser = localTeacher
                    return@withContext localTeacher
                } 
                
                val localStudent = studentAccountDao.getStudentByEmail(email)
                if (localStudent != null) {
                    val mappedUser = mapStudentToUser(localStudent)
                    cachedUser = mappedUser
                    return@withContext mappedUser
                }
            }

            // 2. Fetch from Firestore
            try {
                val querySnapshot = firestore.collection("users")
                    .whereEqualTo("email", email)
                    .get().await()
                
                val user = querySnapshot.documents.firstOrNull()?.toObject(User::class.java)
                if (user != null) {
                    cachedUser = user
                    // Sync to correct local table
                    if (user.role == "STUDENT") {
                        studentAccountDao.insertStudent(mapToStudentAccount(user.studentId ?: user.teacherId, user, ""))
                    } else {
                        userDao.insertUser(user)
                    }
                    return@withContext user
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching profile from Firestore: ${e.message}")
            }
        }
        return@withContext null
    }

    private fun mapStudentToUser(student: StudentAccount): User {
        return User(
            teacherId = student.studentId,
            studentId = student.studentId,
            name = student.name,
            email = student.email,
            phoneNumber = student.phoneNumber,
            role = "STUDENT",
            level = student.level,
            gradeOrYear = student.gradeOrYear,
            courseOrSection = student.courseOrSection,
            photoUrl = student.photoUrl,
            password = student.password
        )
    }

    override suspend fun getUser(teacherId: String): User? {
        return userDao.getUserById(teacherId)
    }

    override suspend fun getUserByEmail(email: String): User? {
        val teacher = userDao.getUserByEmail(email)
        if (teacher != null) return teacher
        
        // Try Firestore if not in Room
        return try {
            val userDoc = firestore.collection("users").document(email).get().await()
            userDoc.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getUserByPhone(phone: String?): User? {
        return userDao.getUserByPhone(phone)
    }

    override suspend fun updateUser(oldId: String, user: User): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val fbUser = firebaseAuth.currentUser
            
            // 1. Update Email in Firebase Auth if changed
            if (fbUser != null && fbUser.email != user.email) {
                fbUser.updateEmail(user.email).await()
            }
            
            // 2. Update Password in Firebase Auth if provided and different
            if (fbUser != null && user.password.isNotBlank() && user.password != "********") {
                fbUser.updatePassword(user.password).await()
            }

            // 3. Update Firestore using consistent docId
            val docId = (user.studentId ?: user.teacherId).uppercase()
            firestore.collection("users").document(docId).set(user).await()
            
            // 4. Update Room
            if (user.role == "STUDENT") {
                studentAccountDao.insertStudent(mapToStudentAccount(docId, user))
            } else {
                userDao.insertUser(user)
            }
            
            cachedUser = user
            true
        } catch (e: Exception) {
            Log.e(TAG, "Update profile failed: ${e.message}")
            false
        }
    }

    override suspend fun resetPassword(email: String): Boolean {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun logout() {
        firebaseAuth.signOut()
        cachedUser = null
        _currentUserFlow.value = null
    }
}
