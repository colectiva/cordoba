package com.colectiva.app.viewmodels.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.services.classic.DockService
import com.colectiva.app.views.core.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DockDetailUiState {
    data object Loading : DockDetailUiState
    data class Loaded(val dock: Dock) : DockDetailUiState
    data class Error(val message: String) : DockDetailUiState
}

@HiltViewModel
class DockDetailScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val dockService: DockService
) : ViewModel() {
    private val dockId: Int = checkNotNull(savedStateHandle[Screen.DockDetail.argumentName])
    private val _uiState = MutableStateFlow<DockDetailUiState>(DockDetailUiState.Loading)
    val uiState: StateFlow<DockDetailUiState> = _uiState.asStateFlow()
    private val _bookmarkMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val bookmarkMessages = _bookmarkMessages.asSharedFlow()

    init {
        viewModelScope.launch {
            dockService.find(dockId)
                .ok { _uiState.value = DockDetailUiState.Loaded(it) }
                .noContent {
                    _uiState.value = DockDetailUiState.Error("No se encontró el muelle.")
                }
                .fatalError { error ->
                    _uiState.value = DockDetailUiState.Error(
                        error.message ?: "No se pudo cargar el muelle."
                    )
                }
                .runAsync()
        }
    }

    fun toggleBookmark(dock: Dock) {
        viewModelScope.launch {
            try {
                if (dock.isBookmarked) dockService.deleteBookmark(dock.id)
                else dockService.bookmark(dock.id)

                val updatedDock = dock.copy(isBookmarked = !dock.isBookmarked)
                _uiState.value = DockDetailUiState.Loaded(updatedDock)
                _bookmarkMessages.emit(
                    if (updatedDock.isBookmarked) "Se agregó a favoritos"
                    else "Se quitó de favoritos"
                )
            } catch (ex: Exception) {
                _bookmarkMessages.emit(
                    ex.message ?: "No se pudo actualizar el favorito."
                )
            }
        }
    }
}
