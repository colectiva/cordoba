package com.colectiva.app.viewmodels.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.services.classic.DockService
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class DockPickerUiState(
    val query: String = "",
    val loading: Boolean = false,
    val docks: List<Dock> = emptyList(),
    val error: String? = null,
    val loaded: Boolean = false,
    val recentIds: Set<Int> = emptySet()
)

@OptIn(FlowPreview::class)
@HiltViewModel
class DockPickerViewModel @Inject constructor(
    private val dockService: DockService
) : ViewModel() {
    companion object {
        const val DEBOUNCE_MS = 1000L
        private const val PAGE_SIZE = 30
    }

    private val _uiState = MutableStateFlow(DockPickerUiState(loading = true))
    val uiState: StateFlow<DockPickerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState
                .map { it.query }
                .distinctUntilChanged()
                .debounce { if (it.isEmpty() && !_uiState.value.loaded) 0L else DEBOUNCE_MS }
                .collectLatest { search(it) }
        }
    }

    fun setQuery(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
    }

    private suspend fun search(query: String) {
        _uiState.value = _uiState.value.copy(loading = true, error = null)
        if (query.trim().isEmpty()) {
            runCatching { dockService.getRecent(PAGE_SIZE) }
                .onSuccess { recent ->
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        loaded = true,
                        docks = recent,
                        recentIds = recent.mapTo(mutableSetOf(), Dock::id)
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        loaded = true,
                        error = error.message ?: "No se pudieron cargar los muelles recientes."
                    )
                }
            return
        }
        dockService.search(query.trim(), 0, PAGE_SIZE)
            .ok { page ->
                _uiState.value = _uiState.value.copy(loading = false, loaded = true, docks = page.content)
            }
            .noContent {
                _uiState.value = _uiState.value.copy(loading = false, loaded = true, docks = emptyList())
            }
            .fatalError { error ->
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    error = error.message ?: "No se pudieron cargar los muelles."
                )
            }
            .runAsync()
    }
}
