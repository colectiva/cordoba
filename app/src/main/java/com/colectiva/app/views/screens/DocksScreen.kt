package com.colectiva.app.views.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic // Opcional, por si querés poner el ícono de la derecha
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.ui.lists.dock.DockListItem
import com.colectiva.app.viewmodels.screens.DocksScreenViewModel

@Composable
fun DocksScreen(
    onBack: () -> Unit = {}, // <-- Agregado para el botón de atrás
    onDockClick: (Dock) -> Unit,
    onBookmarkMessage: (String) -> Unit,
    viewModel: DocksScreenViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.bookmarkMessages.collect(onBookmarkMessage)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp) // Margen general para que la barra no pegue contra los bordes de la pantalla
    ) {
        // --- BARRA TIPO PÍLDORA (Buscador + Botón Atrás) ---
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape, // Hace que los bordes sean completamente redondeados como una píldora
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), // Color de fondo sutil
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Botón de Atrás
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // 2. Campo de texto limpio integrado en la píldora usando BasicTextField
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (state.query.isEmpty()) {
                        Text(
                            text = "Search here", // O "Buscar muelles..."
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    BasicTextField(
                        value = state.query,
                        onValueChange = viewModel::setQuery,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 3. Ícono derecho (ej: Micrófono o acción rápida, opcional)
                IconButton(onClick = { /* Acción opcional o dejar vacío */ }) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "Voz",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Botones secundarios (Buscar / Favoritos)
        Row(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = viewModel::search) {
                Text("Buscar")
            }
            Button(onClick = viewModel::showBookmarks) {
                Text("Favoritos")
            }
        }

        state.error?.let { message ->
            Text(message, modifier = Modifier.padding(8.dp))
        }

        if (state.loading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            Column(modifier = Modifier.weight(1f)) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(state.docks, key = Dock::id) { dock ->
                        DockListItem(
                            dock = dock,
                            onClick = onDockClick,
                            onBookmarkClick = viewModel::toggleBookmark
                        )
                    }
                }
                if (state.hasMore && !state.showBookmarks) {
                    Button(
                        onClick = viewModel::loadMore,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Cargar más")
                    }
                }
            }
        }
    }
}