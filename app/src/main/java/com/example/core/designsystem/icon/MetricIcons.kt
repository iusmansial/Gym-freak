package com.example.core.designsystem.icon

import androidx.compose.ui.graphics.vector.ImageVector

/** Navigation, telemetry, and hardware chrome geometric line icons (`1.75.dp` stroke). */
object MetricIcons {
    val Home: ImageVector by lazy {
        kinetiqStrokeIcon("Home") {
            kinetiqStrokePath {
                moveTo(4f, 10.5f); lineTo(12f, 4f); lineTo(20f, 10.5f)
                lineTo(20f, 19.5f); lineTo(14.5f, 19.5f); lineTo(14.5f, 14f)
                lineTo(9.5f, 14f); lineTo(9.5f, 19.5f); lineTo(4f, 19.5f); close()
            }
        }
    }

    val Profile: ImageVector by lazy {
        kinetiqStrokeIcon("Profile") {
            kinetiqStrokePath {
                moveTo(12f, 11f); arcTo(3.5f, 3.5f, 0f, true, true, 11.99f, 11f)
                moveTo(5f, 19.5f); quadTo(6f, 14.5f, 12f, 14.5f); quadTo(18f, 14.5f, 19f, 19.5f)
            }
        }
    }

    val Nutrition: ImageVector by lazy {
        kinetiqStrokeIcon("Nutrition") {
            kinetiqStrokePath {
                moveTo(4f, 12.5f); lineTo(20f, 12.5f); quadTo(19.5f, 19.5f, 12f, 19.5f)
                quadTo(4.5f, 19.5f, 4f, 12.5f); close()
                moveTo(12f, 12.5f); quadTo(12f, 6.5f, 17.5f, 5f); quadTo(17f, 10f, 12f, 10.5f)
                moveTo(8.5f, 9f); lineTo(10.5f, 12.5f)
            }
        }
    }

    val Calories: ImageVector by lazy {
        kinetiqStrokeIcon("Calories") {
            kinetiqStrokePath {
                moveTo(12.5f, 3.5f); quadTo(17f, 7.5f, 17.5f, 13f); quadTo(17.8f, 18.5f, 12f, 20f)
                quadTo(6.2f, 18.5f, 6.5f, 13f); quadTo(6.8f, 9.5f, 9.5f, 7.5f)
                quadTo(9.5f, 10f, 11.5f, 10.5f); quadTo(11f, 6.5f, 12.5f, 3.5f); close()
            }
        }
    }

    val Water: ImageVector by lazy {
        kinetiqStrokeIcon("Water") {
            kinetiqStrokePath {
                moveTo(12f, 3.5f); lineTo(17.5f, 11.5f); quadTo(19f, 14f, 18f, 16.5f)
                quadTo(16.8f, 20f, 12f, 20f); quadTo(7.2f, 20f, 6f, 16.5f)
                quadTo(5f, 14f, 6.5f, 11.5f); close()
                moveTo(9.5f, 14.5f); quadTo(9.5f, 16.8f, 11.5f, 17.2f)
            }
        }
    }

    val Weight: ImageVector by lazy {
        kinetiqStrokeIcon("Weight") {
            kinetiqStrokePath {
                moveTo(5f, 4.5f); lineTo(19f, 4.5f); quadTo(20f, 4.5f, 20f, 5.5f)
                lineTo(20f, 18.5f); quadTo(20f, 19.5f, 19f, 19.5f); lineTo(5f, 19.5f)
                quadTo(4f, 19.5f, 4f, 18.5f); lineTo(4f, 5.5f); quadTo(4f, 4.5f, 5f, 4.5f); close()
                moveTo(8f, 10.5f); quadTo(12f, 7f, 16f, 10.5f); moveTo(12f, 11.5f); lineTo(14f, 8.5f)
            }
        }
    }

    val Progress: ImageVector by lazy {
        kinetiqStrokeIcon("Progress") {
            kinetiqStrokePath {
                moveTo(4f, 18.5f); lineTo(20f, 18.5f); moveTo(5f, 14.5f); lineTo(9.5f, 10.5f)
                lineTo(13f, 13f); lineTo(19f, 6.5f); moveTo(15f, 6.5f); lineTo(19f, 6.5f); lineTo(19f, 10.5f)
            }
        }
    }

    val WorkoutComplete: ImageVector by lazy {
        kinetiqStrokeIcon("WorkoutComplete") {
            kinetiqStrokePath {
                moveTo(20f, 12f); arcTo(8f, 8f, 0f, true, true, 19.99f, 11.9f)
                moveTo(8.5f, 12.2f); lineTo(11f, 14.7f); lineTo(15.8f, 9.5f)
            }
        }
    }

    val RestTimer: ImageVector by lazy {
        kinetiqStrokeIcon("RestTimer") {
            kinetiqStrokePath {
                moveTo(9.5f, 3f); lineTo(14.5f, 3f); moveTo(12f, 3f); lineTo(12f, 5.5f)
                moveTo(18f, 7f); lineTo(19.5f, 5.5f)
                moveTo(19.5f, 13f); arcTo(7.5f, 7.5f, 0f, true, true, 19.49f, 12.9f)
                moveTo(12f, 13f); lineTo(12f, 9f); moveTo(12f, 13f); lineTo(15f, 14.5f)
            }
        }
    }
}
