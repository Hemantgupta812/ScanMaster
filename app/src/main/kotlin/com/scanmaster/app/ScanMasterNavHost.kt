package com.scanmaster.app

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.scanmaster.core.domain.model.Page
import com.scanmaster.core.domain.repository.DocumentRepository
import com.scanmaster.core.domain.repository.SettingsRepository
import com.scanmaster.core.navigation.ScanMasterDestinations
import com.scanmaster.core.utils.storage.StorageManager
import com.scanmaster.feature.camera.CameraScreen
import com.scanmaster.feature.editor.EditorScreen
import com.scanmaster.feature.onboarding.OnboardingScreen
import com.scanmaster.feature.pdf.PdfPreviewScreen
import com.scanmaster.feature.scanner.ScannerScreen
import com.scanmaster.feature.settings.AboutScreen
import com.scanmaster.feature.settings.SettingsScreen
import com.scanmaster.feature.splash.SplashScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class NavViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val documentRepository: DocumentRepository,
    private val storageManager: StorageManager,
) : ViewModel() {
    val session = ScanSession()
    var currentDocumentId: Long = 0
    var isSavingDocument by mutableStateOf(false)

    suspend fun resolveStartDestination(): String {
        return if (settingsRepository.isOnboardingComplete()) {
            ScanMasterDestinations.MAIN
        } else {
            ScanMasterDestinations.ONBOARDING
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch { settingsRepository.setOnboardingComplete(true) }
    }

    fun setBatchMode(batch: Boolean) {
        session.isBatchMode = batch
        if (!batch && session.pages.size > 1) {
            val last = session.pages.lastOrNull()
            session.pages.clear()
            last?.let { session.pages.add(it) }
            session.currentPageIndex = 0
        }
    }

    fun addCapturedPage(path: String) {
        if (!session.isBatchMode) {
            session.pages.clear()
        }
        session.addPage(path)
    }

    fun updateCurrentPageProcessed(path: String) {
        if (session.currentPageIndex in session.pages.indices) {
            session.pages[session.currentPageIndex] = path
        }
    }

    fun startCropFlow(onNavigate: () -> Unit) {
        session.currentPageIndex = 0
        onNavigate()
    }

    fun createDocumentFromSession(onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val paths = session.pages.toList()
            if (paths.isEmpty()) return@launch
            isSavingDocument = true
            try {
                val thumb = BitmapFactory.decodeFile(paths.first())?.let { storageManager.saveThumbnail(it) }
                val pages = paths.mapIndexed { index, path ->
                    Page(documentId = 0, imagePath = path, pageOrder = index)
                }
                val id = documentRepository.createDocument(session.documentTitle, pages)
                documentRepository.updateDocument(
                    documentRepository.getDocument(id)!!.copy(
                        thumbnailPath = thumb,
                        pageCount = paths.size,
                    ),
                )
                currentDocumentId = id
                withContext(Dispatchers.Main) { onCreated(id) }
            } finally {
                withContext(Dispatchers.Main) { isSavingDocument = false }
            }
        }
    }

    fun importImages(context: android.content.Context, uris: List<Uri>, onDone: () -> Unit) {
        viewModelScope.launch {
            session.clear()
            session.isBatchMode = uris.size > 1
            uris.forEach { uri ->
                copyUriToStorage(context, uri, storageManager)?.let { addCapturedPage(it) }
            }
            withContext(Dispatchers.Main) { onDone() }
        }
    }
}

private suspend fun copyUriToStorage(
    context: android.content.Context,
    uri: Uri,
    storage: StorageManager,
): String? = withContext(Dispatchers.IO) {
    try {
        val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: return@withContext null
        storage.saveBitmap(bitmap)
    } catch (_: Exception) {
        null
    }
}

