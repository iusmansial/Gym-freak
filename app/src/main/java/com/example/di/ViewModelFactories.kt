package com.example.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** Lightweight constructor-injection helper eliminating reflection and Hilt build overhead. */
object ViewModelFactories {

    inline fun <reified VM : ViewModel> create(crossinline creator: () -> VM): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(VM::class.java)) {
                    "Unsupported ViewModel class: ${modelClass.name}"
                }
                return creator() as T
            }
        }
}
