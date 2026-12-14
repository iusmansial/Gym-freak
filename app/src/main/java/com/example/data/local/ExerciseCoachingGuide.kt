package com.example.data.local

import com.example.data.model.Equipment
import com.example.data.model.MuscleGroup
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

enum class ExerciseMotionType {
    BENCH_PRESS,
    INCLINE_PRESS,
    PUSH_UP,
    DIP,
    CHEST_FLY,
    PULL_UP,
    LAT_PULLDOWN,
    BENT_OVER_ROW,
    SEATED_ROW,
    OVERHEAD_PRESS,
    LATERAL_RAISE,
    BICEP_CURL,
    TRICEPS_EXTENSION,
    SQUAT,
    LUNGE,
    LEG_PRESS_MACHINE,
    LEG_CURL,
    DEADLIFT_HINGE,
    HIP_THRUST,
    CALF_RAISE,
    PLANK_HOLD,
    CORE_CRUNCH,
    CARDIO_STRIDE,
    FULL_BODY_EXPLOSIVE
}

data class CoachingGuide(
    val difficulty: String,
    val steps: List<String>,
    val commonMistake: String,
    val breathingCue: String,
    val motionType: ExerciseMotionType = ExerciseMotionType.FULL_BODY_EXPLOSIVE,
    val tempoLabel: String = "2-1-1-0 Controlled",
    val secondaryMuscles: List<String> = emptyList(),
    val phaseLabels: List<String> = listOf("Setup", "Lower / Stretch", "Drive / Squeeze")
)

object ExerciseCoachingGuide {

    fun videoSearchUrl(exerciseName: String): String {
        val clean = exerciseName.trim().ifBlank { "strength training" }
        val encoded = URLEncoder.encode("$clean proper form tutorial", StandardCharsets.UTF_8.name())
        return "https://www.youtube.com/results?search_query=$encoded"
    }

