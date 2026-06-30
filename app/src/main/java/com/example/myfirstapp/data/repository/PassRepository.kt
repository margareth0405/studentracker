package com.example.myfirstapp.data.repository

import com.example.myfirstapp.data.PassDao
import com.example.myfirstapp.data.PassRecord
import com.example.myfirstapp.data.Student
import com.example.myfirstapp.data.network.models.*
import com.example.myfirstapp.util.FirestoreCollections
import com.example.myfirstapp.util.FirestoreFields
import com.example.myfirstapp.util.PassStatus
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import javax.inject.Inject

interface PassRepository {
    fun getAllPasses(): Flow<List<PassRecord>>
    fun getPassesByTeacher(teacherId: String): Flow<List<PassRecord>>
    fun getPassesByStudent(studentId: String): Flow<List<PassRecord>>
    suspend fun insertPass(pass: PassRecord)
    suspend fun updatePass(pass: PassRecord)
    suspend fun deletePass(pass: PassRecord)
    suspend fun clearHistoryForTeacher(teacherId: String)
    suspend fun searchStudents(query: String): List<Student>
    suspend fun getStudentProfile(studentId: String): Response<Student>
    
    // Firebase Cloud methods
    suspend fun activatePass(request: ActivatePassRequest): Response<Map<String, String>>
    suspend fun returnPass(passId: Long, manualStatus: String? = null): Response<Map<String, String>>
    suspend fun getActivePasses(): Response<List<ActivePass>>
    fun getActivePassesFlow(): Flow<List<ActivePass>>
    suspend fun geoFenceExit(request: GeoFenceExitRequest): Response<Map<String, String>>
    suspend fun getStudentActivePass(studentId: String): Response<StudentPass>
    fun getStudentActivePassFlow(studentId: String): Flow<StudentPass?>
    suspend fun updatePassStatus(studentId: String, status: String, campusExited: Boolean? = null): Boolean
    suspend fun clearAllPasses(): Boolean
}

