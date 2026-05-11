package com.example.uniaccsmartpath

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Estados sellados para manejar UI
sealed class UiState {
    object Loading : UiState()
    data class Success(val data: StudentData, val isAtRisk: Boolean) : UiState()
    data class Error(val message: String) : UiState()
}

class AcademicViewModel(private val repository: AcademicRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState

    fun loadDataAndPredict(studentId: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            val data = repository.getStudentData(studentId)

            if (data != null) {
                // Hacer predicción con ML on-device
                val risk = repository.predictRisk(data.currentGrade, data.studyHours)
                _uiState.value = UiState.Success(data, risk)
            } else {
                _uiState.value = UiState.Error("Error de conectividad o datos no encontrados en la nube.")
            }
        }
    }
}