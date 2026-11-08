package com.colectiva.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults.DecorationBox
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.viewmodels.DockSelectorViewModel

fun dockSelectionResultKey(key: String) = "dock_selection_$key"

/**
 * [key] debe ser �nico por selector en la misma pantalla: identifica tanto su ViewModel
 * como el resultado que devuelve la pantalla de b�squeda.
 */
@Composable
fun DockSelector(
    key: String,
    value: Dock?,
    onValueChange: (Dock?) -> Unit,
    findNearestDefault: Boolean,
    onOpenPicker: (key: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DockSelectorViewModel = hiltViewModel(key = key),
    showBorders: Boolean = true
) {
    val backStackEntry = LocalViewModelStoreOwner.current as? NavBackStackEntry
    val resultKey = dockSelectionResultKey(key)

    if (backStackEntry != null) {
        val pickedId by backStackEntry.savedStateHandle
            .getStateFlow<Int?>(resultKey, null)
            .collectAsState()
        LaunchedEffect(pickedId) {
            pickedId?.let {
                viewModel.selectById(it, onValueChange)
                backStackEntry.savedStateHandle.remove<Int>(resultKey)
            }
        }
    }

    LaunchedEffect(value) {
        viewModel.select(value)
    }

    LaunchedEffect(findNearestDefault) {
        if (findNearestDefault) viewModel.findNearestIfNeeded(onValueChange)
    }

    DockSelector(
        selectedDock = value,
        isLoading = viewModel.loading,
        findNearestDefault = findNearestDefault,
        onClick = { onOpenPicker(key) },
        modifier = modifier,
        showBorders = showBorders
    )
}

@Composable
fun DockSelector(
    selectedDock: Dock?,
    isLoading: Boolean,
    findNearestDefault: Boolean,
    onClick: () -> Unit, // Para disparar la navegación
    modifier: Modifier = Modifier,
    placeholder: String = "Selecionar muelle",
    showBorders: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }

    val textColor = when {
        isLoading -> Color.Gray
        selectedDock != null -> MaterialTheme.colorScheme.onSurface
        findNearestDefault -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val displayText = when {
        isLoading -> "Buscando muelle más cercano..."
        selectedDock != null -> selectedDock.name
        else -> placeholder
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.extraSmall,
        color = Color.Transparent,
        border = if(showBorders) androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ) else null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = displayText,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
@Composable @Preview
fun DockSelector__Preview() {
    Box(modifier = Modifier.padding(8.dp)) {
        DockSelector(
            selectedDock = null,
            isLoading = false,
            findNearestDefault = true,
            onClick = {}
        )
    }
}