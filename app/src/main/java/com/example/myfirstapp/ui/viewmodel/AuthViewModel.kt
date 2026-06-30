package com.example.myfirstapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstapp.data.User
import com.example.myfirstapp.data.repository.AuthRepository
import com.example.myfirstapp.domain.usecase.*
import com.example.myfirstapp.ui.state.AuthUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * SOLID - Single Responsibility Principle (SRP):
 * AuthViewModel manages authentication state and delegates all actions to Use Cases.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase
) : ViewModel() {

    private val _verificationCode = MutableStateFlow<String?>(null)
    val verificationCode = _verificationCode.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authState = _authState.asStateFlow()

    private val _updateStatus = MutableStateFlow<Boolean?>(null)
    val updateStatus = _updateStatus.asStateFlow()

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            authRepository.getCurrentUserFlow().collect {
                _currentUser.value = it
            }
        }
    }

    fun clearError() {
        _authState.value = AuthUiState.Idle
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            try {
                if (loginUseCase(email, password)) {
                    val user = authRepository.getCurrentUser()
                    _currentUser.value = user
                    user?.let { _authState.value = AuthUiState.Success(it) }
                } else {
                    _authState.value = AuthUiState.Error("Invalid credentials")
                }
            } catch (e: Exception) {
                _authState.value = AuthUiState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun register(user: User) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            try {
                if (registerUseCase(user)) {
                    val updatedUser = authRepository.getCurrentUser()
                    _currentUser.value = updatedUser
                    updatedUser?.let { _authState.value = AuthUiState.Success(it) }
                }
            } catch (e: Exception) {
                _authState.value = AuthUiState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _currentUser.value = null
        _authState.value = AuthUiState.Idle
    }

    /**
     * SOLID - Encapsulating business logic:
     * Moved email priority logic from UI to ViewModel/UseCase.
     */
    fun updateProfile(
        name: String,
        email: String,
        phone: String,
        yearLevel: String,
        course: String,
        photoUrl: String,
        password: String
    ) {
        viewModelScope.launch {
            _updateStatus.value = null
            val oldUser = _currentUser.value ?: return@launch
            
            val updatedUser = oldUser.copy(
                name = name,
                email = email,
                phoneNumber = phone,
                gradeOrYear = if (oldUser.role == "STUDENT") yearLevel else oldUser.gradeOrYear,
                courseOrSection = if (oldUser.role == "STUDENT") course else oldUser.courseOrSection,
                photoUrl = photoUrl,
                password = if (password.isNotBlank() && password != "********") password else oldUser.password
            )

            val success = updateUserUseCase(oldUser.teacherId, updatedUser)
            if (success) {
                // Force a fresh fetch from Firestore to ensure all instances sync
                authRepository.getCurrentUser(forceRefresh = true)
            }
            _updateStatus.value = success
        }
    }

    fun resetUpdateStatus() {
        _updateStatus.value = null
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            resetPasswordUseCase(email)
        }
    }

    fun generateVerificationCode(): String {
        val code = (100000..999999).random().toString()
        _verificationCode.value = code
        return code
    }

    fun clearVerificationCode() {
        _verificationCode.value = null
    }
}
