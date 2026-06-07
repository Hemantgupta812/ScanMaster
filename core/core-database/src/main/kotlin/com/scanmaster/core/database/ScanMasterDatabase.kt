package com.scanmaster.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.scanmaster.core.database.dao.DocumentDao
import com.scanmaster.core.database.dao.OcrDao
import com.scanmaster.core.database.dao.PageDao
import com.scanmaster.core.database.dao.SettingsDao
import com.scanmaster.core.database.entity.DocumentEntity
import com.scanmaster.core.database.entity.DocumentFtsEntity
import com.scanmaster.core.database.entity.OcrFtsEntity
import com.scanmaster.core.database.entity.OcrTextEntity
import com.scanmaster.core.database.entity.PageEntity
import com.scanmaster.core.database.entity.SettingsEntity

@Database(
    entities = [
        DocumentEntity::class,
        DocumentFtsEntity::class,
        PageEntity::class,
        OcrTextEntity::class,
        OcrFtsEntity::class,
        SettingsEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ScanMasterDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao
    abstract fun pageDao(): PageDao
    abstract fun ocrDao(): OcrDao
    abstract fun settingsDao(): SettingsDao
}
