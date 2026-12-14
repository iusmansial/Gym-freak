package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ads.KinetiqAdManager
import com.example.ui.navigation.KinetiqApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        KinetiqAdManager.initialize(applicationContext)
        setContent {
            KinetiqApp()
        }
    }
}
