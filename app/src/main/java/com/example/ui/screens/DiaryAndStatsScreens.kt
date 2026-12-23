package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppRoute
import com.example.data.MealLog
import com.example.data.UserProfile
import com.example.data.todayDateKey
import com.example.domain.BdFoodItem
import com.example.domain.MealSlot
import com.example.domain.NutritionCatalog
import com.example.domain.RpgEngine
import com.example.ui.components.CalorieDonutRing
import com.example.ui.components.MuscleRadarGraph
import com.example.ui.components.ObsidianCard
import com.example.ui.components.StatTile
import com.example.ui.components.WaterWaveRing
import com.example.ui.components.WeightLineChart
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.HunterGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextSteel
import com.example.viewmodel.VTaperMainState

/**
 * 16. DIET DASHBOARD (Screenshot 2 inspired Macro Donut Ring + Bangladesh meal plan)
 */
@Composable
fun DietDashboardScreen(
    state: VTaperMainState,
    onNavigate: (AppRoute) -> Unit,
    onQuickLogFood: (BdFoodItem, MealSlot) -> Unit,
    onDeleteMeal: (String) -> Unit,
) {
    val profile = state.profile ?: UserProfile()
    val todayMeals = state.mealsForSelectedDate
    val eaten = todayMeals.sumOf { it.calories }
    val carbs = todayMeals.sumOf { it.carbsG }
    val protein = todayMeals.sumOf { it.proteinG }
    val fats = todayMeals.sumOf { it.fatG }
    val costToday = todayMeals.sumOf { it.costBdt }
    val burned = state.workouts.filter { it.dateKey == state.selectedDateKey }.sumOf { it.caloriesBurned }
    val suggested = remember(profile.budgetTier, profile.dietPreference) {
        NutritionCatalog.suggestedDailyPlan(profile.budgetTier, profile.dietPreference)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 106.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("NUTRITION DIARY", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextIvory)
                    Text("BD Budget: ${profile.budgetTier.replace("_", " ")} • ৳$costToday today", style = MaterialTheme.typography.labelMedium, color = HunterGold)
                }
                IconButton(onClick = { onNavigate(AppRoute.WATER_TRACKING) }) {
                    Icon(Icons.Filled.WaterDrop, contentDescription = "Water Tracking", tint = StatusCyan)
                }
            }
        }

        item {
            CalorieDonutRing(
                eaten = eaten,
                burned = burned,
                target = profile.dailyCaloriesTarget,
                carbsG = carbs,
                carbsTarget = profile.dailyCarbsG,
                proteinG = protein,
                proteinTarget = profile.dailyProteinG,
                fatG = fats,
                fatTarget = profile.dailyFatG,
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onNavigate(AppRoute.MEAL_TRACKING) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange, contentColor = Color(0xFF1A0A02)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("log_meal_btn")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("LOG MEAL", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { onNavigate(AppRoute.WATER_TRACKING) },
                    border = BorderStroke(1.dp, StatusCyan.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Filled.LocalDrink, contentDescription = null, tint = StatusCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${(state.todayWater?.totalMl ?: 0)} ml", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = StatusCyan)
                }
            }
        }

        item {
            Text("Logged Today (${todayMeals.size})", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory)
        }
        if (todayMeals.isEmpty()) {
            item {
                ObsidianCard {
                    Text("No meals logged yet today. Tap any affordable Bangladesh staple below to log instantly!", color = TextSteel, style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(todayMeals, key = { it.id.ifBlank { "${it.foodName}_${it.mealSlot}_${it.calories}" } }) { meal ->
                ObsidianCard(cornerRadius = 14.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${meal.mealSlot} • ${meal.foodName}", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextIvory, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${meal.calories} kcal • P ${meal.proteinG}g  C ${meal.carbsG}g  F ${meal.fatG}g • ৳${meal.costBdt}", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = HunterGold)
                        }
                        if (meal.id.isNotBlank()) {
                            IconButton(onClick = { onDeleteMeal(meal.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete meal", tint = TextDim, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Text("Suggested Bangladesh Daily Plan", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory)
        }
        items(suggested) { (slot, food) ->
            ObsidianCard(cornerRadius = 14.dp) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${slot.label.uppercase()} • ${food.tag}", fontFamily = ChakraPetchFamily, fontSize = 9.sp, letterSpacing = 1.2.sp, color = EmberOrange)
                        Text(food.name, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextIvory)
                        Text("${food.servingLabel} • ${food.calories} kcal • ${food.proteinG}g P • ~৳${food.costBdt}", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = TextSteel)
                    }
                    IconButton(
                        onClick = { onQuickLogFood(food, slot) },
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(EmberOrange)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add ${food.name}", tint = Color(0xFF1A0A02))
                    }
                }
            }
        }
    }
}

/**
 * 17. MEAL TRACKING (Affordable Bangladesh food catalog + custom entry)
 */
@Composable
fun MealTrackingScreen(
    state: VTaperMainState,
    onLogBdFood: (BdFoodItem, MealSlot, Double) -> Unit,
    onLogCustomMeal: (MealLog) -> Unit,
    onBack: () -> Unit,
) {
    val profile = state.profile ?: UserProfile()
    var slot by remember { mutableStateOf(MealSlot.BREAKFAST) }
    var showCustom by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var customCal by remember { mutableStateOf("250") }
    var customPro by remember { mutableStateOf("20") }
    var customCarb by remember { mutableStateOf("25") }
    var customFat by remember { mutableStateOf("8") }
    var customCost by remember { mutableStateOf("40") }

    val foods = remember(profile.budgetTier, profile.dietPreference) {
        NutritionCatalog.filteredFoods(profile.budgetTier, profile.dietPreference)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("Meal Tracking", "Affordable Bangladesh foods & custom log", onBack) }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MealSlot.entries) { ms ->
                    SelectablePill(ms.label, slot == ms, { slot = ms }, Modifier.width(104.dp))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                OutlinedButton(
                    onClick = { showCustom = !showCustom },
                    border = BorderStroke(1.dp, HunterGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(if (showCustom) "HIDE CUSTOM MEAL FORM" else "+ ADD CUSTOM MEAL", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = HunterGold)
                }
            }
            if (showCustom) {
                ObsidianCard(modifier = Modifier.padding(16.dp), borderColor = HunterGold.copy(alpha = 0.5f)) {
                    ObsidianTextField("Meal name", customName, { customName = it })
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ObsidianTextField("kcal", customCal, { customCal = it.filter(Char::isDigit) }, KeyboardType.Number, Modifier.weight(1f))
                        ObsidianTextField("Protein g", customPro, { customPro = it.filter(Char::isDigit) }, KeyboardType.Number, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ObsidianTextField("Carbs g", customCarb, { customCarb = it.filter(Char::isDigit) }, KeyboardType.Number, Modifier.weight(1f))
                        ObsidianTextField("Fat g", customFat, { customFat = it.filter(Char::isDigit) }, KeyboardType.Number, Modifier.weight(1f))
                        ObsidianTextField("BDT", customCost, { customCost = it.filter(Char::isDigit) }, KeyboardType.Number, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (customName.isNotBlank()) {
                                onLogCustomMeal(
                                    MealLog(
                                        dateKey = state.selectedDateKey,
                                        mealSlot = slot.name,
                                        foodName = customName.trim(),
                                        servingLabel = "1 custom serving",
                                        calories = customCal.toIntOrNull() ?: 250,
                                        proteinG = customPro.toIntOrNull() ?: 15,
                                        carbsG = customCarb.toIntOrNull() ?: 25,
                                        fatG = customFat.toIntOrNull() ?: 8,
                                        costBdt = customCost.toIntOrNull() ?: 0,
                                        tag = "Custom"
                                    )
                                )
                                customName = ""
                                showCustom = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmberOrange, contentColor = Color(0xFF1A0A02)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("SAVE TO ${slot.label.uppercase()}", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Bangladesh Muscle Staples", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(6.dp))
        }
        items(foods) { food ->
            ObsidianCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), cornerRadius = 14.dp) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(food.name, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextIvory)
                        Text(food.servingLabel, style = MaterialTheme.typography.labelSmall, color = TextSteel)
                        Text("${food.calories} kcal • P ${food.proteinG}g  C ${food.carbsG}g  F ${food.fatG}g • ~৳${food.costBdt}", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = HunterGold)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmberOrange,
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onLogBdFood(food, slot, 1.0) }
                    ) {
                        Box(modifier = Modifier.height(48.dp).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                            Text("+ ADD", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF1A0A02))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 18. WATER TRACKING
 */
@Composable
fun WaterTrackingScreen(
    state: VTaperMainState,
    onAddWater: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val profile = state.profile ?: UserProfile()
    val currentMl = state.todayWater?.totalMl ?: 0
    Column(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SubScreenHeader("Water Tracking", "Fuel muscle recovery & lean look", onBack)
        Spacer(modifier = Modifier.height(26.dp))
        WaterWaveRing(currentMl = currentMl, targetMl = profile.dailyWaterMl)
        Spacer(modifier = Modifier.height(14.dp))
        Text("${currentMl / 250} glasses logged today", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory)
        Text("Goal: ${profile.dailyWaterMl} ml (${profile.dailyWaterMl / 250} glasses)", style = MaterialTheme.typography.labelMedium, color = TextSteel)
        Spacer(modifier = Modifier.height(28.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            WaterActionBtn("+250 ml", StatusCyan, Modifier.weight(1f)) { onAddWater(250) }
            WaterActionBtn("+500 ml", StatusEmerald, Modifier.weight(1f)) { onAddWater(500) }
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = { onAddWater(-250) },
            border = BorderStroke(1.dp, ObsidianBorder),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Filled.Remove, contentDescription = null, tint = TextSteel)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Undo 250 ml", color = TextSteel)
        }
    }
}

@Composable
private fun WaterActionBtn(label: String, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.2f), contentColor = accent),
        border = BorderStroke(1.dp, accent),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.height(54.dp)
    ) {
        Icon(Icons.Filled.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold)
    }
}

/**
 * 19. BODY PROGRESS (Stats Tab — Screenshot 3 inspired golden Radar Graph)
 */
@Composable
fun BodyProgressScreen(
    state: VTaperMainState,
    onNavigate: (AppRoute) -> Unit,
) {
    val profile = state.profile ?: UserProfile()
    val latestMetric = state.bodyMetrics.firstOrNull { it.vTaperRatio > 0.0 }
    val vRatio = latestMetric?.vTaperRatio ?: 0.0

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 106.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("BODY PROGRESS", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextIvory)
            Text("Real muscle balance & V-Taper telemetry", style = MaterialTheme.typography.labelMedium, color = TextSteel)
        }

        item {
            ObsidianCard(borderColor = HunterGold.copy(alpha = 0.55f)) {
                Text("Muscle Training Graph", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextIvory)
                Text("Volume accumulated across home workouts", style = MaterialTheme.typography.labelMedium, color = TextSteel)
                Spacer(modifier = Modifier.height(6.dp))
                MuscleRadarGraph(
                    chest = profile.chestScore,
                    shoulders = profile.shouldersScore,
                    back = profile.backScore,
                    arms = profile.armsScore,
                    abs = profile.absScore,
                    legs = profile.legsScore,
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("Weight", "${profile.currentWeightKg}", "kg", Icons.Filled.MonitorWeight, EmberOrange, Modifier.weight(1f))
                StatTile(
                    "V-Taper Ratio",
                    if (vRatio > 0.0) String.format("%.2f", vRatio) else "--",
                    "goal 1.61",
                    Icons.Filled.Straighten,
                    HunterGold,
                    Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onNavigate(AppRoute.WEIGHT_TRACKING) },
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianCard, contentColor = TextIvory),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("WEIGHT LOG", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = { onNavigate(AppRoute.BODY_MEASUREMENTS) },
                    colors = ButtonDefaults.buttonColors(containerColor = HunterGold, contentColor = Color(0xFF1A1200)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("MEASUREMENTS", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item {
            ObsidianCard {
                Text("Weight Trend", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory)
                Spacer(modifier = Modifier.height(6.dp))
                WeightLineChart(metrics = state.bodyMetrics)
            }
        }
    }
}

/**
 * 20. WEIGHT TRACKING
 */
@Composable
fun WeightTrackingScreen(
    state: VTaperMainState,
    onLogWeight: (Double) -> Unit,
    onBack: () -> Unit,
) {
    var weightText by remember { mutableStateOf(state.profile?.currentWeightKg?.toString() ?: "68") }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("Weight Tracking", "Saved progress history", onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ObsidianCard {
                    WeightLineChart(metrics = state.bodyMetrics)
                }
                ObsidianCard {
                    ObsidianTextField("Today's weight (kg)", weightText, { weightText = it }, KeyboardType.Decimal)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { weightText.toDoubleOrNull()?.let { onLogWeight(it) } },
                        colors = ButtonDefaults.buttonColors(containerColor = EmberOrange, contentColor = Color(0xFF1A0A02)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("SAVE WEIGHT (+25 XP)", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        items(state.bodyMetrics.take(15)) { m ->
            ObsidianCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), cornerRadius = 12.dp) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(m.dateKey, style = MaterialTheme.typography.bodyMedium, color = TextSteel)
                    Text("${m.weightKg} kg", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = HunterGold)
                }
            }
        }
    }
}

/**
 * 21. BODY MEASUREMENTS (with live V-Taper Shoulder-to-Waist Ratio Calculator)
 */
@Composable
fun BodyMeasurementsScreen(
    state: VTaperMainState,
    onSaveMetrics: (Double, Double, Double, Double, Double, Double) -> Unit,
    onBack: () -> Unit,
) {
    val latest = state.bodyMetrics.firstOrNull()
    var weight by remember { mutableStateOf((state.profile?.currentWeightKg ?: 68.0).toString()) }
    var shoulders by remember { mutableStateOf(if ((latest?.shouldersCm ?: 0.0) > 0) latest!!.shouldersCm.toString() else "114") }
    var chest by remember { mutableStateOf(if ((latest?.chestCm ?: 0.0) > 0) latest!!.chestCm.toString() else "96") }
    var waist by remember { mutableStateOf(if ((latest?.waistCm ?: 0.0) > 0) latest!!.waistCm.toString() else "78") }
    var arms by remember { mutableStateOf(if ((latest?.armsCm ?: 0.0) > 0) latest!!.armsCm.toString() else "34") }
    var thighs by remember { mutableStateOf(if ((latest?.thighsCm ?: 0.0) > 0) latest!!.thighsCm.toString() else "54") }

    val previewRatio = RpgEngine.computeVTaperRatio(
        shoulders.toDoubleOrNull() ?: 0.0,
        waist.toDoubleOrNull() ?: 0.0
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("Body Measurements", "Track your V-Taper ratio (ideal ≈ 1.61)", onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ObsidianCard(borderColor = HunterGold.copy(alpha = 0.6f)) {
                    Text("CALCULATED V-TAPER RATIO", fontFamily = ChakraPetchFamily, fontSize = 11.sp, letterSpacing = 1.4.sp, color = HunterGold)
                    Text(
                        if (previewRatio > 0.0) String.format("%.2f : 1", previewRatio) else "--",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = TextIvory
                    )
                    Text(
                        when {
                            previewRatio >= 1.55 -> "Elite Hunter V-Frame!"
                            previewRatio >= 1.42 -> "Strong athletic taper building"
                            else -> "Keep overloading Delts & Lats while leaning waist"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = StatusEmerald
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ObsidianTextField("Weight kg", weight, { weight = it }, KeyboardType.Decimal, Modifier.weight(1f))
                    ObsidianTextField("Shoulders cm", shoulders, { shoulders = it }, KeyboardType.Decimal, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ObsidianTextField("Chest cm", chest, { chest = it }, KeyboardType.Decimal, Modifier.weight(1f))
                    ObsidianTextField("Waist cm", waist, { waist = it }, KeyboardType.Decimal, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ObsidianTextField("Arms cm", arms, { arms = it }, KeyboardType.Decimal, Modifier.weight(1f))
                    ObsidianTextField("Thighs cm", thighs, { thighs = it }, KeyboardType.Decimal, Modifier.weight(1f))
                }

                Button(
                    onClick = {
                        onSaveMetrics(
                            weight.toDoubleOrNull() ?: 68.0,
                            shoulders.toDoubleOrNull() ?: 0.0,
                            chest.toDoubleOrNull() ?: 0.0,
                            waist.toDoubleOrNull() ?: 0.0,
                            arms.toDoubleOrNull() ?: 0.0,
                            thighs.toDoubleOrNull() ?: 0.0,
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HunterGold, contentColor = Color(0xFF1A1200)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text("SAVE MEASUREMENTS (+25 XP)", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
