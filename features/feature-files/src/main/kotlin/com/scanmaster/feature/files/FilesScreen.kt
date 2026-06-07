package com.scanmaster.feature.files

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.collectAsLazyPagingItems
import com.scanmaster.core.designsystem.ScanMasterSpacing
import com.scanmaster.core.designsystem.theme.ScanMasterTeal
import com.scanmaster.core.designsystem.theme.ScanMasterTealLight
import com.scanmaster.core.ui.components.DocumentCard
import com.scanmaster.core.ui.components.EmptyState
import com.scanmaster.core.ui.components.FeatureGrid
import com.scanmaster.core.ui.components.FeatureGridItem

@Composable
fun FilesScreen(
    onDocumentClick: (Long) -> Unit,
    onScanClick: () -> Unit,
    onImportImages: () -> Unit,
    viewModel: FilesViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    val documents = viewModel.documents.collectAsLazyPagingItems()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 88.dp),
    ) {
        item {
            Text(
                text = "My PDFs",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(ScanMasterSpacing.medium),
            )
        }
        item {
            FeatureGrid(
                items = listOf("Import"),
                columns = 1,
                modifier = Modifier.padding(horizontal = ScanMasterSpacing.medium),
            ) {
                FeatureGridItem(
                    icon = Icons.Default.Image,
                    label = "Import Image",
                    iconTint = ScanMasterTeal,
                    backgroundColor = ScanMasterTealLight.copy(alpha = 0.15f),
                    onClick = onImportImages,
                )
            }
        }
        if (documents.itemCount == 0) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(ScanMasterSpacing.large),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    EmptyState(
                        title = "No PDFs saved",
                        message = "Scan or import an image to create your first PDF.",
                    )
                    OutlinedButton(
                        onClick = onScanClick,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ScanMasterTeal),
                        modifier = Modifier.padding(top = ScanMasterSpacing.medium),
                    ) {
                        Text("Scan Now")
                    }
                }
            }
        } else {
            items(documents.itemCount) { index ->
                documents[index]?.let { doc ->
                    DocumentCard(
                        document = doc,
                        onClick = { onDocumentClick(doc.id) },
                        modifier = Modifier.padding(horizontal = ScanMasterSpacing.medium, vertical = ScanMasterSpacing.small),
                    )
                }
            }
        }
    }
}
