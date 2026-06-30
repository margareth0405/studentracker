package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.PassRecord
import com.example.myfirstapp.data.repository.PassRepository
import javax.inject.Inject

class DeletePassUseCase @Inject constructor(
    private val repository: PassRepository
) {
    suspend operator fun invoke(pass: PassRecord) {
        repository.deletePass(pass)
    }
}
