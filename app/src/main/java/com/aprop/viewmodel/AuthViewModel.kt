package com.aprop.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aprop.SessionManager
import com.aprop.core.ApiResult
import com.aprop.network.dto.NetAuthResponse
import com.aprop.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val data: NetAuthResponse) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = AuthRepository()

    private val _state = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val state: StateFlow<AuthUiState> = _state

    fun register(
        email: String,
        password: String,
        role: String,
        name: String?,
        phone: String?
    ) {
        _state.value = AuthUiState.Loading
        viewModelScope.launch {
            when (val res = repo.register(email, password, role, name, phone)) {
                is ApiResult.Success -> {
                    SessionManager.init(getApplication())
                    res.data.token?.let { token ->
                        val u = res.data.user
                        SessionManager.saveSession(
                            token = token,
                            role = u?.role,
                            email = u?.email,
                            userId = u?.id,
                            name = u?.name
                        )
                        SessionManager.saveUserEmail(u?.email)
                    }
                    _state.value = AuthUiState.Success(res.data)
                }
                is ApiResult.Error -> _state.value = AuthUiState.Error(res.message)
                is ApiResult.Loading -> Unit
            }
        }
    }

    fun login(email: String, password: String) {
        _state.value = AuthUiState.Loading
        viewModelScope.launch {
            when (val res = repo.login(email, password)) {
                is ApiResult.Success -> {
                    SessionManager.init(getApplication())
                    res.data.token?.let { token ->
                        val u = res.data.user
                        SessionManager.saveSession(
                            token = token,
                            role = u?.role,
                            email = u?.email,
                            userId = u?.id,
                            name = u?.name
                        )
                        SessionManager.saveUserEmail(u?.email)
                    }
                    _state.value = AuthUiState.Success(res.data)
                }
                is ApiResult.Error -> _state.value = AuthUiState.Error(res.message)
                is ApiResult.Loading -> Unit
            }
        }
    }

    fun logout() {
        SessionManager.init(getApplication())
        SessionManager.clear()
        _state.value = AuthUiState.Idle
    }
}
