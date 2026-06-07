package com.scanmaster.core.database.di

import android.content.Context
import androidx.room.Room
import com.scanmaster.core.common.DispatchersProvider
import com.scanmaster.core.common.DefaultDispatchersProvider
import com.scanmaster.core.common.ScanMasterConstants
import com.scanmaster.core.database.ScanMasterDatabase
import com.scanmaster.core.database.dao.DocumentDao
import com.scanmaster.core.database.dao.OcrDao
import com.scanmaster.core.database.dao.PageDao
import com.scanmaster.core.database.dao.SettingsDao
import com.scanmaster.core.database.entity.SettingsEntity
import com.scanmaster.core.database.repository.DocumentRepositoryImpl
import com.scanmaster.core.database.repository.OcrRepositoryImpl
import com.scanmaster.core.database.repository.SearchRepositoryImpl
import com.scanmaster.core.database.repository.SettingsRepositoryImpl
import com.scanmaster.core.domain.repository.DocumentRepository
import com.scanmaster.core.domain.repository.OcrRepository
import com.scanmaster.core.domain.repository.SearchRepository
import com.scanmaster.core.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDispatchers(): DispatchersProvider = DefaultDispatchersProvider()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ScanMasterDatabase {
        val passphrase = SQLiteDatabase.getBytes("scanmaster_local_key".toCharArray())
        val factory = SupportFactory(passphrase)
        return Room.databaseBuilder(
            context,
            ScanMasterDatabase::class.java,
            ScanMasterConstants.DATABASE_NAME,
        )
            .openHelperFactory(factory)
            .fallbackToDestructiveMigration()
            .addCallback(object : androidx.room.RoomDatabase.Callback() {
                override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                    super.onCreate(db)
                }
            })
            .build()
            .also { database ->
                // Default settings row is created on first settings access
            }
    }

    @Provides fun provideDocumentDao(db: ScanMasterDatabase): DocumentDao = db.documentDao()

    @Provides fun providePageDao(db: ScanMasterDatabase): PageDao = db.pageDao()

    @Provides fun provideOcrDao(db: ScanMasterDatabase): OcrDao = db.ocrDao()

    @Provides fun provideSettingsDao(db: ScanMasterDatabase): SettingsDao = db.settingsDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindDocumentRepository(impl: DocumentRepositoryImpl): DocumentRepository

    @Binds @Singleton
    abstract fun bindSearchRepository(impl: SearchRepositoryImpl): SearchRepository

    @Binds @Singleton
    abstract fun bindOcrRepository(impl: OcrRepositoryImpl): OcrRepository

    @Binds @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
