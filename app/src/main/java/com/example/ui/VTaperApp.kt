package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppRoute
import com.example.data.FitnessRepository
import com.example.data.attemptAutoSignIn
import com.example.data.signOutUser
import com.example.domain.VTaperCatalog
import com.example.ui.components.AchievementUnlockDialog
import com.example.ui.components.AdaptiveNavRail
import com.example.ui.components.FloatingPillBottomNav
import com.example.ui.components.LevelUpCelebrationOverlay
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.ActiveWorkoutScreen
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BodyMeasurementsScreen
import com.example.ui.screens.BodyProfileSetupScreen
import com.example.ui.screens.BodyProgressScreen
import com.example.ui.screens.CharacterEvolutionScreen
import com.example.ui.screens.CharacterLevelScreen
import com.example.ui.screens.CharacterProfileScreen
import com.example.ui.screens.DailyMissionsScreen
import com.example.ui.screens.DietDashboardScreen
import com.example.ui.screens.ExerciseDetailsScreen
import com.example.ui.screens.ExerciseLibraryScreen
import com.example.ui.screens.GoalSetupScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MealTrackingScreen
import com.example.ui.screens.OnboardingDraft
import com.example.ui.screens.OnboardingOverviewScreen
import com.example.ui.screens.RankProgressionScreen
import com.example.ui.screens.RestTimerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WaterTrackingScreen
import com.example.ui.screens.WeightTrackingScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.WorkoutCategoriesScreen
import com.example.ui.screens.WorkoutCompletionScreen
import com.example.ui.screens.WorkoutDashboardScreen
import com.example.ui.screens.WorkoutHistoryScreen
import com.example.ui.screens.XpDashboardScreen
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.TextIvory
import com.example.viewmodel.VTaperViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

