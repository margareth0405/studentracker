package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.User
import com.example.myfirstapp.data.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(user: User): Boolean {
        // Business logic: Ensure IDs are formatted consistently
        val formattedUser = user.copy(
            teacherId = user.teacherId.trim().uppercase(),
            studentId = user.studentId?.trim()?.uppercase()
        )
        return authRepository.register(formattedUser)
    }
}
