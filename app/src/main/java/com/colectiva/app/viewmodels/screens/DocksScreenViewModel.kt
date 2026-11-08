package com.colectiva.app.viewmodels.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.services.classic.DockService
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DocksUiState(
    val loading: Boolean = false,
    val query: String = "",
    val docks: List<Dock> = emptyList(),
    val showBookmarks: Boolean = false,
    val page: Int = 0,
    val hasMore: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class DocksScreenViewModel @Inject constructor(
    private val dockService: DockService
) : ViewModel() {
    private val _uiState = MutableStateFlow(DocksUiState(loading = true))
    val uiState: StateFlow<DocksUiState> = _uiState.asStateFlow()
    private val _bookmarkMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val bookmarkMessages = _bookmarkMessages.asSharedFlow()

    init {
        search()
    }

    fun setQuery(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
    }

    fun search() {
        _uiState.value = _uiState.value.copy(
            docks = emptyList(),
            page = 0,
            hasMore = true,
            showBookmarks = false
        )
        loadPage()
    }

    fun loadMore() {
        if (!_uiState.value.loading && _uiState.value.hasMore && !_uiState.value.showBookmarks) {
            loadPage()
        }
    }

    private fun loadPage() {
        val current = _uiState.value
        val query = current.query
        val requestedPage = current.page
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null, showBookmarks = false)
            dockService.search(query, requestedPage, 20)
                .ok { page ->
                    val hasNext = page.pageable?.let {
                        it.number + 1 < it.totalPages
                    } ?: false
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        docks = _uiState.value.docks + page.content,
                        page = requestedPage + 1,
                        hasMore = hasNext
                    )
                }
                .noContent {
                    _uiState.value = _uiState.value.copy(loading = false, hasMore = false)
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

    fun showBookmarks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true, error = null, showBookmarks = true)
            try {
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    docks = dockService.getBookmarks(),
                    page = 0,
                    hasMore = false
                )
            } catch (ex: Exception) {
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    error = ex.message ?: "No se pudieron cargar los favoritos."
                )
            }
        }
    }

    fun toggleBookmark(dock: Dock) {
        viewModelScope.launch {
            try {
                if (dock.isBookmarked) dockService.deleteBookmark(dock.id)
                else dockService.bookmark(dock.id)

                _bookmarkMessages.emit(
                    if (dock.isBookmarked) "Se quitó de favoritos"
                    else "Se agregó a favoritos"
                )

                if (_uiState.value.showBookmarks) {
                    showBookmarks()
                } else {
                    _uiState.value = _uiState.value.copy(
                        docks = _uiState.value.docks.map {
                            if (it.id == dock.id) it.copy(isBookmarked = !dock.isBookmarked) else it
                        }
                    )
                }
            } catch (ex: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = ex.message ?: "No se pudo actualizar el favorito."
                )
            }
        }
    }
}
