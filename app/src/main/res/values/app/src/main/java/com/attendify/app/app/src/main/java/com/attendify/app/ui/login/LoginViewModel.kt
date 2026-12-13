package com.attendify.app.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.attendify.app.domain.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val role: UserRole = UserRole.ADMIN,
    val identifier: String = "",
    val password: String = "",
    val showPassword: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

class LoginViewModel : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onRoleChange(role: UserRole) = _state.update { it.copy(role = role, error = null) }
    fun onIdentifierChange(v: String) = _state.update { it.copy(identifier = v, error = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, error = null) }
    fun toggleShowPassword() = _state.update { it.copy(showPassword = !it.showPassword) }

    /** PLACEHOLDER login. Real Supabase authentication arrives in Phase 6. */
    fun submit(onSuccess: (UserRole) -> Unit) {
        val s = _state.value
        if (s.isLoading) return
        if (s.identifier.isBlank() || s.password.isBlank()) {
            _state.update { it.copy(error = "Please fill in all fields.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            delay(700)
            _state.update { it.copy(isLoading = false) }
            onSuccess(s.role)
        }
    }
}