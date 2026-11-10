package com.colectiva.app.views.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.colectiva.app.models.classic.Via
import com.colectiva.app.viewmodels.screens.ViaDetailScreenViewModel
import com.colectiva.app.viewmodels.screens.ViaDetailUiState
import java.text.DateFormat

@Composable
fun ViaDetailScreen(
    onBack: () -> Unit,
    viewModel: ViaDetailScreenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TextButton(onClick = onBack) {
            Text("Volver")
        }

        when (val state = uiState) {
            ViaDetailUiState.Loading -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
            is ViaDetailUiState.Error -> Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = state.message)
            }
            is ViaDetailUiState.Loaded -> ViaPropertiesList(
                via = state.via,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ViaPropertiesList(via: Via, modifier: Modifier = Modifier) {
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
    val properties = buildList {
        add("Nombre" to via.name)
        add("Categoría" to via.prettyCategory)
        via.createdAt?.let { add("Creado" to dateFormat.format(it)) }
        via.updatedAt?.let { add("Actualizado" to dateFormat.format(it)) }
        via.lastRetrieved?.let { add("Última recuperación" to dateFormat.format(it)) }
        via.deletedAt?.let { add("Eliminado" to dateFormat.format(it)) }
        add("Origen" to if (via.isFromLocal) "Base de datos local" else "Internet")
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(properties.size) { index ->
            val (label, value) = properties[index]
            ListItem(
                headlineContent = { Text(label) },
                supportingContent = { Text(value) }
            )
        }
    }
}
