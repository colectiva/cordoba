package com.colectiva.app.viewmodels.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.colectiva.app.models.classic.Dock
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TripQueryScreenViewModel @Inject constructor() : ViewModel() {
    var originDock by mutableStateOf<Dock?>(null)
        private set

    var destinationDock by mutableStateOf<Dock?>(null)
        private set

    fun updateOriginDock(dock: Dock?) {
        originDock = dock
    }

    fun updateDestinationDock(dock: Dock?) {
        destinationDock = dock
    }

    fun swapDocks() {
        val currentOrigin = originDock
        originDock = destinationDock
        destinationDock = currentOrigin
    }
}
