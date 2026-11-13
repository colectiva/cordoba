package com.colectiva.app.ui.lists.dock

import android.view.RoundedCorner
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.colectiva.app.core.samples.dockZafiro
import com.colectiva.app.models.classic.DockType
import com.colectiva.app.models.classic.getPrettyLongName
import com.colectiva.app.models.classic.getPrettyShortName

@Composable
fun DockListItem(
    dock: Dock,
    onClick: (Dock) -> Unit,
    onBookmarkClick: (Dock) -> Unit,
    isRecent: Boolean = false,
    showBookmark: Boolean = true
) {

    val i_c_background = if(isRecent) MaterialTheme.colorScheme.surfaceVariant
    else if (dock.isBookmarked) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.secondaryContainer

    val i_c_icontint = if(isRecent) MaterialTheme.colorScheme.onSurfaceVariant
    else if (dock.isBookmarked) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSecondaryContainer

    Surface(onClick = { onClick(dock) }, modifier = Modifier.fillMaxWidth()) {
        ListItem(
            leadingContent = {
                Surface(
                    modifier = Modifier.size(48.dp).padding(4.dp),
                    color = i_c_background,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Icon(
                        modifier = Modifier.padding(4.dp),
                        imageVector = if (isRecent) Icons.Filled.Schedule else when (dock.type) {
                            DockType.PUBLIC, DockType.COMMUNITY -> Icons.Filled.Place
                            DockType.BUSINESS -> Icons.Filled.Store
                            DockType.PRIVATE -> Icons.Filled.Key
                            DockType.REFERENCE -> Icons.Filled.Flag
                        },
                        tint = i_c_icontint,
                        contentDescription = if (isRecent) "Muelle reciente" else dock.type.long
                    )
                }
            },
            content = { Text(dock.name) },
            supportingContent = {
                Text(
                    listOfNotNull(
                        dock.type.getPrettyLongName().lowercase().replaceFirstChar(Char::uppercase),
                        "en",
                        (dock.via?.prettyName ?: "").replaceFirstChar(Char::lowercase),
                        dock.prettyDistance.takeIf { it.isNotBlank() }
                    ).joinToString(" ")
                )
            },
            trailingContent = if (showBookmark) {
                {
                    IconButton(onClick = { onBookmarkClick(dock) }) {
                        Icon(
                            imageVector = if (dock.isBookmarked) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = if (dock.isBookmarked) {
                                "Eliminar de favoritos"
                            } else {
                                "Añadir a favoritos"
                            }
                        )
                    }
                }
            } else null
        )
    }
}


@Composable @Preview
fun DockListItem__Preview() {
    DockListItem(
        dock = dockZafiro,
        onClick = {},
        onBookmarkClick = {}
    )
}