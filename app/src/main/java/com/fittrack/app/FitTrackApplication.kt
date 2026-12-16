package com.fittrack.app

import android.app.Application
import com.fittrack.app.data.local.FitTrackDatabase
import com.fittrack.app.di.AppContainer

class FitTrackApplication : Application() {
    internal val container by lazy {
        AppContainer(FitTrackDatabase.open(this, "fittrack.db"))
    }
}
