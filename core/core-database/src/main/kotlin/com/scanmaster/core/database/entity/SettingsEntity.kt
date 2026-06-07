package com.scanmaster.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val darkMode: String,
    val dynamicColor: Boolean,
    val language: String,
    val compressionLevel: String,
)
