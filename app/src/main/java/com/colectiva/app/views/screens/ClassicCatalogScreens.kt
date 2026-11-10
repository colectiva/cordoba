package com.colectiva.app.views.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.colectiva.app.models.classic.BranchDto
import com.colectiva.app.models.classic.Company
import com.colectiva.app.models.classic.RouteDto
import com.colectiva.app.viewmodels.screens.BranchDetailScreenViewModel
import com.colectiva.app.viewmodels.screens.BranchScreenViewModel
import com.colectiva.app.viewmodels.screens.CatalogDetailState
import com.colectiva.app.viewmodels.screens.CatalogListState
import com.colectiva.app.viewmodels.screens.CompanyScreenViewModel
import com.colectiva.app.viewmodels.screens.CompanyDetailScreenViewModel
import com.colectiva.app.viewmodels.screens.RouteDetailScreenViewModel
import com.colectiva.app.viewmodels.screens.RouteScreenViewModel
import java.text.DateFormat

@Composable
fun CompanyScreen(
    onCompanyClick: (Company) -> Unit,
    viewModel: CompanyScreenViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    CatalogList(
        title = "Empresas",
        state = state,
        key = { it.id.toString() },
        label = { it.name },
        supporting = { listOfNotNull(it.phone, it.website).joinToString(" · ") },
        onClick = onCompanyClick
    )
}

@Composable
fun RouteScreen(
    onRouteClick: (RouteDto) -> Unit,
    viewModel: RouteScreenViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    CatalogList(
        title = "Recorridos",
        state = state,
        key = { it.id.toString() },
        label = { it.name },
        supporting = { it.branch?.name ?: it.description.orEmpty() },
        onClick = onRouteClick
    )
}

@Composable
fun BranchScreen(
    onBranchClick: (BranchDto) -> Unit,
    viewModel: BranchScreenViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    CatalogList(
        title = "Sucursales",
        state = state,
        key = { it.id.toString() },
        label = { it.name },
        supporting = { listOfNotNull(it.company?.name, it.departureTime.toString()).joinToString(" · ") },
        onClick = onBranchClick
    )
}

@Composable
private fun <T> CatalogList(
    title: String,
    state: CatalogListState<T>,
    key: (T) -> String,
    label: (T) -> String,
    supporting: (T) -> String,
    onClick: (T) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(title, modifier = Modifier.padding(vertical = 8.dp))
        when {
            state.loading -> CatalogLoading()
            state.error != null -> Text(requireNotNull(state.error), modifier = Modifier.padding(12.dp))
            state.items.isEmpty() -> Text("No hay registros guardados.", modifier = Modifier.padding(12.dp))
            else -> LazyColumn {
                items(state.items, key = key) { item ->
                    ListItem(
                        headlineContent = { Text(label(item)) },
                        supportingContent = { supporting(item).takeIf(String::isNotBlank)?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth().clickable { onClick(item) },
                        trailingContent = { Text("›") }
                    )
                }
            }
        }
    }
}

@Composable
fun CompanyDetailScreen(
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: CompanyDetailScreenViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var confirmDelete by remember { mutableStateOf(false) }
    DetailLayout(onBack = onBack) {
        when {
            state.loading -> CatalogLoading()
            state.error != null -> Text(requireNotNull(state.error), modifier = Modifier.padding(12.dp))
            state.item == null -> Text("No se encontró la empresa guardada.")
            else -> {
                val company = requireNotNull(state.item)
                val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                Property("Nombre", company.name)
                Property("Teléfono", company.phone)
                Property("Sitio web", company.website)
                company.createdAt?.let { Property("Creada", dateFormat.format(it)) }
                company.updatedAt?.let { Property("Actualizada", dateFormat.format(it)) }
                Button(onClick = { confirmDelete = true }) { Text("Eliminar empresa local") }
            }
        }
    }
    if (confirmDelete) {
        ConfirmDeleteDialog(
            message = "Se eliminará esta empresa de la base local.",
            onDismiss = { confirmDelete = false },
            onConfirm = { confirmDelete = false; viewModel.delete(onDeleted) }
        )
    }
}

