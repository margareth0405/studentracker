package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.User
import com.example.myfirstapp.data.repository.AuthRepository
import javax.inject.Inject

class UpdateUserUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(oldId: String, user: User): Boolean {
        return repository.updateUser(oldId, user)
    }
}
