package com.scanmaster.app

import android.app.Application
import com.scanmaster.core.utils.opencv.OpenCvInitializer
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ScanMasterApplication : Application() {

    @Inject lateinit var openCvInitializer: OpenCvInitializer

    override fun onCreate() {
        super.onCreate()
        // OpenCV loads after Hilt injection in first usage; warm up when possible
    }
}
