package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "Hunter",
    val age: Int = 21,
    val heightCm: Double = 175.0,
    val currentWeightKg: Double = 68.0,
    val targetWeightKg: Double = 72.0,
    val experienceLevel: String = "BEGINNER",
    val dietPreference: String = "STANDARD",
    val budgetTier: String = "ULTRA_BUDGET",
    val unitSystem: String = "METRIC",
    val dailyCaloriesTarget: Int = 2300,
    val dailyProteinG: Int = 140,
    val dailyCarbsG: Int = 270,
    val dailyFatG: Int = 70,
    val dailyWaterMl: Int = 3000,
    val restTimerSeconds: Int = 60,
    val xp: Int = 0,
    val level: Int = 1,
    val rank: String = "E",
    val streakDays: Int = 0,
    val totalWorkouts: Int = 0,
    val totalReps: Int = 0,
    val chestScore: Int = 0,
    val shouldersScore: Int = 0,
    val backScore: Int = 0,
    val armsScore: Int = 0,
    val absScore: Int = 0,
    val legsScore: Int = 0,
    val bonusStatStrength: Int = 0,
    val bonusStatEndurance: Int = 0,
    val bonusStatAesthetics: Int = 0,
    val bonusStatDiscipline: Int = 0,
    val availableStatPoints: Int = 0,
    val onboardingDone: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val lastWorkoutDateKey: String = "",
    val scheduleCsv: String = "1,2,3,4,5,6,7",
    val unlockedAchievementsCsv: String = "",
    val claimedMissionsCsv: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun unlockedAchievementSet(): Set<String> =
        unlockedAchievementsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun claimedMissionSet(): Set<String> =
        claimedMissionsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun scheduleDayOrder(): List<Int> {
        val parsed = scheduleCsv.split(",").mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
        return if (parsed.size == 7) parsed else listOf(1, 2, 3, 4, 5, 6, 7)
    }
}

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val programDayTitle: String = "",
    val categorySummary: String = "",
    val durationSeconds: Int = 0,
    val totalSets: Int = 0,
    val totalReps: Int = 0,
    val caloriesBurned: Int = 0,
    val xpEarned: Int = 0,
    val chestReps: Int = 0,
    val shouldersReps: Int = 0,
    val backReps: Int = 0,
    val armsReps: Int = 0,
    val absReps: Int = 0,
    val legsReps: Int = 0,
    val exerciseSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MealLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val mealSlot: String = "BREAKFAST",
    val foodName: String = "",
    val servingLabel: String = "",
    val servings: Double = 1.0,
    val calories: Int = 0,
    val proteinG: Int = 0,
    val carbsG: Int = 0,
    val fatG: Int = 0,
    val costBdt: Int = 0,
    val tag: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WaterLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val totalMl: Int = 0,
    val glasses: Int = 0,
    val targetMl: Int = 3000,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class BodyMetric(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val weightKg: Double = 0.0,
    val shouldersCm: Double = 0.0,
    val chestCm: Double = 0.0,
    val waistCm: Double = 0.0,
    val armsCm: Double = 0.0,
    val thighsCm: Double = 0.0,
    val vTaperRatio: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class XpEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val source: String = "",
    val amount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CoachMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface CoachUiState {
    data object Idle : CoachUiState
    data object Thinking : CoachUiState
    data class Streaming(val partialText: String) : CoachUiState
    data class Error(val message: String) : CoachUiState
}

enum class AppRoute {
    // Entry Flow (1..6)
    SPLASH,
    WELCOME,
    AUTH,
    ONBOARDING,
    BODY_PROFILE,
    GOAL_SETUP,

    // Main Tabs (7, 8, 9, 16, 19)
    HOME,
    TRAIN,
    DIARY,
    STATS,
    HUNTER,

    // Train Sub-Screens (10..15, 29)
    CATEGORIES,
    EXERCISE_LIBRARY,
    EXERCISE_DETAILS,
    ACTIVE_WORKOUT,
    REST_TIMER,
    WORKOUT_COMPLETE,
    WORKOUT_HISTORY,

    // Diary Sub-Screens (17, 18)
    MEAL_TRACKING,
    WATER_TRACKING,

    // Stats Sub-Screens (20, 21)
    WEIGHT_TRACKING,
    BODY_MEASUREMENTS,

    // Hunter Sub-Screens (22..27)
    XP_DASHBOARD,
    CHARACTER_LEVEL,
    RANK_PROGRESSION,
    DAILY_MISSIONS,
    ACHIEVEMENTS,
    CHARACTER_EVOLUTION,

    // Home / Utility Sub-Screens (28, 30)
    AI_COACH,
    SETTINGS,
}
