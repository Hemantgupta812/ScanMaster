package com.scanmaster.core.domain.model

enum class FilterType {
    ORIGINAL,
    GRAYSCALE,
    BLACK_AND_WHITE,
    MAGIC_COLOR,
    SHARPEN,
    DENOISE,
}

data class Page(
    val id: Long = 0,
    val documentId: Long,
    val imagePath: String,
    val pageOrder: Int,
    val filterType: FilterType = FilterType.ORIGINAL,
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val rotation: Int = 0,
)
