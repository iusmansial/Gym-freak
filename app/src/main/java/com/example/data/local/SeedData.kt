package com.example.data.local

import com.example.data.model.Equipment
import com.example.data.model.EquipmentAccess
import com.example.data.model.ExperienceLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.FoodCategory
import com.example.data.model.MealType
import com.example.data.model.MuscleGroup

object SeedData {

    data class TemplateRoutineSpec(
        val name: String,
        val focusTag: String,
        val exercises: List<Triple<String, Pair<Int, Int>, Double?>>
    )

    data class ProgramTemplate(
        val id: String,
        val name: String,
        val description: String,
        val daysPerWeek: Int,
        val targetGoal: FitnessGoal,
        val level: ExperienceLevel,
        val equipmentAccess: EquipmentAccess,
        val routines: List<TemplateRoutineSpec>,
        val weeklyDays: Map<Int, String>
    )

    fun programTemplates(): List<ProgramTemplate> = listOf(
        ProgramTemplate(
            id = "ppl_upper_5d",
            name = "Athletic PPL + Upper (5-Day)",
            description = "High-synergy push/pull/legs + upper strength & conditioning split.",
            daysPerWeek = 5,
            targetGoal = FitnessGoal.BUILD_MUSCLE,
            level = ExperienceLevel.INTERMEDIATE,
            equipmentAccess = EquipmentAccess.FULL_GYM,
            routines = listOf(
                TemplateRoutineSpec(
                    name = "Push Day",
                    focusTag = "Chest • Shoulders • Triceps",
                    exercises = listOf(
                        Triple("Barbell Bench Press", 3 to 10, 60.0),
                        Triple("Incline Dumbbell Press", 3 to 10, 22.0),
                        Triple("Overhead Shoulder Press", 3 to 10, 18.0),
                        Triple("Dumbbell Lateral Raises", 3 to 15, 8.0),
                        Triple("Triceps Rope Pushdown", 3 to 12, 20.0)
                    )
                ),
                TemplateRoutineSpec(
                    name = "Pull Day",
                    focusTag = "Back • Biceps • Rear Delts",
                    exercises = listOf(
                        Triple("Pull-Ups", 3 to 8, null),
                        Triple("Barbell Bent-Over Row", 3 to 10, 55.0),
                        Triple("Seated Cable Row", 3 to 12, 45.0),
                        Triple("Face Pulls", 3 to 15, 15.0),
                        Triple("EZ-Bar Bicep Curl", 3 to 12, 25.0)
                    )
                ),
                TemplateRoutineSpec(
                    name = "Legs & Power",
                    focusTag = "Quads • Hamstrings • Glutes",
                    exercises = listOf(
                        Triple("Barbell Back Squat", 4 to 8, 80.0),
                        Triple("Romanian Deadlift", 3 to 10, 70.0),
                        Triple("Bulgarian Split Squat", 3 to 10, 16.0),
                        Triple("Lying Leg Curl", 3 to 12, 35.0),
                        Triple("Standing Calf Raises", 4 to 15, 50.0)
                    )
                ),
                TemplateRoutineSpec(
                    name = "Upper Body",
                    focusTag = "Compound Strength",
                    exercises = listOf(
                        Triple("Barbell Overhead Press", 3 to 8, 40.0),
                        Triple("Lat Pulldown", 3 to 12, 45.0),
                        Triple("Push-Ups", 3 to 20, null),
                        Triple("Single-Arm Dumbbell Row", 3 to 10, 24.0),
                        Triple("Hammer Curls", 3 to 12, 14.0)
                    )
                ),
                TemplateRoutineSpec(
                    name = "Cardio & Core",
                    focusTag = "Conditioning • Stability",
                    exercises = listOf(
                        Triple("Zone 2 Treadmill Run (min)", 1 to 30, null),
                        Triple("Hanging Leg Raises", 3 to 12, null),
                        Triple("Forearm Plank (Seconds)", 3 to 60, null),
                        Triple("Cable Woodchoppers", 3 to 12, 15.0)
                    )
                )
            ),
            weeklyDays = mapOf(
                1 to "Push Day",
                2 to "Pull Day",
                3 to "Legs & Power",
                5 to "Upper Body",
                6 to "Cardio & Core"
            )
        ),
        ProgramTemplate(
            id = "upper_lower_4d",
            name = "Upper / Lower Strength (4-Day)",
            description = "Twice-weekly upper/lower split balancing compound lifts and hypertrophy.",
            daysPerWeek = 4,
            targetGoal = FitnessGoal.RECOMP,
            level = ExperienceLevel.INTERMEDIATE,
            equipmentAccess = EquipmentAccess.FULL_GYM,
            routines = listOf(
                TemplateRoutineSpec(
                    name = "Upper Power",
                    focusTag = "Horizontal Press • Row",
                    exercises = listOf(
                        Triple("Barbell Bench Press", 4 to 6, 65.0),
                        Triple("Barbell Bent-Over Row", 4 to 8, 60.0),
                        Triple("Barbell Overhead Press", 3 to 8, 40.0),
                        Triple("Lat Pulldown", 3 to 10, 45.0),
                        Triple("EZ-Bar Bicep Curl", 3 to 12, 25.0),
                        Triple("Triceps Rope Pushdown", 3 to 12, 20.0)
                    )
                ),
                TemplateRoutineSpec(
                    name = "Lower Power",
                    focusTag = "Squat • Posterior Chain",
                    exercises = listOf(
                        Triple("Barbell Back Squat", 4 to 6, 85.0),
                        Triple("Romanian Deadlift", 3 to 8, 75.0),
                        Triple("Leg Press", 3 to 12, 120.0),
                        Triple("Lying Leg Curl", 3 to 12, 35.0),
                        Triple("Standing Calf Raises", 4 to 15, 50.0)
                    )
                ),
                TemplateRoutineSpec(
                    name = "Upper Hypertrophy",
                    focusTag = "Incline • Vertical Pull • Delts",
                    exercises = listOf(
                        Triple("Incline Dumbbell Press", 3 to 10, 22.0),
                        Triple("Seated Cable Row", 3 to 12, 45.0),
                        Triple("Dumbbell Lateral Raises", 4 to 15, 8.0),
                        Triple("Face Pulls", 3 to 15, 15.0),
                        Triple("Hammer Curls", 3 to 12, 14.0),
                        Triple("Overhead Cable Triceps Extension", 3 to 12, 17.5)
                    )
                ),
                TemplateRoutineSpec(
                    name = "Lower Hypertrophy",
                    focusTag = "Unilateral • Glutes • Core",
                    exercises = listOf(
                        Triple("Conventional Barbell Deadlift", 3 to 5, 100.0),
                        Triple("Bulgarian Split Squat", 3 to 10, 16.0),
                        Triple("Barbell Hip Thrust", 3 to 10, 80.0),
                        Triple("Leg Extension Machine", 3 to 15, 45.0),
                        Triple("Hanging Leg Raises", 3 to 12, null)
                    )
                )
            ),
            weeklyDays = mapOf(
                1 to "Upper Power",
                2 to "Lower Power",
                4 to "Upper Hypertrophy",
                5 to "Lower Hypertrophy"
            )
        ),
        ProgramTemplate(
            id = "full_body_3d",
            name = "Full Body Foundation (3-Day)",
            description = "Efficient 3x/week compound strength template for steady progression.",
            daysPerWeek = 3,
            targetGoal = FitnessGoal.MAINTAIN,
            level = ExperienceLevel.BEGINNER,
            equipmentAccess = EquipmentAccess.FULL_GYM,
            routines = listOf(
                TemplateRoutineSpec(
                    name = "Full Body A",
                    focusTag = "Squat • Press • Row",
                    exercises = listOf(
                        Triple("Barbell Back Squat", 3 to 8, 70.0),
                        Triple("Barbell Bench Press", 3 to 10, 55.0),
                        Triple("Barbell Bent-Over Row", 3 to 10, 50.0),
                        Triple("Dumbbell Lateral Raises", 3 to 15, 8.0),
                        Triple("Forearm Plank (Seconds)", 3 to 60, null)
                    )
                ),
                TemplateRoutineSpec(
                    name = "Full Body B",
                    focusTag = "Hinge • Overhead • Pulldown",
                    exercises = listOf(
                        Triple("Romanian Deadlift", 3 to 10, 65.0),
                        Triple("Barbell Overhead Press", 3 to 8, 35.0),
                        Triple("Lat Pulldown", 3 to 10, 45.0),
                        Triple("Leg Press", 3 to 12, 100.0),
                        Triple("Dead Bug", 3 to 16, null)
                    )
                )
            ),
            weeklyDays = mapOf(
                1 to "Full Body A",
                3 to "Full Body B",
                5 to "Full Body A"
            )
        ),
        ProgramTemplate(
            id = "dumbbell_home_4d",
            name = "Home Dumbbell Sculpt (4-Day)",
            description = "Complete dumbbell and bodyweight split built for home gyms.",
            daysPerWeek = 4,
            targetGoal = FitnessGoal.LOSE_FAT,
            level = ExperienceLevel.BEGINNER,
            equipmentAccess = EquipmentAccess.DUMBBELLS_HOME,
            routines = listOf(
                TemplateRoutineSpec(
                    name = "DB Upper Push & Pull",
                    focusTag = "Chest • Back • Arms",
                    exercises = listOf(
                        Triple("Flat Dumbbell Bench Press", 3 to 10, 20.0),
                        Triple("Single-Arm Dumbbell Row", 3 to 10, 22.0),
                        Triple("Overhead Shoulder Press", 3 to 10, 16.0),
                        Triple("Hammer Curls", 3 to 12, 12.0),
                        Triple("Overhead Triceps Extension", 3 to 12, 14.0)
                    )
                ),
                TemplateRoutineSpec(
                    name = "DB Lower & Glutes",
                    focusTag = "Quads • Hamstrings • Calves",
                    exercises = listOf(
                        Triple("Bulgarian Split Squat", 3 to 10, 14.0),
                        Triple("Dumbbell Romanian Deadlift", 3 to 12, 20.0),
                        Triple("Walking Lunges", 3 to 12, 14.0),
                        Triple("Dumbbell Single-Leg Calf Raise", 3 to 15, 12.0),
                        Triple("Forearm Plank (Seconds)", 3 to 60, null)
                    )
                ),
                TemplateRoutineSpec(
                    name = "DB Shoulders & Back",
                    focusTag = "Delts • Upper Back • Core",
                    exercises = listOf(
                        Triple("Incline Dumbbell Press", 3 to 10, 18.0),
                        Triple("Chest-Supported Dumbbell Row", 3 to 12, 16.0),
                        Triple("Arnold Press", 3 to 10, 14.0),
                        Triple("Dumbbell Lateral Raises", 3 to 15, 7.5),
                        Triple("Rear Delt Dumbbell Fly", 3 to 15, 7.5)
                    )
                ),
                TemplateRoutineSpec(
                    name = "DB Metabolic Conditioning",
                    focusTag = "Full Body • Fat Burn",
                    exercises = listOf(
                        Triple("Dumbbell Thrusters", 3 to 10, 12.0),
                        Triple("Dumbbell Reverse Lunge", 3 to 12, 14.0),
                        Triple("Push-Ups", 3 to 18, null),
                        Triple("Mountain Climbers", 3 to 30, null),
                        Triple("Dead Bug", 3 to 16, null)
                    )
                )
            ),
            weeklyDays = mapOf(
                1 to "DB Upper Push & Pull",
                2 to "DB Lower & Glutes",
                4 to "DB Shoulders & Back",
                6 to "DB Metabolic Conditioning"
            )
        ),
        ProgramTemplate(
            id = "bodyweight_3d",
            name = "Calisthenics Mastery (3-Day)",
            description = "Zero-equipment strength, relative power, and core control program.",
            daysPerWeek = 3,
            targetGoal = FitnessGoal.RECOMP,
            level = ExperienceLevel.BEGINNER,
            equipmentAccess = EquipmentAccess.BODYWEIGHT_ONLY,
            routines = listOf(
                TemplateRoutineSpec(
                    name = "Calisthenics Upper & Core",
                    focusTag = "Push • Pull • Core",
                    exercises = listOf(
                        Triple("Push-Ups", 4 to 15, null),
                        Triple("Pull-Ups", 3 to 8, null),
                        Triple("Diamond Push-Ups", 3 to 12, null),
                        Triple("Inverted Bodyweight Row", 3 to 12, null),
                        Triple("Hollow Body Hold (Seconds)", 3 to 40, null)
                    )
                ),
                TemplateRoutineSpec(
                    name = "Calisthenics Legs & Conditioning",
                    focusTag = "Legs • Glutes • Stamina",
                    exercises = listOf(
                        Triple("Bodyweight Step-Ups", 3 to 12, null),
                        Triple("Glute Bridge", 3 to 20, null),
                        Triple("Wall Sit (Seconds)", 3 to 60, null),
                        Triple("Single-Leg Bodyweight Calf Raise", 3 to 18, null),
                        Triple("Burpees", 3 to 15, null),
                        Triple("Side Plank (Seconds)", 3 to 45, null)
                    )
                )
            ),
            weeklyDays = mapOf(
                1 to "Calisthenics Upper & Core",
                3 to "Calisthenics Legs & Conditioning",
                5 to "Calisthenics Upper & Core"
            )
        )
    )

