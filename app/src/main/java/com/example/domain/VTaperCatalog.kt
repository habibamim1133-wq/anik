package com.example.domain

enum class MuscleCategory(val id: String, val label: String, val shortLabel: String) {
    CHEST("CHEST", "Chest", "Chest"),
    SHOULDERS("SHOULDERS", "Shoulders", "Delts"),
    BACK("BACK", "Back", "Back"),
    ARMS("ARMS", "Arms", "Arms"),
    ABS("ABS", "Abs & Core", "Abs"),
    LEGS("LEGS", "Legs", "Legs"),
}

enum class Difficulty(val label: String, val xpMultiplier: Double) {
    BEGINNER("Beginner", 1.0),
    INTERMEDIATE("Intermediate", 1.25),
    ADVANCED("Advanced", 1.5),
}

enum class DemoPose {
    PUSH_UP,
    PIKE_PUSH_UP,
    ROW,
    PULL_UP_ALT,
    CURL,
    TRICEPS,
    PLANK,
    CRUNCH,
    LEG_RAISE,
    SQUAT,
    LUNGE,
    CALF_RAISE,
    GLUTE_BRIDGE,
    SHOULDER_TAP,
    SUPERMAN,
}

data class Exercise(
    val id: String,
    val name: String,
    val category: MuscleCategory,
    val targetMuscle: String,
    val difficulty: Difficulty,
    val defaultSets: Int,
    val defaultReps: Int,
    val isTimedSeconds: Boolean = false,
    val restSeconds: Int = 60,
    val householdNote: String = "Zero equipment",
    val beginnerAlternative: String,
    val progressionTip: String,
    val instructions: List<String>,
    val demoPose: DemoPose,
    val xpPerSet: Int,
)

data class ProgramDay(
    val dayNumber: Int,
    val title: String,
    val focusTag: String,
    val categorySummary: String,
    val estimatedMinutes: Int,
    val isRecoveryDay: Boolean,
    val exerciseIds: List<String>,
)

