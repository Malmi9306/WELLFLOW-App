package com.wellflow.app.data.db

import android.content.Context

object DatabaseProvider {
    fun get(context: Context): WellFlowDatabase = WellFlowDatabase.getInstance(context)
}
