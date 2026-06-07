package com.scanmaster.feature.tools

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.scanmaster.core.designsystem.ScanMasterSpacing
import com.scanmaster.core.designsystem.theme.ScanMasterTeal
import com.scanmaster.core.designsystem.theme.ScanMasterTealLight
import com.scanmaster.core.ui.components.FeatureGrid
import com.scanmaster.core.ui.components.FeatureGridItem

data class ToolAction(val label: String, val icon: ImageVector, val tint: Color, val bg: Color)

private val scanTools = listOf(
    ToolAction("ID Cards", Icons.Default.Badge, ScanMasterTeal, ScanMasterTealLight.copy(alpha = 0.2f)),
    ToolAction("Extract Text", Icons.Default.TextFields, ScanMasterTeal, ScanMasterTealLight.copy(alpha = 0.2f)),
    ToolAction("Smart Scan", Icons.Default.Description, ScanMasterTeal, ScanMasterTealLight.copy(alpha = 0.2f)),
    ToolAction("Book", Icons.Default.Book, ScanMasterTeal, ScanMasterTealLight.copy(alpha = 0.2f)),
    ToolAction("Photo Translate", Icons.Default.Translate, Color(0xFF42A5F5), Color(0xFFE3F2FD)),
    ToolAction("PDF Export", Icons.Default.PictureAsPdf, Color(0xFFE53935), Color(0xFFFFEBEE)),
)

private val importTools = listOf(
    ToolAction("Import Images", Icons.Default.Image, ScanMasterTeal, ScanMasterTealLight.copy(alpha = 0.2f)),
    ToolAction("Import Files", Icons.Default.FolderOpen, Color(0xFF1565C0), Color(0xFFE3F2FD)),
)

@Composable
fun ToolsScreen(
    onScanClick: () -> Unit,
    onOcrClick: () -> Unit,
    onImportImages: () -> Unit,
    onPdfTools: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 88.dp),
    ) {
        item {
            Text(
                text = "Tools",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(ScanMasterSpacing.medium),
            )
        }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScanMasterSpacing.medium),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ScanMasterTealLight.copy(alpha = 0.15f)),
            ) {
                Column(modifier = Modifier.padding(ScanMasterSpacing.medium)) {
                    Text("ScanMaster AI", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Smart document workflows — fully offline on your device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item { SectionTitle("Scan") }
        item {
            ToolGrid(
                tools = scanTools,
                onToolClick = { tool ->
                    when (tool.label) {
                        "Extract Text" -> onOcrClick()
                        "PDF Export" -> onPdfTools()
                        else -> onScanClick()
                    }
                },
            )
        }
        item { SectionTitle("Import") }
        item {
            ToolGrid(
                tools = importTools,
                onToolClick = { tool ->
                    if (tool.label == "Import Images") onImportImages() else onScanClick()
                },
            )
        }
        item { SectionTitle("Convert") }
        item {
            ToolGrid(
                tools = listOf(
                    ToolAction("To PDF", Icons.Default.PictureAsPdf, Color(0xFFE53935), Color(0xFFFFEBEE)),
                    ToolAction("Enhance", Icons.Default.AutoAwesome, ScanMasterTeal, ScanMasterTealLight.copy(alpha = 0.2f)),
                ),
                onToolClick = { onScanClick() },
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(
            horizontal = ScanMasterSpacing.medium,
            vertical = ScanMasterSpacing.small,
        ),
    )
}

@Composable
private fun ToolGrid(tools: List<ToolAction>, onToolClick: (ToolAction) -> Unit) {
    FeatureGrid(
        items = tools,
        columns = 4,
        modifier = Modifier.padding(horizontal = ScanMasterSpacing.small),
    ) { tool ->
        FeatureGridItem(
            icon = tool.icon,
            label = tool.label,
            iconTint = tool.tint,
            backgroundColor = tool.bg,
            onClick = { onToolClick(tool) },
        )
    }
}
