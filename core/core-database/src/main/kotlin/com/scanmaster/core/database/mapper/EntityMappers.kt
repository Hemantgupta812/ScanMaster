package com.scanmaster.core.database.mapper

import com.scanmaster.core.database.entity.DocumentEntity
import com.scanmaster.core.database.entity.OcrTextEntity
import com.scanmaster.core.database.entity.PageEntity
import com.scanmaster.core.database.entity.SettingsEntity
import com.scanmaster.core.domain.model.AppSettings
import com.scanmaster.core.domain.model.CompressionLevel
import com.scanmaster.core.domain.model.Document
import com.scanmaster.core.domain.model.FilterType
import com.scanmaster.core.domain.model.OcrText
import com.scanmaster.core.domain.model.Page
import com.scanmaster.core.domain.model.ThemeMode

fun DocumentEntity.toDomain(): Document = Document(
    id = id,
    title = title,
    thumbnailPath = thumbnailPath,
    pdfPath = pdfPath,
    pageCount = pageCount,
    createdAt = createdAt,
    updatedAt = updatedAt,
    fileSize = fileSize,
    tags = tags.split(",").filter { it.isNotBlank() },
)

fun Document.toEntity(): DocumentEntity = DocumentEntity(
    id = id,
    title = title,
    thumbnailPath = thumbnailPath,
    pdfPath = pdfPath,
    pageCount = pageCount,
    createdAt = createdAt,
    updatedAt = updatedAt,
    fileSize = fileSize,
    tags = tags.joinToString(","),
)

fun PageEntity.toDomain(): Page = Page(
    id = id,
    documentId = documentId,
    imagePath = imagePath,
    pageOrder = pageOrder,
    filterType = FilterType.valueOf(filterType),
    brightness = brightness,
    contrast = contrast,
    rotation = rotation,
)

fun Page.toEntity(): PageEntity = PageEntity(
    id = id,
    documentId = documentId,
    imagePath = imagePath,
    pageOrder = pageOrder,
    filterType = filterType.name,
    brightness = brightness,
    contrast = contrast,
    rotation = rotation,
)

fun OcrTextEntity.toDomain(): OcrText = OcrText(
    id = id,
    documentId = documentId,
    extractedText = extractedText,
    createdAt = createdAt,
)

fun SettingsEntity.toDomain(): AppSettings = AppSettings(
    id = id,
    darkMode = ThemeMode.valueOf(darkMode),
    dynamicColor = dynamicColor,
    language = language,
    compressionLevel = CompressionLevel.valueOf(compressionLevel),
)

fun AppSettings.toEntity(): SettingsEntity = SettingsEntity(
    id = id,
    darkMode = darkMode.name,
    dynamicColor = dynamicColor,
    language = language,
    compressionLevel = compressionLevel.name,
)
