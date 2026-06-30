package com.example.myfirstapp.data.network

import com.example.myfirstapp.data.Student
import com.example.myfirstapp.data.StudentAccount
import com.example.myfirstapp.data.User
import com.example.myfirstapp.data.network.model.LoginRequest
import com.example.myfirstapp.data.network.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    /*
    =====================================
    LOGIN
    =====================================
    */

    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<User>

    @POST("login_student")
    suspend fun loginStudent(
        @Body request: LoginRequest
    ): Response<User>

    /*
    =====================================
    USER PROFILE
    =====================================
    */

    @GET("users/{id}")
    suspend fun getUserProfile(
        @Path("id") id: String
    ): User

    /*
    =====================================
    REGISTER USER
    =====================================
    */

    @POST("register")
    suspend fun registerUser(
        @Body user: User
    )

    @POST("register_student")
    suspend fun registerStudent(
        @Body student: StudentAccount
    )

    /*
    =====================================
    SEARCH STUDENTS
    =====================================
    */

    @GET("students/search")
    suspend fun searchStudents(
        @Query("query") query: String
    ): List<Student>

    /*
    =====================================
    ACTIVATE PASS
    =====================================
    */

    @POST("pass/activate")
    suspend fun activatePass(
        @Body request: ActivatePassRequest
    ): Response<Map<String, String>>

    /*
    =====================================
    RETURN PASS
    =====================================
    */

    @POST("pass/return")
    suspend fun returnPass(
        @Body request: ReturnPassRequest
    ): Response<Map<String, String>>

    /*
    =====================================
    GET ACTIVE PASSES
    =====================================
    */

    @GET("pass/active")
    suspend fun getActivePasses():
            Response<List<ActivePass>>

    /*
    =====================================
    NFC LOOKUP
    =====================================
    */

    @GET("students/nfc/{uid}")
    suspend fun getStudentByNfc(
        @Path("uid") uid: String
    ): Response<StudentResponse>

    /*
    =====================================
    GEOFENCE EXIT
    =====================================
    */

    @POST("geofence/exit")
    suspend fun geoFenceExit(
        @Body request: GeoFenceExitRequest
    ): Response<Map<String, String>>

    /*
    =====================================
    STUDENT ACTIVE PASS
    =====================================
    */

    @GET("pass/student/{studentId}")
    suspend fun getStudentActivePass(
        @Path("studentId")
        studentId: String
    ): Response<StudentPass>

    @GET("students/{studentId}")
    suspend fun getStudentProfile(
        @Path("studentId") studentId: String
    ): Response<Student>
}