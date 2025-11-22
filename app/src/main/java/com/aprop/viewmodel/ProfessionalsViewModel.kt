package com.aprop.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aprop.core.ApiResult
import com.aprop.network.dto.NetProfessional
import com.aprop.repository.ProfessionalsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ProfessionalsUiState {
    object Idle : ProfessionalsUiState()
    object Loading : ProfessionalsUiState()
    data class Data(val list: List<NetProfessional>) : ProfessionalsUiState()
    data class Error(val message: String) : ProfessionalsUiState()
}

class ProfessionalsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ProfessionalsRepository()

    private val _state = MutableStateFlow<ProfessionalsUiState>(ProfessionalsUiState.Idle)
    val state: StateFlow<ProfessionalsUiState> = _state

    fun load(rubroId: Int) {
        _state.value = ProfessionalsUiState.Loading
        viewModelScope.launch {
            repo.getByRubro(rubroId).collect { res ->
                when (res) {
                    is ApiResult.Loading -> _state.value = ProfessionalsUiState.Loading
                    is ApiResult.Success -> _state.value = ProfessionalsUiState.Data(res.data)
                    is ApiResult.Error -> _state.value = ProfessionalsUiState.Error(res.message)
                }
            }
        }
    }
}
