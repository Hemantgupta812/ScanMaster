package com.scanmaster.core.utils.opencv

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.opencv.android.OpenCVLoader
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenCvInitializer @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    @Volatile
    private var initialized = false

    fun ensureInitialized(): Boolean {
        if (initialized) return true
        synchronized(this) {
            if (!initialized) {
                initialized = OpenCVLoader.initDebug()
            }
            return initialized
        }
    }
}
