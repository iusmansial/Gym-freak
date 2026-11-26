package com.example.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.example.data.model.MuscleGroup

/**
 * Cohesive custom athletic vector icon family for Kinetiq.
 * Unified 24dp viewport, 1.85f stroke width, rounded caps & joins.
 */
object KinetiqIcons {

    private fun strokeIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }

    private fun ImageVector.Builder.strokePath(block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.85f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block
        )
    }

    // 1. Chest: Sculpted dual pectoral plates & sternum centerline
    val Chest: ImageVector by lazy {
        strokeIcon("Chest") {
            strokePath {
                moveTo(4f, 7f)
                lineTo(9f, 5.5f)
                lineTo(12f, 8f)
                lineTo(15f, 5.5f)
                lineTo(20f, 7f)
                lineTo(19f, 14f)
                quadTo(16f, 16.5f, 12f, 14.5f)
                quadTo(8f, 16.5f, 5f, 14f)
                close()
                moveTo(12f, 8f)
                lineTo(12f, 18.5f)
                moveTo(7f, 18.5f)
                lineTo(17f, 18.5f)
            }
        }
    }

    // 2. Back: V-taper lats with central spine axis
    val Back: ImageVector by lazy {
        strokeIcon("Back") {
            strokePath {
                moveTo(4.5f, 6f)
                lineTo(19.5f, 6f)
                lineTo(16f, 16f)
                lineTo(14.5f, 20f)
                lineTo(9.5f, 20f)
                lineTo(8f, 16f)
                close()
                moveTo(12f, 6f)
                lineTo(12f, 20f)
                moveTo(8.5f, 10.5f)
                lineTo(12f, 12.5f)
                lineTo(15.5f, 10.5f)
            }
        }
    }

    // 3. Shoulders: Broad deltoid caps & clavicle bar
    val Shoulders: ImageVector by lazy {
        strokeIcon("Shoulders") {
            strokePath {
                moveTo(3.5f, 14f)
                quadTo(3.5f, 7.5f, 9f, 7.5f)
                lineTo(15f, 7.5f)
                quadTo(20.5f, 7.5f, 20.5f, 14f)
                moveTo(7.5f, 11.5f)
                lineTo(16.5f, 11.5f)
                moveTo(9f, 15.5f)
                lineTo(12f, 18.5f)
                lineTo(15f, 15.5f)
                moveTo(10f, 4.5f)
                lineTo(14f, 4.5f)
            }
        }
    }

    // 4. Arms: Flexed athletic bicep contour & dumbbell plate accent
    val Arms: ImageVector by lazy {
        strokeIcon("Arms") {
            strokePath {
                moveTo(6f, 18f)
                lineTo(15.5f, 18f)
                quadTo(19.5f, 18f, 19.5f, 14f)
                quadTo(19.5f, 10.5f, 15.5f, 10.5f)
                quadTo(12.5f, 10.5f, 11f, 13f)
                lineTo(8.5f, 9.5f)
                lineTo(10.5f, 6.5f)
                lineTo(7.5f, 5.5f)
                lineTo(4.5f, 9.5f)
                lineTo(6f, 18f)
            }
        }
    }

    // 5. Legs: Athletic quad/knee stride silhouette
    val Legs: ImageVector by lazy {
        strokeIcon("Legs") {
            strokePath {
                moveTo(8f, 4f)
                lineTo(15f, 4f)
                lineTo(16.5f, 11f)
                lineTo(13.5f, 19.5f)
                lineTo(10.5f, 19.5f)
                lineTo(12f, 12f)
                lineTo(7.5f, 10.5f)
                close()
                moveTo(10.5f, 19.5f)
                lineTo(16f, 19.5f)
            }
        }
    }

    // 6. Core: Six-pack grid inside sculpted torso shield
    val Core: ImageVector by lazy {
        strokeIcon("Core") {
            strokePath {
                moveTo(6.5f, 4.5f)
                lineTo(17.5f, 4.5f)
                lineTo(16.5f, 16.5f)
                lineTo(12f, 20f)
                lineTo(7.5f, 16.5f)
                close()
                moveTo(12f, 6.5f)
                lineTo(12f, 17f)
                moveTo(8.5f, 9.5f)
                lineTo(15.5f, 9.5f)
                moveTo(8.5f, 13.5f)
                lineTo(15.5f, 13.5f)
            }
        }
    }

    // 7. Cardio: Crisp heartbeat EKG wave inside pulse ring
    val Cardio: ImageVector by lazy {
        strokeIcon("Cardio") {
            strokePath {
                moveTo(3f, 12f)
                lineTo(7f, 12f)
                lineTo(9.2f, 6.5f)
                lineTo(12.5f, 17.5f)
                lineTo(15.2f, 10f)
                lineTo(17f, 12f)
                lineTo(21f, 12f)
            }
        }
    }

    // 8. Running: Dynamic forward sprinter geometric glyph
    val Running: ImageVector by lazy {
        strokeIcon("Running") {
            strokePath {
                moveTo(14.5f, 5.5f)
                arcTo(1.5f, 1.5f, 0f, true, true, 14.5f, 5.49f)
                moveTo(8f, 10.5f)
                lineTo(11.5f, 8.5f)
                lineTo(15f, 10f)
                lineTo(18.5f, 8.5f)
                moveTo(12.5f, 9.5f)
                lineTo(11f, 14.5f)
                lineTo(15.5f, 16.5f)
                lineTo(14.5f, 20f)
                moveTo(11f, 14.5f)
                lineTo(7.5f, 16.5f)
                lineTo(5.5f, 19.5f)
            }
        }
    }

    // 9. Cycling: Precision road bicycle frame & twin wheels
    val Cycling: ImageVector by lazy {
        strokeIcon("Cycling") {
            strokePath {
                moveTo(6.5f, 17.5f)
                arcTo(3f, 3f, 0f, true, true, 6.49f, 17.5f)
                moveTo(17.5f, 17.5f)
                arcTo(3f, 3f, 0f, true, true, 17.49f, 17.5f)
                moveTo(6.5f, 17.5f)
                lineTo(11.5f, 11f)
                lineTo(16f, 11f)
                lineTo(17.5f, 17.5f)
                moveTo(11.5f, 11f)
                lineTo(12.5f, 17.5f)
                lineTo(6.5f, 17.5f)
                moveTo(15f, 8f)
                lineTo(17.5f, 8f)
            }
        }
    }

    // 10. Full Body: Precision hexagonal barbell emblem
    val FullBody: ImageVector by lazy {
        strokeIcon("FullBody") {
            strokePath {
                moveTo(3f, 10f)
                lineTo(3f, 14f)
                moveTo(6f, 8f)
                lineTo(6f, 16f)
                moveTo(6f, 12f)
                lineTo(18f, 12f)
                moveTo(18f, 8f)
                lineTo(18f, 16f)
                moveTo(21f, 10f)
                lineTo(21f, 14f)
            }
        }
    }

    // 11. Nutrition: Minimalist clean bowl & fresh leaf sprig
    val Nutrition: ImageVector by lazy {
        strokeIcon("Nutrition") {
            strokePath {
                moveTo(4f, 12.5f)
                lineTo(20f, 12.5f)
                quadTo(19.5f, 19.5f, 12f, 19.5f)
                quadTo(4.5f, 19.5f, 4f, 12.5f)
                close()
                moveTo(12f, 12.5f)
                quadTo(12f, 6.5f, 17.5f, 5f)
                quadTo(17f, 10f, 12f, 10.5f)
                moveTo(8.5f, 9f)
                lineTo(10.5f, 12.5f)
            }
        }
    }

    // 12. Calories: Sharp athletic energy flame
    val Calories: ImageVector by lazy {
        strokeIcon("Calories") {
            strokePath {
                moveTo(12.5f, 3.5f)
                quadTo(17f, 7.5f, 17.5f, 13f)
                quadTo(17.8f, 18.5f, 12f, 20f)
                quadTo(6.2f, 18.5f, 6.5f, 13f)
                quadTo(6.8f, 9.5f, 9.5f, 7.5f)
                quadTo(9.5f, 10f, 11.5f, 10.5f)
                quadTo(11f, 6.5f, 12.5f, 3.5f)
                close()
            }
        }
    }

    // 13. Water: Geometric hydration droplet with sheen arc
    val Water: ImageVector by lazy {
        strokeIcon("Water") {
            strokePath {
                moveTo(12f, 3.5f)
                lineTo(17.5f, 11.5f)
                quadTo(19f, 14f, 18f, 16.5f)
                quadTo(16.8f, 20f, 12f, 20f)
                quadTo(7.2f, 20f, 6f, 16.5f)
                quadTo(5f, 14f, 6.5f, 11.5f)
                close()
                moveTo(9.5f, 14.5f)
                quadTo(9.5f, 16.8f, 11.5f, 17.2f)
            }
        }
    }

    // 14. Weight: Precision body scale / kettlebell dial
    val Weight: ImageVector by lazy {
        strokeIcon("Weight") {
            strokePath {
                moveTo(5f, 4.5f)
                lineTo(19f, 4.5f)
                quadTo(20f, 4.5f, 20f, 5.5f)
                lineTo(20f, 18.5f)
                quadTo(20f, 19.5f, 19f, 19.5f)
                lineTo(5f, 19.5f)
                quadTo(4f, 19.5f, 4f, 18.5f)
                lineTo(4f, 5.5f)
                quadTo(4f, 4.5f, 5f, 4.5f)
                close()
                moveTo(8f, 10.5f)
                quadTo(12f, 7f, 16f, 10.5f)
                moveTo(12f, 11.5f)
                lineTo(14f, 8.5f)
            }
        }
    }

    // 15. Progress: Upward trajectory line with peak node
    val Progress: ImageVector by lazy {
        strokeIcon("Progress") {
            strokePath {
                moveTo(4f, 18.5f)
                lineTo(20f, 18.5f)
                moveTo(5f, 14.5f)
                lineTo(9.5f, 10.5f)
                lineTo(13f, 13f)
                lineTo(19f, 6.5f)
                moveTo(15f, 6.5f)
                lineTo(19f, 6.5f)
                lineTo(19f, 10.5f)
            }
        }
    }

    // 16. Workout Completion: Bold circular badge with athletic checkmark
    val WorkoutComplete: ImageVector by lazy {
        strokeIcon("WorkoutComplete") {
            strokePath {
                moveTo(20f, 12f)
                arcTo(8f, 8f, 0f, true, true, 19.99f, 11.9f)
                moveTo(8.5f, 12.2f)
                lineTo(11f, 14.7f)
                lineTo(15.8f, 9.5f)
            }
        }
    }

    // 17. Rest Timer: Precision stopwatch bezel with crown & hand
    val RestTimer: ImageVector by lazy {
        strokeIcon("RestTimer") {
            strokePath {
                moveTo(9.5f, 3f)
                lineTo(14.5f, 3f)
                moveTo(12f, 3f)
                lineTo(12f, 5.5f)
                moveTo(18f, 7f)
                lineTo(19.5f, 5.5f)
                moveTo(19.5f, 13f)
                arcTo(7.5f, 7.5f, 0f, true, true, 19.49f, 12.9f)
                moveTo(12f, 13f)
                lineTo(12f, 9f)
                moveTo(12f, 13f)
                lineTo(15f, 14.5f)
            }
        }
    }

    fun forMuscleGroup(group: MuscleGroup): ImageVector = when (group) {
        MuscleGroup.CHEST -> Chest
        MuscleGroup.BACK -> Back
        MuscleGroup.SHOULDERS -> Shoulders
        MuscleGroup.BICEPS, MuscleGroup.TRICEPS, MuscleGroup.FOREARMS -> Arms
        MuscleGroup.QUADRICEPS, MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.CALVES -> Legs
        MuscleGroup.CORE -> Core
        MuscleGroup.CARDIO -> Cardio
        MuscleGroup.FULL_BODY -> FullBody
    }
}
