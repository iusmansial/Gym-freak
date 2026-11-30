package com.example.navigation

import com.example.core.designsystem.component.KinetiqNavDestination
import com.example.core.designsystem.icon.KinetiqIcons

/** Top-level route constants and bottom/rail destinations for Kinetiq v3. */
object KinetiqRoutes {
    const val HOME = "home"
    const val WORKOUTS = "workouts"
    const val NUTRITION = "nutrition"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"

    val TopDestinations: List<KinetiqNavDestination> by lazy {
        listOf(
            KinetiqNavDestination(HOME, "Home", KinetiqIcons.Home),
            KinetiqNavDestination(WORKOUTS, "Workouts", KinetiqIcons.FullBody),
            KinetiqNavDestination(NUTRITION, "Nutrition", KinetiqIcons.Nutrition),
            KinetiqNavDestination(PROGRESS, "Progress", KinetiqIcons.Progress),
            KinetiqNavDestination(PROFILE, "Profile", KinetiqIcons.Profile)
        )
    }
}
