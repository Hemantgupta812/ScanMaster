package com.scanmaster.core.domain.model

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class CompressionLevel { LOW, MEDIUM, HIGH }

data class AppSettings(
    val id: Int = 1,
    val darkMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val language: String = "en",
    val compressionLevel: CompressionLevel = CompressionLevel.MEDIUM,
)