object VTaperCatalog {
    val exercises: List<Exercise> = listOf(
        // A. CHEST
        Exercise(
            id = "push_ups",
            name = "Push-Ups",
            category = MuscleCategory.CHEST,
            targetMuscle = "Mid Chest & Triceps",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 12,
            restSeconds = 60,
            beginnerAlternative = "Knee Push-Ups or Wall Push-Ups",
            progressionTip = "Slow 3-second lowering phase before switching to Decline Push-Ups.",
            instructions = listOf(
                "Place hands slightly wider than shoulders, body in a rigid plank line.",
                "Brace core and glutes so hips never sag.",
                "Lower chest until elbows reach 45° angle, then press cleanly to full lockout."
            ),
            demoPose = DemoPose.PUSH_UP,
            xpPerSet = 22
        ),
        Exercise(
            id = "wide_push_ups",
            name = "Wide Push-Ups",
            category = MuscleCategory.CHEST,
            targetMuscle = "Outer Chest Width",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 12,
            restSeconds = 60,
            beginnerAlternative = "Wide Knee Push-Ups",
            progressionTip = "Add a 2-second pause at the bottom for deep pectoral stretch.",
            instructions = listOf(
                "Set palms wider than standard push-ups with fingers angled slightly outward.",
                "Keep shoulder blades squeezed down away from ears.",
                "Lower with control until chest hovers just above the floor, press wide."
            ),
            demoPose = DemoPose.PUSH_UP,
            xpPerSet = 24
        ),
        Exercise(
            id = "diamond_push_ups",
            name = "Diamond Push-Ups",
            category = MuscleCategory.CHEST,
            targetMuscle = "Inner Chest & Triceps",
            difficulty = Difficulty.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = 10,
            restSeconds = 75,
            beginnerAlternative = "Elevated Diamond Push-Ups on bed or table",
            progressionTip = "Keep elbows tucked tightly past your ribs to overload triceps.",
            instructions = listOf(
                "Form a diamond beneath your sternum using thumbs and index fingers.",
                "Keep shoulders packed and torso locked rigid.",
                "Lower slowly until chest taps hands, then drive back up forcefully."
            ),
            demoPose = DemoPose.PUSH_UP,
            xpPerSet = 30
        ),
        Exercise(
            id = "decline_push_ups",
            name = "Decline Push-Ups",
            category = MuscleCategory.CHEST,
            targetMuscle = "Upper Chest & Front Delts",
            difficulty = Difficulty.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = 10,
            restSeconds = 75,
            householdNote = "Use sturdy chair or bed edge",
            beginnerAlternative = "Standard Push-Ups",
            progressionTip = "Elevate feet higher to shift even more tension onto upper pec shelf.",
            instructions = listOf(
                "Rest toes on a bed or chair while hands stay planted below shoulders.",
                "Brace your abs tight to keep your spine neutral.",
                "Lower your upper chest between your thumbs and press tall."
            ),
            demoPose = DemoPose.PUSH_UP,
            xpPerSet = 32
        ),
        Exercise(
            id = "incline_push_ups",
            name = "Incline Push-Ups",
            category = MuscleCategory.CHEST,
            targetMuscle = "Lower Chest & Beginner Base",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 15,
            restSeconds = 45,
            householdNote = "Use sturdy desk, bed, or wall",
            beginnerAlternative = "High Wall Push-Ups",
            progressionTip = "Lower hand elevation gradually until you transition to floor Push-Ups.",
            instructions = listOf(
                "Place hands firmly on an elevated sturdy surface at shoulder width.",
                "Step feet back into a straight diagonal plank.",
                "Lower chest to the edge, keeping elbows at 45°, and push smoothly back."
            ),
            demoPose = DemoPose.PUSH_UP,
            xpPerSet = 18
        ),

        // B. SHOULDERS
        Exercise(
            id = "pike_push_ups",
            name = "Pike Push-Ups",
            category = MuscleCategory.SHOULDERS,
            targetMuscle = "Broad Front & Side Delts",
            difficulty = Difficulty.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = 8,
            restSeconds = 75,
            beginnerAlternative = "Incline Pike Hold or Knee Pike Press",
            progressionTip = "Walk feet closer to hands for steeper vertical shoulder loading.",
            instructions = listOf(
                "Start in an inverted V / downward-dog shape with hips high.",
                "Bend elbows forward slightly and lower crown of head toward floor ahead of hands.",
                "Press powerfully through palms until arms lock overhead."
            ),
            demoPose = DemoPose.PIKE_PUSH_UP,
            xpPerSet = 32
        ),
        Exercise(
            id = "shoulder_taps",
            name = "Shoulder Taps",
            category = MuscleCategory.SHOULDERS,
            targetMuscle = "Shoulder Stability & Core",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 20,
            restSeconds = 45,
            beginnerAlternative = "Knee Plank Shoulder Taps",
            progressionTip = "Slow each tap to 3 seconds with zero hip sway.",
            instructions = listOf(
                "Hold a high plank with feet slightly wider than hip width.",
                "Lift one hand smoothly and tap the opposite shoulder without twisting.",
                "Alternate left and right steadily while locking your waist."
            ),
            demoPose = DemoPose.SHOULDER_TAP,
            xpPerSet = 22
        ),
        Exercise(
            id = "wall_walks",
            name = "Wall Walks",
            category = MuscleCategory.SHOULDERS,
            targetMuscle = "Capped Delts & Upper Traps",
            difficulty = Difficulty.ADVANCED,
            defaultSets = 3,
            defaultReps = 4,
            restSeconds = 90,
            householdNote = "Use clear wall space",
            beginnerAlternative = "Half Wall Walk + 15s Hold",
            progressionTip = "Pause chest close to wall for 5 seconds at peak position.",
            instructions = listOf(
                "Begin in push-up position with feet pressed against the wall.",
                "Step feet upward while walking hands carefully closer to the wall.",
                "Control your descent step by step without dropping hips."
            ),
            demoPose = DemoPose.PIKE_PUSH_UP,
            xpPerSet = 40
        ),
        Exercise(
            id = "elevated_pike_push_ups",
            name = "Elevated Pike Push-Ups",
            category = MuscleCategory.SHOULDERS,
            targetMuscle = "Overhead Deltoid Mass",
            difficulty = Difficulty.ADVANCED,
            defaultSets = 3,
            defaultReps = 8,
            restSeconds = 90,
            householdNote = "Use sturdy chair or bed edge",
            beginnerAlternative = "Floor Pike Push-Ups",
            progressionTip = "Increase pause depth to build handstand-strength shoulders.",
            instructions = listOf(
                "Place feet on a sturdy elevated surface and hinge hips vertically over shoulders.",
                "Lower head smoothly in a tripod line in front of your palms.",
                "Drive shoulders up hard to lock out tall."
            ),
            demoPose = DemoPose.PIKE_PUSH_UP,
            xpPerSet = 38
        ),

        // C. BACK
        Exercise(
            id = "backpack_rows",
            name = "Backpack Rows",
            category = MuscleCategory.BACK,
            targetMuscle = "Wide Lats & Mid-Back",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 4,
            defaultReps = 12,
            restSeconds = 60,
            householdNote = "Load backpack with books or water bottles",
            beginnerAlternative = "Light Backpack Bent-Over Rows",
            progressionTip = "Add extra books/bottles and hold top squeeze for 2 full seconds.",
            instructions = listOf(
                "Hinge hips back with flat spine and torso nearly parallel to floor.",
                "Grip sturdy backpack straps securely.",
                "Pull elbows back toward your hips, squeezing shoulder blades hard."
            ),
            demoPose = DemoPose.ROW,
            xpPerSet = 28
        ),
        Exercise(
            id = "reverse_snow_angels",
            name = "Reverse Snow Angels",
            category = MuscleCategory.BACK,
            targetMuscle = "Rear Delts, Upper Back & Posture",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 12,
            restSeconds = 45,
            beginnerAlternative = "Shorter Range Floor Y-T Raises",
            progressionTip = "Hold light water bottles in each hand for extra burn.",
            instructions = listOf(
                "Lie face down with forehead hovering lightly off the mat.",
                "Lift straight arms off floor and sweep from hips overhead in a wide arc.",
                "Squeeze back muscles continuously without touching floor."
            ),
            demoPose = DemoPose.SUPERMAN,
            xpPerSet = 22
        ),
        Exercise(
            id = "superman_hold",
            name = "Superman Hold",
            category = MuscleCategory.BACK,
            targetMuscle = "Lower Back & Rear Chain",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 30,
            isTimedSeconds = true,
            restSeconds = 45,
            beginnerAlternative = "Alternating Arm/Leg Lift Holds",
            progressionTip = "Extend hold to 45–60s with full glute and spinal engagement.",
            instructions = listOf(
                "Lie face down extending arms straight overhead.",
                "Simultaneously lift chest, arms, and legs cleanly off floor.",
                "Keep neck neutral looking down and hold steady."
            ),
            demoPose = DemoPose.SUPERMAN,
            xpPerSet = 20
        ),
        Exercise(
            id = "towel_band_rows",
            name = "Resistance / Towel Rows",
            category = MuscleCategory.BACK,
            targetMuscle = "Lats & Mid-Trap Thickness",
            difficulty = Difficulty.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = 12,
            restSeconds = 60,
            householdNote = "Use heavy towel looped on solid post or optional band",
            beginnerAlternative = "Seated Isometric Towel Pull",
            progressionTip = "Keep feet forward and lean back deeper for greater bodyweight resistance.",
            instructions = listOf(
                "Anchor a thick towel securely around a sturdy closed pillar or frame.",
                "Lean back with straight rigid torso and arms extended.",
                "Pull chest smoothly toward anchor, driving elbows behind ribs."
            ),
            demoPose = DemoPose.ROW,
            xpPerSet = 28
        ),
        Exercise(
            id = "doorway_pull_alt",
            name = "Doorway-Safe Pull-Up Alt",
            category = MuscleCategory.BACK,
            targetMuscle = "Wide V-Taper Lats",
            difficulty = Difficulty.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = 12,
            restSeconds = 75,
            householdNote = "Use thick towel on sturdy doorway floor slide or table",
            beginnerAlternative = "Floor Towel Lat Pulldown Slides",
            progressionTip = "Drive forearms straight down into floor for intense lat contraction.",
            instructions = listOf(
                "Lie face down on smooth floor holding a folded towel out in front.",
                "Press hands into the floor and pull your chest forward toward the towel.",
                "Squeeze lats down into pockets for 2 seconds each rep."
            ),
            demoPose = DemoPose.PULL_UP_ALT,
            xpPerSet = 30
        ),

        // D. ARMS
        Exercise(
            id = "close_grip_push_ups",
            name = "Close-Grip Push-Ups",
            category = MuscleCategory.ARMS,
            targetMuscle = "Triceps Horseshoe & Chest",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 12,
            restSeconds = 60,
            beginnerAlternative = "Close-Grip Knee Push-Ups",
            progressionTip = "Lower slowly and stop 1 inch from full lockout for constant tension.",
            instructions = listOf(
                "Set hands straight beneath shoulders with elbows pinned close to ribs.",
                "Keep shoulders proud and glutes engaged.",
                "Press forcefully through the heel of your palms using triceps."
            ),
            demoPose = DemoPose.PUSH_UP,
            xpPerSet = 24
        ),
        Exercise(
            id = "backpack_bicep_curls",
            name = "Backpack Bicep Curls",
            category = MuscleCategory.ARMS,
            targetMuscle = "Bicep Peak & Forearms",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 12,
            restSeconds = 60,
            householdNote = "Backpack with books or water jugs",
            beginnerAlternative = "Light Single-Strap Curls",
            progressionTip = "Lower over 3 full seconds with zero torso swinging.",
            instructions = listOf(
                "Stand tall gripping the top handle or straps of a loaded backpack.",
                "Pin elbows slightly in front of your ribs.",
                "Curl upward squeezing biceps tightly at the top, lower with strict control."
            ),
            demoPose = DemoPose.CURL,
            xpPerSet = 24
        ),
        Exercise(
            id = "triceps_extensions",
            name = "Triceps Extensions",
            category = MuscleCategory.ARMS,
            targetMuscle = "Long Head Triceps Mass",
            difficulty = Difficulty.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = 12,
            restSeconds = 60,
            householdNote = "Bodyweight on sturdy table edge or backpack",
            beginnerAlternative = "Wall Bodyweight Triceps Extensions",
            progressionTip = "Lower hands closer to floor height to amplify triceps tension.",
            instructions = listOf(
                "Grip sturdy edge at hip-to-chest height with arms extended forward.",
                "Bend strictly at the elbows, lowering forehead just below edge.",
                "Extend arms cleanly back to straight without flaring elbows wide."
            ),
            demoPose = DemoPose.TRICEPS,
            xpPerSet = 26
        ),

        // E. ABS & CORE
        Exercise(
            id = "plank",
            name = "Plank",
            category = MuscleCategory.ABS,
            targetMuscle = "Deep Core & Narrow Waist",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 45,
            isTimedSeconds = true,
            restSeconds = 45,
            beginnerAlternative = "Knee Forearm Plank (25s)",
            progressionTip = "Pull elbows softly toward toes (RKC Plank) for extreme ab tension.",
            instructions = listOf(
                "Rest on forearms with elbows directly underneath shoulders.",
                "Tuck pelvis slightly, squeeze glutes, and brace abs hard.",
                "Breathe steadily through your nose without sagging lower back."
            ),
            demoPose = DemoPose.PLANK,
            xpPerSet = 20
        ),
        Exercise(
            id = "reverse_crunches",
            name = "Reverse Crunches",
            category = MuscleCategory.ABS,
            targetMuscle = "Lower Abs Definition",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 15,
            restSeconds = 45,
            beginnerAlternative = "Bent-Knee Heel Taps",
            progressionTip = "Exhale sharply as hips peel slightly off floor at the top.",
            instructions = listOf(
                "Lie on back with knees bent at 90° and palms pressed flat beside hips.",
                "Curl pelvis upward bringing knees smoothly toward your chest.",
                "Lower slowly without letting lower back arch off floor."
            ),
            demoPose = DemoPose.CRUNCH,
            xpPerSet = 22
        ),
        Exercise(
            id = "leg_raises",
            name = "Leg Raises",
            category = MuscleCategory.ABS,
            targetMuscle = "Lower Abs & V-Line",
            difficulty = Difficulty.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = 12,
            restSeconds = 60,
            beginnerAlternative = "Single-Leg Bent Knee Raises",
            progressionTip = "Pause legs 2 inches above the mat for 2 seconds per rep.",
            instructions = listOf(
                "Lie flat pressing lower back solidly into the floor.",
                "Keep legs straight together and raise smoothly to 90°.",
                "Lower slowly with absolute core control."
            ),
            demoPose = DemoPose.LEG_RAISE,
            xpPerSet = 26
        ),
        Exercise(
            id = "bicycle_crunches",
            name = "Bicycle Crunches",
            category = MuscleCategory.ABS,
            targetMuscle = "Obliques & Tapered Core",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 20,
            restSeconds = 45,
            beginnerAlternative = "Slow Alternating Knee Crosses",
            progressionTip = "Pause 1 second on every elbow-to-knee rotation.",
            instructions = listOf(
                "Lie flat with fingertips lightly behind ears—never pull neck.",
                "Rotate shoulder across to opposite knee while extending other leg long.",
                "Move deliberately for crisp oblique definition."
            ),
            demoPose = DemoPose.CRUNCH,
            xpPerSet = 24
        ),
        Exercise(
            id = "hollow_body_hold",
            name = "Hollow Body Hold",
            category = MuscleCategory.ABS,
            targetMuscle = "Total Core & Aesthetic Tightness",
            difficulty = Difficulty.ADVANCED,
            defaultSets = 3,
            defaultReps = 30,
            isTimedSeconds = true,
            restSeconds = 60,
            beginnerAlternative = "Tucked Hollow Hold (knees pulled in)",
            progressionTip = "Extend arms straight past ears to increase lever arm difficulty.",
            instructions = listOf(
                "Glue your lower back permanently flat onto the mat.",
                "Lift shoulder blades and straight legs a few inches off the ground.",
                "Hold a rigid banana curve with controlled breathing."
            ),
            demoPose = DemoPose.PLANK,
            xpPerSet = 34
        ),

        // F. LEGS
        Exercise(
            id = "bodyweight_squats",
            name = "Bodyweight Squats",
            category = MuscleCategory.LEGS,
            targetMuscle = "Quads, Glutes & Foundation",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 18,
            restSeconds = 60,
            beginnerAlternative = "Chair Box Squats",
            progressionTip = "Wear a loaded backpack or pause 2 seconds at the bottom.",
            instructions = listOf(
                "Stand shoulder-width apart with toes flared slightly outward.",
                "Sit hips down and back keeping chest lifted tall.",
                "Drive evenly through mid-foot to stand straight."
            ),
            demoPose = DemoPose.SQUAT,
            xpPerSet = 22
        ),
        Exercise(
            id = "lunges",
            name = "Lunges",
            category = MuscleCategory.LEGS,
            targetMuscle = "Quads, Glutes & Athletic Balance",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 12,
            restSeconds = 60,
            beginnerAlternative = "Static Split Squats holding wall",
            progressionTip = "Switch to Reverse Lunges carrying a heavy backpack.",
            instructions = listOf(
                "Step forward/back smoothly keeping torso tall and stacked.",
                "Lower rear knee until it lightly nears the floor.",
                "Drive powerfully through the front heel to return."
            ),
            demoPose = DemoPose.LUNGE,
            xpPerSet = 24
        ),
        Exercise(
            id = "bulgarian_split_squats",
            name = "Bulgarian Split Squats",
            category = MuscleCategory.LEGS,
            targetMuscle = "Sculpted Quads & Glutes",
            difficulty = Difficulty.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = 10,
            restSeconds = 75,
            householdNote = "Rear foot on bed or chair",
            beginnerAlternative = "Floor Split Squats",
            progressionTip = "Hold loaded backpack to unlock massive leg stimulus at home.",
            instructions = listOf(
                "Place rear instep onto a chair or bed edge a couple feet behind you.",
                "Drop hips vertically keeping front knee tracking over toes.",
                "Drive strongly through front heel and switch legs evenly."
            ),
            demoPose = DemoPose.LUNGE,
            xpPerSet = 34
        ),
        Exercise(
            id = "calf_raises",
            name = "Calf Raises",
            category = MuscleCategory.LEGS,
            targetMuscle = "Calves & Lower Leg Proportion",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 4,
            defaultReps = 20,
            restSeconds = 45,
            householdNote = "Flat floor or stair step edge",
            beginnerAlternative = "Two-Leg Wall-Supported Calf Raises",
            progressionTip = "Progress to Single-Leg Calf Raises with a 2-second top squeeze.",
            instructions = listOf(
                "Stand tall on balls of feet holding wall lightly for balance.",
                "Drive heels as high as possible pausing for a crisp squeeze.",
                "Lower slowly to full stretch before next rep."
            ),
            demoPose = DemoPose.CALF_RAISE,
            xpPerSet = 18
        ),
        Exercise(
            id = "glute_bridges",
            name = "Glute Bridges",
            category = MuscleCategory.LEGS,
            targetMuscle = "Glutes, Hamstrings & Posture",
            difficulty = Difficulty.BEGINNER,
            defaultSets = 3,
            defaultReps = 15,
            restSeconds = 45,
            beginnerAlternative = "Short-Range Glute Squeezes",
            progressionTip = "Progress to Single-Leg Elevated Glute Bridges.",
            instructions = listOf(
                "Lie on back with knees bent and heels close to hips.",
                "Drive through heels lifting hips until shoulders, hips, and knees align.",
                "Squeeze glutes hard at the top for 1 full second."
            ),
            demoPose = DemoPose.GLUTE_BRIDGE,
            xpPerSet = 20
        ),
    )

