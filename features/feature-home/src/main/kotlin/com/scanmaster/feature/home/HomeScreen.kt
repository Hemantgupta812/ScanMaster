package com.scanmaster.feature.home

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scanmaster.core.designsystem.ScanMasterSpacing
import com.scanmaster.core.designsystem.theme.ScanMasterTeal
import com.scanmaster.core.designsystem.theme.ScanMasterTealLight
import com.scanmaster.core.domain.model.Document
import com.scanmaster.core.ui.components.CompactDocumentItem
import com.scanmaster.core.ui.components.EmptyState
import com.scanmaster.core.ui.components.FeatureGrid
import com.scanmaster.core.ui.components.FeatureGridItem
import java.io.File

@Composable
fun HomeScreen(
    onScanClick: () -> Unit,
    onDocumentClick: (Long) -> Unit,
    onImportImages: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var renameTarget by remember { mutableStateOf<Document?>(null) }
    var deleteTarget by remember { mutableStateOf<Document?>(null) }
    var renameText by remember { mutableStateOf("") }

    fun sharePdf(document: Document) {
        val path = document.pdfPath ?: return
        val file = File(path)
        if (!file.exists()) return
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, document.title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share PDF"))
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 88.dp),
    ) {
        item {
            Text(
                text = "ScanMaster",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(
                    horizontal = ScanMasterSpacing.medium,
                    vertical = ScanMasterSpacing.medium,
                ),
            )
            Text(
                text = "Scan images → Crop → Save as PDF",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = ScanMasterSpacing.medium),
            )
        }
        item {
            FeatureGrid(
                items = listOf("Scan", "Import"),
                columns = 2,
                modifier = Modifier.padding(horizontal = ScanMasterSpacing.medium, vertical = ScanMasterSpacing.small),
            ) { action ->
                when (action) {
                    "Scan" -> FeatureGridItem(
                        icon = Icons.Default.Description,
                        label = "Scan Document",
                        iconTint = ScanMasterTeal,
                        backgroundColor = ScanMasterTealLight.copy(alpha = 0.2f),
                        onClick = onScanClick,
                    )
                    else -> FeatureGridItem(
                        icon = Icons.Default.Image,
                        label = "Import Image",
                        iconTint = ScanMasterTeal,
                        backgroundColor = ScanMasterTealLight.copy(alpha = 0.2f),
                        onClick = onImportImages,
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScanMasterSpacing.medium, vertical = ScanMasterSpacing.small),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Recent PDFs", style = MaterialTheme.typography.titleLarge)
            }
        }
        if (uiState.recentDocuments.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(ScanMasterSpacing.large),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    EmptyState(
                        title = "No PDFs yet",
                        message = "Tap Scan to capture a document and convert it to PDF.",
                    )
                    OutlinedButton(
                        onClick = onScanClick,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ScanMasterTeal),
                        modifier = Modifier.padding(top = ScanMasterSpacing.medium),
                    ) {
                        Text("Start Scanning")
                    }
                }
            }
        } else {
            items(uiState.recentDocuments, key = { it.id }) { doc ->
                CompactDocumentItem(
                    document = doc,
                    onClick = { onDocumentClick(doc.id) },
                    onShare = { sharePdf(doc) },
                    onRename = {
                        renameTarget = doc
                        renameText = doc.title
                    },
                    onDelete = { deleteTarget = doc },
                    modifier = Modifier.padding(
                        horizontal = ScanMasterSpacing.medium,
                        vertical = 4.dp,
                    ),
                )
            }
        }
    }

    renameTarget?.let { doc ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename PDF") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("PDF name") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.renameDocument(doc.id, renameText)
                        renameTarget = null
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    deleteTarget?.let { doc ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete PDF?") },
            text = { Text("\"${doc.title}\" will be permanently deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteDocument(doc.id)
                        deleteTarget = null
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}
