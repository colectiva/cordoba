package com.colectiva.app.views.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.colectiva.app.core.samples.dockZafiro
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.models.classic.getPrettyLongName
import com.colectiva.app.viewmodels.screens.DockDetailScreenViewModel
import com.colectiva.app.viewmodels.screens.DockDetailUiState
import java.text.DateFormat

import kotlin.math.abs

fun Double.toDMS(isLatitude: Boolean): String {
    val absolute = abs(this)
    val degrees = absolute.toInt()
    val minutesDecimal = (absolute - degrees) * 60
    val minutes = minutesDecimal.toInt()
    val seconds = ((minutesDecimal - minutes) * 60)

    val direction = if (isLatitude) {
        if (this >= 0) "N" else "S"
    } else {
        if (this >= 0) "E" else "W"
    }

    // Formato con 1 decimal en segundos (ej: 35º 25' 25.4" N) o usa .toInt() si prefieres enteros
    return String.format("%d° %d' %.1f\" %s", degrees, minutes, seconds, direction)
}

@Composable
fun DockDetailScreen(
    onBack: () -> Unit,
    onBookmarkMessage: (String) -> Unit,
    viewModel: DockDetailScreenViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(viewModel) {
        viewModel.bookmarkMessages.collect(onBookmarkMessage)
    }
    Column(modifier = Modifier.fillMaxSize()) {
        when (val current = state) {
            DockDetailUiState.Loading -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
            is DockDetailUiState.Error -> Text(
                text = current.message,
                modifier = Modifier.padding(16.dp)
            )
            is DockDetailUiState.Loaded -> DockPropertiesList(
                dock = current.dock,
                onBookmarkClick = { viewModel.toggleBookmark(current.dock) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable fun DockHeader(
    modifier: Modifier = Modifier,
    dock: Dock,
    onBookmarkClick: () -> Unit,
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f).padding(16.dp)) {
            Text(
                text = dock.name,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = dock.type.getPrettyLongName(),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = dock.via?.prettyName ?: dock.viaId?.toString() ?: "",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Column(modifier = Modifier.wrapContentWidth().padding(16.dp)) {
            IconButton(onClick = onBookmarkClick) {
                Icon(
                    imageVector = if (dock.isBookmarked) Icons.Filled.Star else Icons.Outlined.Star,
                    contentDescription = if (dock.isBookmarked) "Eliminar de favoritos" else "Añadir a favoritos"
                )
            }
        }
    }
}

@Composable
private fun DockPropertiesList(
    dock: Dock,
    onBookmarkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
    val properties = buildList {
        add("Ubicación" to "${dock.latitude.toDMS(isLatitude = true)}, ${dock.longitude.toDMS(isLatitude = false)}")
        dock.distance?.let { add("Distancia" to dock.prettyDistance) }
        dock.createdAt?.let { add("Creado" to dateFormat.format(it)) }
        dock.updatedAt?.let { add("Actualizado" to dateFormat.format(it)) }
        dock.savedAt?.let { add("Guardado localmente" to dateFormat.format(it)) }
        dock.lastRetrieved?.let { add("Última recuperación" to dateFormat.format(it)) }
        add("Origen" to if (dock.isFromLocal) "Este dispositivo" else "Internet")
    }

    LazyColumn(modifier = modifier.fillMaxWidth()) {
        item("title") {
            DockHeader(dock = dock, onBookmarkClick = onBookmarkClick)
        }
        items(properties.size) { index ->
            val (label, value) = properties[index]
            ListItem(
                headlineContent = { Text(label) },
                supportingContent = { Text(value) },
                modifier = Modifier.background(Color.Transparent)
            )
        }
    }
}


@Composable
@Preview
fun DockScreen__Preview() {
    DockPropertiesList(dock = dockZafiro, onBookmarkClick = {}, modifier = Modifier)
}