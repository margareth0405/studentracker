package com.example.myfirstapp.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirstapp.data.PassRecord
import com.example.myfirstapp.data.Student
import com.example.myfirstapp.data.network.models.ActivePass
import com.example.myfirstapp.data.network.models.ActivatePassRequest
import com.example.myfirstapp.data.network.models.StudentPass
import com.example.myfirstapp.data.repository.PassRepository
import com.example.myfirstapp.domain.usecase.*
import com.example.myfirstapp.ui.models.TeacherAnalytics
import com.example.myfirstapp.ui.state.PassHistoryUiState
import com.example.myfirstapp.util.PassStatus
import com.example.myfirstapp.utils.LocationHelper
import com.example.myfirstapp.utils.NotificationHelper
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * SOLID - Single Responsibility Principle (SRP):
 * The ViewModel acts as a state holder and coordinator. 
 * Now includes real-time location tracking for students.
 */
@HiltViewModel
class PassViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: PassRepository,
    private val getPassHistoryUseCase: GetPassHistoryUseCase,
    private val issuePassUseCase: IssuePassUseCase,
    private val searchStudentsUseCase: SearchStudentsUseCase,
    private val remoteReturnPassUseCase: RemoteReturnPassUseCase,
    private val activatePassUseCase: ActivatePassUseCase,
    private val deletePassUseCase: DeletePassUseCase,
    private val clearTeacherHistoryUseCase: ClearTeacherHistoryUseCase,
    private val processQrScanUseCase: ProcessQrScanUseCase,
    private val getPassAlertsUseCase: GetPassAlertsUseCase
) : ViewModel() {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    // --- State Holders ---
    
    private val _suggestions = MutableStateFlow<List<Student>>(emptyList())
    val suggestions = _suggestions.asStateFlow()

    private val _studentPass = MutableStateFlow<StudentPass?>(null)
    val studentPass = _studentPass.asStateFlow()

    private val _currentStudent = MutableStateFlow<Student?>(null)
    val currentStudent = _currentStudent.asStateFlow()

    private val _activePasses = MutableStateFlow<List<ActivePass>>(emptyList())
    val activePasses = _activePasses.asStateFlow()

    private val _notifications = MutableStateFlow<List<String>>(emptyList())
    val notifications = _notifications.asStateFlow()

    private val _scanResult = MutableStateFlow<ProcessQrScanUseCase.Result?>(null)
    val scanResult = _scanResult.asStateFlow()

    // Real-time Location State
    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation = _currentLocation.asStateFlow()

    private val _distanceFromSchool = MutableStateFlow(0f)
    val distanceFromSchool = _distanceFromSchool.asStateFlow()

    // History Filters
    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery = _historySearchQuery.asStateFlow()

    private val _historyFilter = MutableStateFlow("All")
    val historyFilter = _historyFilter.asStateFlow()

    // --- Data Streams ---

    val passHistory: StateFlow<PassHistoryUiState> = getPassHistoryUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PassHistoryUiState.Loading)

    val filteredHistory: StateFlow<List<PassRecord>> = combine(
        passHistory, _historySearchQuery, _historyFilter
    ) { state, query, filter ->
        if (state is PassHistoryUiState.Success) {
            state.passes.filter { record ->
                val matchesSearch = record.name.contains(query, true) || record.id.contains(query, true)
                val matchesFilter = when (filter) {
                    "Returned Late" -> record.status == "Returned Late"
                    "Returned On Time" -> record.status == "Returned On Time"
                    else -> true
                }
                record.returnTime != null && matchesSearch && matchesFilter
            }
        } else emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teacherAnalytics: StateFlow<TeacherAnalytics?> = passHistory.map { state ->
        if (state is PassHistoryUiState.Success) TeacherAnalytics.from(state.passes) else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- Initialization ---

    init {
        monitorGlobalBoundaryAlerts()
        startLocationTracking()
        startExpirationMonitor()
        // One-time cleanup for this update as requested
        viewModelScope.launch {
            repository.clearAllPasses()
        }
    }

    private fun startExpirationMonitor() {
        viewModelScope.launch {
            while (true) {
                _activePasses.value.forEach { pass ->
                    val isExcused = pass.reason.startsWith("EXCUSED:") || pass.allowedSeconds == 0
                    if (!isExcused) {
                        val elapsed = (System.currentTimeMillis() - pass.startTime) / 1000
                        if (elapsed > pass.allowedSeconds && pass.status != PassStatus.RETURNED_LATE && pass.status != PassStatus.RETURNED_ON_TIME) {
                            // Mark as Overdue in Firestore if not already
                            if (pass.status != "OVERDUE") {
                                repository.updatePassStatus(pass.studentId, "OVERDUE")
                            }
                            
                            val msg = "ALERT: ${pass.studentName}'s pass is OVERDUE!"
                            if (!_notifications.value.contains(msg)) {
                                addNotification(msg)
                            }
                        }
                    }
                }
                delay(30000) // Check every 30 seconds
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLocationTracking() {
        viewModelScope.launch {
            while (true) {
                try {
                    val locationResult = fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    locationResult.addOnSuccessListener { location: Location? ->
                        if (location != null) {
                            _currentLocation.value = location
                            _distanceFromSchool.value = LocationHelper.getDistanceToSchool(location)
                        }
                    }
                } catch (e: Exception) {
                    // Log error
                }
                delay(10000) // Update every 10 seconds
            }
        }
    }

    private fun monitorGlobalBoundaryAlerts() {
        viewModelScope.launch {
            getPassAlertsUseCase().collect { alerts ->
                if (alerts.isNotEmpty()) {
                    _notifications.update { (alerts + it).distinct().take(15) }
                }
            }
        }
        
        viewModelScope.launch {
            repository.getActivePassesFlow().collect { _activePasses.value = it }
        }
    }

    // --- Actions ---

    fun updateHistorySearch(query: String) { _historySearchQuery.value = query }
    fun updateHistoryFilter(filter: String) { _historyFilter.value = filter }

    fun processQrScan(json: String, context: Context, teacherId: String?) {
        viewModelScope.launch {
            val result = processQrScanUseCase(json, context, teacherId)
            _scanResult.value = result
            if (result is ProcessQrScanUseCase.Result.Success) loadActivePasses()
        }
    }

    fun resetScanResult() { _scanResult.value = null }

    fun searchStudents(query: String) {
        viewModelScope.launch {
            _suggestions.value = searchStudentsUseCase(query)
        }
    }

    private var studentPassJob: kotlinx.coroutines.Job? = null

    fun loadStudentPass(studentId: String) {
        studentPassJob?.cancel()
        studentPassJob = viewModelScope.launch {
            try {
                val profile = repository.getStudentProfile(studentId)
                if (profile.isSuccessful) _currentStudent.value = profile.body()

                repository.getStudentActivePassFlow(studentId).collect { pass ->
                    handlePassUpdates(pass)
                }
            } catch(e: Exception) {
                _studentPass.value = null
            }
        }
    }

    private fun handlePassUpdates(newPass: StudentPass?) {
        val oldPass = _studentPass.value
        _studentPass.value = newPass
        
        newPass?.let { current ->
            val isExcused = current.reason.startsWith("EXCUSED:") || current.allowedSeconds == 0
            
            if (oldPass == null) {
                val startMsg = if (isExcused) "You are officially EXCUSED for the day." else "Pass active for ${current.reason}"
                addNotification(startMsg)
            }
            
            if (!isExcused) {
                val elapsed = (System.currentTimeMillis() - current.startTime) / 1000
                if (elapsed > current.allowedSeconds) {
                    val expireMsg = "ALERT: Your pass has EXPIRED! Please return immediately."
                    if (!_notifications.value.contains(expireMsg)) {
                        addNotification(expireMsg)
                    }
                }
            }

            if (current.campusExited && oldPass?.campusExited == false) {
                val exitMsg = "ALERT: You have exited school perimeter!"
                if (!_notifications.value.contains(exitMsg)) {
                    addNotification(exitMsg)
                }
            } else if (!current.campusExited && oldPass?.campusExited == true) {
                val backMsg = "You are now back within campus."
                if (!_notifications.value.contains(backMsg)) {
                    addNotification(backMsg)
                }
            }
        }
    }

    fun activatePass(request: ActivatePassRequest) {
        viewModelScope.launch {
            try {
                val response = activatePassUseCase(request)
                if (response.isSuccessful) {
                    addNotification("Pass activated.")
                    loadActivePasses()
                } else {
                    addNotification("Failed to activate pass: ${response.code()}")
                }
            } catch (e: Exception) {
                android.util.Log.e("PassViewModel", "Error activating pass", e)
                addNotification("Error: ${e.message}")
            }
        }
    }

    fun returnPass(passId: Long) {
        viewModelScope.launch {
            remoteReturnPassUseCase(passId).takeIf { it.isSuccessful }?.let { loadActivePasses() }
        }
    }

    fun markAsAbsent(passId: Long) {
        viewModelScope.launch {
            try {
                val queryResult = _activePasses.value.find { it.passId == passId }
                if (queryResult != null) {
                    // Update Firestore with explicit ABSENT status
                    repository.returnPass(passId, PassStatus.ABSENT)
                    loadActivePasses()
                    addNotification("Student ${queryResult.studentName} marked as ABSENT.")
                }
            } catch (e: Exception) {
                android.util.Log.e("PassViewModel", "Error marking as absent", e)
            }
        }
    }

    fun loadActivePasses() {
        viewModelScope.launch {
            repository.getActivePasses().takeIf { it.isSuccessful }?.body()?.let { _activePasses.value = it }
        }
    }

    fun addNotification(message: String) {
        _notifications.update { (listOf(message) + it).take(15) }
        NotificationHelper.showNotification(context, "Pass Tracker Alert", message)
    }

    fun clearNotifications() { _notifications.value = emptyList() }

    fun deletePass(pass: PassRecord) {
        viewModelScope.launch { deletePassUseCase(pass) }
    }

    fun clearHistory() {
        viewModelScope.launch { clearTeacherHistoryUseCase() }
    }

    fun clearAllActivePasses() {
        viewModelScope.launch {
            if (repository.clearAllPasses()) {
                addNotification("All passes cleared from system.")
                loadActivePasses()
            }
        }
    }

    fun updatePass(pass: PassRecord) {
        viewModelScope.launch {
            repository.updatePass(pass)
        }
    }

    fun addPass(pass: PassRecord) {
        viewModelScope.launch { issuePassUseCase(pass) }
    }
}
