package com.example.domain

import com.example.R
import com.example.data.UserProfile

data class RankTier(
    val code: String,
    val title: String,
    val minXp: Int,
    val minLevel: Int,
    val evolutionStage: Int,
    val perk: String,
)

data class EvolutionStage(
    val stage: Int,
    val title: String,
    val rankRange: String,
    val minXp: Int,
    val drawableRes: Int,
    val auraLabel: String,
    val physiqueDesc: String,
)

data class MissionDef(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val isWeekly: Boolean,
    val targetValue: Int,
    val metricType: String, // "WORKOUTS_TODAY", "REPS_TOTAL", "WATER_ML", "MEALS_TODAY", "STREAK", "WORKOUTS_TOTAL"
)

data class AchievementDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val xpBonus: Int,
)

object RpgEngine {
    val ranks: List<RankTier> = listOf(
        RankTier("E", "Awakened Trainee", 0, 1, 1, "Base V-Taper home split unlocked"),
        RankTier("D", "Iron Recruit", 450, 3, 1, "Ember Rim Aura unlocked"),
        RankTier("C", "Ember Fighter", 1200, 6, 2, "Stage 2 Physique Evolution unlocked"),
        RankTier("B", "V-Frame Striker", 2600, 10, 2, "+10% Streak XP Multiplier"),
        RankTier("A", "Shadow Athlete", 4800, 15, 3, "Stage 3 V-Taper Jacket Aura unlocked"),
        RankTier("S", "Apex Hunter", 8200, 22, 3, "Golden Crest Glow unlocked"),
        RankTier("SS", "V-Taper Monarch", 13000, 30, 4, "Stage 4 Peak Monarch Evolution unlocked"),
    )

    val evolutionStages: List<EvolutionStage> = listOf(
        EvolutionStage(
            stage = 1,
            title = "Rookie Awakening",
            rankRange = "E – D Rank",
            minXp = 0,
            drawableRes = R.drawable.img_hunter_rank_e,
            auraLabel = "Charcoal Ember",
            physiqueDesc = "Lean beginner frame building push-up, pull, and core foundations."
        ),
        EvolutionStage(
            stage = 2,
            title = "Ember Fighter",
            rankRange = "C – B Rank",
            minXp = 1200,
            drawableRes = R.drawable.img_hunter_rank_c,
            auraLabel = "Blazing Ember",
            physiqueDesc = "Noticeably wider shoulders, fuller upper chest, and defined arms."
        ),
        EvolutionStage(
            stage = 3,
            title = "Shadow Athlete",
            rankRange = "A – S Rank",
            minXp = 4800,
            drawableRes = R.drawable.img_hunter_rank_a,
            auraLabel = "Ember Gold Flame",
            physiqueDesc = "Broad capped delts, sweeping lats, narrow waist, and visible abs."
        ),
        EvolutionStage(
            stage = 4,
            title = "V-Taper Monarch",
            rankRange = "SS Rank",
            minXp = 13000,
            drawableRes = R.drawable.img_hunter_rank_ss,
            auraLabel = "Molten Sovereign Gold",
            physiqueDesc = "Peak aesthetic anime male V-Taper physique with radiant golden aura."
        ),
    )

