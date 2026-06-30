package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.Student
import com.example.myfirstapp.data.repository.PassRepository
import javax.inject.Inject

class SearchStudentsUseCase @Inject constructor(
    private val repository: PassRepository
) {
    suspend operator fun invoke(query: String): List<Student> {
        if (query.length < 2) return emptyList()
        return repository.searchStudents(query)
    }
}
