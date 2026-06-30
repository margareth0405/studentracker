package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.repository.AuthRepository
import com.example.myfirstapp.data.repository.PassRepository
import javax.inject.Inject

class ClearTeacherHistoryUseCase @Inject constructor(
    private val passRepository: PassRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        authRepository.getCurrentUser()?.let {
            passRepository.clearHistoryForTeacher(it.teacherId)
        }
    }
}