@Composable
fun VTaperRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var entryRoute by remember { mutableStateOf(AppRoute.SPLASH) }
    var autoTried by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (entryRoute == AppRoute.SPLASH) {
        SplashScreen(
            onFinished = {
                if (currentUser != null) {
                    entryRoute = AppRoute.HOME
                } else if (!autoTried) {
                    autoTried = true
                    attemptAutoSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {
                            currentUser = Firebase.auth.currentUser
                            entryRoute = AppRoute.HOME
                        },
                        onUnauthenticated = { entryRoute = AppRoute.WELCOME }
                    )
                } else {
                    entryRoute = AppRoute.WELCOME
                }
            }
        )
        return
    }

    if (currentUser == null) {
        when (entryRoute) {
            AppRoute.AUTH -> AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onBack = { entryRoute = AppRoute.WELCOME }
            )
            else -> WelcomeScreen(
                onGetStarted = { entryRoute = AppRoute.AUTH },
                onSignInClick = { entryRoute = AppRoute.AUTH }
            )
        }
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            val vm: VTaperViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        VTaperViewModel(
                            userId = uid,
                            repository = FitnessRepository(context.applicationContext)
                        )
                    }
                }
            )
            AuthenticatedVTaperShell(
                vm = vm,
                defaultName = currentUser?.displayName ?: "Hunter",
                onSignOut = {
                    signOutUser(credentialManager, scope) {
                        entryRoute = AppRoute.WELCOME
                    }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedVTaperShell(
    vm: VTaperViewModel,
    defaultName: String,
    onSignOut: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.actionMessage, state.error) {
        val msg = state.actionMessage ?: state.error
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearMessage()
        }
    }

    if (state.loading) {
        Box(
            modifier = Modifier.fillMaxSize().background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = EmberOrange)
        }
        return
    }

    // First-time user onboarding flow (3 -> 5 -> 6)
    val needsOnboarding = state.profile == null || state.profile?.onboardingDone == false
    if (needsOnboarding) {
        var onboardStep by remember { mutableStateOf(AppRoute.ONBOARDING) }
        var draft by remember { mutableStateOf(OnboardingDraft(displayName = defaultName.ifBlank { "Hunter" })) }
        when (onboardStep) {
            AppRoute.ONBOARDING -> OnboardingOverviewScreen(onNext = { onboardStep = AppRoute.BODY_PROFILE })
            AppRoute.BODY_PROFILE -> {
                BackHandler { onboardStep = AppRoute.ONBOARDING }
                BodyProfileSetupScreen(
                    draft = draft,
                    onDraftChange = { draft = it },
                    onBack = { onboardStep = AppRoute.ONBOARDING },
                    onNext = { onboardStep = AppRoute.GOAL_SETUP }
                )
            }
            else -> {
                BackHandler { onboardStep = AppRoute.BODY_PROFILE }
                GoalSetupScreen(
                    draft = draft,
                    onDraftChange = { draft = it },
                    onBack = { onboardStep = AppRoute.BODY_PROFILE },
                    onComplete = {
                        vm.completeOnboarding(
                            displayName = draft.displayName,
                            age = draft.age.toIntOrNull() ?: 21,
                            heightCm = draft.heightCm.toDoubleOrNull() ?: 175.0,
                            weightKg = draft.weightKg.toDoubleOrNull() ?: 68.0,
                            targetWeightKg = draft.targetWeightKg.toDoubleOrNull() ?: 72.0,
                            experienceLevel = draft.experienceLevel,
                            dietPreference = draft.dietPreference,
                            budgetTier = draft.budgetTier,
                            onDone = {}
                        )
                    }
                )
            }
        }
        return
    }

    val backStack = remember { mutableStateListOf(AppRoute.HOME) }
    val currentRoute = backStack.lastOrNull() ?: AppRoute.HOME
    val topLevelTabs = remember {
        setOf(AppRoute.HOME, AppRoute.TRAIN, AppRoute.DIARY, AppRoute.STATS, AppRoute.HUNTER)
    }

    fun pushRoute(route: AppRoute) {
        if (route in topLevelTabs) {
            backStack.clear()
            backStack.add(route)
        } else if (currentRoute != route) {
            backStack.add(route)
        }
    }

    fun popRoute() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        } else {
            backStack[0] = AppRoute.HOME
        }
    }

    if (currentRoute != AppRoute.HOME) {
        BackHandler { popRoute() }
    }

    val showBottomNav = currentRoute in topLevelTabs

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomNav && !useNavRail) {
                    FloatingPillBottomNav(
                        currentRoute = currentRoute,
                        onNavigate = { pushRoute(it) }
                    )
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (showBottomNav && useNavRail) {
                    AdaptiveNavRail(currentRoute = currentRoute, onNavigate = { pushRoute(it) })
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(top = 0.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                        AnimatedContent(
                            targetState = currentRoute,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "screenTransition"
                        ) { route ->
                            when (route) {
                                AppRoute.HOME -> HomeDashboardScreen(
                                    state = state,
                                    onNavigate = { pushRoute(it) },
                                    onStartWorkoutDay = { day ->
                                        if (day.exerciseIds.isNotEmpty()) {
                                            vm.startProgramWorkout(day)
                                            pushRoute(AppRoute.ACTIVE_WORKOUT)
                                        } else {
                                            pushRoute(AppRoute.TRAIN)
                                        }
                                    }
                                )
                                AppRoute.TRAIN -> WorkoutDashboardScreen(
                                    state = state,
                                    onNavigate = { pushRoute(it) },
                                    onStartDay = { day ->
                                        vm.startProgramWorkout(day)
                                        pushRoute(AppRoute.ACTIVE_WORKOUT)
                                    },
                                    onRotateDay = { vm.rotateScheduleDay(it) }
                                )
                                AppRoute.CATEGORIES -> WorkoutCategoriesScreen(
                                    onSelectCategory = { cat ->
                                        vm.selectCategory(cat)
                                        pushRoute(AppRoute.EXERCISE_LIBRARY)
                                    },
                                    onBack = { popRoute() }
                                )
                                AppRoute.EXERCISE_LIBRARY -> ExerciseLibraryScreen(
                                    initialCategory = state.selectedCategory,
                                    onSelectCategory = { vm.selectCategory(it) },
                                    onOpenExercise = { ex ->
                                        vm.selectExercise(ex.id)
                                        pushRoute(AppRoute.EXERCISE_DETAILS)
                                    },
                                    onBack = { popRoute() }
                                )
                                AppRoute.EXERCISE_DETAILS -> {
                                    val ex = VTaperCatalog.byId[state.selectedExerciseId] ?: VTaperCatalog.exercises.first()
                                    ExerciseDetailsScreen(
                                        exercise = ex,
                                        onStartSolo = {
                                            vm.startSingleExerciseWorkout(it)
                                            pushRoute(AppRoute.ACTIVE_WORKOUT)
                                        },
                                        onBack = { popRoute() }
                                    )
                                }
                                AppRoute.ACTIVE_WORKOUT -> ActiveWorkoutScreen(
                                    state = state,
                                    onAdjustReps = { idx, delta -> vm.adjustSetReps(idx, delta) },
                                    onToggleSet = { idx -> vm.toggleSetComplete(idx) },
                                    onOpenRestTimer = { pushRoute(AppRoute.REST_TIMER) },
                                    onFinishWorkout = {
                                        vm.finishActiveWorkout {
                                            pushRoute(AppRoute.WORKOUT_COMPLETE)
                                        }
                                    },
                                    onBack = { popRoute() }
                                )
                                AppRoute.REST_TIMER -> RestTimerScreen(
                                    state = state,
                                    onAdjust = { vm.adjustRestTimer(it) },
                                    onTogglePause = { vm.toggleRestTimerPause() },
                                    onSkip = {
                                        vm.skipRestTimer()
                                        popRoute()
                                    }
                                )
                                AppRoute.WORKOUT_COMPLETE -> WorkoutCompletionScreen(
                                    state = state,
                                    onDone = { pushRoute(AppRoute.HOME) }
                                )
                                AppRoute.WORKOUT_HISTORY -> WorkoutHistoryScreen(
                                    state = state,
                                    onBack = { popRoute() }
                                )
                                AppRoute.DIARY -> DietDashboardScreen(
                                    state = state,
                                    onNavigate = { pushRoute(it) },
                                    onQuickLogFood = { food, slot -> vm.logBdFood(food, slot) },
                                    onDeleteMeal = { vm.deleteMeal(it) }
                                )
                                AppRoute.MEAL_TRACKING -> MealTrackingScreen(
                                    state = state,
                                    onLogBdFood = { food, slot, srv -> vm.logBdFood(food, slot, srv) },
                                    onLogCustomMeal = { vm.logMeal(it) },
                                    onBack = { popRoute() }
                                )
                                AppRoute.WATER_TRACKING -> WaterTrackingScreen(
                                    state = state,
                                    onAddWater = { vm.addWater(it) },
                                    onBack = { popRoute() }
                                )
                                AppRoute.STATS -> BodyProgressScreen(
                                    state = state,
                                    onNavigate = { pushRoute(it) }
                                )
                                AppRoute.WEIGHT_TRACKING -> WeightTrackingScreen(
                                    state = state,
                                    onLogWeight = { vm.logBodyMetric(weightKg = it) },
                                    onBack = { popRoute() }
                                )
                                AppRoute.BODY_MEASUREMENTS -> BodyMeasurementsScreen(
                                    state = state,
                                    onSaveMetrics = { w, s, c, wa, a, t ->
                                        vm.logBodyMetric(w, s, c, wa, a, t)
                                    },
                                    onBack = { popRoute() }
                                )
                                AppRoute.HUNTER -> CharacterProfileScreen(
                                    state = state,
                                    onNavigate = { pushRoute(it) }
                                )
                                AppRoute.XP_DASHBOARD -> XpDashboardScreen(state, onBack = { popRoute() })
                                AppRoute.CHARACTER_LEVEL -> CharacterLevelScreen(
                                    state = state,
                                    onAllocateStat = { vm.allocateStatPoint(it) },
                                    onBack = { popRoute() }
                                )
                                AppRoute.RANK_PROGRESSION -> RankProgressionScreen(state, onBack = { popRoute() })
                                AppRoute.DAILY_MISSIONS -> DailyMissionsScreen(
                                    state = state,
                                    progressProvider = { vm.missionProgressValue(it) },
                                    claimKeyProvider = { vm.missionClaimKey(it) },
                                    onClaim = { vm.claimMission(it) },
                                    onBack = { popRoute() }
                                )
                                AppRoute.ACHIEVEMENTS -> AchievementsScreen(
                                    state = state,
                                    onSelectAchievement = { vm.openAchievementModal(it) },
                                    onBack = { popRoute() }
                                )
                                AppRoute.CHARACTER_EVOLUTION -> CharacterEvolutionScreen(state, onBack = { popRoute() })
                                AppRoute.AI_COACH -> AiCoachScreen(
                                    state = state,
                                    onSendMessage = { vm.sendCoachMessage(it) },
                                    onClearError = { vm.clearCoachError() },
                                    onBack = { popRoute() }
                                )
                                AppRoute.SETTINGS -> SettingsScreen(
                                    state = state,
                                    onUpdateSettings = { name, budget, diet, rest, hap, snd ->
                                        vm.updateSettings(
                                            displayName = name,
                                            budgetTier = budget,
                                            dietPreference = diet,
                                            restTimerSeconds = rest,
                                            hapticsEnabled = hap,
                                            soundEnabled = snd,
                                        )
                                    },
                                    onSignOut = onSignOut,
                                    onBack = { popRoute() }
                                )
                                else -> HomeDashboardScreen(
                                    state = state,
                                    onNavigate = { pushRoute(it) },
                                    onStartWorkoutDay = { day ->
                                        vm.startProgramWorkout(day)
                                        pushRoute(AppRoute.ACTIVE_WORKOUT)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Arise-style Achievement Celebration Modal
        state.celebrationAchievement?.let { ach ->
            AchievementUnlockDialog(
                achievement = ach,
                onDismiss = { vm.dismissAchievementModal() }
            )
        }

        // Cinematic Level-Up / Rank-Up Overlay
        state.celebrationLevelUp?.let { (newLvl, newRank) ->
            LevelUpCelebrationOverlay(
                newLevel = newLvl,
                newRank = newRank,
                onDismiss = { vm.dismissLevelUpOverlay() }
            )
        }
    }
}
