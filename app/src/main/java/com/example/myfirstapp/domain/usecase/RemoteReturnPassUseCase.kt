package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.network.models.ReturnPassRequest
import com.example.myfirstapp.data.repository.PassRepository
import retrofit2.Response
import javax.inject.Inject

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Encapsulates the logic for returning a pass remotely.
 */
class RemoteReturnPassUseCase @Inject constructor(
    private val repository: PassRepository
) {
    suspend operator fun invoke(passId: Long): Response<Map<String, String>> {
        return repository.returnPass(passId)
    }
}
