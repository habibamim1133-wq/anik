package com.example.domain

import kotlin.math.roundToInt

enum class MealSlot(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    SNACK("Snack"),
    DINNER("Dinner"),
}

enum class BudgetTier(val id: String, val label: String, val subtitle: String) {
    ULTRA_BUDGET("ULTRA_BUDGET", "Ultra-Budget", "Eggs, dal, rice, banana, peanuts"),
    BALANCED("BALANCED", "Balanced BD", "Eggs, fish, chicken, oats, milk"),
    HIGH_PROTEIN("HIGH_PROTEIN", "High-Protein", "Chicken, eggs, fish, oats, milk"),
}

enum class DietPreference(val id: String, val label: String) {
    STANDARD("STANDARD", "Standard"),
    HIGH_PROTEIN("HIGH_PROTEIN", "High Protein"),
    VEG_EGG("VEG_EGG", "Egg & Veg"),
}

data class BdFoodItem(
    val id: String,
    val name: String,
    val servingLabel: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val costBdt: Int,
    val tag: String,
    val isEggVegFriendly: Boolean = false,
    val budgetLevel: Int = 1, // 1=Ultra budget, 2=Balanced, 3=High protein
)

data class MacroTargets(
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val waterMl: Int,
)

object NutritionCatalog {
    val bdFoods: List<BdFoodItem> = listOf(
        BdFoodItem("eggs_2", "Boiled Eggs", "2 large eggs", 155, 13, 1, 11, 24, "Protein", true, 1),
        BdFoodItem("egg_whites_4", "Egg Whites", "4 whites", 70, 14, 1, 0, 48, "Lean", true, 2),
        BdFoodItem("rice_cooked", "Steamed Rice (Bhat)", "1.5 cup cooked", 300, 6, 67, 1, 15, "Energy", true, 1),
        BdFoodItem("dal_masoor", "Masoor Dal", "1 bowl thick (250ml)", 180, 12, 28, 2, 18, "Budget", true, 1),
        BdFoodItem("chicken_breast", "Chicken Breast / Curry", "150g cooked", 245, 42, 3, 7, 65, "High-Pro", false, 2),
        BdFoodItem("fish_rui", "Rui / Tilapia Fish", "140g cooked", 210, 30, 0, 9, 55, "Omega", false, 2),
        BdFoodItem("milk_cup", "Full Cream Milk", "1 glass (250ml)", 150, 8, 12, 8, 25, "Calcium", true, 1),
        BdFoodItem("banana_sagor", "Banana (Sagor Kola)", "2 medium", 190, 2, 48, 1, 20, "Pre-WO", true, 1),
        BdFoodItem("oats_bowl", "Oats with Water/Milk", "60g dry oats", 230, 8, 40, 4, 28, "Fiber", true, 2),
        BdFoodItem("peanuts_roasted", "Roasted Peanuts (Badam)", "35g handful", 205, 9, 7, 17, 15, "Fats", true, 1),
        BdFoodItem("mixed_veg", "Seasonal Vegetables (Sobji)", "1 large plate", 95, 4, 16, 2, 20, "Micros", true, 1),
        BdFoodItem("chola_boiled", "Boiled Chickpeas (Chola)", "1 cup cooked", 210, 11, 34, 3, 18, "Budget", true, 1),
        BdFoodItem("oats_banana_shake", "Oats Milk Banana Shake", "1 tall glass", 410, 15, 68, 9, 60, "Muscle", true, 2),
        BdFoodItem("fish_rice_dal", "Desi Power Plate", "Rice + Fish + Dal + Veg", 585, 44, 78, 10, 95, "Complete", false, 2),
        BdFoodItem("chicken_rice_veg", "V-Taper Chicken Bowl", "Rice + 150g Chicken + Veg", 610, 50, 74, 9, 100, "Peak", false, 3),
    )