@Composable
fun ScanMasterNavHost() {
    val navController = rememberNavController()
    val navViewModel: NavViewModel = hiltViewModel()
    val context = LocalContext.current
    var startDestination by remember { mutableStateOf<String?>(null) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(20),
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        navViewModel.importImages(context, uris) {
            if (navViewModel.session.pages.isNotEmpty()) {
                navViewModel.startCropFlow {
                    navController.navigate(ScanMasterDestinations.scanner(UUID.randomUUID().toString()))
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        startDestination = navViewModel.resolveStartDestination()
    }

    if (startDestination == null) return

    val onImportImages = {
        importLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    val goToCrop: () -> Unit = {
        navViewModel.session.cropFromEditor = false
        navViewModel.startCropFlow {
            navController.navigate(ScanMasterDestinations.scanner(UUID.randomUUID().toString()))
        }
    }

    NavHost(
        navController = navController,
        startDestination = ScanMasterDestinations.SPLASH,
    ) {
        composable(ScanMasterDestinations.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(startDestination!!) {
                        popUpTo(ScanMasterDestinations.SPLASH) { inclusive = true }
                    }
                },
            )
        }
        composable(ScanMasterDestinations.ONBOARDING) {
            OnboardingScreen(
                onSkip = {
                    navViewModel.completeOnboarding()
                    navController.navigate(ScanMasterDestinations.MAIN) {
                        popUpTo(ScanMasterDestinations.ONBOARDING) { inclusive = true }
                    }
                },
                onComplete = {
                    navViewModel.completeOnboarding()
                    navController.navigate(ScanMasterDestinations.MAIN) {
                        popUpTo(ScanMasterDestinations.ONBOARDING) { inclusive = true }
                    }
                },
            )
        }
        composable(ScanMasterDestinations.MAIN) {
            MainShell(
                onScanClick = {
                    navViewModel.session.clear()
                    navViewModel.session.isBatchMode = false
                    navController.navigate(ScanMasterDestinations.CAMERA)
                },
                onDocumentClick = { id ->
                    if (id > 0) {
                        navViewModel.currentDocumentId = id
                        navController.navigate(ScanMasterDestinations.pdf(id))
                    }
                },
                onImportImages = onImportImages,
                onSettingsClick = { navController.navigate(ScanMasterDestinations.SETTINGS) },
                onAboutClick = { navController.navigate(ScanMasterDestinations.ABOUT) },
            )
        }
        composable(ScanMasterDestinations.CAMERA) {
            CameraScreen(
                capturedPages = navViewModel.session.pages,
                isBatchMode = navViewModel.session.isBatchMode,
                onBatchModeChange = { navViewModel.setBatchMode(it) },
                onImageCaptured = { path -> navViewModel.addCapturedPage(path) },
                onComplete = goToCrop,
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = ScanMasterDestinations.SCANNER,
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType }),
        ) {
            val path = navViewModel.session.currentPath()
            ScannerScreen(
                imagePath = path,
                onContinue = { processed ->
                    navViewModel.updateCurrentPageProcessed(processed)
                    if (navViewModel.session.cropFromEditor) {
                        navViewModel.session.cropFromEditor = false
                        navController.popBackStack()
                    } else if (navViewModel.session.currentPageIndex < navViewModel.session.pages.lastIndex) {
                        navViewModel.session.currentPageIndex++
                        navController.navigate(ScanMasterDestinations.scanner(UUID.randomUUID().toString())) {
                            popUpTo(ScanMasterDestinations.SCANNER) { inclusive = true }
                        }
                    } else {
                        navController.navigate(ScanMasterDestinations.editor(0, 0)) {
                            popUpTo(ScanMasterDestinations.CAMERA) { inclusive = true }
                        }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = ScanMasterDestinations.EDITOR,
            arguments = listOf(
                navArgument("documentId") { type = NavType.LongType },
                navArgument("pageId") { type = NavType.LongType },
            ),
        ) {
            EditorScreen(
                imagePaths = navViewModel.session.pages,
                documentTitle = navViewModel.session.documentTitle,
                onTitleChange = { navViewModel.session.documentTitle = it },
                currentPageIndex = navViewModel.session.currentPageIndex,
                onPageChange = { navViewModel.session.currentPageIndex = it },
                isSavingPdf = navViewModel.isSavingDocument,
                onCrop = {
                    navViewModel.session.cropFromEditor = true
                    navController.navigate(ScanMasterDestinations.scanner(UUID.randomUUID().toString()))
                },
                onSavePdf = { editedPath ->
                    navViewModel.updateCurrentPageProcessed(editedPath)
                    navViewModel.createDocumentFromSession { docId ->
                        navViewModel.currentDocumentId = docId
                        navController.navigate(ScanMasterDestinations.pdf(docId)) {
                            popUpTo(ScanMasterDestinations.MAIN)
                        }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = ScanMasterDestinations.PDF_PREVIEW,
            arguments = listOf(navArgument("documentId") { type = NavType.LongType }),
        ) {
            val docId = it.arguments?.getLong("documentId") ?: 0L
            PdfPreviewScreen(
                documentId = docId,
                onBack = { navController.popBackStack() },
                onDone = {
                    navViewModel.session.clear()
                    navController.popBackStack(ScanMasterDestinations.MAIN, false)
                },
            )
        }
        composable(ScanMasterDestinations.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onAbout = { navController.navigate(ScanMasterDestinations.ABOUT) },
            )
        }
        composable(ScanMasterDestinations.ABOUT) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
