package com.aprop.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aprop.core.ApiResult
import com.aprop.network.dto.NetRubro
import com.aprop.repository.RubrosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class RubrosUiState {
    object Loading : RubrosUiState()
    data class Data(val rubros: List<NetRubro>) : RubrosUiState()
    data class Error(val message: String) : RubrosUiState()
    object Idle : RubrosUiState()
}

class RubrosViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = RubrosRepository()

    private val _state = MutableStateFlow<RubrosUiState>(RubrosUiState.Idle)
    val state: StateFlow<RubrosUiState> = _state

    fun loadRubros() {
        _state.value = RubrosUiState.Loading
        viewModelScope.launch {
            repo.getRubros().collect { result ->
                when (result) {
                    is ApiResult.Loading -> _state.value = RubrosUiState.Loading
                    is ApiResult.Success -> _state.value = RubrosUiState.Data(result.data)
                    is ApiResult.Error -> _state.value = RubrosUiState.Error(result.message)
                }
            }
        }
    }
}
