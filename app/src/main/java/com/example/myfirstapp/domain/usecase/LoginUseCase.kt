package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(loginId: String, pass: String): Boolean {
        // Here we could add extra logic like trimming inputs or basic validation
        return authRepository.login(loginId.trim(), pass)
    }
}
