package com.scanmaster.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scanmaster.core.designsystem.ScanMasterSpacing
import com.scanmaster.core.designsystem.theme.ScanMasterTealLight

@Composable
fun MeScreen(
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onManageDocuments: () -> Unit,
    onScanClick: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ScanMasterSpacing.medium),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ScanMasterTealLight.copy(alpha = 0.2f)),
        ) {
            Column(modifier = Modifier.padding(ScanMasterSpacing.medium)) {
                Text("ScanMaster", style = MaterialTheme.typography.titleLarge)
                Text(
                    "100% offline · Image to PDF converter",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        MenuCard {
            MeMenuItem(Icons.Default.Description, "Scan Document", onClick = onScanClick)
            MeMenuItem(Icons.Default.Storage, "My PDFs", onClick = onManageDocuments)
            MeMenuItem(Icons.Default.Settings, "Settings", onClick = onSettingsClick)
        }
        MenuCard {
            MeMenuItem(Icons.Default.Security, "Privacy", "Data stays on your device only")
            MeMenuItem(Icons.Default.Help, "About", onClick = onAboutClick)
        }
        Text(
            text = "Storage used: ${viewModel.storageUsedMb} MB",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(ScanMasterSpacing.medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MenuCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScanMasterSpacing.medium, vertical = ScanMasterSpacing.small),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Column { content() }
    }
}

@Composable
private fun MeMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = subtitle?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
    )
    HorizontalDivider()
}
