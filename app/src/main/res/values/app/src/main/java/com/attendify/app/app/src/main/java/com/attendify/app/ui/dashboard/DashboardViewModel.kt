package com.attendify.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendify.app.data.DemoDashboardRepository
import com.attendify.app.domain.model.DashboardStats
import com.attendify.app.ui.common.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel : ViewModel() {
    private val _state = MutableStateFlow<UiState<DashboardStats>>(UiState.Loading)
    val state: StateFlow<UiState<DashboardStats>> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.value = UiState.Loading
        viewModelScope.launch {
            _state.value = try {
                UiState.Success(DemoDashboardRepository.load())
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Something went wrong.")
            }
        }
    }
}