package com.scanmaster.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScanSession {
    val pages: SnapshotStateList<String> = mutableStateListOf()
    var currentPageIndex by mutableIntStateOf(0)
    var isBatchMode by mutableStateOf(false)
    var cropFromEditor by mutableStateOf(false)
    var documentTitle by mutableStateOf(defaultTitle())

    fun addPage(path: String) {
        pages.add(path)
    }

    fun removePageAt(index: Int) {
        if (index in pages.indices) pages.removeAt(index)
        if (currentPageIndex >= pages.size) currentPageIndex = (pages.size - 1).coerceAtLeast(0)
    }

    fun currentPath(): String = pages.getOrElse(currentPageIndex) { "" }

    fun clear() {
        pages.clear()
        currentPageIndex = 0
        cropFromEditor = false
        documentTitle = defaultTitle()
    }

    companion object {
        fun defaultTitle(): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd HH.mm", Locale.getDefault())
            return "ScanMaster ${fmt.format(Date())}"
        }
    }
}
