package com.scanmaster.core.database.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.scanmaster.core.common.DispatchersProvider
import com.scanmaster.core.common.ScanMasterConstants
import com.scanmaster.core.database.dao.SettingsDao
import com.scanmaster.core.database.mapper.toDomain
import com.scanmaster.core.database.mapper.toEntity
import com.scanmaster.core.domain.model.AppSettings
import com.scanmaster.core.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = ScanMasterConstants.PREFS_NAME,
)

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDao: SettingsDao,
    private val dispatchers: DispatchersProvider,
) : SettingsRepository {

    private val onboardingKey = booleanPreferencesKey(ScanMasterConstants.ONBOARDING_COMPLETE_KEY)

    override fun observeSettings(): Flow<AppSettings> =
        settingsDao.observe()
            .map { entity ->
                entity?.toDomain() ?: AppSettings()
            }
            .flowOn(dispatchers.io)

    override suspend fun updateSettings(settings: AppSettings) = withContext(dispatchers.io) {
        settingsDao.upsert(settings.toEntity())
    }

    override suspend fun isOnboardingComplete(): Boolean = withContext(dispatchers.io) {
        context.dataStore.data.first()[onboardingKey] ?: false
    }

    override suspend fun setOnboardingComplete(complete: Boolean) {
        withContext(dispatchers.io) {
            context.dataStore.edit { prefs ->
                prefs[onboardingKey] = complete
            }
        }
    }
}
