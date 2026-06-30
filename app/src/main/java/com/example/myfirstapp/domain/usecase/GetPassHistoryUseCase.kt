package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.PassRecord
import com.example.myfirstapp.data.repository.AuthRepository
import com.example.myfirstapp.data.repository.PassRepository
import com.example.myfirstapp.ui.state.PassHistoryUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetPassHistoryUseCase @Inject constructor(
    private val passRepository: PassRepository,
    private val authRepository: AuthRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<PassHistoryUiState> {
        return authRepository.getCurrentUserFlow()
            .flatMapLatest { user ->
                if (user != null) {
                    val historyFlow = if (user.role == "STUDENT") {
                        passRepository.getPassesByStudent(user.studentId ?: user.teacherId)
                    } else {
                        passRepository.getPassesByTeacher(user.teacherId)
                    }

                    historyFlow.map { passes ->
                        if (passes.isEmpty()) PassHistoryUiState.Empty
                        else PassHistoryUiState.Success(passes)
                    }
                    .catch { emit(PassHistoryUiState.Error(it.message ?: "Unknown Error")) }
                } else {
                    flowOf(PassHistoryUiState.Loading)
                }
            }
    }
}
