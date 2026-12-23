package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiCoachRepository
import com.example.data.BodyMetric
import com.example.data.CoachMessage
import com.example.data.CoachUiState
import com.example.data.FitnessRepository
import com.example.data.MealLog
import com.example.data.UserProfile
import com.example.data.WaterLog
import com.example.data.WorkoutLog
import com.example.data.XpEntry
import com.example.data.todayDateKey
import com.example.domain.AchievementDef
import com.example.domain.BdFoodItem
import com.example.domain.Exercise
import com.example.domain.MealSlot
import com.example.domain.MissionDef
import com.example.domain.MuscleCategory
import com.example.domain.NutritionCatalog
import com.example.domain.ProgramDay
import com.example.domain.RpgEngine
import com.example.domain.VTaperCatalog
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val VM_TAG = "VTaperViewModel"

data class ActiveSetEntry(
    val exercise: Exercise,
    val setIndex: Int,
    val targetReps: Int,
    val completed: Boolean = false,
)

data class ActiveWorkoutState(
    val programDayTitle: String = "",
    val categorySummary: String = "",
    val entries: List<ActiveSetEntry> = emptyList(),
    val startedAtMillis: Long = 0L,
    val currentExerciseIndex: Int = 0,
    val isRunning: Boolean = false,
) {
    val completedSets: Int get() = entries.count { it.completed }
    val totalSets: Int get() = entries.size
    val progress: Float get() = if (totalSets == 0) 0f else completedSets.toFloat() / totalSets.toFloat()
}

data class RestTimerState(
    val remainingSeconds: Int = 60,
    val totalSeconds: Int = 60,
    val running: Boolean = false,
    val nextExerciseName: String = "",
)

data class CompletionSummary(
    val programDayTitle: String,
    val durationSeconds: Int,
    val totalSets: Int,
    val totalReps: Int,
    val caloriesBurned: Int,
    val xpEarned: Int,
    val previousRank: String,
    val newRank: String,
    val previousLevel: Int,
    val newLevel: Int,
    val evolvedToStage: Int?,
    val newlyUnlockedAchievements: List<AchievementDef>,
)

data class VTaperMainState(
    val loading: Boolean = true,
    val error: String? = null,
    val actionMessage: String? = null,
    val profile: UserProfile? = null,
    val workouts: List<WorkoutLog> = emptyList(),
    val meals: List<MealLog> = emptyList(),
    val waterLogs: List<WaterLog> = emptyList(),
    val bodyMetrics: List<BodyMetric> = emptyList(),
    val xpLedger: List<XpEntry> = emptyList(),
    val coachMessages: List<CoachMessage> = emptyList(),
    val selectedDateKey: String = todayDateKey(),
    val selectedCategory: MuscleCategory? = null,
    val selectedExerciseId: String = "push_ups",
    val activeWorkout: ActiveWorkoutState = ActiveWorkoutState(),
    val restTimer: RestTimerState = RestTimerState(),
    val lastCompletion: CompletionSummary? = null,
    val celebrationAchievement: AchievementDef? = null,
    val celebrationLevelUp: Pair<Int, String>? = null, // newLevel, newRank
    val coachUiState: CoachUiState = CoachUiState.Idle,
) {
    val todayWater: WaterLog? get() = waterLogs.firstOrNull { it.dateKey == selectedDateKey }
    val mealsForSelectedDate: List<MealLog> get() = meals.filter { it.dateKey == selectedDateKey }
    val workoutsTodayCount: Int get() = workouts.count { it.dateKey == todayDateKey() }
    val mealsTodayCount: Int get() = meals.count { it.dateKey == todayDateKey() }
}

