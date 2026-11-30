package com.avolu.aeropill

import android.app.Application
import com.avolu.aeropill.core.AeroWindLogger

class AeroWindApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AeroWindLogger.record(this, "AeroWind process started")
    }
}