    fun recommendTemplateId(
        goal: FitnessGoal,
        level: ExperienceLevel,
        equipment: EquipmentAccess,
        daysPerWeek: Int
    ): String {
        return when (equipment) {
            EquipmentAccess.BODYWEIGHT_ONLY -> "bodyweight_3d"
            EquipmentAccess.DUMBBELLS_HOME -> "dumbbell_home_4d"
            EquipmentAccess.FULL_GYM -> when {
                daysPerWeek >= 5 && level != ExperienceLevel.BEGINNER -> "ppl_upper_5d"
                daysPerWeek >= 5 && goal == FitnessGoal.BUILD_MUSCLE -> "ppl_upper_5d"
                daysPerWeek == 4 -> "upper_lower_4d"
                daysPerWeek >= 5 -> "upper_lower_4d"
                else -> "full_body_3d"
            }
        }
    }

    fun starterExercises(): List<ExerciseEntity> = listOf(
        // CHEST (11)
        ExerciseEntity(
            name = "Barbell Bench Press",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Retract shoulder blades, arch slightly, lower bar with control to mid-chest, and drive vertically to full lockout.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 60.0, defaultRestSeconds = 120, isFavorite = true
        ),
        ExerciseEntity(
            name = "Incline Dumbbell Press",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Set bench to 30 degrees. Press dumbbells up and slightly inward while keeping elbows at roughly 45 degrees.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 22.0, defaultRestSeconds = 90, isFavorite = true
        ),
        ExerciseEntity(
            name = "Incline Barbell Bench Press",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Set bench at 30 degrees, lower barbell smoothly to upper chest, and press cleanly to lockout.",
            defaultSets = 3, defaultReps = 8, defaultWeightKg = 50.0, defaultRestSeconds = 120
        ),
        ExerciseEntity(
            name = "Flat Dumbbell Bench Press",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Lower dumbbells alongside mid-chest for a deep stretch, then press upward without clanging weights.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 24.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Decline Barbell Bench Press",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Secure legs on decline bench, lower bar to lower sternum under control, and press straight up.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 60.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Cable Chest Fly",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.CABLE.name,
            instructions = "Step forward with a soft bend in elbows, sweep handles together in front of sternum, squeeze chest for one second.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 12.5, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Low-to-High Cable Fly",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.CABLE.name,
            instructions = "Set pulleys low, arc handles upward toward upper-chest height with palms facing up for upper pec focus.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 10.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Pec Deck Machine Fly",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Align handles with mid-chest, keep shoulders pinned back, and bring arms together in a smooth arc.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 40.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Converging Chest Press Machine",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Brace back firmly against pad and press handles forward until arms are just short of lockout.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 50.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Push-Ups",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Maintain a rigid plank from head to heels, lower chest to just above the floor, and press explosively.",
            defaultSets = 3, defaultReps = 20, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true, isFavorite = true
        ),
        ExerciseEntity(
            name = "Weighted Chest Dips",
            muscleGroup = MuscleGroup.CHEST.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Lean torso slightly forward on parallel bars, lower until shoulders drop just below elbows, then press up.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = null, defaultRestSeconds = 90, isBodyweight = true
        ),

        // BACK (12)
        ExerciseEntity(
            name = "Pull-Ups",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Grip bar slightly wider than shoulders, pull chest toward bar by driving elbows down, lower to full dead hang.",
            defaultSets = 3, defaultReps = 8, defaultWeightKg = null, defaultRestSeconds = 120, isBodyweight = true, isFavorite = true
        ),
        ExerciseEntity(
            name = "Chin-Ups",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Take a shoulder-width underhand grip, pull collarbone toward bar, and lower under control.",
            defaultSets = 3, defaultReps = 8, defaultWeightKg = null, defaultRestSeconds = 120, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Inverted Bodyweight Row",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Keep body rigid from heels to shoulders under a bar and pull chest up to meet the bar.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = null, defaultRestSeconds = 75, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Barbell Bent-Over Row",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Hinge at hips to 45 degrees with neutral spine, pull bar toward lower ribs, pause briefly and lower smoothly.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 55.0, defaultRestSeconds = 90, isFavorite = true
        ),
        ExerciseEntity(
            name = "Pendlay Row",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Set torso nearly parallel to floor, pull barbell explosively from dead stop on floor to lower chest.",
            defaultSets = 4, defaultReps = 6, defaultWeightKg = 60.0, defaultRestSeconds = 120
        ),
        ExerciseEntity(
            name = "T-Bar Row",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Brace chest or hinge cleanly, drive elbows back to pull handles toward sternum, and control the descent.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 45.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Lat Pulldown",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.CABLE.name,
            instructions = "Sit tall with thighs secured, pull bar to upper chest while depressing shoulder blades, control the return.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 45.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Close-Grip V-Bar Pulldown",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.CABLE.name,
            instructions = "Pull neutral-grip attachment toward upper chest while keeping elbows tucked tight to ribs.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 45.0, defaultRestSeconds = 75
        ),
        ExerciseEntity(
            name = "Seated Cable Row",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.CABLE.name,
            instructions = "Keep torso upright, draw handle toward navel while squeezing shoulder blades together without swinging.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 45.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Straight-Arm Cable Pulldown",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.CABLE.name,
            instructions = "Hinge slightly with soft elbows and sweep bar down in an arc to thighs using lats.",
            defaultSets = 3, defaultReps = 14, defaultWeightKg = 20.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Single-Arm Dumbbell Row",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Brace one hand on a flat bench, row dumbbell toward hip with elbow tucked, stretch lat fully at bottom.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 24.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Chest-Supported Dumbbell Row",
            muscleGroup = MuscleGroup.BACK.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Lie face down on a 30-degree incline bench and row dumbbells toward hips without lifting chest.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 18.0, defaultRestSeconds = 75
        ),

        // SHOULDERS (11)
        ExerciseEntity(
            name = "Overhead Shoulder Press",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Brace core, press dumbbells overhead from ear height to lockout without flaring lower ribs.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 18.0, defaultRestSeconds = 90, isFavorite = true
        ),
        ExerciseEntity(
            name = "Arnold Press",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Start with palms facing you at chin level, rotate palms forward as you press overhead to lockout.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 16.0, defaultRestSeconds = 75
        ),
        ExerciseEntity(
            name = "Dumbbell Lateral Raises",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Raise dumbbells out to shoulder height with a slight forward lean and soft elbow bend, lower slowly.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 8.0, defaultRestSeconds = 60, isFavorite = true
        ),
        ExerciseEntity(
            name = "Rear Delt Dumbbell Fly",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Hinge torso forward, sweep dumbbells out wide in line with shoulders, and pause at the top.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 8.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Barbell Overhead Press",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Squeeze glutes and core, press bar straight overhead past face, finish with bar stacked over midfoot.",
            defaultSets = 4, defaultReps = 8, defaultWeightKg = 40.0, defaultRestSeconds = 120
        ),
        ExerciseEntity(
            name = "Push Press",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Perform a shallow knee dip, drive forcefully through heels, and press barbell overhead to lockout.",
            defaultSets = 4, defaultReps = 6, defaultWeightKg = 50.0, defaultRestSeconds = 120
        ),
        ExerciseEntity(
            name = "Cable Lateral Raises",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.CABLE.name,
            instructions = "Set pulley at wrist height, sweep arm out to shoulder level under constant cable tension.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 7.5, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Face Pulls",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.CABLE.name,
            instructions = "Pull rope attachment toward forehead while externally rotating hands apart to engage rear delts and upper back.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 15.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Machine Shoulder Press",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Adjust seat so handles align with shoulders and press overhead smoothly without shrugging traps.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 35.0, defaultRestSeconds = 75
        ),
        ExerciseEntity(
            name = "Reverse Pec Deck Fly",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Sit facing pad, sweep arms backward at shoulder height to isolate posterior deltoids.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 30.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Band Pull-Aparts",
            muscleGroup = MuscleGroup.SHOULDERS.name,
            equipment = Equipment.RESISTANCE_BAND.name,
            instructions = "Hold band at shoulder width with straight arms and pull apart until band touches chest.",
            defaultSets = 3, defaultReps = 20, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),

        // BICEPS (8)
        ExerciseEntity(
            name = "EZ-Bar Bicep Curl",
            muscleGroup = MuscleGroup.BICEPS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Pin elbows by sides, curl bar upward without swinging torso, squeeze biceps at top and lower in 2 seconds.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 25.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Straight Barbell Curl",
            muscleGroup = MuscleGroup.BICEPS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Grip barbell shoulder-width, keep ribs stacked over hips, and curl smoothly through full range.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 30.0, defaultRestSeconds = 75
        ),
        ExerciseEntity(
            name = "Incline Dumbbell Curl",
            muscleGroup = MuscleGroup.BICEPS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Sit on a 45-degree incline bench, let arms hang straight behind torso, curl smoothly through full range.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 12.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Hammer Curls",
            muscleGroup = MuscleGroup.BICEPS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Hold dumbbells with neutral palms-in grip, curl toward shoulders to emphasize brachialis and forearms.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 14.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Concentration Curl",
            muscleGroup = MuscleGroup.BICEPS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Brace elbow against inner thigh while seated and curl dumbbell cleanly toward shoulder.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 12.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Bayesian Cable Curl",
            muscleGroup = MuscleGroup.BICEPS.name,
            equipment = Equipment.CABLE.name,
            instructions = "Step ahead of a low pulley so your arm trails behind torso, then curl forward without moving elbow.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 10.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Cable Rope Hammer Curl",
            muscleGroup = MuscleGroup.BICEPS.name,
            equipment = Equipment.CABLE.name,
            instructions = "Hold rope handles with thumbs up and curl upward while keeping upper arms pinned to sides.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 17.5, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Preacher Curl Machine",
            muscleGroup = MuscleGroup.BICEPS.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Lock triceps onto angled pad, curl handles upward smoothly, and lower short of hyperextension.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 25.0, defaultRestSeconds = 60
        ),

        // TRICEPS (8)
        ExerciseEntity(
            name = "Triceps Rope Pushdown",
            muscleGroup = MuscleGroup.TRICEPS.name,
            equipment = Equipment.CABLE.name,
            instructions = "Lock upper arms against ribs, extend forearms fully and flare rope handles apart at bottom.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 20.0, defaultRestSeconds = 60, isFavorite = true
        ),
        ExerciseEntity(
            name = "Straight-Bar Triceps Pushdown",
            muscleGroup = MuscleGroup.TRICEPS.name,
            equipment = Equipment.CABLE.name,
            instructions = "Keep elbows fixed at sides and press bar straight down until elbows reach full extension.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 25.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Overhead Cable Triceps Extension",
            muscleGroup = MuscleGroup.TRICEPS.name,
            equipment = Equipment.CABLE.name,
            instructions = "Step forward with rope overhead, let hands travel behind head for a deep long-head stretch, then extend.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 17.5, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Overhead Triceps Extension",
            muscleGroup = MuscleGroup.TRICEPS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Hold dumbbell overhead with both hands, lower behind head keeping elbows narrow, then extend completely.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 16.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "EZ-Bar Skull Crushers",
            muscleGroup = MuscleGroup.TRICEPS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Lie flat on bench, hinge elbows to lower bar just behind forehead, and extend back up.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 25.0, defaultRestSeconds = 75
        ),
        ExerciseEntity(
            name = "Close-Grip Barbell Bench Press",
            muscleGroup = MuscleGroup.TRICEPS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Grip bar shoulder-width, keep elbows tucked close to torso on descent, and press powerfully.",
            defaultSets = 3, defaultReps = 8, defaultWeightKg = 55.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Dip Machine",
            muscleGroup = MuscleGroup.TRICEPS.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Sit upright with chest tall and press handles downward until triceps reach full lockout.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 50.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Diamond Push-Ups",
            muscleGroup = MuscleGroup.TRICEPS.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Place thumbs and index fingers together under chest, keep elbows tracking backward as you lower and press.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),

        // FOREARMS (5)
        ExerciseEntity(
            name = "Farmer's Carry",
            muscleGroup = MuscleGroup.FOREARMS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Grip heavy dumbbells at sides, pack shoulders back, brace core, and walk briskly for 30–40 steps.",
            defaultSets = 3, defaultReps = 40, defaultWeightKg = 28.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Seated Wrist Curls",
            muscleGroup = MuscleGroup.FOREARMS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Rest forearms on thighs with wrists past knees, let dumbbells roll to fingertips, then curl wrists upward.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 10.0, defaultRestSeconds = 45
        ),
        ExerciseEntity(
            name = "Reverse Barbell Curl",
            muscleGroup = MuscleGroup.FOREARMS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Use a pronated palms-down grip on barbell and curl smoothly to train brachioradialis and extensors.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 20.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Dead Hang (Seconds)",
            muscleGroup = MuscleGroup.FOREARMS.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Grip pull-up bar firmly with engaged shoulders and hold body suspended for target seconds.",
            defaultSets = 3, defaultReps = 45, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Kettlebell Bottoms-Up Hold",
            muscleGroup = MuscleGroup.FOREARMS.name,
            equipment = Equipment.KETTLEBELL.name,
            instructions = "Hold kettlebell inverted at shoulder height with elbow tucked to challenge wrist stability and grip.",
            defaultSets = 3, defaultReps = 30, defaultWeightKg = 12.0, defaultRestSeconds = 60
        ),

        // QUADRICEPS (10)
        ExerciseEntity(
            name = "Barbell Back Squat",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Brace core deeply, sit hips back and down until thighs reach parallel or below, drive forcefully through midfoot.",
            defaultSets = 4, defaultReps = 8, defaultWeightKg = 80.0, defaultRestSeconds = 150, isFavorite = true
        ),
        ExerciseEntity(
            name = "Barbell Front Squat",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Rack barbell across front delts with elbows high, descend upright between hips, and stand tall.",
            defaultSets = 4, defaultReps = 6, defaultWeightKg = 60.0, defaultRestSeconds = 150
        ),
        ExerciseEntity(
            name = "Bulgarian Split Squat",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Elevate rear foot on bench, lower back knee vertically toward floor while keeping front knee aligned over toes.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 16.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Dumbbell Reverse Lunge",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Step one foot backward, lower back knee gently toward floor, and drive through front foot to stand.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 16.0, defaultRestSeconds = 75
        ),
        ExerciseEntity(
            name = "Leg Press",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Place feet shoulder-width on sled, lower smoothly until knees reach 90 degrees without lifting lower back, press up.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 120.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Hack Squat Machine",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Set feet low-to-mid on platform, descend into deep knee flexion under control, and drive sled up.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 80.0, defaultRestSeconds = 120
        ),
        ExerciseEntity(
            name = "Leg Extension Machine",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Align knee joint with machine pivot, extend shins smoothly to full lockout, and lower in 2 seconds.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 45.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Goblet Squat",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            equipment = Equipment.KETTLEBELL.name,
            instructions = "Hold kettlebell or dumbbell tight at chest, keep torso tall, descend smoothly between knees and stand strong.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 20.0, defaultRestSeconds = 75
        ),
        ExerciseEntity(
            name = "Bodyweight Step-Ups",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Place full foot onto a knee-high box and drive upward through front heel without pushing off rear foot.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Wall Sit (Seconds)",
            muscleGroup = MuscleGroup.QUADRICEPS.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Press back flat against wall with thighs parallel to floor and hold steady for target seconds.",
            defaultSets = 3, defaultReps = 60, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),

        // HAMSTRINGS (7)
        ExerciseEntity(
            name = "Romanian Deadlift",
            muscleGroup = MuscleGroup.HAMSTRINGS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Soften knees, push hips straight back keeping bar close to thighs until deep hamstring stretch, drive hips forward.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 70.0, defaultRestSeconds = 120, isFavorite = true
        ),
        ExerciseEntity(
            name = "Stiff-Legged Barbell Deadlift",
            muscleGroup = MuscleGroup.HAMSTRINGS.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Maintain minimal knee bend, hinge hips backward keeping spine flat, and return smoothly via glutes and hamstrings.",
            defaultSets = 3, defaultReps = 8, defaultWeightKg = 65.0, defaultRestSeconds = 120
        ),
        ExerciseEntity(
            name = "Dumbbell Romanian Deadlift",
            muscleGroup = MuscleGroup.HAMSTRINGS.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Slide dumbbells down the front of thighs while pushing hips back, pause at mid-shin stretch, and stand.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 22.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Lying Leg Curl",
            muscleGroup = MuscleGroup.HAMSTRINGS.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Keep hips pressed into pad, curl heels toward glutes smoothly, hold peak contraction briefly.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 35.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Seated Leg Curl",
            muscleGroup = MuscleGroup.HAMSTRINGS.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Lock lap pad firmly over thighs, drive heels downward under seat, and control the return.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 40.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Nordic Hamstring Curl",
            muscleGroup = MuscleGroup.HAMSTRINGS.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Anchor ankles securely, keep hips extended, and lower torso forward as slowly as possible.",
            defaultSets = 3, defaultReps = 6, defaultWeightKg = null, defaultRestSeconds = 90, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Single-Leg Kettlebell RDL",
            muscleGroup = MuscleGroup.HAMSTRINGS.name,
            equipment = Equipment.KETTLEBELL.name,
            instructions = "Balance on one leg, hinge hips back while trailing rear leg straight behind you, then drive hip forward.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 16.0, defaultRestSeconds = 60
        ),

        // GLUTES (7)
        ExerciseEntity(
            name = "Barbell Hip Thrust",
            muscleGroup = MuscleGroup.GLUTES.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Rest upper back on bench, drive through heels to lift hips until torso is parallel to floor, squeeze glutes hard.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 80.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Walking Lunges",
            muscleGroup = MuscleGroup.GLUTES.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Take controlled forward strides lowering rear knee gently toward ground, push through front heel to step forward.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 14.0, defaultRestSeconds = 75
        ),
        ExerciseEntity(
            name = "Cable Glute Kickback",
            muscleGroup = MuscleGroup.GLUTES.name,
            equipment = Equipment.CABLE.name,
            instructions = "Attach ankle cuff to low pulley, keep torso steady, and sweep leg straight back squeezing glute at top.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 10.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Cable Pull-Through",
            muscleGroup = MuscleGroup.GLUTES.name,
            equipment = Equipment.CABLE.name,
            instructions = "Face away from low pulley with rope between legs, hinge hips back, and snap glutes upright.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 25.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Hip Abduction Machine",
            muscleGroup = MuscleGroup.GLUTES.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Press knees outward against pads in a controlled arc to target gluteus medius and upper glutes.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 45.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Glute Bridge",
            muscleGroup = MuscleGroup.GLUTES.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Lie supine with knees bent, press through heels to elevate hips, pause at top, and lower smoothly.",
            defaultSets = 3, defaultReps = 20, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Banded Lateral Monster Walk",
            muscleGroup = MuscleGroup.GLUTES.name,
            equipment = Equipment.RESISTANCE_BAND.name,
            instructions = "Place mini band around knees or ankles, drop into athletic quarter squat, and step laterally under tension.",
            defaultSets = 3, defaultReps = 20, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),

        // CALVES (5)
        ExerciseEntity(
            name = "Standing Calf Raises",
            muscleGroup = MuscleGroup.CALVES.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Lower heels below platform for a full stretch, rise high onto balls of feet and pause for one second.",
            defaultSets = 4, defaultReps = 15, defaultWeightKg = 50.0, defaultRestSeconds = 45
        ),
        ExerciseEntity(
            name = "Seated Calf Raises",
            muscleGroup = MuscleGroup.CALVES.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Position pad over lower thighs, drop heels deep for soleus stretch, then press up onto toes.",
            defaultSets = 4, defaultReps = 15, defaultWeightKg = 35.0, defaultRestSeconds = 45
        ),
        ExerciseEntity(
            name = "Leg Press Calf Raise",
            muscleGroup = MuscleGroup.CALVES.name,
            equipment = Equipment.MACHINE.name,
            instructions = "Place balls of feet on bottom edge of sled with near-straight knees and press ankles through full range.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 80.0, defaultRestSeconds = 45
        ),
        ExerciseEntity(
            name = "Dumbbell Single-Leg Calf Raise",
            muscleGroup = MuscleGroup.CALVES.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Hold dumbbell on same side as working leg, stand on a step edge, and perform full-range calf raises.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 14.0, defaultRestSeconds = 45
        ),
        ExerciseEntity(
            name = "Single-Leg Bodyweight Calf Raise",
            muscleGroup = MuscleGroup.CALVES.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Balance lightly on a wall, perform slow full-range raises on one foot before switching sides.",
            defaultSets = 3, defaultReps = 18, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),

        // CORE (10)
        ExerciseEntity(
            name = "Forearm Plank (Seconds)",
            muscleGroup = MuscleGroup.CORE.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Stack elbows under shoulders, tuck pelvis slightly, brace abs and glutes tightly for target seconds.",
            defaultSets = 3, defaultReps = 60, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Side Plank (Seconds)",
            muscleGroup = MuscleGroup.CORE.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Stack shoulder over elbow and align hips straight from head to heels to stabilize obliques.",
            defaultSets = 3, defaultReps = 45, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Hanging Leg Raises",
            muscleGroup = MuscleGroup.CORE.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Hang calmly from pull-up bar, curl pelvis upward raising legs smoothly without using momentum.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Dead Bug",
            muscleGroup = MuscleGroup.CORE.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Press lower back firmly into floor, extend opposite arm and leg slowly while exhaling, alternate sides.",
            defaultSets = 3, defaultReps = 16, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Hollow Body Hold (Seconds)",
            muscleGroup = MuscleGroup.CORE.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Press lower back into mat, lift shoulder blades and straight legs slightly off floor, and hold steady.",
            defaultSets = 3, defaultReps = 40, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Bicycle Crunches",
            muscleGroup = MuscleGroup.CORE.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Rotate ribcage toward opposite knee with controlled tempo without pulling on neck.",
            defaultSets = 3, defaultReps = 20, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Cable Woodchoppers",
            muscleGroup = MuscleGroup.CORE.name,
            equipment = Equipment.CABLE.name,
            instructions = "Pivot back foot and rotate torso diagonally across body with extended arms, controlling the eccentric.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 15.0, defaultRestSeconds = 45
        ),
        ExerciseEntity(
            name = "Kneeling Cable Crunch",
            muscleGroup = MuscleGroup.CORE.name,
            equipment = Equipment.CABLE.name,
            instructions = "Hold rope beside temples while kneeling and flex spine downward toward thighs without sitting hips back.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = 25.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Pallof Press",
            muscleGroup = MuscleGroup.CORE.name,
            equipment = Equipment.CABLE.name,
            instructions = "Stand perpendicular to cable stack, press handle straight out from sternum, and resist rotational pull.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = 12.5, defaultRestSeconds = 45
        ),
        ExerciseEntity(
            name = "Russian Twist",
            muscleGroup = MuscleGroup.CORE.name,
            equipment = Equipment.KETTLEBELL.name,
            instructions = "Lean back 45 degrees with braced core and rotate torso side-to-side tapping weight smoothly.",
            defaultSets = 3, defaultReps = 20, defaultWeightKg = 10.0, defaultRestSeconds = 45
        ),

        // CARDIO (9)
        ExerciseEntity(
            name = "Zone 2 Treadmill Run (min)",
            muscleGroup = MuscleGroup.CARDIO.name,
            equipment = Equipment.CARDIO_MACHINE.name,
            instructions = "Maintain an aerobic conversational pace targeting 65–75% max heart rate for target minutes.",
            defaultSets = 1, defaultReps = 30, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Incline Treadmill Power Walk (min)",
            muscleGroup = MuscleGroup.CARDIO.name,
            equipment = Equipment.CARDIO_MACHINE.name,
            instructions = "Set incline to 8–12% and stride briskly without holding handrails for steady low-impact conditioning.",
            defaultSets = 1, defaultReps = 25, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Indoor Cycling Intervals (min)",
            muscleGroup = MuscleGroup.CARDIO.name,
            equipment = Equipment.CARDIO_MACHINE.name,
            instructions = "Alternate 1 minute high cadence resistance climbs with 2 minutes easy spinning recovery.",
            defaultSets = 1, defaultReps = 25, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Rowing Ergometer (500m splits)",
            muscleGroup = MuscleGroup.CARDIO.name,
            equipment = Equipment.CARDIO_MACHINE.name,
            instructions = "Drive with legs first, lean back slightly, then pull handle cleanly to lower sternum. Log completed intervals.",
            defaultSets = 4, defaultReps = 500, defaultWeightKg = null, defaultRestSeconds = 90, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Assault Air Bike Sprints (Seconds)",
            muscleGroup = MuscleGroup.CARDIO.name,
            equipment = Equipment.CARDIO_MACHINE.name,
            instructions = "Drive arms and legs at maximum sustainable output for short anaerobic intervals.",
            defaultSets = 6, defaultReps = 20, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Stair Climber Steady State (min)",
            muscleGroup = MuscleGroup.CARDIO.name,
            equipment = Equipment.CARDIO_MACHINE.name,
            instructions = "Step smoothly upright without leaning on rails to keep glutes and aerobic system engaged.",
            defaultSets = 1, defaultReps = 20, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Elliptical Cross-Trainer (min)",
            muscleGroup = MuscleGroup.CARDIO.name,
            equipment = Equipment.CARDIO_MACHINE.name,
            instructions = "Maintain an even stride cadence with moderate resistance for joint-friendly endurance work.",
            defaultSets = 1, defaultReps = 25, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Jump Rope Conditioning (Seconds)",
            muscleGroup = MuscleGroup.CARDIO.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Bounce lightly on balls of feet with relaxed wrists turning the rope smoothly.",
            defaultSets = 5, defaultReps = 60, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Mountain Climbers",
            muscleGroup = MuscleGroup.CARDIO.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Hold a strong high plank and drive knees rapidly toward chest while keeping hips level.",
            defaultSets = 3, defaultReps = 30, defaultWeightKg = null, defaultRestSeconds = 45, isBodyweight = true
        ),

        // FULL BODY (7)
        ExerciseEntity(
            name = "Conventional Barbell Deadlift",
            muscleGroup = MuscleGroup.FULL_BODY.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Set midfoot under bar, flatten spine, pull slack out of bar, push floor away and lock hips upright.",
            defaultSets = 3, defaultReps = 5, defaultWeightKg = 100.0, defaultRestSeconds = 180, isFavorite = true
        ),
        ExerciseEntity(
            name = "Barbell Clean & Press",
            muscleGroup = MuscleGroup.FULL_BODY.name,
            equipment = Equipment.BARBELL.name,
            instructions = "Pull barbell explosively from floor to front rack, brace core, and press overhead cleanly.",
            defaultSets = 3, defaultReps = 6, defaultWeightKg = 45.0, defaultRestSeconds = 120
        ),
        ExerciseEntity(
            name = "Dumbbell Thrusters",
            muscleGroup = MuscleGroup.FULL_BODY.name,
            equipment = Equipment.DUMBBELL.name,
            instructions = "Squat deep with dumbbells at shoulders and use upward leg drive to press weights overhead in one motion.",
            defaultSets = 3, defaultReps = 10, defaultWeightKg = 14.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Kettlebell Swings",
            muscleGroup = MuscleGroup.FULL_BODY.name,
            equipment = Equipment.KETTLEBELL.name,
            instructions = "Hinge dynamically at hips and snap glutes forward to float kettlebell to chest height with relaxed arms.",
            defaultSets = 3, defaultReps = 20, defaultWeightKg = 16.0, defaultRestSeconds = 60
        ),
        ExerciseEntity(
            name = "Kettlebell Turkish Get-Up",
            muscleGroup = MuscleGroup.FULL_BODY.name,
            equipment = Equipment.KETTLEBELL.name,
            instructions = "Move deliberately from lying to standing while keeping kettlebell locked vertically overhead.",
            defaultSets = 3, defaultReps = 4, defaultWeightKg = 12.0, defaultRestSeconds = 90
        ),
        ExerciseEntity(
            name = "Burpees",
            muscleGroup = MuscleGroup.FULL_BODY.name,
            equipment = Equipment.BODYWEIGHT.name,
            instructions = "Drop smoothly to chest-to-floor plank, snap feet forward, and finish with a crisp vertical jump.",
            defaultSets = 3, defaultReps = 15, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        ),
        ExerciseEntity(
            name = "Banded Squat-to-Press",
            muscleGroup = MuscleGroup.FULL_BODY.name,
            equipment = Equipment.RESISTANCE_BAND.name,
            instructions = "Stand on resistance band with handles at shoulders, squat cleanly, and press arms overhead as you stand.",
            defaultSets = 3, defaultReps = 12, defaultWeightKg = null, defaultRestSeconds = 60, isBodyweight = true
        )
    )