class PassRepositoryImpl @Inject constructor(
    private val passDao: PassDao,
    private val firestore: FirebaseFirestore
) : PassRepository {
    override fun getAllPasses(): Flow<List<PassRecord>> = callbackFlow {
        val subscription = firestore.collection(FirestoreCollections.PASSES)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val passes = snapshot.documents.mapNotNull { doc ->
                        mapDocumentToPassRecord(doc)
                    }.sortedByDescending { it.startTime }
                    trySend(passes)
                }
            }
        awaitClose { subscription.remove() }
    }

    override fun getPassesByTeacher(teacherId: String): Flow<List<PassRecord>> = callbackFlow {
        val subscription = firestore.collection(FirestoreCollections.PASSES)
            .whereEqualTo("teacherId", teacherId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val passes = snapshot.documents.mapNotNull { doc ->
                        mapDocumentToPassRecord(doc)
                    }.sortedByDescending { it.startTime }
                    trySend(passes)
                }
            }
        awaitClose { subscription.remove() }
    }

    override fun getPassesByStudent(studentId: String): Flow<List<PassRecord>> = callbackFlow {
        val subscription = firestore.collection(FirestoreCollections.PASSES)
            .whereEqualTo(FirestoreFields.STUDENT_ID, studentId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val passes = snapshot.documents.mapNotNull { doc ->
                        mapDocumentToPassRecord(doc)
                    }.sortedByDescending { it.startTime }
                    trySend(passes)
                }
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun updatePassStatus(studentId: String, status: String, campusExited: Boolean?): Boolean {
        return try {
            val activePasses = firestore.collection(FirestoreCollections.PASSES)
                .whereEqualTo(FirestoreFields.STUDENT_ID, studentId)
                .get().await()
            
            for (doc in activePasses.documents) {
                val currentStatus = doc.getString(FirestoreFields.STATUS) ?: ""
                if (currentStatus !in listOf(PassStatus.RETURNED, PassStatus.RETURNED_LATE, PassStatus.RETURNED_ON_TIME, PassStatus.ABSENT)) {
                    val updates = mutableMapOf<String, Any>(FirestoreFields.STATUS to status)
                    if (campusExited != null) updates["campusExited"] = campusExited
                    doc.reference.update(updates).await()
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun mapDocumentToPassRecord(doc: com.google.firebase.firestore.DocumentSnapshot): PassRecord? {
        val studentId = doc.getString(FirestoreFields.STUDENT_ID) ?: return null
        val name = doc.getString("studentName") ?: "Student $studentId"
        val teacherId = doc.getString("teacherId") ?: ""
        val teacherName = doc.getString("teacherName") ?: "Teacher $teacherId"
        val reason = doc.getString("reason") ?: ""
        val startTime = doc.getLong(FirestoreFields.START_TIME) ?: 0L
        val allowedTime = doc.getLong("allowedSeconds")?.toInt() ?: 0
        val returnTime = doc.getLong("returnTime")
        val status = doc.getString(FirestoreFields.STATUS) ?: ""
        val notes = doc.getString("notes")
        
        return PassRecord(
            uid = 0,
            name = name,
            id = studentId,
            reason = reason,
            allowedTime = allowedTime,
            startTime = startTime,
            returnTime = returnTime,
            status = status,
            teacherId = teacherId,
            teacherName = teacherName,
            notes = notes
        )
    }

    override suspend fun insertPass(pass: PassRecord) = passDao.insert(pass)
    override suspend fun updatePass(pass: PassRecord) {
        // Find by student ID and start time to update Firestore
        try {
            val query = firestore.collection(FirestoreCollections.PASSES)
                .whereEqualTo(FirestoreFields.STUDENT_ID, pass.id)
                .whereEqualTo(FirestoreFields.START_TIME, pass.startTime)
                .get().await()
            
            val doc = query.documents.firstOrNull()
            if (doc != null) {
                val updates = mutableMapOf<String, Any?>(
                    FirestoreFields.STATUS to pass.status,
                    "reason" to pass.reason,
                    "notes" to pass.notes
                )
                
                // If marking as terminal status and returnTime is missing, set it now
                val terminalStatuses = listOf("Returned On Time", "Returned Late", "Absent")
                if (pass.status in terminalStatuses && pass.returnTime == null) {
                    updates["returnTime"] = System.currentTimeMillis()
                } else {
                    updates["returnTime"] = pass.returnTime
                }
                
                doc.reference.update(updates).await()
            }
        } catch (e: Exception) {
            // log
        }
        passDao.update(pass)
    }
    override suspend fun deletePass(pass: PassRecord) = passDao.delete(pass)
    override suspend fun clearHistoryForTeacher(teacherId: String) = passDao.deletePassesByTeacher(teacherId)

    override suspend fun searchStudents(query: String): List<Student> {
        return try {
            val result = firestore.collection(FirestoreCollections.USERS)
                .whereEqualTo(FirestoreFields.ROLE, PassStatus.STUDENT)
                .get().await()
            val allStudents: List<Student> = result.toObjects(Student::class.java)
            allStudents.filter { student: Student -> 
                student.name.contains(query, ignoreCase = true) || student.studentId.contains(query) 
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getStudentProfile(studentId: String): Response<Student> {
        return try {
            val queryResult = firestore.collection(FirestoreCollections.USERS)
                .whereEqualTo(FirestoreFields.STUDENT_ID, studentId)
                .limit(1).get().await()
            val student = queryResult.toObjects(Student::class.java).firstOrNull()
            if (student != null) Response.success(student) 
            else Response.error(404, "".toResponseBody(null))
        } catch (e: Exception) {
            Response.error(500, "".toResponseBody(null))
        }
    }

    override suspend fun activatePass(request: ActivatePassRequest): Response<Map<String, String>> {
        return try {
            val passId = System.currentTimeMillis()
            val passData = mapOf(
                FirestoreFields.STUDENT_ID to request.studentId,
                "studentName" to request.studentName,
                "teacherId" to request.teacherId,
                "teacherName" to request.teacherName,
                "reason" to request.reason,
                FirestoreFields.START_TIME to System.currentTimeMillis(),
                "allowedSeconds" to request.allowedSeconds,
                FirestoreFields.STATUS to PassStatus.INSIDE_CAMPUS,
                "campusExited" to false,
                "passId" to passId
            )
            firestore.collection(FirestoreCollections.PASSES).add(passData).await()
            Response.success(mapOf("status" to "success", "passId" to passId.toString()))
        } catch (e: Exception) {
            Response.error(500, "".toResponseBody(null))
        }
    }

    override suspend fun returnPass(passId: Long, manualStatus: String?): Response<Map<String, String>> {
        return try {
            val queryResult = firestore.collection(FirestoreCollections.PASSES)
                .whereEqualTo("passId", passId)
                .limit(1).get().await()
            
            val doc = queryResult.documents.firstOrNull()
            if (doc != null) {
                val startTime = doc.getLong(FirestoreFields.START_TIME) ?: 0L
                val allowedSeconds = doc.getLong("allowedSeconds") ?: 0L
                val currentTime = System.currentTimeMillis()
                
                val finalStatus = if (manualStatus != null) {
                    manualStatus
                } else {
                    val isLate = (currentTime - startTime) > (allowedSeconds * 1000)
                    if (isLate) PassStatus.RETURNED_LATE else PassStatus.RETURNED_ON_TIME
                }
                
                doc.reference.update(
                    FirestoreFields.STATUS, finalStatus, 
                    "returnTime", currentTime
                ).await()
                Response.success(mapOf("status" to "success"))
            } else {
                Response.error(404, "".toResponseBody(null))
            }
        } catch (e: Exception) {
            Response.error(500, "".toResponseBody(null))
        }
    }

    override suspend fun clearAllPasses(): Boolean {
        return try {
            val collection = firestore.collection(FirestoreCollections.PASSES).get().await()
            for (doc in collection.documents) {
                doc.reference.delete().await()
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getActivePasses(): Response<List<ActivePass>> {
        return try {
            val result = firestore.collection(FirestoreCollections.PASSES)
                .whereEqualTo(FirestoreFields.STATUS, PassStatus.INSIDE_CAMPUS)
                .get().await()
            Response.success(result.toObjects(ActivePass::class.java))
        } catch (e: Exception) {
            Response.error(500, "".toResponseBody(null))
        }
    }

    override fun getActivePassesFlow(): Flow<List<ActivePass>> = callbackFlow {
        val subscription = firestore.collection(FirestoreCollections.PASSES)
            .whereNotIn(FirestoreFields.STATUS, listOf(PassStatus.RETURNED, PassStatus.RETURNED_LATE, PassStatus.RETURNED_ON_TIME, PassStatus.ABSENT))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val passes = snapshot.toObjects(ActivePass::class.java)
                    trySend(passes)
                }
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun geoFenceExit(request: GeoFenceExitRequest): Response<Map<String, String>> {
        return try {
            val queryResult = firestore.collection(FirestoreCollections.PASSES)
                .whereEqualTo(FirestoreFields.STUDENT_ID, request.studentId)
                .whereEqualTo(FirestoreFields.STATUS, PassStatus.INSIDE_CAMPUS)
                .limit(1).get().await()
            
            val doc = queryResult.documents.firstOrNull()
            if (doc != null) {
                doc.reference.update(
                    FirestoreFields.STATUS, PassStatus.OUTSIDE_PERIMETER,
                    "campusExited", true
                ).await()
                Response.success(mapOf("status" to "success"))
            } else {
                Response.error(404, "".toResponseBody(null))
            }
        } catch (e: Exception) {
            Response.error(500, "".toResponseBody(null))
        }
    }

    override suspend fun getStudentActivePass(studentId: String): Response<StudentPass> {
        return try {
            val queryResult = firestore.collection(FirestoreCollections.PASSES)
                .whereEqualTo(FirestoreFields.STUDENT_ID, studentId)
                .get().await()
                
            val pass = queryResult.toObjects(StudentPass::class.java)
                .filter { it.status !in listOf(PassStatus.RETURNED, PassStatus.RETURNED_LATE, PassStatus.RETURNED_ON_TIME, PassStatus.ABSENT) }
                .sortedByDescending { it.startTime }
                .firstOrNull()

            if (pass != null) Response.success(pass) 
            else Response.error(404, "".toResponseBody(null))
        } catch (e: Exception) {
            Response.error(500, "".toResponseBody(null))
        }
    }

    override fun getStudentActivePassFlow(studentId: String): Flow<StudentPass?> = callbackFlow {
        val subscription = firestore.collection(FirestoreCollections.PASSES)
            .whereEqualTo(FirestoreFields.STUDENT_ID, studentId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    // Filter locally for non-returned passes
                    val activePass = snapshot.toObjects(StudentPass::class.java)
                        .filter { it.status != PassStatus.RETURNED && 
                                 it.status != PassStatus.RETURNED_LATE && 
                                 it.status != PassStatus.RETURNED_ON_TIME &&
                                 it.status != PassStatus.ABSENT }
                        .sortedByDescending { it.startTime }
                        .firstOrNull()
                    trySend(activePass)
                }
            }
        awaitClose { subscription.remove() }
    }
}