class VTaperViewModel(
    private val userId: String,
    private val repository: FitnessRepository,
    private val aiCoach: AiCoachRepository = AiCoachRepository(),
) : ViewModel() {

    private val _state = MutableStateFlow(VTaperMainState())
    val state: StateFlow<VTaperMainState> = _state.asStateFlow()

    private var timerJob: Job? = null

    init {
        startObserving()
    }

    private fun Throwable.unwrapFirestoreError(): Throwable {
        val fs = generateSequence(this) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fs == null && this is CancellationException) throw this
        return fs ?: this
    }

    private fun startObserving() {
        viewModelScope.launch {
            repository.observeProfile()
                .catch { e ->
                    val root = e.unwrapFirestoreError()
                    _state.update { it.copy(loading = false, error = root.message ?: "Failed to load profile.") }
                }
                .collect { profile ->
                    _state.update { it.copy(loading = false, profile = profile, error = null) }
                }
        }
        viewModelScope.launch {
            repository.observeWorkouts()
                .catch { e ->
                    val root = e.unwrapFirestoreError()
                    _state.update { it.copy(error = root.message ?: "Failed to load workouts.") }
                }
                .collect { list -> _state.update { it.copy(workouts = list) } }
        }
        viewModelScope.launch {
            repository.observeMeals()
                .catch { e ->
                    val root = e.unwrapFirestoreError()
                    _state.update { it.copy(error = root.message ?: "Failed to load meals.") }
                }
                .collect { list -> _state.update { it.copy(meals = list) } }
        }
        viewModelScope.launch {
            repository.observeWaterLogs()
                .catch { e ->
                    val root = e.unwrapFirestoreError()
                    _state.update { it.copy(error = root.message ?: "Failed to load hydration logs.") }
                }
                .collect { list -> _state.update { it.copy(waterLogs = list) } }
        }
        viewModelScope.launch {
            repository.observeBodyMetrics()
                .catch { e ->
                    val root = e.unwrapFirestoreError()
                    _state.update { it.copy(error = root.message ?: "Failed to load metrics.") }
                }
                .collect { list -> _state.update { it.copy(bodyMetrics = list) } }
        }
        viewModelScope.launch {
            repository.observeXpLedger()
                .catch { e ->
                    val root = e.unwrapFirestoreError()
                    _state.update { it.copy(error = root.message ?: "Failed to load XP ledger.") }
                }
                .collect { list -> _state.update { it.copy(xpLedger = list) } }
        }
        viewModelScope.launch {
            repository.observeCoachMessages()
                .catch { e ->
                    val root = e.unwrapFirestoreError()
                    _state.update { it.copy(error = root.message ?: "Failed to load coach messages.") }
                }
                .collect { list -> _state.update { it.copy(coachMessages = list) } }
        }
    }

    fun clearMessage() {
        _state.update { it.copy(actionMessage = null, error = null) }
    }

    fun selectDate(dateKey: String) {
        _state.update { it.copy(selectedDateKey = dateKey) }
    }

    fun selectCategory(category: MuscleCategory?) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun selectExercise(exerciseId: String) {
        _state.update { it.copy(selectedExerciseId = exerciseId) }
    }

    fun dismissAchievementModal() {
        _state.update { it.copy(celebrationAchievement = null) }
    }

    fun openAchievementModal(def: AchievementDef) {
        _state.update { it.copy(celebrationAchievement = def) }
    }

    fun dismissLevelUpOverlay() {
        _state.update { it.copy(celebrationLevelUp = null) }
    }

    fun completeOnboarding(
        displayName: String,
        age: Int,
        heightCm: Double,
        weightKg: Double,
        targetWeightKg: Double,
        experienceLevel: String,
        dietPreference: String,
        budgetTier: String,
        onDone: () -> Unit,
    ) {
        val targets = NutritionCatalog.calculateTargets(
            weightKg = weightKg,
            heightCm = heightCm,
            age = age,
            experienceLevel = experienceLevel,
            targetWeightKg = targetWeightKg,
        )
        val profile = UserProfile(
            userId = userId,
            displayName = displayName.ifBlank { "Hunter" },
            age = age.coerceIn(13, 100),
            heightCm = heightCm.coerceIn(100.0, 250.0),
            currentWeightKg = weightKg.coerceIn(25.0, 300.0),
            targetWeightKg = targetWeightKg.coerceIn(25.0, 300.0),
            experienceLevel = experienceLevel,
            dietPreference = dietPreference,
            budgetTier = budgetTier,
            dailyCaloriesTarget = targets.calories,
            dailyProteinG = targets.proteinG,
            dailyCarbsG = targets.carbsG,
            dailyFatG = targets.fatG,
            dailyWaterMl = targets.waterMl,
            onboardingDone = true,
            xp = 0,
            level = 1,
            rank = "E",
        )
        viewModelScope.launch {
            val result = repository.createInitialProfile(profile)
            if (result.isSuccess) {
                repository.addBodyMetric(
                    BodyMetric(
                        userId = userId,
                        dateKey = todayDateKey(),
                        weightKg = profile.currentWeightKg,
                    )
                )
                onDone()
            } else {
                _state.update { it.copy(error = result.exceptionOrNull()?.message ?: "Could not save profile.") }
            }
        }
    }

    fun startProgramWorkout(day: ProgramDay) {
        val exercises = day.exerciseIds.mapNotNull { VTaperCatalog.byId[it] }
        val entries = exercises.flatMap { ex ->
            (1..ex.defaultSets).map { setNum ->
                ActiveSetEntry(exercise = ex, setIndex = setNum, targetReps = ex.defaultReps)
            }
        }
        _state.update {
            it.copy(
                activeWorkout = ActiveWorkoutState(
                    programDayTitle = "Day ${day.dayNumber}: ${day.title}",
                    categorySummary = day.categorySummary,
                    entries = entries,
                    startedAtMillis = System.currentTimeMillis(),
                    currentExerciseIndex = 0,
                    isRunning = true,
                )
            )
        }
    }

    fun startSingleExerciseWorkout(exercise: Exercise) {
        val entries = (1..exercise.defaultSets).map { setNum ->
            ActiveSetEntry(exercise = exercise, setIndex = setNum, targetReps = exercise.defaultReps)
        }
        _state.update {
            it.copy(
                activeWorkout = ActiveWorkoutState(
                    programDayTitle = exercise.name,
                    categorySummary = exercise.category.label,
                    entries = entries,
                    startedAtMillis = System.currentTimeMillis(),
                    currentExerciseIndex = 0,
                    isRunning = true,
                )
            )
        }
    }

    fun adjustSetReps(entryIndex: Int, delta: Int) {
        _state.update { current ->
            val updated = current.activeWorkout.entries.toMutableList()
            if (entryIndex in updated.indices) {
                val item = updated[entryIndex]
                updated[entryIndex] = item.copy(targetReps = (item.targetReps + delta).coerceIn(1, 200))
            }
            current.copy(activeWorkout = current.activeWorkout.copy(entries = updated))
        }
    }

    fun toggleSetComplete(entryIndex: Int): Boolean {
        var shouldStartTimer = false
        var timerSeconds = _state.value.profile?.restTimerSeconds ?: 60
        var nextName = ""
        _state.update { current ->
            val list = current.activeWorkout.entries.toMutableList()
            if (entryIndex in list.indices) {
                val item = list[entryIndex]
                val nowDone = !item.completed
                list[entryIndex] = item.copy(completed = nowDone)
                if (nowDone) {
                    shouldStartTimer = true
                    timerSeconds = item.exercise.restSeconds.coerceAtLeast(15)
                    nextName = list.firstOrNull { !it.completed }?.exercise?.name ?: "Session Complete!"
                }
            }
            current.copy(activeWorkout = current.activeWorkout.copy(entries = list))
        }
        if (shouldStartTimer) {
            startRestTimer(timerSeconds, nextName)
        }
        return shouldStartTimer
    }

    fun startRestTimer(seconds: Int, nextName: String = "") {
        timerJob?.cancel()
        val safeSec = seconds.coerceIn(10, 300)
        _state.update {
            it.copy(
                restTimer = RestTimerState(
                    remainingSeconds = safeSec,
                    totalSeconds = safeSec,
                    running = true,
                    nextExerciseName = nextName
                )
            )
        }
        timerJob = viewModelScope.launch {
            while (_state.value.restTimer.remainingSeconds > 0 && _state.value.restTimer.running) {
                delay(1000L)
                _state.update { st ->
                    val next = (st.restTimer.remainingSeconds - 1).coerceAtLeast(0)
                    st.copy(
                        restTimer = st.restTimer.copy(
                            remainingSeconds = next,
                            running = next > 0
                        )
                    )
                }
            }
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        _state.update { st ->
            val next = (st.restTimer.remainingSeconds + deltaSeconds).coerceIn(0, 300)
            val total = maxOf(st.restTimer.totalSeconds, next)
            st.copy(restTimer = st.restTimer.copy(remainingSeconds = next, totalSeconds = total))
        }
    }

    fun toggleRestTimerPause() {
        val currentlyRunning = _state.value.restTimer.running
        if (currentlyRunning) {
            timerJob?.cancel()
            _state.update { it.copy(restTimer = it.restTimer.copy(running = false)) }
        } else {
            val remaining = _state.value.restTimer.remainingSeconds
            if (remaining > 0) {
                startRestTimer(remaining, _state.value.restTimer.nextExerciseName)
            }
        }
    }

    fun skipRestTimer() {
        timerJob?.cancel()
        _state.update { it.copy(restTimer = it.restTimer.copy(remainingSeconds = 0, running = false)) }
    }

    fun finishActiveWorkout(onFinished: () -> Unit) {
        val current = _state.value
        val active = current.activeWorkout
        val profile = current.profile ?: return
        val completedEntries = active.entries.filter { it.completed }
        if (completedEntries.isEmpty()) {
            _state.update { it.copy(actionMessage = "Complete at least one set before finishing.") }
            return
        }
        timerJob?.cancel()

        val durationSec = (((System.currentTimeMillis() - active.startedAtMillis) / 1000L).toInt()).coerceIn(60, 14400)
        val totalSets = completedEntries.size
        val totalReps = completedEntries.sumOf { it.targetReps }
        val caloriesBurned = (durationSec / 60 * 7 + totalSets * 6).coerceIn(20, 1200)

        val chestReps = completedEntries.filter { it.exercise.category == MuscleCategory.CHEST }.sumOf { it.targetReps }
        val shouldersReps = completedEntries.filter { it.exercise.category == MuscleCategory.SHOULDERS }.sumOf { it.targetReps }
        val backReps = completedEntries.filter { it.exercise.category == MuscleCategory.BACK }.sumOf { it.targetReps }
        val armsReps = completedEntries.filter { it.exercise.category == MuscleCategory.ARMS }.sumOf { it.targetReps }
        val absReps = completedEntries.filter { it.exercise.category == MuscleCategory.ABS }.sumOf { it.targetReps }
        val legsReps = completedEntries.filter { it.exercise.category == MuscleCategory.LEGS }.sumOf { it.targetReps }

        val baseXp = completedEntries.sumOf { (it.exercise.xpPerSet * it.exercise.difficulty.xpMultiplier).toInt() }
        val streakBonus = if (profile.rank in listOf("B", "A", "S", "SS")) (baseXp * 0.1).toInt() else 0
        val xpEarned = (baseXp + streakBonus + 40).coerceIn(40, 5000)

        val exerciseSummary = completedEntries
            .groupBy { it.exercise.name }
            .entries
            .joinToString(" • ") { (name, sets) -> "$name ${sets.size}x${sets.first().targetReps}" }
            .take(980)

        val today = todayDateKey()
        val newStreak = if (profile.lastWorkoutDateKey == today) {
            profile.streakDays.coerceAtLeast(1)
        } else {
            profile.streakDays + 1
        }

        val provisionalXp = profile.xp + xpEarned
        val provisionalLevel = RpgEngine.levelForXp(provisionalXp)
        val provisionalRank = RpgEngine.rankForXp(provisionalXp).code

        val updatedProfile = profile.copy(
            xp = provisionalXp,
            level = provisionalLevel,
            rank = provisionalRank,
            streakDays = newStreak,
            totalWorkouts = profile.totalWorkouts + 1,
            totalReps = profile.totalReps + totalReps,
            chestScore = profile.chestScore + chestReps,
            shouldersScore = profile.shouldersScore + shouldersReps,
            backScore = profile.backScore + backReps,
            armsScore = profile.armsScore + armsReps,
            absScore = profile.absScore + absReps,
            legsScore = profile.legsScore + legsReps,
            lastWorkoutDateKey = today,
        )

        val newlyUnlocked = RpgEngine.evaluateNewAchievements(
            profile = updatedProfile,
            mealsCount = current.meals.size,
            hitWaterGoal = (current.todayWater?.totalMl ?: 0) >= profile.dailyWaterMl,
            hasMeasurement = current.bodyMetrics.any { it.shouldersCm > 0.0 && it.waistCm > 0.0 },
        )
        val bonusAchXp = newlyUnlocked.sumOf { it.xpBonus }
        val finalXp = provisionalXp + bonusAchXp
        val finalLevel = RpgEngine.levelForXp(finalXp)
        val finalRank = RpgEngine.rankForXp(finalXp).code
        val statPointsGained = (finalLevel - profile.level).coerceAtLeast(0) * 2
        val prevStage = RpgEngine.evolutionForRank(profile.rank).stage
        val newStage = RpgEngine.evolutionForRank(finalRank).stage

        val allUnlockedCsv = (profile.unlockedAchievementSet() + newlyUnlocked.map { it.id })
            .joinToString(",")

        val log = WorkoutLog(
            userId = userId,
            dateKey = today,
            programDayTitle = active.programDayTitle,
            categorySummary = active.categorySummary,
            durationSeconds = durationSec,
            totalSets = totalSets,
            totalReps = totalReps,
            caloriesBurned = caloriesBurned,
            xpEarned = xpEarned + bonusAchXp,
            chestReps = chestReps,
            shouldersReps = shouldersReps,
            backReps = backReps,
            armsReps = armsReps,
            absReps = absReps,
            legsReps = legsReps,
            exerciseSummary = exerciseSummary,
        )

        viewModelScope.launch {
            val logRes = repository.addWorkoutLog(log)
            if (logRes.isFailure) {
                _state.update { it.copy(error = logRes.exceptionOrNull()?.message ?: "Failed to save workout.") }
                return@launch
            }
            repository.updateProfileFields(
                mapOf(
                    "xp" to finalXp,
                    "level" to finalLevel,
                    "rank" to finalRank,
                    "streakDays" to newStreak,
                    "totalWorkouts" to updatedProfile.totalWorkouts,
                    "totalReps" to updatedProfile.totalReps,
                    "chestScore" to updatedProfile.chestScore,
                    "shouldersScore" to updatedProfile.shouldersScore,
                    "backScore" to updatedProfile.backScore,
                    "armsScore" to updatedProfile.armsScore,
                    "absScore" to updatedProfile.absScore,
                    "legsScore" to updatedProfile.legsScore,
                    "availableStatPoints" to (profile.availableStatPoints + statPointsGained),
                    "lastWorkoutDateKey" to today,
                    "unlockedAchievementsCsv" to allUnlockedCsv,
                )
            )
            repository.addXpEntry("Workout: ${active.programDayTitle}", xpEarned, today)
            if (bonusAchXp > 0) {
                repository.addXpEntry("Achievement Bonus", bonusAchXp, today)
            }
            _state.update {
                it.copy(
                    activeWorkout = ActiveWorkoutState(),
                    lastCompletion = CompletionSummary(
                        programDayTitle = active.programDayTitle,
                        durationSeconds = durationSec,
                        totalSets = totalSets,
                        totalReps = totalReps,
                        caloriesBurned = caloriesBurned,
                        xpEarned = xpEarned + bonusAchXp,
                        previousRank = profile.rank,
                        newRank = finalRank,
                        previousLevel = profile.level,
                        newLevel = finalLevel,
                        evolvedToStage = if (newStage > prevStage) newStage else null,
                        newlyUnlockedAchievements = newlyUnlocked,
                    ),
                    celebrationLevelUp = if (finalLevel > profile.level || finalRank != profile.rank) {
                        finalLevel to finalRank
                    } else null,
                    celebrationAchievement = newlyUnlocked.firstOrNull(),
                )
            }
            onFinished()
        }
    }

    fun logBdFood(food: BdFoodItem, slot: MealSlot, servings: Double = 1.0) {
        val dateKey = _state.value.selectedDateKey
        val meal = MealLog(
            userId = userId,
            dateKey = dateKey,
            mealSlot = slot.name,
            foodName = food.name,
            servingLabel = food.servingLabel,
            servings = servings,
            calories = (food.calories * servings).toInt(),
            proteinG = (food.proteinG * servings).toInt(),
            carbsG = (food.carbsG * servings).toInt(),
            fatG = (food.fatG * servings).toInt(),
            costBdt = (food.costBdt * servings).toInt(),
            tag = food.tag,
        )
        logMeal(meal)
    }

    fun logMeal(meal: MealLog) {
        viewModelScope.launch {
            val res = repository.addMealLog(meal)
            if (res.isSuccess) {
                grantMinorXp(15, "Logged Meal: ${meal.foodName}")
                _state.update { it.copy(actionMessage = "Logged ${meal.foodName} (+15 XP)") }
                checkPassiveAchievements(loggedMeal = true)
            } else {
                _state.update { it.copy(error = res.exceptionOrNull()?.message ?: "Could not save meal.") }
            }
        }
    }

    fun deleteMeal(mealId: String) {
        viewModelScope.launch {
            repository.deleteMealLog(mealId)
        }
    }

    fun addWater(deltaMl: Int) {
        val profile = _state.value.profile ?: return
        val dateKey = _state.value.selectedDateKey
        val existing = _state.value.todayWater
        val newMl = ((existing?.totalMl ?: 0) + deltaMl).coerceIn(0, 12000)
        val newGlasses = (newMl / 250).coerceIn(0, 60)
        viewModelScope.launch {
            val res = repository.upsertWaterLog(
                dateKey = dateKey,
                totalMl = newMl,
                glasses = newGlasses,
                targetMl = profile.dailyWaterMl,
                exists = existing != null
            )
            if (res.isSuccess) {
                if (newMl >= profile.dailyWaterMl && (existing?.totalMl ?: 0) < profile.dailyWaterMl) {
                    grantMinorXp(35, "Hydration Goal Reached")
                    checkPassiveAchievements(hitWater = true)
                }
            } else {
                _state.update { it.copy(error = res.exceptionOrNull()?.message ?: "Could not update water log.") }
            }
        }
    }

    fun logBodyMetric(
        weightKg: Double,
        shouldersCm: Double = 0.0,
        chestCm: Double = 0.0,
        waistCm: Double = 0.0,
        armsCm: Double = 0.0,
        thighsCm: Double = 0.0,
    ) {
        val ratio = RpgEngine.computeVTaperRatio(shouldersCm, waistCm)
        val metric = BodyMetric(
            userId = userId,
            dateKey = todayDateKey(),
            weightKg = weightKg,
            shouldersCm = shouldersCm,
            chestCm = chestCm,
            waistCm = waistCm,
            armsCm = armsCm,
            thighsCm = thighsCm,
            vTaperRatio = ratio,
        )
        viewModelScope.launch {
            val res = repository.addBodyMetric(metric)
            if (res.isSuccess) {
                repository.updateProfileFields(mapOf("currentWeightKg" to weightKg.coerceIn(25.0, 300.0)))
                grantMinorXp(25, "Logged Body Metrics")
                checkPassiveAchievements(hasMeasurement = shouldersCm > 0.0 && waistCm > 0.0)
                _state.update { it.copy(actionMessage = "Measurements saved (+25 XP)") }
            } else {
                _state.update { it.copy(error = res.exceptionOrNull()?.message ?: "Could not save metrics.") }
            }
        }
    }

    fun missionProgressValue(def: MissionDef): Int {
        val st = _state.value
        val profile = st.profile ?: return 0
        return when (def.metricType) {
            "WORKOUTS_TODAY" -> st.workoutsTodayCount
            "WATER_ML" -> st.waterLogs.firstOrNull { it.dateKey == todayDateKey() }?.totalMl ?: 0
            "MEALS_TODAY" -> st.mealsTodayCount
            "WORKOUTS_TOTAL" -> profile.totalWorkouts
            "REPS_TOTAL" -> profile.totalReps
            "STREAK" -> profile.streakDays
            else -> 0
        }
    }

    fun missionClaimKey(def: MissionDef): String =
        if (def.isWeekly) def.id else "${def.id}_${todayDateKey()}"

    fun claimMission(def: MissionDef) {
        val profile = _state.value.profile ?: return
        val key = missionClaimKey(def)
        val claimed = profile.claimedMissionSet()
        if (key in claimed) return
        if (missionProgressValue(def) < def.targetValue) return

        val newClaimed = (claimed + key).joinToString(",")
        val newXp = profile.xp + def.xpReward
        val newLevel = RpgEngine.levelForXp(newXp)
        val newRank = RpgEngine.rankForXp(newXp).code
        val statBonus = (newLevel - profile.level).coerceAtLeast(0) * 2
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                mapOf(
                    "claimedMissionsCsv" to newClaimed.take(2000),
                    "xp" to newXp,
                    "level" to newLevel,
                    "rank" to newRank,
                    "availableStatPoints" to (profile.availableStatPoints + statBonus),
                )
            )
            if (res.isSuccess) {
                repository.addXpEntry("Mission: ${def.title}", def.xpReward)
                _state.update {
                    it.copy(
                        actionMessage = "Claimed ${def.title} (+${def.xpReward} XP)",
                        celebrationLevelUp = if (newLevel > profile.level || newRank != profile.rank) newLevel to newRank else null
                    )
                }
            }
        }
    }

    fun allocateStatPoint(statKey: String) {
        val profile = _state.value.profile ?: return
        if (profile.availableStatPoints <= 0) return
        val fieldName = when (statKey) {
            "STR" -> "bonusStatStrength" to (profile.bonusStatStrength + 1)
            "END" -> "bonusStatEndurance" to (profile.bonusStatEndurance + 1)
            "AES" -> "bonusStatAesthetics" to (profile.bonusStatAesthetics + 1)
            "DIS" -> "bonusStatDiscipline" to (profile.bonusStatDiscipline + 1)
            else -> return
        }
        viewModelScope.launch {
            repository.updateProfileFields(
                mapOf(
                    fieldName.first to fieldName.second,
                    "availableStatPoints" to (profile.availableStatPoints - 1)
                )
            )
        }
    }

    fun rotateScheduleDay(index: Int) {
        val profile = _state.value.profile ?: return
        val current = profile.scheduleDayOrder().toMutableList()
        val next = (current[index] % 7) + 1
        current[index] = next
        viewModelScope.launch {
            repository.updateProfileFields(mapOf("scheduleCsv" to current.joinToString(",")))
        }
    }

    fun updateSettings(
        displayName: String? = null,
        experienceLevel: String? = null,
        budgetTier: String? = null,
        dietPreference: String? = null,
        unitSystem: String? = null,
        restTimerSeconds: Int? = null,
        dailyWaterMl: Int? = null,
        dailyCaloriesTarget: Int? = null,
        hapticsEnabled: Boolean? = null,
        soundEnabled: Boolean? = null,
    ) {
        val map = mutableMapOf<String, Any>()
        displayName?.let { map["displayName"] = it.trim().ifBlank { "Hunter" }.take(60) }
        experienceLevel?.let { map["experienceLevel"] = it }
        budgetTier?.let { map["budgetTier"] = it }
        dietPreference?.let { map["dietPreference"] = it }
        unitSystem?.let { map["unitSystem"] = it }
        restTimerSeconds?.let { map["restTimerSeconds"] = it.coerceIn(15, 300) }
        dailyWaterMl?.let { map["dailyWaterMl"] = it.coerceIn(1000, 8000) }
        dailyCaloriesTarget?.let { map["dailyCaloriesTarget"] = it.coerceIn(1200, 6000) }
        hapticsEnabled?.let { map["hapticsEnabled"] = it }
        soundEnabled?.let { map["soundEnabled"] = it }
        if (map.isEmpty()) return
        viewModelScope.launch {
            val res = repository.updateProfileFields(map)
            if (res.isSuccess) {
                _state.update { it.copy(actionMessage = "Settings updated.") }
            } else {
                _state.update { it.copy(error = res.exceptionOrNull()?.message ?: "Could not save settings.") }
            }
        }
    }

    private suspend fun grantMinorXp(amount: Int, source: String) {
        val profile = _state.value.profile ?: return
        val newXp = profile.xp + amount
        val newLevel = RpgEngine.levelForXp(newXp)
        val newRank = RpgEngine.rankForXp(newXp).code
        val statGain = (newLevel - profile.level).coerceAtLeast(0) * 2
        repository.updateProfileFields(
            mapOf(
                "xp" to newXp,
                "level" to newLevel,
                "rank" to newRank,
                "availableStatPoints" to (profile.availableStatPoints + statGain),
            )
        )
        repository.addXpEntry(source, amount)
        if (newLevel > profile.level || newRank != profile.rank) {
            _state.update { it.copy(celebrationLevelUp = newLevel to newRank) }
        }
    }

    private suspend fun checkPassiveAchievements(
        loggedMeal: Boolean = false,
        hitWater: Boolean = false,
        hasMeasurement: Boolean = false,
    ) {
        val current = _state.value
        val profile = current.profile ?: return
        val newList = RpgEngine.evaluateNewAchievements(
            profile = profile,
            mealsCount = if (loggedMeal) maxOf(1, current.meals.size) else current.meals.size,
            hitWaterGoal = hitWater || ((current.todayWater?.totalMl ?: 0) >= profile.dailyWaterMl),
            hasMeasurement = hasMeasurement || current.bodyMetrics.any { it.shouldersCm > 0.0 && it.waistCm > 0.0 },
        )
        if (newList.isEmpty()) return
        val merged = (profile.unlockedAchievementSet() + newList.map { it.id }).joinToString(",")
        val bonus = newList.sumOf { it.xpBonus }
        val newXp = profile.xp + bonus
        repository.updateProfileFields(
            mapOf(
                "unlockedAchievementsCsv" to merged.take(2000),
                "xp" to newXp,
                "level" to RpgEngine.levelForXp(newXp),
                "rank" to RpgEngine.rankForXp(newXp).code,
            )
        )
        repository.addXpEntry("Achievement Unlocked", bonus)
        _state.update { it.copy(celebrationAchievement = newList.first()) }
    }

    fun sendCoachMessage(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return
        val current = _state.value
        val historySnapshot = current.coachMessages
        viewModelScope.launch {
            _state.update { it.copy(coachUiState = CoachUiState.Thinking) }
            repository.addCoachMessage("user", trimmed)
            try {
                val reply = aiCoach.streamReply(
                    profile = current.profile,
                    history = historySnapshot,
                    userMessage = trimmed,
                    onPartial = { partial ->
                        _state.update { it.copy(coachUiState = CoachUiState.Streaming(partial)) }
                    }
                )
                if (reply.isNotBlank()) {
                    repository.addCoachMessage("model", reply)
                    _state.update { it.copy(coachUiState = CoachUiState.Idle) }
                } else {
                    _state.update { it.copy(coachUiState = CoachUiState.Error("Coach returned an empty reply.")) }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "AI Coach timed out", e)
                _state.update { it.copy(coachUiState = CoachUiState.Error("Coach Vanguard timed out. Tap retry.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "AI Coach failed", e)
                _state.update { it.copy(coachUiState = CoachUiState.Error(e.localizedMessage ?: "AI Coach request failed.")) }
            }
        }
    }

    fun clearCoachError() {
        _state.update { it.copy(coachUiState = CoachUiState.Idle) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
