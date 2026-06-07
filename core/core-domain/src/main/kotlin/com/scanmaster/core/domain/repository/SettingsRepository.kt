package com.scanmaster.core.domain.repository

import com.scanmaster.core.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>

    suspend fun updateSettings(settings: AppSettings)

    suspend fun isOnboardingComplete(): Boolean

    suspend fun setOnboardingComplete(complete: Boolean)
}
