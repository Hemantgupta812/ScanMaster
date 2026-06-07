package com.scanmaster.core.navigation

object ScanMasterDestinations {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val MAIN = "main"
    const val HOME = "home"
    const val FILES = "files"
    const val TOOLS = "tools"
    const val ME = "me"
    const val CAMERA = "camera"
    const val SCANNER = "scanner/{sessionId}"
    const val EDITOR = "editor/{documentId}/{pageId}"
    const val OCR = "ocr/{documentId}"
    const val PDF_PREVIEW = "pdf/{documentId}"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val ABOUT = "about"

    fun scanner(sessionId: String) = "scanner/$sessionId"
    fun editor(documentId: Long, pageId: Long) = "editor/$documentId/$pageId"
    fun ocr(documentId: Long) = "ocr/$documentId"
    fun pdf(documentId: Long) = "pdf/$documentId"
}

enum class MainTab(val route: String, val label: String) {
    HOME(ScanMasterDestinations.HOME, "Home"),
    FILES(ScanMasterDestinations.FILES, "Files"),
    ME(ScanMasterDestinations.ME, "Me"),
}
