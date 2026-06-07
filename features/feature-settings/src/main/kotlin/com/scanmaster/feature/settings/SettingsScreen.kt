package com.scanmaster.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scanmaster.core.domain.model.AppSettings
import com.scanmaster.core.domain.model.CompressionLevel
import com.scanmaster.core.domain.model.ThemeMode
import com.scanmaster.core.domain.repository.SettingsRepository
import com.scanmaster.core.ui.components.ScanMasterTopBar
import com.scanmaster.core.utils.storage.StorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    storageManager: StorageManager,
) : ViewModel() {
    val settings = settingsRepository.observeSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    val storageUsedMb = storageManager.getStorageUsedBytes() / (1024 * 1024)

    fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            settingsRepository.updateSettings(transform(settings.value))
        }
    }
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onAbout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { ScanMasterTopBar("Settings", showBack = true, onBack = onBack) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            Text("Appearance", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
            ThemeRow("System", settings.darkMode == ThemeMode.SYSTEM) {
                viewModel.update { it.copy(darkMode = ThemeMode.SYSTEM) }
            }
            ThemeRow("Light", settings.darkMode == ThemeMode.LIGHT) {
                viewModel.update { it.copy(darkMode = ThemeMode.LIGHT) }
            }
            ThemeRow("Dark", settings.darkMode == ThemeMode.DARK) {
                viewModel.update { it.copy(darkMode = ThemeMode.DARK) }
            }
            ListItem(
                headlineContent = { Text("Dynamic color") },
                trailingContent = {
                    Switch(
                        checked = settings.dynamicColor,
                        onCheckedChange = { enabled ->
                            viewModel.update { it.copy(dynamicColor = enabled) }
                        },
                    )
                },
            )
            HorizontalDivider()
            Text("PDF compression", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
            CompressionLevel.entries.forEach { level ->
                ListItem(
                    headlineContent = { Text(level.name) },
                    modifier = Modifier.clickable {
                        viewModel.update { it.copy(compressionLevel = level) }
                    },
                )
            }
            HorizontalDivider()
            ListItem(headlineContent = { Text("Storage used") }, supportingContent = { Text("${viewModel.storageUsedMb} MB local") })
            ListItem(
                headlineContent = { Text("Privacy") },
                supportingContent = { Text("All data stays on your device. No cloud. No accounts.") },
            )
            ListItem(
                headlineContent = { Text("About ScanMaster") },
                modifier = Modifier.clickable(onClick = onAbout),
            )
        }
    }
}

@Composable
private fun ThemeRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    ListItem(
        headlineContent = { Text(label) },
        trailingContent = { if (selected) Text("✓") },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
    )
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(topBar = { ScanMasterTopBar("About", showBack = true, onBack = onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
            Text("ScanMaster", style = MaterialTheme.typography.headlineMedium)
            Text("Version 1.0.0", modifier = Modifier.padding(top = 8.dp))
            Text(
                "Premium offline document scanner. Your scans never leave this device.",
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
