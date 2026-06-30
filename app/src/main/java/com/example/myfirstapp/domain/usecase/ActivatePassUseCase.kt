package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.network.models.ActivatePassRequest
import com.example.myfirstapp.data.repository.PassRepository
import retrofit2.Response
import javax.inject.Inject

class ActivatePassUseCase @Inject constructor(
    private val repository: PassRepository
) {
    suspend operator fun invoke(request: ActivatePassRequest): Response<Map<String, String>> {
        return repository.activatePass(request)
    }
}
