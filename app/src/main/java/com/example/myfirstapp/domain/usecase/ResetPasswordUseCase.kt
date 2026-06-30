package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.repository.AuthRepository
import javax.inject.Inject

class ResetPasswordUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String): Boolean {
        return repository.resetPassword(email)
    }
}
