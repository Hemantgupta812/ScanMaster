package com.scanmaster.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.scanmaster.core.navigation.MainTab
import com.scanmaster.core.ui.components.MainBottomBar
import com.scanmaster.core.ui.components.ScanFab
import com.scanmaster.feature.files.FilesScreen
import com.scanmaster.feature.home.HomeScreen
import com.scanmaster.feature.settings.MeScreen

@Composable
fun MainShell(
    onScanClick: () -> Unit,
    onDocumentClick: (Long) -> Unit,
    onImportImages: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }

    Scaffold(
        bottomBar = {
            MainBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (selectedTab) {
                MainTab.HOME -> HomeScreen(
                    onScanClick = onScanClick,
                    onDocumentClick = onDocumentClick,
                    onImportImages = onImportImages,
                )
                MainTab.FILES -> FilesScreen(
                    onDocumentClick = onDocumentClick,
                    onScanClick = onScanClick,
                    onImportImages = onImportImages,
                )
                MainTab.ME -> MeScreen(
                    onSettingsClick = onSettingsClick,
                    onAboutClick = onAboutClick,
                    onManageDocuments = { selectedTab = MainTab.FILES },
                    onScanClick = onScanClick,
                )
            }
            if (selectedTab != MainTab.ME) {
                ScanFab(
                    onClick = onScanClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 8.dp),
                )
            }
        }
    }
}