@Composable
fun RouteDetailScreen(
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: RouteDetailScreenViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var confirmDeleteRoute by remember { mutableStateOf(false) }
    DetailLayout(onBack = onBack) {
        when {
            state.loading -> CatalogLoading()
            state.error != null -> Text(requireNotNull(state.error), modifier = Modifier.padding(12.dp))
            state.item == null -> Text("No se encontró el recorrido guardado.")
            else -> {
                val route = requireNotNull(state.item)
                val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                Property("Nombre", route.name)
                Property("Descripción", route.description)
                Property("Rama", route.branch?.name)
                Property("Empresa", route.branch?.company?.name)
                Property("Original", if (route.original) "Sí" else "No")
                route.createdAt?.let { Property("Creado", dateFormat.format(it)) }
                route.updatedAt?.let { Property("Actualizado", dateFormat.format(it)) }
                Property("Horarios locales", state.relatedCount.toString())
                Button(onClick = viewModel::deleteSchedules) { Text("Borrar horarios") }
                Button(onClick = { confirmDeleteRoute = true }) { Text("Borrar recorrido") }
            }
        }
    }
    if (confirmDeleteRoute) {
        ConfirmDeleteDialog(
            message = "Se borrarán los horarios y el recorrido guardados localmente.",
            onDismiss = { confirmDeleteRoute = false },
            onConfirm = { confirmDeleteRoute = false; viewModel.deleteRoute(onDeleted) }
        )
    }
}

@Composable
fun BranchDetailScreen(
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: BranchDetailScreenViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var confirmDeleteRoutes by remember { mutableStateOf(false) }
    var confirmDeleteBranch by remember { mutableStateOf(false) }
    DetailLayout(onBack = onBack) {
        when {
            state.loading -> CatalogLoading()
            state.error != null -> Text(requireNotNull(state.error), modifier = Modifier.padding(12.dp))
            state.item == null -> Text("No se encontró la sucursal guardada.")
            else -> {
                val branch = requireNotNull(state.item)
                val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                Property("Nombre", branch.name)
                Property("Empresa", branch.company?.name)
                Property("Disponibilidad", branch.availability)
                Property("Muelle de salida", branch.departureDock?.name)
                Property("Horario de salida", branch.departureTime.toString())
                branch.createdAt?.let { Property("Creada", dateFormat.format(it)) }
                branch.updatedAt?.let { Property("Actualizada", dateFormat.format(it)) }
                branch.deletedAt?.let { Property("Eliminada", dateFormat.format(it)) }
                Text("Recorridos asociados")
                if (branch.routes.orEmpty().isEmpty()) {
                    Text("No hay recorridos guardados para esta rama.")
                } else {
                    branch.routes.orEmpty().forEach { route ->
                        ListItem(
                            headlineContent = { Text(route.name) },
                            supportingContent = { route.description?.let { Text(it) } }
                        )
                    }
                }
                Button(onClick = { confirmDeleteRoutes = true }) {
                    Text("Borrar todos los recorridos locales")
                }
                Button(onClick = { confirmDeleteBranch = true }) { Text("Eliminar sucursal local") }
            }
        }
    }
    if (confirmDeleteRoutes) {
        ConfirmDeleteDialog(
            message = "Se borrarán todos los recorridos y sus horarios locales asociados a esta rama.",
            onDismiss = { confirmDeleteRoutes = false },
            onConfirm = { confirmDeleteRoutes = false; viewModel.deleteRoutes() }
        )
    }
    if (confirmDeleteBranch) {
        ConfirmDeleteDialog(
            message = "Se borrarán la sucursal, sus recorridos y los horarios asociados de la base local.",
            onDismiss = { confirmDeleteBranch = false },
            onConfirm = { confirmDeleteBranch = false; viewModel.deleteBranch(onDeleted) }
        )
    }
}

@Composable
private fun DetailLayout(onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TextButton(onClick = onBack) { Text("Volver") }
        content()
    }
}

@Composable
private fun ColumnScope.Property(label: String, value: String?) {
    if (!value.isNullOrBlank()) {
        ListItem(
            headlineContent = { Text(label) },
            supportingContent = { Text(value) }
        )
    }
}

@Composable
private fun CatalogLoading() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ConfirmDeleteDialog(
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirmar eliminación") },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