    fun starterFoods(): List<FoodItemEntity> = listOf(
        // PROTEINS
        FoodItemEntity(name = "Chicken Breast (Grilled)", category = FoodCategory.PROTEIN.name, servingLabel = "150 g", calories = 248, proteinG = 46.5, carbsG = 0.0, fatG = 5.4, isFavorite = true),
        FoodItemEntity(name = "Whole Egg (Large)", category = FoodCategory.PROTEIN.name, servingLabel = "1 egg", calories = 72, proteinG = 6.3, carbsG = 0.4, fatG = 4.8, isFavorite = true),
        FoodItemEntity(name = "Egg Whites (Liquid)", category = FoodCategory.PROTEIN.name, servingLabel = "100 g", calories = 52, proteinG = 10.9, carbsG = 0.7, fatG = 0.2),
        FoodItemEntity(name = "Atlantic Salmon Fillet", category = FoodCategory.PROTEIN.name, servingLabel = "150 g", calories = 312, proteinG = 30.6, carbsG = 0.0, fatG = 20.1, isFavorite = true),
        FoodItemEntity(name = "Lean Ground Beef (93/7)", category = FoodCategory.PROTEIN.name, servingLabel = "150 g", calories = 228, proteinG = 31.5, carbsG = 0.0, fatG = 10.5),
        FoodItemEntity(name = "Sirloin Steak (Grilled)", category = FoodCategory.PROTEIN.name, servingLabel = "150 g", calories = 276, proteinG = 40.5, carbsG = 0.0, fatG = 11.7),
        FoodItemEntity(name = "Turkey Breast (Roasted)", category = FoodCategory.PROTEIN.name, servingLabel = "150 g", calories = 203, proteinG = 45.0, carbsG = 0.0, fatG = 1.5),
        FoodItemEntity(name = "Canned Tuna in Water", category = FoodCategory.PROTEIN.name, servingLabel = "1 can (120 g)", calories = 139, proteinG = 30.6, carbsG = 0.0, fatG = 1.0),
        FoodItemEntity(name = "Firm Tofu", category = FoodCategory.PROTEIN.name, servingLabel = "150 g", calories = 216, proteinG = 23.7, carbsG = 4.2, fatG = 12.6),
        FoodItemEntity(name = "Whey Protein Isolate", category = FoodCategory.PROTEIN.name, servingLabel = "1 scoop (30 g)", calories = 115, proteinG = 25.0, carbsG = 2.0, fatG = 0.5, isFavorite = true),
        FoodItemEntity(name = "Shrimp (Cooked)", category = FoodCategory.PROTEIN.name, servingLabel = "150 g", calories = 149, proteinG = 36.0, carbsG = 0.3, fatG = 0.5),
        FoodItemEntity(name = "Tempeh", category = FoodCategory.PROTEIN.name, servingLabel = "100 g", calories = 192, proteinG = 20.3, carbsG = 7.6, fatG = 10.8),

        // CARBS & GRAINS
        FoodItemEntity(name = "White Rice (Cooked)", category = FoodCategory.CARBS.name, servingLabel = "200 g", calories = 260, proteinG = 5.4, carbsG = 56.4, fatG = 0.6, isFavorite = true),
        FoodItemEntity(name = "Brown Rice (Cooked)", category = FoodCategory.CARBS.name, servingLabel = "200 g", calories = 222, proteinG = 5.2, carbsG = 46.0, fatG = 1.8),
        FoodItemEntity(name = "Rolled Oats (Dry)", category = FoodCategory.CARBS.name, servingLabel = "60 g", calories = 233, proteinG = 10.1, carbsG = 39.8, fatG = 4.1, isFavorite = true),
        FoodItemEntity(name = "Whole Wheat Bread", category = FoodCategory.CARBS.name, servingLabel = "1 slice (35 g)", calories = 88, proteinG = 4.2, carbsG = 15.0, fatG = 1.2, isFavorite = true),
        FoodItemEntity(name = "Sourdough Bread", category = FoodCategory.CARBS.name, servingLabel = "1 slice (45 g)", calories = 120, proteinG = 4.5, carbsG = 23.0, fatG = 0.8),
        FoodItemEntity(name = "Sweet Potato (Baked)", category = FoodCategory.CARBS.name, servingLabel = "180 g", calories = 162, proteinG = 3.6, carbsG = 37.3, fatG = 0.3),
        FoodItemEntity(name = "Russet Potato (Baked)", category = FoodCategory.CARBS.name, servingLabel = "200 g", calories = 194, proteinG = 5.2, carbsG = 43.0, fatG = 0.3),
        FoodItemEntity(name = "Quinoa (Cooked)", category = FoodCategory.CARBS.name, servingLabel = "185 g", calories = 222, proteinG = 8.1, carbsG = 39.4, fatG = 3.6),
        FoodItemEntity(name = "Whole Wheat Pasta (Cooked)", category = FoodCategory.CARBS.name, servingLabel = "150 g", calories = 186, proteinG = 8.0, carbsG = 39.8, fatG = 0.8),
        FoodItemEntity(name = "Black Beans (Cooked)", category = FoodCategory.CARBS.name, servingLabel = "130 g", calories = 171, proteinG = 11.5, carbsG = 30.8, fatG = 0.7),
        FoodItemEntity(name = "Lentils (Cooked)", category = FoodCategory.CARBS.name, servingLabel = "150 g", calories = 174, proteinG = 13.5, carbsG = 30.2, fatG = 0.6),
        FoodItemEntity(name = "Flour Tortilla (Medium)", category = FoodCategory.CARBS.name, servingLabel = "1 tortilla", calories = 140, proteinG = 4.0, carbsG = 24.0, fatG = 3.5),
        FoodItemEntity(name = "Bagel (Plain)", category = FoodCategory.CARBS.name, servingLabel = "1 bagel (105 g)", calories = 270, proteinG = 10.5, carbsG = 53.0, fatG = 1.5),

        // DAIRY
        FoodItemEntity(name = "Greek Yogurt (0% Fat)", category = FoodCategory.DAIRY.name, servingLabel = "200 g", calories = 118, proteinG = 20.4, carbsG = 7.2, fatG = 0.8, isFavorite = true),
        FoodItemEntity(name = "Cottage Cheese (Low-Fat)", category = FoodCategory.DAIRY.name, servingLabel = "150 g", calories = 123, proteinG = 16.5, carbsG = 5.4, fatG = 3.4),
        FoodItemEntity(name = "Skim Milk", category = FoodCategory.DAIRY.name, servingLabel = "250 ml", calories = 85, proteinG = 8.5, carbsG = 12.2, fatG = 0.2),
        FoodItemEntity(name = "Whole Milk", category = FoodCategory.DAIRY.name, servingLabel = "250 ml", calories = 152, proteinG = 8.0, carbsG = 12.0, fatG = 8.2),
        FoodItemEntity(name = "Cheddar Cheese", category = FoodCategory.DAIRY.name, servingLabel = "30 g", calories = 121, proteinG = 7.5, carbsG = 0.4, fatG = 10.0),
        FoodItemEntity(name = "Unsweetened Almond Milk", category = FoodCategory.BEVERAGE.name, servingLabel = "250 ml", calories = 35, proteinG = 1.2, carbsG = 1.5, fatG = 2.8),

        // FRUIT
        FoodItemEntity(name = "Banana (Medium)", category = FoodCategory.FRUIT.name, servingLabel = "1 medium (118 g)", calories = 105, proteinG = 1.3, carbsG = 27.0, fatG = 0.4, isFavorite = true),
        FoodItemEntity(name = "Apple (Medium)", category = FoodCategory.FRUIT.name, servingLabel = "1 medium (182 g)", calories = 95, proteinG = 0.5, carbsG = 25.1, fatG = 0.3),
        FoodItemEntity(name = "Blueberries", category = FoodCategory.FRUIT.name, servingLabel = "100 g", calories = 57, proteinG = 0.7, carbsG = 14.5, fatG = 0.3),
        FoodItemEntity(name = "Strawberries", category = FoodCategory.FRUIT.name, servingLabel = "150 g", calories = 48, proteinG = 1.0, carbsG = 11.5, fatG = 0.5),
        FoodItemEntity(name = "Orange (Medium)", category = FoodCategory.FRUIT.name, servingLabel = "1 medium", calories = 62, proteinG = 1.2, carbsG = 15.4, fatG = 0.2),
        FoodItemEntity(name = "Mango Chunks", category = FoodCategory.FRUIT.name, servingLabel = "150 g", calories = 90, proteinG = 1.2, carbsG = 22.5, fatG = 0.6),

        // VEGETABLES
        FoodItemEntity(name = "Broccoli (Steamed)", category = FoodCategory.VEGETABLE.name, servingLabel = "150 g", calories = 52, proteinG = 3.6, carbsG = 10.8, fatG = 0.6),
        FoodItemEntity(name = "Baby Spinach", category = FoodCategory.VEGETABLE.name, servingLabel = "60 g", calories = 14, proteinG = 1.7, carbsG = 2.2, fatG = 0.2),
        FoodItemEntity(name = "Asparagus Spears", category = FoodCategory.VEGETABLE.name, servingLabel = "120 g", calories = 26, proteinG = 2.9, carbsG = 4.9, fatG = 0.2),
        FoodItemEntity(name = "Mixed Salad Greens", category = FoodCategory.VEGETABLE.name, servingLabel = "100 g", calories = 20, proteinG = 1.5, carbsG = 3.5, fatG = 0.2),
        FoodItemEntity(name = "Bell Pepper (Red)", category = FoodCategory.VEGETABLE.name, servingLabel = "120 g", calories = 37, proteinG = 1.2, carbsG = 7.2, fatG = 0.4),
        FoodItemEntity(name = "Carrots (Raw)", category = FoodCategory.VEGETABLE.name, servingLabel = "100 g", calories = 41, proteinG = 0.9, carbsG = 9.6, fatG = 0.2),

        // HEALTHY FATS
        FoodItemEntity(name = "Avocado (Half)", category = FoodCategory.FATS.name, servingLabel = "1/2 avocado (75 g)", calories = 120, proteinG = 1.5, carbsG = 6.4, fatG = 11.0, isFavorite = true),
        FoodItemEntity(name = "Extra Virgin Olive Oil", category = FoodCategory.FATS.name, servingLabel = "1 tbsp (15 ml)", calories = 119, proteinG = 0.0, carbsG = 0.0, fatG = 13.5),
        FoodItemEntity(name = "Natural Peanut Butter", category = FoodCategory.FATS.name, servingLabel = "1 tbsp (16 g)", calories = 94, proteinG = 4.0, carbsG = 3.2, fatG = 8.0),
        FoodItemEntity(name = "Raw Almonds", category = FoodCategory.FATS.name, servingLabel = "28 g (23 nuts)", calories = 164, proteinG = 6.0, carbsG = 6.1, fatG = 14.2),
        FoodItemEntity(name = "Walnuts", category = FoodCategory.FATS.name, servingLabel = "28 g", calories = 185, proteinG = 4.3, carbsG = 3.9, fatG = 18.5),
        FoodItemEntity(name = "Chia Seeds", category = FoodCategory.FATS.name, servingLabel = "1 tbsp (14 g)", calories = 69, proteinG = 2.3, carbsG = 6.0, fatG = 4.4),

        // SNACKS & COMPLETE MEALS
        FoodItemEntity(name = "Protein Bar", category = FoodCategory.SNACK.name, servingLabel = "1 bar (60 g)", calories = 210, proteinG = 20.0, carbsG = 22.0, fatG = 7.0),
        FoodItemEntity(name = "Rice Cakes (Plain)", category = FoodCategory.SNACK.name, servingLabel = "2 cakes", calories = 70, proteinG = 1.4, carbsG = 14.6, fatG = 0.6),
        FoodItemEntity(name = "Dark Chocolate (70%)", category = FoodCategory.SNACK.name, servingLabel = "25 g", calories = 149, proteinG = 2.0, carbsG = 11.5, fatG = 10.6),
        FoodItemEntity(name = "Hummus", category = FoodCategory.SNACK.name, servingLabel = "50 g", calories = 83, proteinG = 4.0, carbsG = 7.1, fatG = 4.8),
        FoodItemEntity(name = "Honey", category = FoodCategory.SNACK.name, servingLabel = "1 tbsp (21 g)", calories = 64, proteinG = 0.1, carbsG = 17.3, fatG = 0.0),
        FoodItemEntity(name = "Black Coffee", category = FoodCategory.BEVERAGE.name, servingLabel = "240 ml", calories = 2, proteinG = 0.3, carbsG = 0.0, fatG = 0.0),
        FoodItemEntity(name = "Electrolyte Sports Drink", category = FoodCategory.BEVERAGE.name, servingLabel = "500 ml", calories = 120, proteinG = 0.0, carbsG = 30.0, fatG = 0.0)
    )

