package com.colectiva.app.viewmodels.screens

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colectiva.app.models.classic.BranchDto
import com.colectiva.app.models.classic.Company
import com.colectiva.app.models.classic.RouteDto
import com.colectiva.app.repositories.local.BranchLocalRepository
import com.colectiva.app.repositories.local.CompanyLocalRepository
import com.colectiva.app.repositories.local.RouteLocalRepository
import com.colectiva.app.repositories.local.ScheduleLocalRepository
import com.colectiva.app.views.core.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class CatalogListState<T>(
    val loading: Boolean = true,
    val items: List<T> = emptyList(),
    val error: String? = null
)

data class CatalogDetailState<T>(
    val loading: Boolean = true,
    val item: T? = null,
    val relatedCount: Int = 0,
    val error: String? = null
)

@HiltViewModel
class CompanyScreenViewModel @Inject constructor(
    repository: CompanyLocalRepository
) : ViewModel() {
    private val _state = MutableStateFlow(CatalogListState<Company>())
    val state: StateFlow<CatalogListState<Company>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAll()
                .catch { error -> _state.value = CatalogListState(false, error = error.message ?: "No se pudieron cargar las empresas.") }
                .collect { _state.value = CatalogListState(false, it) }
        }
    }
}

@HiltViewModel
class RouteScreenViewModel @Inject constructor(
    repository: RouteLocalRepository
) : ViewModel() {
    private val _state = MutableStateFlow(CatalogListState<RouteDto>())
    val state: StateFlow<CatalogListState<RouteDto>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAll()
                .catch { error -> _state.value = CatalogListState(false, error = error.message ?: "No se pudieron cargar los recorridos.") }
                .collect { _state.value = CatalogListState(false, it) }
        }
    }
}

@HiltViewModel
class BranchScreenViewModel @Inject constructor(
    repository: BranchLocalRepository
) : ViewModel() {
    private val _state = MutableStateFlow(CatalogListState<BranchDto>())
    val state: StateFlow<CatalogListState<BranchDto>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAll()
                .catch { error -> _state.value = CatalogListState(false, error = error.message ?: "No se pudieron cargar las sucursales.") }
                .collect { _state.value = CatalogListState(false, it) }
        }
    }
}

@HiltViewModel
class CompanyDetailScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CompanyLocalRepository
) : ViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[Screen.CompanyDetail.argumentName])
    private val _state = MutableStateFlow(CatalogDetailState<Company>())
    val state: StateFlow<CatalogDetailState<Company>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = CatalogDetailState(loading = false, item = repository.getById(id))
        }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.delete(id)
                onDeleted()
            } catch (error: Exception) {
                _state.value = _state.value.copy(error = error.message ?: "No se pudo eliminar la empresa.")
            }
        }
    }
}

@HiltViewModel
class RouteDetailScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val routes: RouteLocalRepository,
    private val schedules: ScheduleLocalRepository
) : ViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[Screen.RouteDetail.argumentName])
    private val _state = MutableStateFlow(CatalogDetailState<RouteDto>())
    val state: StateFlow<CatalogDetailState<RouteDto>> = _state.asStateFlow()

    init {
        refresh()
    }

    fun deleteSchedules() {
        viewModelScope.launch {
            try {
                routes.deleteSchedules(id)
                refresh()
            } catch (error: Exception) {
                _state.value = _state.value.copy(error = error.message ?: "No se pudieron borrar los horarios.")
            }
        }
    }

    fun deleteRoute(onDeleted: () -> Unit) {
        viewModelScope.launch {
            try {
                routes.delete(id)
                onDeleted()
            } catch (error: Exception) {
                _state.value = _state.value.copy(error = error.message ?: "No se pudo borrar el recorrido.")
            }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            try {
                val route = routes.getById(id)
                val scheduleCount = schedules.getAll().count { it.route?.id == id }
                _state.value = CatalogDetailState(false, route, scheduleCount)
            } catch (error: Exception) {
                _state.value = CatalogDetailState(false, error = error.message ?: "No se pudo cargar el recorrido.")
            }
        }
    }
}

@HiltViewModel
class BranchDetailScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: BranchLocalRepository
) : ViewModel() {
    private val id: Int = checkNotNull(savedStateHandle[Screen.BranchDetail.argumentName])
    private val _state = MutableStateFlow(CatalogDetailState<BranchDto>())
    val state: StateFlow<CatalogDetailState<BranchDto>> = _state.asStateFlow()

    init {
        refresh()
    }

    fun deleteRoutes() {
        viewModelScope.launch {
            try {
                repository.deleteRoutes(id)
                refresh()
            } catch (error: Exception) {
                _state.value = _state.value.copy(error = error.message ?: "No se pudieron borrar los recorridos.")
            }
        }
    }

    fun deleteBranch(onDeleted: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteRoutes(id)
                repository.delete(id)
                onDeleted()
            } catch (error: Exception) {
                _state.value = _state.value.copy(error = error.message ?: "No se pudo eliminar la sucursal.")
            }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            try {
                _state.value = CatalogDetailState(false, repository.getById(id))
            } catch (error: Exception) {
                _state.value = CatalogDetailState(false, error = error.message ?: "No se pudo cargar la sucursal.")
            }
        }
    }
}
