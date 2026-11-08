package com.colectiva.app.ui.lists.dock

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.colectiva.app.models.classic.Dock
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star

@Composable
fun DockListItem(
    dock: Dock,
    onClick: (Dock) -> Unit,
    onBookmarkClick: (Dock) -> Unit
) {
    Surface(onClick = { onClick(dock) }, modifier = Modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = { Text(dock.name) },
            supportingContent = {
                Text(
                    listOfNotNull(
                        dock.type.name.lowercase().replaceFirstChar(Char::uppercase),
                        dock.viaName,
                        dock.prettyDistance.takeIf { it.isNotBlank() }
                    ).joinToString(" · ")
                )
            },
            trailingContent = {
                IconButton(onClick = { onBookmarkClick(dock) }) {
                    Icon(
                        imageVector = if(dock.isBookmarked) Icons.Filled.Star else Icons.Outlined.Star,
                        contentDescription = if(dock.isBookmarked) "Eliminar de favoritos" else "Añadir a favoritos"
                    )
                }
            }
        )
    }
}