    fun starterSavedMeals(): List<SavedMealEntity> = listOf(
        SavedMealEntity(
            name = "Power Protein Oats",
            mealType = MealType.BREAKFAST.name,
            description = "Slow-release oats with whey isolate, banana, and peanut butter.",
            totalCalories = 547,
            totalProteinG = 40.4,
            totalCarbsG = 72.0,
            totalFatG = 13.0,
            ingredientsSummary = "60g oats, 1 scoop whey, 1 banana, 1 tbsp peanut butter",
            isFavorite = true
        ),
        SavedMealEntity(
            name = "Eggs & Whole Wheat Toast",
            mealType = MealType.BREAKFAST.name,
            description = "Classic balanced strength breakfast with avocado.",
            totalCalories = 440,
            totalProteinG = 22.5,
            totalCarbsG = 37.2,
            totalFatG = 23.0,
            ingredientsSummary = "2 eggs, 2 slices whole wheat bread, 1/2 avocado",
            isFavorite = true
        ),
        SavedMealEntity(
            name = "Chicken, Rice & Broccoli Bowl",
            mealType = MealType.LUNCH.name,
            description = "High-protein clean athlete staple bowl.",
            totalCalories = 620,
            totalProteinG = 55.5,
            totalCarbsG = 67.2,
            totalFatG = 12.6,
            ingredientsSummary = "150g grilled chicken, 200g white rice, 150g broccoli, 1/2 tbsp olive oil",
            isFavorite = true
        ),
        SavedMealEntity(
            name = "Salmon & Sweet Potato Plate",
            mealType = MealType.DINNER.name,
            description = "Omega-3 rich recovery dinner with greens.",
            totalCalories = 540,
            totalProteinG = 37.1,
            totalCarbsG = 42.2,
            totalFatG = 24.8,
            ingredientsSummary = "150g Atlantic salmon, 180g sweet potato, 120g asparagus",
            isFavorite = true
        ),
        SavedMealEntity(
            name = "Greek Yogurt Berry Parfait",
            mealType = MealType.SNACK.name,
            description = "High-protein afternoon recovery snack.",
            totalCalories = 290,
            totalProteinG = 24.2,
            totalCarbsG = 27.8,
            totalFatG = 9.0,
            ingredientsSummary = "200g Greek yogurt, 100g blueberries, 15g almonds, 1 tsp honey",
            isFavorite = true
        )
    )

