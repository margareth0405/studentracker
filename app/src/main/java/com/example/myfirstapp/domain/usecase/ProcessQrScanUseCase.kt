package com.example.myfirstapp.domain.usecase

import android.content.Context
import com.example.myfirstapp.data.network.models.ActivatePassRequest
import com.example.myfirstapp.data.repository.PassRepository
import com.example.myfirstapp.utils.LocationHelper
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProcessQrScanUseCase @Inject constructor(
    private val passRepository: PassRepository,
    private val activatePassUseCase: ActivatePassUseCase
) {
    sealed class Result {
        data class Success(val name: String, val studentId: String) : Result()
        data class AlreadyActive(val name: String, val studentId: String, val passId: Long) : Result()
        object OutsideSchool : Result()
        object InvalidQr : Result()
        object NotAuthorized : Result()
    }

    suspend operator fun invoke(
        json: String,
        context: Context,
        teacherId: String?
    ): Result = withContext(Dispatchers.IO) {
        if (teacherId == null) return@withContext Result.NotAuthorized

        return@withContext try {
            val data = Gson().fromJson(json, JsonObject::class.java)
            val studentId = data.get("student_id").asString
            val name = data.get("name").asString

            // Check if student already has an active pass
            val activePassResponse = passRepository.getStudentActivePass(studentId)
            if (activePassResponse.isSuccessful) {
                val activePass = activePassResponse.body()
                if (activePass != null) {
                    return@withContext Result.AlreadyActive(name, studentId, activePass.passId)
                }
            }

            val isInside = LocationHelper.isWithinSchool(context)
            if (isInside) {
                Result.Success(name, studentId)
            } else {
                Result.OutsideSchool
            }
        } catch (e: Exception) {
            Result.InvalidQr
        }
    }
}