    val missions: List<MissionDef> = listOf(
        MissionDef("d_workout", "Daily Gate Clear", "Complete 1 home workout today", 120, false, 1, "WORKOUTS_TODAY"),
        MissionDef("d_water", "Hydration Protocol", "Drink 2,000 ml of water today", 60, false, 2000, "WATER_ML"),
        MissionDef("d_meals", "Fuel the Frame", "Log 2 protein-focused meals today", 75, false, 2, "MEALS_TODAY"),
        MissionDef("w_workouts", "Weekly Trial", "Complete 4 home sessions total", 280, true, 4, "WORKOUTS_TOTAL"),
        MissionDef("w_reps", "Volume Grind", "Accumulate 350 total reps", 260, true, 350, "REPS_TOTAL"),
        MissionDef("w_streak", "Iron Discipline", "Reach a 3-day training streak", 250, true, 3, "STREAK"),
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("first_steps", "First Steps", "Complete your first home workout.", 100),
        AchievementDef("rep_100", "Century Club", "Log 100 total bodyweight reps.", 120),
        AchievementDef("rep_500", "Relentless Frame", "Log 500 total bodyweight reps.", 250),
        AchievementDef("streak_3", "Ignition", "Keep a 3-day workout streak.", 150),
        AchievementDef("streak_7", "Unbroken Week", "Keep a 7-day workout streak.", 320),
        AchievementDef("fuel_log", "Fuel Strategist", "Log your first nutrition meal.", 80),
        AchievementDef("hydro_king", "Hydro Hunter", "Hit your daily water goal.", 90),
        AchievementDef("v_measured", "Measured Rise", "Save your body measurements.", 100),
        AchievementDef("rank_c", "Ember Evolved", "Reach C Rank and Stage 2.", 300),
        AchievementDef("rank_a", "Shadow Awakening", "Reach A Rank and Stage 3.", 500),
        AchievementDef("rank_ss", "Monarch Physique", "Ascend to SS Rank.", 1000),
        AchievementDef("workouts_10", "Gate Veteran", "Complete 10 total workouts.", 350),
    )

    // Smooth RPG curve: Level 1 -> 2 is 200 XP, scaling up gradually
    fun levelForXp(xp: Int): Int {
        var lvl = 1
        var needed = 200
        var remaining = xp.coerceAtLeast(0)
        while (remaining >= needed && lvl < 500) {
            remaining -= needed
            lvl += 1
            needed = 200 + (lvl - 1) * 90
        }
        return lvl
    }

    fun xpProgressWithinLevel(xp: Int): Pair<Int, Int> {
        var lvl = 1
        var needed = 200
        var remaining = xp.coerceAtLeast(0)
        while (remaining >= needed && lvl < 500) {
            remaining -= needed
            lvl += 1
            needed = 200 + (lvl - 1) * 90
        }
        return remaining to needed
    }

    fun rankForXp(xp: Int): RankTier =
        ranks.lastOrNull { xp >= it.minXp } ?: ranks.first()

    fun nextRankAfter(rankCode: String): RankTier? {
        val idx = ranks.indexOfFirst { it.code.equals(rankCode, ignoreCase = true) }
        return if (idx in 0 until ranks.lastIndex) ranks[idx + 1] else null
    }

    fun evolutionForRank(rankCode: String): EvolutionStage {
        val rank = ranks.firstOrNull { it.code.equals(rankCode, ignoreCase = true) } ?: ranks.first()
        return evolutionStages.firstOrNull { it.stage == rank.evolutionStage } ?: evolutionStages.first()
    }

    fun characterDrawableForRank(rankCode: String): Int =
        evolutionForRank(rankCode).drawableRes

    fun computeVTaperRatio(shouldersCm: Double, waistCm: Double): Double =
        if (shouldersCm > 0.0 && waistCm > 0.0) ((shouldersCm / waistCm) * 100.0).toInt() / 100.0 else 0.0

    fun evaluateNewAchievements(
        profile: UserProfile,
        mealsCount: Int,
        hitWaterGoal: Boolean,
        hasMeasurement: Boolean,
    ): List<AchievementDef> {
        val unlocked = profile.unlockedAchievementSet()
        return achievements.filter { def ->
            if (def.id in unlocked) return@filter false
            when (def.id) {
                "first_steps" -> profile.totalWorkouts >= 1
                "rep_100" -> profile.totalReps >= 100
                "rep_500" -> profile.totalReps >= 500
                "streak_3" -> profile.streakDays >= 3
                "streak_7" -> profile.streakDays >= 7
                "fuel_log" -> mealsCount >= 1
                "hydro_king" -> hitWaterGoal
                "v_measured" -> hasMeasurement
                "rank_c" -> ranks.indexOfFirst { it.code == profile.rank } >= 2
                "rank_a" -> ranks.indexOfFirst { it.code == profile.rank } >= 4
                "rank_ss" -> profile.rank == "SS"
                "workouts_10" -> profile.totalWorkouts >= 10
                else -> false
            }
        }
    }
}
