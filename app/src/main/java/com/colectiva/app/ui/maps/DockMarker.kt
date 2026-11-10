package com.colectiva.app.ui.maps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.colectiva.app.core.samples.dockZafiro
import com.colectiva.app.models.classic.Dock
import com.colectiva.app.models.classic.DockType
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState


@Composable
private fun DockMarkerInternal(
    dock: Dock
) {

    val icon = if(dock.isBookmarked)
        Icons.Default.Star
    else when (dock.type) {
        DockType.PUBLIC, DockType.COMMUNITY -> Icons.Default.Place
        DockType.BUSINESS -> Icons.Default.Store
        DockType.PRIVATE -> Icons.Default.Key
        DockType.REFERENCE -> Icons.Default.Flag
    }

    val background = if(dock.isBookmarked)
        Color(0xffffeb3b)
    else when (dock.type) {
        DockType.PUBLIC -> Color(0xFF2196f3)
        DockType.COMMUNITY -> Color(0xFF009688)
        DockType.BUSINESS -> Color(0xFF4caf50)
        DockType.PRIVATE -> Color(0xff795548)
        DockType.REFERENCE -> Color(0xff607d8b)
    }

    val contentDescription = if(dock.isBookmarked)
        "Favorito"
    else when (dock.type) {
        DockType.PUBLIC -> "Muelle público"
        DockType.COMMUNITY -> "Muelle vecinal"
        DockType.BUSINESS -> "Muelle comercial"
        DockType.PRIVATE -> "Muelle privado"
        DockType.REFERENCE -> "Punto de referencia"
    }

    Surface(
        color = Color.Transparent,
        contentColor = Color.White,
        shape = MaterialTheme.shapes.extraLarge
    ) {


        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(28.dp),
                shape = CircleShape,
                color = background,
                contentColor = Color.White,
                shadowElevation = 6.dp
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    modifier = Modifier.padding(6.dp)
                )
            }

            // Contenedor para el texto con borde/sombra
            Box(
                modifier = Modifier.padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                // 1. Capas traseras en blanco para simular el borde (arriba, abajo, izq, der y diagonales)
                val strokeColor = Color.Black
                val style = MaterialTheme.typography.labelMedium

                for (dx in listOf(-1f, 0f, 1f)) {
                    for (dy in listOf(-1f, 0f, 1f)) {
                        if (dx != 0f || dy != 0f) {
                            Text(
                                text = dock.name,
                                modifier = Modifier.offset(x = dx.dp, y = dy.dp),
                                style = style.copy(color = strokeColor),
                                maxLines = 1
                            )
                        }
                    }
                }

                // 2. Texto principal encima (oscuro o el color que corresponda)
                Text(
                    text = dock.name,
                    style = style,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun DockMarker(
    dock: Dock,
    onClick: (Dock) -> Unit
) {
    val dockState by remember { mutableStateOf(MarkerState(position = LatLng(dock.latitude, dock.longitude))) }
    val textMeasurer = rememberTextMeasurer()
    val markerTextStyle = MaterialTheme.typography.labelMedium
    val textWidth = textMeasurer.measure(
        text = dock.name,
        style = markerTextStyle,
        maxLines = 1
    ).size.width.toFloat()
    val density = LocalDensity.current
    val anchorX = with(density) {
        18.dp.toPx() / (52.dp.toPx() + textWidth)
    }

    MarkerComposable(
        keys = arrayOf<Any>(dock.id, dock.name),
        state = dockState,
        anchor = Offset(anchorX, 0.5f),
        title = dock.name,
        onClick = {
            onClick(dock)
            true
        }
    ) {
        DockMarkerInternal(dock = dock)
    }
}

@Preview @Composable
fun DockMarker__Preview() {
    Box(
        modifier = Modifier.padding(4.dp).background(color = Color.Green)
    ) {
        DockMarkerInternal(dock = dockZafiro)
    }
}