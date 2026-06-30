package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.PassRecord
import com.example.myfirstapp.data.repository.AuthRepository
import com.example.myfirstapp.data.repository.PassRepository
import javax.inject.Inject

class IssuePassUseCase @Inject constructor(
    private val passRepository: PassRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(pass: PassRecord) {
        val currentUser = authRepository.getCurrentUser()
        if (currentUser != null) {
            val userPass = pass.copy(
                teacherId = currentUser.teacherId,
                startTime = System.currentTimeMillis() // Set start time here in the domain layer
            )
            passRepository.insertPass(userPass)
        }
    }
}
