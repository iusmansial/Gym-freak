package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.KinetiqApplication
import com.example.navigation.KinetiqAppShell

/** Legacy entry point delegating cleanly to modular [KinetiqAppShell]. */
@Deprecated("Use com.example.navigation.KinetiqAppShell directly", ReplaceWith("KinetiqAppShell(container)"))
@Composable
fun KinetiqApp() {
    val app = LocalContext.current.applicationContext as KinetiqApplication
    KinetiqAppShell(appContainer = app.appContainer)
}