    val byId: Map<String, Exercise> = exercises.associateBy { it.id }

    fun byCategory(category: MuscleCategory): List<Exercise> =
        exercises.filter { it.category == category }

    val weeklyProgram: List<ProgramDay> = listOf(
        ProgramDay(
            dayNumber = 1,
            title = "Chest + Shoulders",
            focusTag = "UPPER WIDTH",
            categorySummary = "Chest, Delts",
            estimatedMinutes = 35,
            isRecoveryDay = false,
            exerciseIds = listOf("incline_push_ups", "push_ups", "wide_push_ups", "decline_push_ups", "pike_push_ups", "shoulder_taps")
        ),
        ProgramDay(
            dayNumber = 2,
            title = "Back + Arms",
            focusTag = "V-LAT TAPER",
            categorySummary = "Back, Arms",
            estimatedMinutes = 35,
            isRecoveryDay = false,
            exerciseIds = listOf("backpack_rows", "doorway_pull_alt", "reverse_snow_angels", "superman_hold", "backpack_bicep_curls", "close_grip_push_ups", "triceps_extensions")
        ),
        ProgramDay(
            dayNumber = 3,
            title = "Legs + Abs",
            focusTag = "BASE & CORE",
            categorySummary = "Legs, Abs",
            estimatedMinutes = 38,
            isRecoveryDay = false,
            exerciseIds = listOf("bodyweight_squats", "bulgarian_split_squats", "lunges", "glute_bridges", "calf_raises", "reverse_crunches", "plank")
        ),
        ProgramDay(
            dayNumber = 4,
            title = "Recovery + Mobility",
            focusTag = "RESTORATION",
            categorySummary = "Posture, Core",
            estimatedMinutes = 20,
            isRecoveryDay = true,
            exerciseIds = listOf("reverse_snow_angels", "superman_hold", "shoulder_taps", "plank")
        ),
        ProgramDay(
            dayNumber = 5,
            title = "Upper Body + V-Taper",
            focusTag = "PEAK AESTHETIC",
            categorySummary = "Delts, Lats, Chest",
            estimatedMinutes = 40,
            isRecoveryDay = false,
            exerciseIds = listOf("elevated_pike_push_ups", "wall_walks", "towel_band_rows", "backpack_rows", "diamond_push_ups", "decline_push_ups")
        ),
        ProgramDay(
            dayNumber = 6,
            title = "Core + Full Body",
            focusTag = "CONDITIONING",
            categorySummary = "Abs, Full Body",
            estimatedMinutes = 32,
            isRecoveryDay = false,
            exerciseIds = listOf("push_ups", "bodyweight_squats", "leg_raises", "bicycle_crunches", "hollow_body_hold", "shoulder_taps")
        ),
        ProgramDay(
            dayNumber = 7,
            title = "Rest and Recovery",
            focusTag = "GROWTH PHASE",
            categorySummary = "Sleep & Hydration",
            estimatedMinutes = 10,
            isRecoveryDay = true,
            exerciseIds = emptyList()
        ),
    )

    fun programDay(number: Int): ProgramDay =
        weeklyProgram.firstOrNull { it.dayNumber == number } ?: weeklyProgram.first()
}
