package com.colectiva.app.viewmodels.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.services.classic.DockService
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope

@HiltViewModel
class TripQueryScreenViewModel @Inject constructor(
    private val dockService: DockService
) : ViewModel() {
    var originDock by mutableStateOf<Dock?>(null)
        private set

    var destinationDock by mutableStateOf<Dock?>(null)
        private set
    private var initialDestinationRequested = false

    fun updateOriginDock(dock: Dock?) {
        originDock = dock
    }

    fun updateDestinationDock(dock: Dock?) {
        destinationDock = dock
    }

    fun loadInitialDestination(id: Int) {
        if (initialDestinationRequested || destinationDock != null) return
        initialDestinationRequested = true
        viewModelScope.launch {
            dockService.find(id)
                .ok { destinationDock = it }
                .runAsync()
        }
    }

    fun swapDocks() {
        val currentOrigin = originDock
        originDock = destinationDock
        destinationDock = currentOrigin
    }
}
