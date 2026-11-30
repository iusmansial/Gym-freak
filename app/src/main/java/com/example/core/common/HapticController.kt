package com.example.core.common

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** The 5 canonical tactile cues dispatched across Kinetiq hardware interactions. */
enum class KinetiqHapticEvent {
    SetComplete,
    PrBroken,
    RestTimerFinished,
    StepperIncrement,
    ValidationReject
}

/** Platform-agnostic haptic cue contract for UI components and ViewModels. */
interface HapticController {
    fun trigger(event: KinetiqHapticEvent)
}

/** No-op haptic controller useful for previews and pure tests. */
object NoOpHapticController : HapticController {
    override fun trigger(event: KinetiqHapticEvent) = Unit
}

/** Android VibrationEffect dispatcher cleanly separated from ViewModels. */
class AndroidHapticController(context: Context) : HapticController {
    private val appContext = context.applicationContext

    @Suppress("DEPRECATION")
    private fun vibratorOrNull(): Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    override fun trigger(event: KinetiqHapticEvent) {
        val vibrator = vibratorOrNull() ?: return
        if (!vibrator.hasVibrator()) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when (event) {
                    KinetiqHapticEvent.SetComplete ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
                        } else {
                            VibrationEffect.createOneShot(25L, 180)
                        }
                    KinetiqHapticEvent.PrBroken ->
                        VibrationEffect.createWaveform(
                            longArrayOf(0L, 35L, 65L, 65L),
                            intArrayOf(0, 180, 0, 255),
                            -1
                        )
                    KinetiqHapticEvent.RestTimerFinished ->
                        VibrationEffect.createWaveform(
                            longArrayOf(0L, 140L, 90L, 140L, 90L, 200L),
                            intArrayOf(0, 220, 0, 220, 0, 255),
                            -1
                        )
                    KinetiqHapticEvent.StepperIncrement ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                        } else {
                            VibrationEffect.createOneShot(10L, 90)
                        }
                    KinetiqHapticEvent.ValidationReject ->
                        VibrationEffect.createWaveform(
                            longArrayOf(0L, 25L, 45L, 25L),
                            intArrayOf(0, 160, 0, 160),
                            -1
                        )
                }
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                when (event) {
                    KinetiqHapticEvent.SetComplete -> vibrator.vibrate(25L)
                    KinetiqHapticEvent.PrBroken -> vibrator.vibrate(longArrayOf(0L, 35L, 65L, 65L), -1)
                    KinetiqHapticEvent.RestTimerFinished -> vibrator.vibrate(longArrayOf(0L, 140L, 90L, 140L), -1)
                    KinetiqHapticEvent.StepperIncrement -> vibrator.vibrate(10L)
                    KinetiqHapticEvent.ValidationReject -> vibrator.vibrate(longArrayOf(0L, 25L, 45L, 25L), -1)
                }
            }
        }
    }
}
