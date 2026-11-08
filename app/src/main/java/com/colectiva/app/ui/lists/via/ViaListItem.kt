package com.colectiva.app.ui.lists.via

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.colectiva.app.core.samples.viaSarmiento
import com.colectiva.app.models.classic.Via

@Composable
fun ViaListItem(
    data: Via,
    selectable: Boolean = false,
    onSelect: (Via) -> Unit = {},
    onBlur: (Via) -> Unit = {},
    selected: Boolean = false,
    onClick: (Via) -> Unit = {},
    key: Any? = data.id
) {
    Surface(
        onClick = { onClick(data) },
        modifier = Modifier.fillMaxWidth()
    ) {
        ListItem(
            leadingContent = if (selectable) {
                {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = { isChecked ->
                            if (isChecked) onSelect(data) else onBlur(data)
                        }
                    )
                }
            } else null,
            headlineContent = { Text(text = data.name) },
            supportingContent = { Text(text = data.prettyCategory) }
        )
    }
}

@Composable
@Preview
fun ViaListItem__Preview() {
    var selected by remember { mutableStateOf(false) }
    ViaListItem(
        data = viaSarmiento,
        selectable = true,
        selected = selected,
        onSelect = { selected = true },
        onBlur = { selected = false }
    )
}