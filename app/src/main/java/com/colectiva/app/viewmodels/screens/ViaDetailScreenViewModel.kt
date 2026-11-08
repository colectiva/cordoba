package com.colectiva.app.viewmodels.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colectiva.app.models.classic.Via
import com.colectiva.app.services.classic.ViaService
import com.colectiva.app.views.core.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ViaDetailUiState {
    data object Loading : ViaDetailUiState
    data class Loaded(val via: Via) : ViaDetailUiState
    data class Error(val message: String) : ViaDetailUiState
}

@HiltViewModel
class ViaDetailScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val viaService: ViaService
) : ViewModel() {

    private val viaId: Int = checkNotNull(savedStateHandle[Screen.ViaDetail.argumentName])
    private val _uiState = MutableStateFlow<ViaDetailUiState>(ViaDetailUiState.Loading)
    val uiState: StateFlow<ViaDetailUiState> = _uiState.asStateFlow()

    init {
        loadVia()
    }

    private fun loadVia() {
        viewModelScope.launch {
            _uiState.value = ViaDetailUiState.Loading
            viaService.find(viaId)
                .ok { via -> _uiState.value = ViaDetailUiState.Loaded(via) }
                .fatalError { error ->
                    _uiState.value = ViaDetailUiState.Error(
                        error.message ?: "No se pudo cargar el registro."
                    )
                }
                .noContent {
                    _uiState.value = ViaDetailUiState.Error("No se encontró el registro.")
                }
                .runAsync()
        }
    }
}