    fun starterDietPlan(): List<DietPlanDayEntity> {
        val entries = mutableListOf<DietPlanDayEntity>()
        for (day in 1..7) {
            val isHighCarbDay = day in listOf(1, 2, 3, 5)
            entries += DietPlanDayEntity(
                id = "${day}_${MealType.BREAKFAST.name}",
                dayOfWeek = day,
                mealType = MealType.BREAKFAST.name,
                mealTitle = if (isHighCarbDay) "Power Protein Oats" else "Eggs & Whole Wheat Toast",
                ingredientsSummary = if (isHighCarbDay) "60g oats, 1 scoop whey, 1 banana, 1 tbsp PB" else "3 eggs, 2 slices toast, 1/2 avocado",
                calories = if (isHighCarbDay) 547 else 512,
                proteinG = if (isHighCarbDay) 40.4 else 28.8,
                carbsG = if (isHighCarbDay) 72.0 else 37.6,
                fatG = if (isHighCarbDay) 13.0 else 27.8
            )
            entries += DietPlanDayEntity(
                id = "${day}_${MealType.LUNCH.name}",
                dayOfWeek = day,
                mealType = MealType.LUNCH.name,
                mealTitle = if (day % 2 == 1) "Chicken, Rice & Broccoli Bowl" else "Turkey & Quinoa Power Bowl",
                ingredientsSummary = if (day % 2 == 1) "150g chicken, 200g rice, 150g broccoli" else "150g turkey, 185g quinoa, 100g greens, 1/2 avocado",
                calories = if (day % 2 == 1) 620 else 565,
                proteinG = if (day % 2 == 1) 55.5 else 54.6,
                carbsG = if (day % 2 == 1) 67.2 else 49.3,
                fatG = if (day % 2 == 1) 12.6 else 16.3
            )
            entries += DietPlanDayEntity(
                id = "${day}_${MealType.DINNER.name}",
                dayOfWeek = day,
                mealType = MealType.DINNER.name,
                mealTitle = if (day % 2 == 0) "Salmon & Sweet Potato Plate" else "Sirloin Steak & Roasted Potatoes",
                ingredientsSummary = if (day % 2 == 0) "150g salmon, 180g sweet potato, 120g asparagus" else "150g sirloin, 200g potato, 150g broccoli",
                calories = if (day % 2 == 0) 540 else 582,
                proteinG = if (day % 2 == 0) 37.1 else 49.3,
                carbsG = if (day % 2 == 0) 42.2 else 53.8,
                fatG = if (day % 2 == 0) 24.8 else 18.6
            )
            entries += DietPlanDayEntity(
                id = "${day}_${MealType.SNACK.name}",
                dayOfWeek = day,
                mealType = MealType.SNACK.name,
                mealTitle = "Greek Yogurt Berry Parfait",
                ingredientsSummary = "200g Greek yogurt, 100g blueberries, 15g almonds",
                calories = 290,
                proteinG = 24.2,
                carbsG = 27.8,
                fatG = 9.0
            )
        }
        return entries
    }
}
