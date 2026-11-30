package com.example.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import com.example.core.model.MuscleGroup

internal fun kinetiqStrokeIcon(
    name: String,
    block: ImageVector.Builder.() -> Unit
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply(block).build()

internal fun ImageVector.Builder.kinetiqStrokePath(block: PathBuilder.() -> Unit) {
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.75f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block
    )
}

/** Anatomical muscle-group & workout training icons (`24.dp` box, `1.75.dp` uniform stroke). */
object WorkoutIcons {
    val Chest: ImageVector by lazy {
        kinetiqStrokeIcon("Chest") {
            kinetiqStrokePath {
                moveTo(4f, 7f); lineTo(9f, 5.5f); lineTo(12f, 8f); lineTo(15f, 5.5f); lineTo(20f, 7f)
                lineTo(19f, 14f); quadTo(16f, 16.5f, 12f, 14.5f); quadTo(8f, 16.5f, 5f, 14f); close()
                moveTo(12f, 8f); lineTo(12f, 18.5f); moveTo(7f, 18.5f); lineTo(17f, 18.5f)
            }
        }
    }

    val Back: ImageVector by lazy {
        kinetiqStrokeIcon("Back") {
            kinetiqStrokePath {
                moveTo(4.5f, 6f); lineTo(19.5f, 6f); lineTo(16f, 16f); lineTo(14.5f, 20f)
                lineTo(9.5f, 20f); lineTo(8f, 16f); close()
                moveTo(12f, 6f); lineTo(12f, 20f); moveTo(8.5f, 10.5f); lineTo(12f, 12.5f); lineTo(15.5f, 10.5f)
            }
        }
    }

    val Shoulders: ImageVector by lazy {
        kinetiqStrokeIcon("Shoulders") {
            kinetiqStrokePath {
                moveTo(3.5f, 14f); quadTo(3.5f, 7.5f, 9f, 7.5f); lineTo(15f, 7.5f)
                quadTo(20.5f, 7.5f, 20.5f, 14f); moveTo(7.5f, 11.5f); lineTo(16.5f, 11.5f)
                moveTo(9f, 15.5f); lineTo(12f, 18.5f); lineTo(15f, 15.5f); moveTo(10f, 4.5f); lineTo(14f, 4.5f)
            }
        }
    }

    val Arms: ImageVector by lazy {
        kinetiqStrokeIcon("Arms") {
            kinetiqStrokePath {
                moveTo(6f, 18f); lineTo(15.5f, 18f); quadTo(19.5f, 18f, 19.5f, 14f)
                quadTo(19.5f, 10.5f, 15.5f, 10.5f); quadTo(12.5f, 10.5f, 11f, 13f)
                lineTo(8.5f, 9.5f); lineTo(10.5f, 6.5f); lineTo(7.5f, 5.5f); lineTo(4.5f, 9.5f); lineTo(6f, 18f)
            }
        }
    }

    val Legs: ImageVector by lazy {
        kinetiqStrokeIcon("Legs") {
            kinetiqStrokePath {
                moveTo(8f, 4f); lineTo(15f, 4f); lineTo(16.5f, 11f); lineTo(13.5f, 19.5f)
                lineTo(10.5f, 19.5f); lineTo(12f, 12f); lineTo(7.5f, 10.5f); close()
                moveTo(10.5f, 19.5f); lineTo(16f, 19.5f)
            }
        }
    }

    val Core: ImageVector by lazy {
        kinetiqStrokeIcon("Core") {
            kinetiqStrokePath {
                moveTo(6.5f, 4.5f); lineTo(17.5f, 4.5f); lineTo(16.5f, 16.5f)
                lineTo(12f, 20f); lineTo(7.5f, 16.5f); close()
                moveTo(12f, 6.5f); lineTo(12f, 17f)
                moveTo(8.5f, 9.5f); lineTo(15.5f, 9.5f); moveTo(8.5f, 13.5f); lineTo(15.5f, 13.5f)
            }
        }
    }

    val Cardio: ImageVector by lazy {
        kinetiqStrokeIcon("Cardio") {
            kinetiqStrokePath {
                moveTo(3f, 12f); lineTo(7f, 12f); lineTo(9.2f, 6.5f)
                lineTo(12.5f, 17.5f); lineTo(15.2f, 10f); lineTo(17f, 12f); lineTo(21f, 12f)
            }
        }
    }

    val Running: ImageVector by lazy {
        kinetiqStrokeIcon("Running") {
            kinetiqStrokePath {
                moveTo(14.5f, 5.5f); arcTo(1.5f, 1.5f, 0f, true, true, 14.5f, 5.49f)
                moveTo(8f, 10.5f); lineTo(11.5f, 8.5f); lineTo(15f, 10f); lineTo(18.5f, 8.5f)
                moveTo(12.5f, 9.5f); lineTo(11f, 14.5f); lineTo(15.5f, 16.5f); lineTo(14.5f, 20f)
                moveTo(11f, 14.5f); lineTo(7.5f, 16.5f); lineTo(5.5f, 19.5f)
            }
        }
    }

    val Cycling: ImageVector by lazy {
        kinetiqStrokeIcon("Cycling") {
            kinetiqStrokePath {
                moveTo(6.5f, 17.5f); arcTo(3f, 3f, 0f, true, true, 6.49f, 17.5f)
                moveTo(17.5f, 17.5f); arcTo(3f, 3f, 0f, true, true, 17.49f, 17.5f)
                moveTo(6.5f, 17.5f); lineTo(11.5f, 11f); lineTo(16f, 11f); lineTo(17.5f, 17.5f)
                moveTo(11.5f, 11f); lineTo(12.5f, 17.5f); lineTo(6.5f, 17.5f); moveTo(15f, 8f); lineTo(17.5f, 8f)
            }
        }
    }

    val FullBody: ImageVector by lazy {
        kinetiqStrokeIcon("FullBody") {
            kinetiqStrokePath {
                moveTo(3f, 10f); lineTo(3f, 14f); moveTo(6f, 8f); lineTo(6f, 16f)
                moveTo(6f, 12f); lineTo(18f, 12f); moveTo(18f, 8f); lineTo(18f, 16f)
                moveTo(21f, 10f); lineTo(21f, 14f)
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
