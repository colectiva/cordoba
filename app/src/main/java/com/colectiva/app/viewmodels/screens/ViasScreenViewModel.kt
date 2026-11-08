package com.colectiva.app.viewmodels.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colectiva.app.core.Paginator
import com.colectiva.app.core.PaginatorPolicy
import com.colectiva.app.models.api.Page
import com.colectiva.app.models.classic.Via
import com.colectiva.app.services.classic.ViaService
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ViasUiState {
    object Loading : ViasUiState
    data class Error(val message: String) : ViasUiState
}

@HiltViewModel
class ViasScreenViewModel @Inject constructor(
    private val viaService: ViaService
) : ViewModel() {

    private val _uiState = MutableStateFlow<ViasUiState>(ViasUiState.Loading)
    val uiState: StateFlow<ViasUiState> = _uiState.asStateFlow()
    val paginator : Paginator<Via> = Paginator<Via>()
        .loader { p, s ->
            var page: Page<Via> = Page<Via>();
            viaService.page(p, s)
                .ok {
                    page = it;
                }
                .runAsync()
            page
        }
        .pageSize(10)
        .policy(PaginatorPolicy.Append)

    init {
        loadVias()
    }

    fun loadVias() {
        viewModelScope.launch {
            _uiState.value = ViasUiState.Loading
            paginator.load()
        }
    }
}

