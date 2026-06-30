package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.repository.PassRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Encapsulates the business rule for boundary alerts.
 */
class GetPassAlertsUseCase @Inject constructor(
    private val repository: PassRepository
) {
    operator fun invoke(): Flow<List<String>> {
        return repository.getActivePassesFlow().map { passes ->
            passes.filter { it.campusExited }.map { 
                "PERIMETER ALERT: ${it.studentId} is outside boundary!" 
            }
        }
    }
}
