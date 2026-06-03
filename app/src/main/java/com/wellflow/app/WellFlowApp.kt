package com.wellflow.app

import android.app.Application
import com.wellflow.app.data.db.WellFlowDatabase

class WellFlowApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Pre-open the Room database so it's created and visible to Database Inspector
        val db = WellFlowDatabase.getInstance(this)
        // Force open to ensure file is created and connection is active
        db.openHelper.writableDatabase
    }
}