    fun resolveMotionType(ex: ExerciseEntity): ExerciseMotionType {
        val lower = ex.name.lowercase(Locale.US)
        val muscle = ex.muscleEnum()
        val equip = ex.equipmentEnum()

        return when {
            lower.contains("turkish get-up") || lower.contains("clean & press") ||
                lower.contains("thruster") || lower.contains("squat-to-press") ||
                lower.contains("burpee") -> ExerciseMotionType.FULL_BODY_EXPLOSIVE
            lower.contains("calf") -> ExerciseMotionType.CALF_RAISE
            lower.contains("incline") && (lower.contains("press") || lower.contains("bench")) -> ExerciseMotionType.INCLINE_PRESS
            lower.contains("bench press") || lower.contains("chest press") -> ExerciseMotionType.BENCH_PRESS
            lower.contains("push-up") -> ExerciseMotionType.PUSH_UP
            lower.contains("dip") -> ExerciseMotionType.DIP
            lower.contains("rear delt") || lower.contains("reverse pec deck") ||
                lower.contains("lateral raise") || lower.contains("face pull") ||
                lower.contains("pull-apart") -> ExerciseMotionType.LATERAL_RAISE
            lower.contains("fly") || lower.contains("pec deck") -> ExerciseMotionType.CHEST_FLY
            lower.contains("pulldown") -> ExerciseMotionType.LAT_PULLDOWN
            lower.contains("pull-up") || lower.contains("chin-up") || lower.contains("dead hang") -> ExerciseMotionType.PULL_UP
            lower.contains("seated") && lower.contains("row") -> ExerciseMotionType.SEATED_ROW
            lower.contains("row") -> ExerciseMotionType.BENT_OVER_ROW
            lower.contains("overhead press") || lower.contains("shoulder press") ||
                lower.contains("arnold") || lower.contains("push press") -> ExerciseMotionType.OVERHEAD_PRESS
            lower.contains("leg curl") || lower.contains("nordic") -> ExerciseMotionType.LEG_CURL
            lower.contains("curl") -> ExerciseMotionType.BICEP_CURL
            lower.contains("pushdown") || lower.contains("skull") ||
                lower.contains("triceps") -> ExerciseMotionType.TRICEPS_EXTENSION
            lower.contains("wall sit") || lower.contains("plank") ||
                lower.contains("hollow") -> ExerciseMotionType.PLANK_HOLD
            lower.contains("split squat") || lower.contains("lunge") ||
                lower.contains("step-up") || lower.contains("kickback") ||
                lower.contains("monster walk") -> ExerciseMotionType.LUNGE
            lower.contains("leg press") || lower.contains("leg extension") ||
                lower.contains("abduction") -> ExerciseMotionType.LEG_PRESS_MACHINE
            lower.contains("squat") -> ExerciseMotionType.SQUAT
            lower.contains("deadlift") || lower.contains("rdl") ||
                lower.contains("pull-through") || lower.contains("swing") -> ExerciseMotionType.DEADLIFT_HINGE
            lower.contains("hip thrust") || lower.contains("glute bridge") -> ExerciseMotionType.HIP_THRUST
            lower.contains("dead bug") || lower.contains("leg raise") ||
                lower.contains("crunch") || lower.contains("woodchopper") ||
                lower.contains("pallof") || lower.contains("twist") -> ExerciseMotionType.CORE_CRUNCH
            lower.contains("carry") || lower.contains("climber") ||
                lower.contains("jump rope") || muscle == MuscleGroup.CARDIO ||
                equip == Equipment.CARDIO_MACHINE -> ExerciseMotionType.CARDIO_STRIDE
            else -> when (muscle) {
                MuscleGroup.CHEST -> ExerciseMotionType.BENCH_PRESS
                MuscleGroup.BACK -> if (equip == Equipment.BODYWEIGHT) ExerciseMotionType.PULL_UP else ExerciseMotionType.BENT_OVER_ROW
                MuscleGroup.SHOULDERS -> ExerciseMotionType.OVERHEAD_PRESS
                MuscleGroup.BICEPS, MuscleGroup.FOREARMS -> ExerciseMotionType.BICEP_CURL
                MuscleGroup.TRICEPS -> ExerciseMotionType.TRICEPS_EXTENSION
                MuscleGroup.QUADRICEPS -> ExerciseMotionType.SQUAT
                MuscleGroup.HAMSTRINGS -> ExerciseMotionType.DEADLIFT_HINGE
                MuscleGroup.GLUTES -> ExerciseMotionType.HIP_THRUST
                MuscleGroup.CALVES -> ExerciseMotionType.CALF_RAISE
                MuscleGroup.CORE -> ExerciseMotionType.CORE_CRUNCH
                MuscleGroup.CARDIO -> ExerciseMotionType.CARDIO_STRIDE
                MuscleGroup.FULL_BODY -> ExerciseMotionType.FULL_BODY_EXPLOSIVE
            }
        }
    }

