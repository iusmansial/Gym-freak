package com.example

import android.app.Application
import com.example.di.AppContainer

/** Application entry point owning the singleton manual dependency [AppContainer]. */
class KinetiqApplication : Application() {
    val appContainer: AppContainer by lazy { AppContainer(this) }
}
