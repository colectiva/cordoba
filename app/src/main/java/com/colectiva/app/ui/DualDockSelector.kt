package com.colectiva.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.colectiva.app.models.classic.Dock

@Composable
fun DualDockSelector(
    origin: Dock?,
    destination: Dock?,
    onOpenPicker: (String) -> Unit = {},
    onChange: (Dock, Dock) -> Unit = { _, _ -> }
) {
    val iconModifier = Modifier.padding(10.dp).size(24.dp)
    Row(
        modifier = Modifier
    ) {

        Column(
            modifier = Modifier,
        ) {

            Icon(
                modifier = iconModifier,
                imageVector = Icons.Outlined.Stop,
                contentDescription = "Origen"
            )

            Icon(
                modifier = iconModifier,
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = "Destino"
            )
        }
        Column(
            modifier = Modifier.weight(1f)
        ) {
            DockSelector(
                key = "trip-origin",
                value = origin,
                onValueChange = { selected ->
                    if (selected != null && destination != null) {
                        onChange(selected, destination)
                    }
                },
                findNearestDefault = true,
                onOpenPicker = onOpenPicker,
                showBorders = false
            )
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            DockSelector(
                key = "trip-destination",
                value = destination,
                onValueChange = { selected ->
                    if (selected != null && origin != null) {
                        onChange(origin, selected)
                    }
                },
                findNearestDefault = false,
                onOpenPicker = onOpenPicker,
                showBorders = false
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal=8.dp).height(90.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            IconButton(
                modifier= Modifier,
                onClick = {
                    if (origin != null && destination != null) {
                        onChange(destination, origin)
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Filled.SwapVert,
                    contentDescription = "Cambiar",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable @Preview
fun DualDockSelector__Preview() {
    val d1 = Dock(id = 12, name = "Rubí");
    val d2 = Dock(id = 13, name = "Zafiro");
    var dock1 by remember { mutableStateOf(d1) }
    var dock2 by remember { mutableStateOf(d2) }


    Box(
        modifier = Modifier.padding(8.dp)
    ) {
        DualDockSelector(
            origin = dock1,
            destination = dock2,
            onChange = { x, y ->
                dock1 = x
                dock2 = y
            }
        )
    }
}