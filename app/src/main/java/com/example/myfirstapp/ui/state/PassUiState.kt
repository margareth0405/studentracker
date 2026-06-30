package com.example.myfirstapp.ui.state

import com.example.myfirstapp.data.PassRecord

sealed class PassHistoryUiState {
    object Loading : PassHistoryUiState()
    data class Success(val passes: List<PassRecord>) : PassHistoryUiState()
    data class Error(val message: String) : PassHistoryUiState()
    object Empty : PassHistoryUiState()
}
