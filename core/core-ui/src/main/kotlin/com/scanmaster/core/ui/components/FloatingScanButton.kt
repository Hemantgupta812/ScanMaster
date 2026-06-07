package com.scanmaster.core.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

@Composable
fun FloatingScanButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    large: Boolean = true,
) {
    val contentDesc = "Scan document"
    if (large) {
        LargeFloatingActionButton(
            onClick = onClick,
            modifier = modifier.semantics { contentDescription = contentDesc },
            containerColor = MaterialTheme.colorScheme.primary,
        ) {
            Icon(
                imageVector = Icons.Default.DocumentScanner,
                contentDescription = null,
            )
        }
    } else {
        FloatingActionButton(
            onClick = onClick,
            modifier = modifier.semantics { contentDescription = contentDesc },
        ) {
            Icon(
                imageVector = Icons.Default.DocumentScanner,
                contentDescription = null,
            )
        }
    }
}
