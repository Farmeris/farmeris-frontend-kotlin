package com.farmeris.mobile

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import org.maplibre.android.MapLibre

@HiltAndroidApp
class FarmerisApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching {
            MapLibre.getInstance(this)
        }.onFailure { error ->
            if (error is UnsatisfiedLinkError) {
                Log.w("FarmerisApplication", "MapLibre native init skipped in this runtime: ${error.message}")
            } else {
                throw error
            }
        }
    }
}