    fun forExercise(ex: ExerciseEntity): CoachingGuide {
        val lower = ex.name.lowercase(Locale.US)
        val muscle = ex.muscleEnum()
        val equip = ex.equipmentEnum()
        val motionType = resolveMotionType(ex)

        val difficulty = when {
            lower.contains("turkish get-up") || lower.contains("nordic") || lower.contains("clean & press") ||
                lower.contains("pendlay") || lower.contains("front squat") -> "Advanced"
            equip == Equipment.BARBELL || equip == Equipment.KETTLEBELL ||
                lower.contains("bulgarian") || lower.contains("pull-up") || lower.contains("chin-up") ||
                lower.contains("dip") -> "Intermediate"
            else -> "Beginner-Friendly"
        }

        val secondary = secondaryMusclesFor(muscle, motionType, lower)

        val guide = when {
            lower.contains("wall sit") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Stand with your back flat against a sturdy wall and feet shoulder-width about two feet ahead.",
                    "Slide down until thighs are parallel to the floor with knees stacked cleanly over mid-feet.",
                    "Brace core, keep weight pressed through mid-foot and heels, and hold steady for target time."
                ),
                commonMistake = "Resting hands on thighs for support or letting knees collapse inward.",
                breathingCue = "Take steady rhythmic inhales and exhales rather than holding your breath.",
                motionType = motionType,
                tempoLabel = "Isometric Hold",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Set Back", "Parallel Hold", "Steady Breath")
            )
            lower.contains("dead hang") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Grip the pull-up bar slightly outside shoulder width with thumbs wrapped securely.",
                    "Keep arms straight and gently pack shoulders down slightly away from your ears.",
                    "Hang calmly with core lightly braced and legs still until target duration completes."
                ),
                commonMistake = "Letting shoulders shrug completely into ears or swinging legs.",
                breathingCue = "Breathe slowly and deeply through the nose while keeping grip tension steady.",
                motionType = motionType,
                tempoLabel = "Isometric Hang",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Firm Grip", "Pack Shoulders", "Steady Hang")
            )
            lower.contains("bottoms-up") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Grip the kettlebell handle firmly with the bell inverted vertically above your fist.",
                    "Tuck your elbow beside or slightly in front of your ribs at roughly a 90° bend.",
                    "Crush the handle and brace your forearm, shoulder, and core to keep the bell balanced."
                ),
                commonMistake = "Letting the wrist cock backward or flaring the elbow out away from the ribs.",
                breathingCue = "Use crisp, steady breaths behind a braced core while stabilizing the bell.",
                motionType = motionType,
                tempoLabel = "Isometric Grip",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Invert Bell", "Tuck Elbow", "Hold Steady")
            )
            lower.contains("turkish get-up") || lower.contains("clean & press") ||
                lower.contains("thruster") || lower.contains("squat-to-press") ||
                lower.contains("burpee") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    ex.instructions.ifBlank { "Set an athletic stance, brace your core 360°, and align joints before initiating." },
                    "Lower smoothly into the loading phase under control while keeping torso braced and balanced.",
                    "Drive explosively through the legs and hips to finish the full-body extension overhead."
                ),
                commonMistake = "Losing core tension during the transition or rushing the overhead lockout.",
                breathingCue = "Brace before the drop; exhale powerfully as you drive through the finish.",
                motionType = motionType,
                tempoLabel = "Explosive Control",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Setup & Rack", "Load / Squat", "Drive Overhead")
            )
            lower.contains("calf") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Place the balls of your feet securely on the edge of the step or platform with ankles free.",
                    "Lower heels smoothly into a deep bottom stretch, then drive upward onto your toes.",
                    "Pause and squeeze calves hard for 1 second at the top before controlling the descent."
                ),
                commonMistake = "Bouncing quickly through the bottom without pausing at peak stretch and contraction.",
                breathingCue = "Inhale during the bottom stretch; exhale as you press onto the balls of your feet.",
                motionType = motionType,
                tempoLabel = "2-1-1-1 Full Stretch",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Full Stretch", "Press Onto Toes", "Peak Squeeze")
            )
            lower.contains("leg curl") || lower.contains("nordic") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    if (lower.contains("nordic")) {
                        "Anchor ankles securely, kneel tall, and keep hips fully extended in line with torso."
                    } else {
                        "Align your knee joint with the machine pivot and keep hips pressed firmly into the pad."
                    },
                    if (lower.contains("nordic")) {
                        "Lower torso forward as slowly as possible using hamstring tension, catching lightly if needed."
                    } else {
                        "Curl heels smoothly toward your glutes by contracting hamstrings without lifting hips."
                    },
                    if (lower.contains("nordic")) {
                        "Pull yourself back up smoothly with hamstrings while keeping hips straight."
                    } else {
                        "Pause briefly at peak contraction, then lower steadily to near-full extension."
                    }
                ),
                commonMistake = if (lower.contains("nordic")) {
                    "Piking at the hips instead of maintaining a straight line from knees to shoulders."
                } else {
                    "Lifting hips off the pad or letting the weight slam down on the return."
                },
                breathingCue = "Exhale through peak hamstring effort; inhale smoothly during the controlled lengthening.",
                motionType = motionType,
                tempoLabel = "2-0-1-1 Hamstring",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Set & Align", "Curl Heels", "Peak Squeeze")
            )
            lower.contains("wrist curl") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Rest forearms flat along thighs or a bench with wrists hanging freely past the edge.",
                    "Let the weight roll gently toward fingertips, then curl wrists upward toward forearms.",
                    "Pause at peak forearm squeeze and lower slowly without lifting elbows."
                ),
                commonMistake = "Bouncing the wrists or pulling with elbows instead of isolating wrist flexion.",
                breathingCue = "Exhale as you curl wrists up; inhale as you uncurl to full extension.",
                motionType = motionType,
                tempoLabel = "2-0-1-1 Strict",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Brace Forearms", "Curl Wrists", "Peak Squeeze")
            )
            lower.contains("split squat") || lower.contains("lunge") || lower.contains("step-up") ||
                lower.contains("kickback") || lower.contains("monster walk") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    ex.instructions.ifBlank { "Set a balanced staggered stance with torso tall, ribs stacked, and core braced." },
                    "Lower smoothly with control while keeping front knee tracking cleanly over mid-toes.",
                    "Drive forcefully through the working leg's mid-foot and heel to return upright."
                ),
                commonMistake = "Letting the front knee cave inward or pushing excessively off the back toes.",
                breathingCue = "Inhale and brace on the descent; exhale as you drive back up.",
                motionType = motionType,
                tempoLabel = "2-1-1-0 Unilateral",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Split Stance", "Lower Controlled", "Drive Up")
            )
            lower.contains("leg press") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Place feet shoulder-width on the sled and keep lower back and glutes flat against the pad.",
                    "Unlock safety catches and lower the sled smoothly until knees reach ~90° without hips curling.",
                    "Press evenly through whole feet to extend legs just short of hard knee lockout."
                ),
                commonMistake = "Letting your tailbone curl off the pad at the bottom or locking knees aggressively.",
                breathingCue = "Inhale and brace before lowering the sled; exhale past the sticking point.",
                motionType = motionType,
                tempoLabel = "3-1-1-0 Controlled",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Brace on Pad", "Lower Sled", "Press Sled")
            )
            lower.contains("leg extension") || lower.contains("abduction") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    ex.instructions.ifBlank { "Align your joints cleanly with the machine pivot and grip side handles for stability." },
                    "Control the return smoothly without letting the weight stack slam between reps.",
                    "Drive into a crisp 1-second peak contraction at full range before lowering."
                ),
                commonMistake = "Swinging the torso or using fast momentum instead of controlled muscle tension.",
                breathingCue = "Exhale during exertion; inhale smoothly on the 2-second return.",
                motionType = motionType,
                tempoLabel = "2-0-1-1 Controlled",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Align Pivot", "Control Return", "Drive & Squeeze")
            )
            lower.contains("bench press") || lower.contains("chest press") ||
                (lower.contains("incline") && lower.contains("press")) -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set feet flat on the floor, squeeze glutes, and retract shoulder blades into the bench.",
                    if (lower.contains("close-grip")) {
                        "Grip evenly at shoulder width with wrists stacked and elbows tucked close to your ribs."
                    } else {
                        "Grip evenly just outside shoulder width with wrists stacked vertically over elbows."
                    },
                    "Lower smoothly with controlled elbows until touching chest, pause briefly, and drive straight up."
                ),
                commonMistake = "Flaring elbows out to 90° or bouncing the weight off the sternum.",
                breathingCue = "Inhale and brace at the top before lowering; exhale past the sticking point.",
                motionType = motionType,
                tempoLabel = "2-1-1-0 Controlled",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Set & Brace", "Lower to Chest", "Press to Lockout")
            )
            lower.contains("push-up") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    if (lower.contains("diamond")) {
                        "Place thumbs and index fingers close under chest with hands stable against the floor."
                    } else {
                        "Set hands slightly outside shoulder width with fingers spread for stability."
                    },
                    "Lock ribs down and squeeze glutes to maintain a rigid straight plank line.",
                    "Lower chest to an inch above the floor with controlled elbows, then press cleanly to lockout."
                ),
                commonMistake = "Letting hips sag or craning the neck toward the floor.",
                breathingCue = "Inhale on the descent; exhale forcefully as you press away from the floor.",
                motionType = motionType,
                tempoLabel = "2-1-1-0 Controlled",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Plank Setup", "Lower Chest", "Press Up")
            )
            lower.contains("squat") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set stance shoulder-width with toes turned slightly out for natural hip clearance.",
                    "Take a 360° core brace and initiate by sitting hips back and bending knees together.",
                    "Keep knees tracking over mid-toes and drive evenly through the whole foot to stand."
                ),
                commonMistake = "Letting knees cave inward or heels lift off the floor at the bottom.",
                breathingCue = "Big diaphragmatic brace at the top; hold through the bottom and exhale near lockout.",
                motionType = motionType,
                tempoLabel = "3-1-1-0 Controlled",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Stance & Brace", "Descend Deep", "Drive Up")
            )
            lower.contains("deadlift") || lower.contains("romanian") || lower.contains("rdl") ||
                lower.contains("pull-through") || lower.contains("swing") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set feet hip-width and keep weight centered over mid-foot with lats engaged.",
                    "Push hips straight back with a flat neutral spine while keeping weight close to your legs.",
                    "Drive feet into the floor and snap hips forward to lock out upright without hyperextending."
                ),
                commonMistake = "Rounding the lower back or letting the weight drift away from your body.",
                breathingCue = "Brace hard before initiating the hinge; exhale cleanly at top lockout.",
                motionType = motionType,
                tempoLabel = if (lower.contains("swing")) "Explosive Hinge" else "2-1-1-1 Crisp Lock",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Mid-Foot Set", "Hip Hinge", "Lockout")
            )
            lower.contains("hip thrust") || lower.contains("glute bridge") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    if (lower.contains("bridge")) {
                        "Lie supine with knees bent and feet flat hip-width close enough for vertical shins at top."
                    } else {
                        "Position mid-scapulae cleanly on the bench edge with shins vertical at top lockout."
                    },
                    "Tuck chin slightly and keep ribs stacked over pelvis rather than arching the lower back.",
                    "Drive through heels to full hip extension, pause 1 second at peak squeeze, and lower smoothly."
                ),
                commonMistake = "Overarching the lumbar spine instead of finishing with posterior pelvic tilt.",
                breathingCue = "Inhale at the bottom; exhale strongly as you lock out the hips.",
                motionType = motionType,
                tempoLabel = "2-0-1-1 Peak Pause",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Setup Position", "Drive Hips Up", "Peak Squeeze")
            )
            lower.contains("straight-arm") && lower.contains("pulldown") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Step back from the high pulley, hinge slightly at hips, and lock a soft bend in your elbows.",
                    "Keep arms long and sweep the bar down in an arc toward your thighs using your lats.",
                    "Squeeze lats briefly at the bottom, then control the bar overhead to a full shoulder stretch."
                ),
                commonMistake = "Bending the elbows into a triceps pushdown instead of sweeping from the shoulders.",
                breathingCue = "Exhale as you sweep the bar down; inhale smoothly as arms rise overhead.",
                motionType = motionType,
                tempoLabel = "2-0-1-1 Lat Sweep",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Hinge & Reach", "Sweep to Thighs", "Squeeze Lats")
            )
            lower.contains("pull-up") || lower.contains("chin-up") || lower.contains("pulldown") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Start from a full overhead stretch with shoulders packed slightly down away from ears.",
                    "Initiate the pull by driving elbows down toward your back pockets rather than shrugging.",
                    "Pull upper chest toward the bar, pause briefly, and return smoothly to a full stretch."
                ),
                commonMistake = "Swinging torso for momentum or cutting the top/bottom stretch short.",
                breathingCue = "Exhale as you pull to upper chest; inhale on the controlled 2-second return.",
                motionType = motionType,
                tempoLabel = "2-1-1-1 Full Stretch",
                secondaryMuscles = secondary,
                phaseLabels = if (motionType == ExerciseMotionType.LAT_PULLDOWN) {
                    listOf("Full Stretch", "Drive Elbows", "Pull to Chest")
                } else {
                    listOf("Full Stretch", "Drive Elbows", "Chest to Bar")
                }
            )
            lower.contains("row") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Stabilize your torso with a neutral spine and braced core before pulling.",
                    "Lead with the elbow, drawing the weight toward your lower ribs or hip crease.",
                    "Pause at peak contraction with shoulder blade retracted, then lower with full lat stretch."
                ),
                commonMistake = "Yanking with the lower back or shrugging traps toward the ears.",
                breathingCue = "Exhale during the row; inhale as you extend arms back to full stretch.",
                motionType = motionType,
                tempoLabel = "2-0-1-1 Squeeze",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Brace & Reach", "Row & Pull", "Peak Squeeze")
            )
            lower.contains("overhead press") || lower.contains("shoulder press") || lower.contains("arnold") || lower.contains("push press") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Squeeze glutes and brace abs so your ribcage stays stacked directly over your hips.",
                    "Start with forearms vertical under the weight and elbows slightly in front of the torso.",
                    "Press straight overhead until biceps align beside ears without leaning back."
                ),
                commonMistake = "Excessively arching the lower back to compensate for tight shoulders.",
                breathingCue = "Brace before pressing; exhale at lockout or smoothly on the return.",
                motionType = motionType,
                tempoLabel = "2-0-1-0 Vertical",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Setup Lockout", "Lower to Rack", "Press Overhead")
            )
            lower.contains("lateral raise") || lower.contains("face pull") || lower.contains("fly") || lower.contains("pull-apart") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set a tall posture with shoulders depressed and a soft, fixed bend at the elbows.",
                    "Move the resistance smoothly in an arc driven by the target muscle rather than body sway.",
                    "Control the eccentric lowering phase for 2 full seconds to maximize tension."
                ),
                commonMistake = "Using heavy momentum or elevating traps above shoulder height.",
                breathingCue = "Exhale as you raise or sweep; inhale slowly during the return.",
                motionType = motionType,
                tempoLabel = "2-0-1-1 Smooth Arc",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Set Posture", "Sweep Arc", "Peak & Return")
            )
            lower.contains("curl") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Start from full arm extension with upper arms pinned beside your torso and wrists neutral.",
                    "Curl upward smoothly along an arc without swinging hips or drifting elbows forward.",
                    "Squeeze biceps at the top for a beat, then lower all the way down under control."
                ),
                commonMistake = "Swinging torso backward to heave heavier weight through the bottom half.",
                breathingCue = "Exhale on the curl up; inhale smoothly as you extend the elbow.",
                motionType = motionType,
                tempoLabel = "2-0-1-1 Strict",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Full Extension", "Curl Up", "Peak Squeeze")
            )
            lower.contains("dip") && muscle == MuscleGroup.CHEST -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Support body on parallel bars with arms locked and lean torso slightly forward (~20°).",
                    "Lower smoothly with elbows angled back until shoulders dip slightly below elbows.",
                    "Drive palms down into the bars to press cleanly back to lockout without shrugging."
                ),
                commonMistake = "Dropping too fast into shoulder rounding or staying completely upright for triceps only.",
                breathingCue = "Inhale on the descent; exhale forcefully as you press back to top support.",
                motionType = motionType,
                tempoLabel = "2-1-1-0 Controlled",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Support & Lean", "Lower Deep", "Press to Lockout")
            )
            lower.contains("dip") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Keep torso tall and elbows tucked cleanly backward over the handles or bars.",
                    "Lower smoothly until elbows reach roughly a 90° bend without shoulders rolling forward.",
                    "Press forcefully through palms to full triceps lockout at the top."
                ),
                commonMistake = "Letting elbows flare wide or shrugging shoulders up toward your ears.",
                breathingCue = "Inhale as you bend elbows; exhale as you press to lockout.",
                motionType = motionType,
                tempoLabel = "2-1-1-0 Lockout",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Upright Setup", "Deep Bend", "Full Lockout")
            )
            lower.contains("triceps") || lower.contains("pushdown") || lower.contains("skull") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Lock upper arms in position and start with elbows bent in a full triceps stretch.",
                    "Extend forearms smoothly by contracting triceps while keeping elbows pinned.",
                    "Hit a crisp full lockout at peak squeeze, then control the return slowly."
                ),
                commonMistake = "Letting elbows flare wide or shoulders drift forward during extension.",
                breathingCue = "Exhale as you extend to lockout; inhale during the controlled bend.",
                motionType = motionType,
                tempoLabel = "2-0-1-1 Lockout",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Pin & Stretch", "Extend Arm", "Full Lockout")
            )
            lower.contains("plank") || lower.contains("dead bug") || lower.contains("hollow") ||
                lower.contains("leg raise") || lower.contains("crunch") || lower.contains("pallof") ||
                lower.contains("woodchopper") || lower.contains("twist") -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Set a neutral pelvis by gently tucking hips and flattening excessive low-back arch.",
                    "Brace abdominals and initiate controlled core flexion without yanking with neck or hips.",
                    "Pause briefly at peak tension, then return smoothly while keeping abs engaged."
                ),
                commonMistake = "Holding your breath completely or letting the lower back arch off support.",
                breathingCue = "Maintain steady, controlled nasal inhales and crisp exhales through braced abs.",
                motionType = motionType,
                tempoLabel = if (motionType == ExerciseMotionType.PLANK_HOLD) "Isometric Brace" else "2-1-1-1 Controlled",
                secondaryMuscles = secondary,
                phaseLabels = if (motionType == ExerciseMotionType.PLANK_HOLD) {
                    listOf("Align Spine", "Brace Core", "Steady Breath")
                } else {
                    listOf("Neutral Pelvis", "Flex & Brace", "Peak & Return")
                }
            )
            muscle == MuscleGroup.CARDIO || equip == Equipment.CARDIO_MACHINE -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    "Spend the first 2–3 minutes ramping cadence smoothly to warm joints and elevate heart rate.",
                    "Keep posture tall, shoulders relaxed, and breathing rhythmic throughout the interval.",
                    "Track pace, distance, or time consistently and finish with a 1–2 minute cool-down."
                ),
                commonMistake = "Starting intervals too aggressively in minute one and fading early.",
                breathingCue = "Use steady rhythmic inhales and full exhales matched to your stride or stroke cadence.",
                motionType = motionType,
                tempoLabel = "Steady Rhythm",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Warm Cadence", "Rhythm Stride", "Smooth Finish")
            )
            else -> CoachingGuide(
                difficulty = difficulty,
                steps = listOf(
                    ex.instructions.ifBlank { "Set a balanced, stable stance and align joints cleanly before starting." },
                    "Control the lowering (eccentric) phase for 2 seconds and pause briefly in the stretched position.",
                    "Drive smoothly through full range of motion while keeping core braced and posture aligned."
                ),
                commonMistake = "Rushing reps with partial range of motion or breaking brace under fatigue.",
                breathingCue = "Inhale during the lowering/prep phase; exhale smoothly through exertion.",
                motionType = motionType,
                tempoLabel = "2-1-1-0 Controlled",
                secondaryMuscles = secondary,
                phaseLabels = listOf("Setup & Align", "Lower / Stretch", "Drive & Lock")
            )
        }

        val customNote = ex.instructions.trim()
        return if (ex.isCustom && customNote.isNotEmpty() && guide.steps.none { it.equals(customNote, ignoreCase = true) }) {
            guide.copy(steps = listOf(customNote) + guide.steps.drop(1))
        } else {
            guide
        }
    }

    private fun secondaryMusclesFor(
        primary: MuscleGroup,
        motionType: ExerciseMotionType,
        lowerName: String
    ): List<String> = when (motionType) {
        ExerciseMotionType.BENCH_PRESS, ExerciseMotionType.INCLINE_PRESS, ExerciseMotionType.PUSH_UP, ExerciseMotionType.DIP ->
            if (primary == MuscleGroup.TRICEPS) listOf("Chest", "Front Delts")
            else listOf("Triceps", "Front Delts")
        ExerciseMotionType.CHEST_FLY -> listOf("Front Delts")
        ExerciseMotionType.PULL_UP, ExerciseMotionType.LAT_PULLDOWN, ExerciseMotionType.BENT_OVER_ROW, ExerciseMotionType.SEATED_ROW ->
            listOf("Biceps", "Rear Delts", "Core")
        ExerciseMotionType.OVERHEAD_PRESS -> listOf("Triceps", "Upper Chest", "Core")
        ExerciseMotionType.LATERAL_RAISE ->
            if (lowerName.contains("face") || lowerName.contains("rear") || lowerName.contains("reverse")) listOf("Upper Back", "Traps")
            else listOf("Upper Traps")
        ExerciseMotionType.BICEP_CURL -> listOf("Forearms")
        ExerciseMotionType.TRICEPS_EXTENSION -> listOf("Shoulders")
        ExerciseMotionType.SQUAT -> listOf("Glutes", "Core", "Lower Back")
        ExerciseMotionType.LUNGE -> listOf("Glutes", "Hamstrings", "Core")
        ExerciseMotionType.LEG_PRESS_MACHINE -> listOf("Glutes")
        ExerciseMotionType.LEG_CURL -> listOf("Calves", "Glutes")
        ExerciseMotionType.DEADLIFT_HINGE -> listOf("Glutes", "Back", "Forearms")
        ExerciseMotionType.HIP_THRUST -> listOf("Hamstrings", "Core")
        ExerciseMotionType.CALF_RAISE -> listOf("Ankle Stabilizers")
        ExerciseMotionType.PLANK_HOLD, ExerciseMotionType.CORE_CRUNCH -> listOf("Hip Flexors", "Lower Back")
        ExerciseMotionType.CARDIO_STRIDE -> listOf("Legs", "Core", "Heart & Lungs")
        ExerciseMotionType.FULL_BODY_EXPLOSIVE -> listOf("Legs", "Shoulders", "Core")
    }
}
