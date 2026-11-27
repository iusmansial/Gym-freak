package com.example.data.local

import com.example.data.model.Equipment
import com.example.data.model.MuscleGroup
import java.util.Locale

data class CoachingGuide(
    val difficulty: String,
    val steps: List<String>,
    val commonMistake: String,
    val breathingCue: String
)

object ExerciseCoachingGuide {

    fun forExercise(ex: ExerciseEntity): CoachingGuide {
        val lower = ex.name.lowercase(Locale.US)
        val muscle = ex.muscleEnum()
        val equip = ex.equipmentEnum()

        val difficulty = when {
            lower.contains("turkish get-up") || lower.contains("nordic") || lower.contains("clean & press") ||
                lower.contains("pendlay") || lower.contains("front squat") -> "Advanced"
            equip == Equipment.BARBELL || equip == Equipment.KETTLEBELL ||
                lower.contains("bulgarian") || lower.contains("pull-up") || lower.contains("chin-up") ||
                lower.contains("dip") -> "Intermediate"
            else -> "Beginner-Friendly"
        }

        return when {
            lower.contains("bench press") || lower.contains("chest press") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set feet flat on the floor, squeeze glutes, and retract shoulder blades into the bench.",
                    "Grip evenly just outside shoulder width with wrists stacked vertically over elbows.",
                    "Lower smoothly with a ~45° elbow tuck until touching chest, pause briefly, and drive straight up."
                ),
                commonMistake = "Flaring elbows out to 90° or bouncing the weight off the sternum.",
                breathingCue = "Inhale and brace at the top before lowering; exhale past the sticking point."
            )
            lower.contains("push-up") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set hands slightly outside shoulder width with fingers spread for stability.",
                    "Lock ribs down and squeeze glutes to maintain a rigid straight plank line.",
                    "Lower chest to an inch above the floor with elbows at 45°, then press cleanly to lockout."
                ),
                commonMistake = "Letting hips sag or craning the neck toward the floor.",
                breathingCue = "Inhale on the descent; exhale forcefully as you press away from the floor."
            )
            lower.contains("squat") || lower.contains("leg press") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set stance shoulder-width with toes turned slightly out for natural hip clearance.",
                    "Take a 360° core brace and initiate by sitting hips back and bending knees together.",
                    "Keep knees tracking over mid-toes and drive evenly through the whole foot to stand."
                ),
                commonMistake = "Letting knees cave inward or heels lift off the floor at the bottom.",
                breathingCue = "Big diaphragmatic brace at the top; hold through the bottom and exhale near lockout."
            )
            lower.contains("deadlift") || lower.contains("romanian") || lower.contains("rdl") || lower.contains("pull-through") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set feet hip-width and keep weight centered over mid-foot with lats engaged.",
                    "Push hips straight back with a flat neutral spine while keeping weight close to your legs.",
                    "Drive feet into the floor and snap hips forward to lock out upright without hyperextending."
                ),
                commonMistake = "Rounding the lower back or letting the bar drift away from the shins.",
                breathingCue = "Brace hard before initiating the pull; exhale at the top or reset between reps."
            )
            lower.contains("hip thrust") || lower.contains("glute bridge") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Position mid-scapulae cleanly on the bench edge with shins vertical at top lockout.",
                    "Tuck chin slightly and keep ribs stacked over pelvis rather than arching the lower back.",
                    "Drive through heels to full hip extension, pause 1 second at peak squeeze, and lower smoothly."
                ),
                commonMistake = "Overarching the lumbar spine instead of finishing with posterior pelvic tilt.",
                breathingCue = "Inhale at the bottom; exhale strongly as you lock out the hips."
            )
            lower.contains("pull-up") || lower.contains("chin-up") || lower.contains("pulldown") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Start from a controlled hang with shoulders packed slightly down away from ears.",
                    "Initiate the pull by driving elbows down toward your back pockets rather than shrugging.",
                    "Pull upper chest toward the bar, pause briefly, and lower smoothly to a full stretch."
                ),
                commonMistake = "Swinging legs for momentum or cutting the bottom stretch short.",
                breathingCue = "Exhale as you pull chest to bar; inhale on the controlled 2-second descent."
            )
            lower.contains("row") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Stabilize your torso with a neutral spine and braced core before pulling.",
                    "Lead with the elbow, drawing the weight toward your lower ribs or hip crease.",
                    "Pause at peak contraction with shoulder blade retracted, then lower with full lat stretch."
                ),
                commonMistake = "Yanking with the lower back or shrugging traps toward the ears.",
                breathingCue = "Exhale during the row; inhale as you extend arms back to full stretch."
            )
            lower.contains("overhead press") || lower.contains("shoulder press") || lower.contains("arnold") || lower.contains("push press") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Squeeze glutes and brace abs so your ribcage stays stacked directly over your hips.",
                    "Start with forearms vertical under the weight and elbows slightly in front of the torso.",
                    "Press straight overhead until biceps align beside ears without leaning back."
                ),
                commonMistake = "Excessively arching the lower back to compensate for tight shoulders.",
                breathingCue = "Brace before pressing; exhale at lockout or smoothly on the return."
            )
            lower.contains("lateral raise") || lower.contains("face pull") || lower.contains("fly") || lower.contains("pull-apart") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set a tall posture with shoulders depressed and a soft, fixed bend at the elbows.",
                    "Move the resistance smoothly in an arc driven by the target muscle rather than body sway.",
                    "Control the eccentric lowering phase for 2 full seconds to maximize tension."
                ),
                commonMistake = "Using heavy momentum or elevating traps above shoulder height.",
                breathingCue = "Exhale as you raise or sweep; inhale slowly during the return."
            )
            lower.contains("curl") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Pin upper arms beside your torso (or on pad) and keep wrists neutral.",
                    "Curl upward smoothly without swinging hips or letting elbows drift forward excessively.",
                    "Squeeze at the top for a beat and lower all the way down under control."
                ),
                commonMistake = "Swinging torso backward to heave heavier weight through the bottom half.",
                breathingCue = "Exhale on the curl up; inhale smoothly as you extend the elbow."
            )
            lower.contains("triceps") || lower.contains("pushdown") || lower.contains("skull") || lower.contains("dip") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Lock upper arms in position so only the elbow joint hinges during the set.",
                    "Press or extend smoothly to a crisp full lockout to engage all three triceps heads.",
                    "Control the return until forearms compress fully against biceps for a deep stretch."
                ),
                commonMistake = "Letting elbows flare wide or shoulders roll forward at lockout.",
                breathingCue = "Exhale as you extend to lockout; inhale during the controlled bend."
            )
            lower.contains("plank") || lower.contains("dead bug") || lower.contains("hollow") ||
                lower.contains("leg raise") || lower.contains("crunch") || lower.contains("pallof") ||
                lower.contains("woodchopper") || lower.contains("twist") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set a neutral pelvis by gently tucking hips and flattening excessive low-back arch.",
                    "Brace abdominals as if preparing for a light tap before initiating each rep or hold.",
                    "Move slowly with zero hip shift or momentum, keeping tension squarely on the core."
                ),
                commonMistake = "Holding your breath completely or letting the lower back arch off support.",
                breathingCue = "Maintain steady, controlled nasal inhales and crisp exhales through braced abs."
            )
            muscle == MuscleGroup.CARDIO || equip == Equipment.CARDIO_MACHINE -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Spend the first 2–3 minutes ramping cadence smoothly to warm joints and elevate heart rate.",
                    "Keep posture tall, shoulders relaxed, and breathing rhythmic throughout the interval.",
                    "Track pace, distance, or time consistently and finish with a 1–2 minute cool-down."
                ),
                commonMistake = "Starting intervals too aggressively in minute one and fading early.",
                breathingCue = "Use steady rhythmic inhales and full exhales matched to your stride or stroke cadence."
            )
            else -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    ex.instructions.ifBlank { "Set a balanced, stable stance and align joints cleanly before starting." },
                    "Control the lowering (eccentric) phase for 2 seconds and pause briefly in the stretched position.",
                    "Drive smoothly through full range of motion while keeping core braced and posture aligned."
                ),
                commonMistake = "Rushing reps with partial range of motion or breaking brace under fatigue.",
                breathingCue = "Inhale during the lowering/prep phase; exhale smoothly through exertion."
            )
        }
    }
}