    fun filteredFoods(budgetTier: String, dietPreference: String): List<BdFoodItem> {
        val maxBudget = when (budgetTier) {
            BudgetTier.ULTRA_BUDGET.id -> 2
            BudgetTier.BALANCED.id -> 3
            else -> 3
        }
        return bdFoods.filter { item ->
            val vegOk = if (dietPreference == DietPreference.VEG_EGG.id) item.isEggVegFriendly else true
            val budgetOk = item.budgetLevel <= maxBudget
            vegOk && budgetOk
        }.sortedBy {
            if (budgetTier == BudgetTier.ULTRA_BUDGET.id) it.costBdt else -it.proteinG
        }
    }

    fun calculateTargets(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        experienceLevel: String,
        targetWeightKg: Double,
    ): MacroTargets {
        // Mifflin-St Jeor male base BMR * moderate home training multiplier
        val bmr = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age) + 5.0
        val activity = when (experienceLevel) {
            "ADVANCED" -> 1.58
            "INTERMEDIATE" -> 1.48
            else -> 1.38
        }
        val tdee = bmr * activity
        val goalDelta = when {
            targetWeightKg > weightKg + 1.5 -> 200.0
            targetWeightKg < weightKg - 1.5 -> -280.0
            else -> 0.0
        }
        val calories = (tdee + goalDelta).roundToInt().coerceIn(1600, 3800)
        val proteinG = (weightKg * 1.9).roundToInt().coerceIn(90, 220)
        val fatG = ((calories * 0.25) / 9.0).roundToInt().coerceIn(45, 110)
        val carbsG = ((calories - (proteinG * 4 + fatG * 9)) / 4.0).roundToInt().coerceIn(120, 480)
        val waterMl = (weightKg * 42.0).roundToInt().coerceIn(2200, 4500)
        return MacroTargets(calories, proteinG, carbsG, fatG, waterMl)
    }

    fun suggestedDailyPlan(budgetTier: String, dietPreference: String): List<Pair<MealSlot, BdFoodItem>> {
        val isVeg = dietPreference == DietPreference.VEG_EGG.id
        return when {
            isVeg -> listOf(
                MealSlot.BREAKFAST to bdFoods.first { it.id == "oats_bowl" },
                MealSlot.BREAKFAST to bdFoods.first { it.id == "eggs_2" },
                MealSlot.LUNCH to bdFoods.first { it.id == "rice_cooked" },
                MealSlot.LUNCH to bdFoods.first { it.id == "dal_masoor" },
                MealSlot.SNACK to bdFoods.first { it.id == "banana_sagor" },
                MealSlot.SNACK to bdFoods.first { it.id == "peanuts_roasted" },
                MealSlot.DINNER to bdFoods.first { it.id == "chola_boiled" },
                MealSlot.DINNER to bdFoods.first { it.id == "milk_cup" },
            )
            budgetTier == BudgetTier.ULTRA_BUDGET.id -> listOf(
                MealSlot.BREAKFAST to bdFoods.first { it.id == "eggs_2" },
                MealSlot.BREAKFAST to bdFoods.first { it.id == "banana_sagor" },
                MealSlot.LUNCH to bdFoods.first { it.id == "rice_cooked" },
                MealSlot.LUNCH to bdFoods.first { it.id == "dal_masoor" },
                MealSlot.SNACK to bdFoods.first { it.id == "peanuts_roasted" },
                MealSlot.DINNER to bdFoods.first { it.id == "fish_rui" },
                MealSlot.DINNER to bdFoods.first { it.id == "mixed_veg" },
            )
            else -> listOf(
                MealSlot.BREAKFAST to bdFoods.first { it.id == "oats_banana_shake" },
                MealSlot.BREAKFAST to bdFoods.first { it.id == "eggs_2" },
                MealSlot.LUNCH to bdFoods.first { it.id == "fish_rice_dal" },
                MealSlot.SNACK to bdFoods.first { it.id == "peanuts_roasted" },
                MealSlot.DINNER to bdFoods.first { it.id == "chicken_rice_veg" },
            )
        }
    }
}
