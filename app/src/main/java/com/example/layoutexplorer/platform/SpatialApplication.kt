package com.example.layoutexplorer.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.example.layoutexplorer.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
