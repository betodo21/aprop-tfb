package com.aprop.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aprop.network.dto.NetDisponibilidadCreateRequest
import com.aprop.network.dto.NetDisponibilidadItem
import com.aprop.network.dto.NetDisponibilidadUpdateRequest
import com.aprop.repository.DisponibilidadRepository
import kotlinx.coroutines.launch

data class DisponibilidadUiState(
    val isLoading: Boolean = false,
    val items: List<NetDisponibilidadItem> = emptyList(),
    val error: String? = null,
    val message: String? = null
)

class DisponibilidadViewModel : ViewModel() {

    private val repo = DisponibilidadRepository()

    private val _uiState = MutableLiveData(DisponibilidadUiState())
    val uiState: LiveData<DisponibilidadUiState> = _uiState

    fun clearMessage() {
        _uiState.value = _uiState.value?.copy(message = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value?.copy(error = null)
    }

    fun cargarDisponibilidad(email: String) {
        _uiState.value = _uiState.value?.copy(
            isLoading = true,
            error = null,
            message = null
        )

        viewModelScope.launch {
            repo.getDisponibilidad(email)
                .onSuccess { list ->
                    _uiState.postValue(
                        DisponibilidadUiState(
                            isLoading = false,
                            items = list,
                            error = null,
                            message = null
                        )
                    )
                }
                .onFailure { e ->
                    _uiState.postValue(
                        _uiState.value?.copy(
                            isLoading = false,
                            error = e.message ?: "Error al cargar disponibilidad"
                        )
                    )
                }
        }
    }

    fun crearDisponibilidad(req: NetDisponibilidadCreateRequest) {
        _uiState.value = _uiState.value?.copy(
            isLoading = true,
            error = null,
            message = null
        )

        viewModelScope.launch {
            repo.createDisponibilidad(req)
                .onSuccess { msg ->
                    // Recargamos la lista
                    repo.getDisponibilidad(req.email)
                        .onSuccess { list ->
                            _uiState.postValue(
                                DisponibilidadUiState(
                                    isLoading = false,
                                    items = list,
                                    error = null,
                                    message = msg
                                )
                            )
                        }
                        .onFailure { e ->
                            _uiState.postValue(
                                DisponibilidadUiState(
                                    isLoading = false,
                                    items = emptyList(),
                                    error = e.message,
                                    message = msg
                                )
                            )
                        }
                }
                .onFailure { e ->
                    _uiState.postValue(
                        _uiState.value?.copy(
                            isLoading = false,
                            error = e.message ?: "Error al crear disponibilidad"
                        )
                    )
                }
        }
    }

    fun actualizarDisponibilidad(req: NetDisponibilidadUpdateRequest) {
        _uiState.value = _uiState.value?.copy(
            isLoading = true,
            error = null,
            message = null
        )

        viewModelScope.launch {
            repo.updateDisponibilidad(req)
                .onSuccess { msg ->
                    repo.getDisponibilidad(req.email)
                        .onSuccess { list ->
                            _uiState.postValue(
                                DisponibilidadUiState(
                                    isLoading = false,
                                    items = list,
                                    error = null,
                                    message = msg
                                )
                            )
                        }
                        .onFailure { e ->
                            _uiState.postValue(
                                DisponibilidadUiState(
                                    isLoading = false,
                                    items = emptyList(),
                                    error = e.message,
                                    message = msg
                                )
                            )
                        }
                }
                .onFailure { e ->
                    _uiState.postValue(
                        _uiState.value?.copy(
                            isLoading = false,
                            error = e.message ?: "Error al actualizar disponibilidad"
                        )
                    )
                }
        }
    }

    fun eliminarDisponibilidad(email: String, id: Int) {
        _uiState.value = _uiState.value?.copy(
            isLoading = true,
            error = null,
            message = null
        )

        viewModelScope.launch {
            repo.deleteDisponibilidad(email, id)
                .onSuccess { msg ->
                    repo.getDisponibilidad(email)
                        .onSuccess { list ->
                            _uiState.postValue(
                                DisponibilidadUiState(
                                    isLoading = false,
                                    items = list,
                                    error = null,
                                    message = msg
                                )
                            )
                        }
                        .onFailure { e ->
                            _uiState.postValue(
                                DisponibilidadUiState(
                                    isLoading = false,
                                    items = emptyList(),
                                    error = e.message,
                                    message = msg
                                )
                            )
                        }
                }
                .onFailure { e ->
                    _uiState.postValue(
                        _uiState.value?.copy(
                            isLoading = false,
                            error = e.message ?: "Error al eliminar disponibilidad"
                        )
                    )
                }
        }
    }
}
