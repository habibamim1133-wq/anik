package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppRoute
import com.example.domain.Difficulty
import com.example.domain.Exercise
import com.example.domain.MuscleCategory
import com.example.domain.ProgramDay
import com.example.domain.RpgEngine
import com.example.domain.VTaperCatalog
import com.example.ui.components.ExerciseDemoCanvas
import com.example.ui.components.ObsidianCard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.HunterGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextSteel
import com.example.viewmodel.VTaperMainState

/**
 * 9. WORKOUT DASHBOARD (7-day adjustable V-Taper program)
 */
@Composable
fun WorkoutDashboardScreen(
    state: VTaperMainState,
    onNavigate: (AppRoute) -> Unit,
    onStartDay: (ProgramDay) -> Unit,
    onRotateDay: (Int) -> Unit,
) {
    val schedule = state.profile?.scheduleDayOrder() ?: listOf(1, 2, 3, 4, 5, 6, 7)
    val weekdayLabels = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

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
                    Text("V-TAPER TRAINING", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextIvory)
                    Text("Zero-equipment home program", style = MaterialTheme.typography.labelMedium, color = TextSteel)
                }
                IconButton(onClick = { onNavigate(AppRoute.WORKOUT_HISTORY) }) {
                    Icon(Icons.Filled.History, contentDescription = "Workout History", tint = HunterGold)
                }
            }
        }

        // Quick nav chips to Categories & Exercise Library
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onNavigate(AppRoute.CATEGORIES) },
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianCard, contentColor = TextIvory),
                    border = BorderStroke(1.dp, ObsidianBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("CATEGORIES", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = { onNavigate(AppRoute.EXERCISE_LIBRARY) },
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianCard, contentColor = EmberOrange),
                    border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("LIBRARY (${VTaperCatalog.exercises.size})", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item {
            Text(
                "7-Day Adjustable Split (tap swap icon to shift recovery)",
                style = MaterialTheme.typography.labelMedium,
                color = TextSteel
            )
        }

        itemsIndexed(schedule) { idx, progNum ->
            val day = VTaperCatalog.programDay(progNum)
            ObsidianCard(
                borderColor = if (day.isRecoveryDay) StatusCyan.copy(alpha = 0.45f) else EmberOrange.copy(alpha = 0.4f),
                onClick = { if (!day.exerciseIds.isEmpty()) onStartDay(day) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (day.isRecoveryDay) StatusCyan.copy(alpha = 0.16f) else EmberOrange.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            weekdayLabels[idx],
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (day.isRecoveryDay) StatusCyan else EmberOrange
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DAY ${day.dayNumber} • ${day.focusTag}", fontFamily = ChakraPetchFamily, fontSize = 9.sp, letterSpacing = 1.2.sp, color = HunterGold)
                        Text(day.title, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory)
                        Text(
                            if (day.exerciseIds.isEmpty()) "Sleep, stretch & hydrate"
                            else "${day.exerciseIds.size} moves • ~${day.estimatedMinutes} min • ${day.categorySummary}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSteel
                        )
                    }
                    IconButton(onClick = { onRotateDay(idx) }) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Swap workout day", tint = TextSteel)
                    }
                    if (day.exerciseIds.isNotEmpty()) {
                        IconButton(onClick = { onStartDay(day) }) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Start Day", tint = EmberOrange)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 10. HOME WORKOUT CATEGORIES
 */
@Composable
fun WorkoutCategoriesScreen(
    onSelectCategory: (MuscleCategory) -> Unit,
    onBack: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("Workout Categories", "Target every V-Taper zone at home", onBack) }
        items(MuscleCategory.entries) { cat ->
            val list = VTaperCatalog.byCategory(cat)
            ObsidianCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                onClick = { onSelectCategory(cat) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(EmberOrange.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.FitnessCenter, contentDescription = cat.label, tint = EmberOrange)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(cat.label, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextIvory)
                            Text("${list.size} home exercises • zero gym required", style = MaterialTheme.typography.labelMedium, color = TextSteel)
                        }
                    }
                    Text("OPEN ▸", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = HunterGold)
                }
            }
        }
    }
}

/**
 * 11. EXERCISE LIBRARY
 */
@Composable
fun ExerciseLibraryScreen(
    initialCategory: MuscleCategory?,
    onSelectCategory: (MuscleCategory?) -> Unit,
    onOpenExercise: (Exercise) -> Unit,
    onBack: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var diffFilter by remember { mutableStateOf<Difficulty?>(null) }

    val filtered = remember(initialCategory, query, diffFilter) {
        VTaperCatalog.exercises.filter { ex ->
            (initialCategory == null || ex.category == initialCategory) &&
                (diffFilter == null || ex.difficulty == diffFilter) &&
                (query.isBlank() || ex.name.contains(query, ignoreCase = true) || ex.targetMuscle.contains(query, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("Exercise Library", "${filtered.size} bodyweight & household moves", onBack) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search push-up, pike, row, core...", color = TextDim) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSteel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmberOrange,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedTextColor = TextIvory,
                    unfocusedTextColor = TextIvory,
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChipBox("All", initialCategory == null) { onSelectCategory(null) }
                }
                items(MuscleCategory.entries) { cat ->
                    FilterChipBox(cat.shortLabel, initialCategory == cat) { onSelectCategory(cat) }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { FilterChipBox("Any Level", diffFilter == null, HunterGold) { diffFilter = null } }
                items(Difficulty.entries) { diff ->
                    FilterChipBox(diff.label, diffFilter == diff, HunterGold) { diffFilter = diff }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        items(filtered) { ex ->
            ObsidianCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                onClick = { onOpenExercise(ex) }
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.name, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory)
                        Text(ex.targetMuscle, style = MaterialTheme.typography.bodyMedium, color = TextSteel)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${ex.defaultSets} sets × ${ex.defaultReps}${if (ex.isTimedSeconds) "s" else " reps"} • ${ex.difficulty.label} • +${ex.xpPerSet} XP/set",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            color = HunterGold
                        )
                    }
                    Text("DETAILS ▸", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = EmberOrange)
                }
            }
        }
    }
}

@Composable
private fun FilterChipBox(
    label: String,
    selected: Boolean,
    accent: Color = EmberOrange,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) accent else ObsidianCard,
        border = BorderStroke(1.dp, if (selected) accent else ObsidianBorder),
        modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.height(48.dp).padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
            Text(
                label,
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (selected) Color(0xFF1A0A02) else TextSteel
            )
        }
    }
}

/**
 * 12. EXERCISE DETAILS
 */
@Composable
fun ExerciseDetailsScreen(
    exercise: Exercise,
    onStartSolo: (Exercise) -> Unit,
    onBack: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader(exercise.name, "${exercise.category.label} • ${exercise.difficulty.label}", onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExerciseDemoCanvas(pose = exercise.demoPose)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    DetailMiniStat("SETS", "${exercise.defaultSets}", EmberOrange, Modifier.weight(1f))
                    DetailMiniStat("TARGET", "${exercise.defaultReps}${if (exercise.isTimedSeconds) "s" else ""}", HunterGold, Modifier.weight(1f))
                    DetailMiniStat("REST", "${exercise.restSeconds}s", StatusCyan, Modifier.weight(1f))
                }

                ObsidianCard {
                    Text("Target Muscle", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = EmberOrange, fontSize = 13.sp)
                    Text(exercise.targetMuscle, style = MaterialTheme.typography.titleMedium, color = TextIvory)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Setup: ${exercise.householdNote}", style = MaterialTheme.typography.bodyMedium, color = TextSteel)
                }

                ObsidianCard {
                    Text("Execution Form", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = TextIvory, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    exercise.instructions.forEachIndexed { idx, step ->
                        Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                            Text("${idx + 1}.", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = HunterGold, modifier = Modifier.width(24.dp))
                            Text(step, style = MaterialTheme.typography.bodyMedium, color = TextSteel)
                        }
                    }
                }

                ObsidianCard(borderColor = StatusEmerald.copy(alpha = 0.45f)) {
                    Text("Beginner Alternative", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = StatusEmerald, fontSize = 13.sp)
                    Text(exercise.beginnerAlternative, style = MaterialTheme.typography.bodyMedium, color = TextIvory)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Progression Tip", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = HunterGold, fontSize = 13.sp)
                    Text(exercise.progressionTip, style = MaterialTheme.typography.bodyMedium, color = TextSteel)
                }

                Button(
                    onClick = { onStartSolo(exercise) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange, contentColor = Color(0xFF1A0A02)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("START THIS EXERCISE", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DetailMiniStat(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianCard)
            .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontFamily = ChakraPetchFamily, fontSize = 9.sp, letterSpacing = 1.2.sp, color = TextDim)
        Text(value, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = accent)
    }
}

/**
 * 13. ACTIVE WORKOUT SESSION
 */
@Composable
fun ActiveWorkoutScreen(
    state: VTaperMainState,
    onAdjustReps: (Int, Int) -> Unit,
    onToggleSet: (Int) -> Boolean,
    onOpenRestTimer: () -> Unit,
    onFinishWorkout: () -> Unit,
    onBack: () -> Unit,
) {
    val active = state.activeWorkout
    val currentEntry = active.entries.firstOrNull { !it.completed } ?: active.entries.lastOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            SubScreenHeader(
                title = active.programDayTitle.ifBlank { "Active Session" },
                subtitle = "${active.completedSets}/${active.totalSets} sets done",
                onBack = onBack,
                trailing = {
                    IconButton(onClick = onOpenRestTimer) {
                        Icon(Icons.Filled.Timer, contentDescription = "Rest Timer", tint = HunterGold)
                    }
                }
            )
            LinearProgressIndicator(
                progress = { active.progress },
                color = EmberOrange,
                trackColor = ObsidianCard,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(8.dp).clip(CircleShape)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (currentEntry != null) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ExerciseDemoCanvas(pose = currentEntry.exercise.demoPose, accent = EmberOrange)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "UP NEXT: ${currentEntry.exercise.name} • Set ${currentEntry.setIndex}",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = HunterGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        itemsIndexed(active.entries) { idx, entry ->
            ObsidianCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                borderColor = if (entry.completed) StatusEmerald.copy(alpha = 0.6f) else ObsidianBorder,
                containerColor = if (entry.completed) StatusEmerald.copy(alpha = 0.10f) else ObsidianCard,
                cornerRadius = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.exercise.name, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextIvory, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Set ${entry.setIndex} • ${entry.exercise.category.shortLabel}", style = MaterialTheme.typography.labelSmall, color = TextSteel)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onAdjustReps(idx, -1) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease reps", tint = TextSteel, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            "${entry.targetReps}${if (entry.exercise.isTimedSeconds) "s" else ""}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = HunterGold
                        )
                        IconButton(onClick = { onAdjustReps(idx, 1) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase reps", tint = TextSteel, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = {
                                val launchTimer = onToggleSet(idx)
                                if (launchTimer) onOpenRestTimer()
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (entry.completed) StatusEmerald else EmberOrange)
                                .testTag("set_complete_btn_$idx")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = "Complete Set", tint = Color(0xFF0A140C))
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onFinishWorkout,
                colors = ButtonDefaults.buttonColors(containerColor = HunterGold, contentColor = Color(0xFF1A1200)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(54.dp)
                    .testTag("finish_workout_btn")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("FINISH & CLAIM XP", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

/**
 * 14. WORKOUT REST TIMER
 */
@Composable
fun RestTimerScreen(
    state: VTaperMainState,
    onAdjust: (Int) -> Unit,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
) {
    val timer = state.restTimer
    val progress by animateFloatAsState(
        targetValue = if (timer.totalSeconds <= 0) 0f else timer.remainingSeconds.toFloat() / timer.totalSeconds.toFloat(),
        animationSpec = tween(400),
        label = "restArc"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("RECOVERY PHASE", fontFamily = ChakraPetchFamily, fontSize = 12.sp, letterSpacing = 2.sp, color = HunterGold)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Rest Timer", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = TextIvory)
        Spacer(modifier = Modifier.height(28.dp))
        Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 16.dp.toPx()
                drawArc(
                    color = ObsidianElevated,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(EmberOrange, HunterGold, EmberOrange)),
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%02d:%02d", timer.remainingSeconds / 60, timer.remainingSeconds % 60),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp,
                    color = TextIvory
                )
                Text(if (timer.remainingSeconds == 0) "READY!" else "breathe deep", style = MaterialTheme.typography.labelMedium, color = EmberOrange)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        if (timer.nextExerciseName.isNotBlank()) {
            Text("Next: ${timer.nextExerciseName}", style = MaterialTheme.typography.titleMedium, color = TextSteel, textAlign = TextAlign.Center)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { onAdjust(-15) }, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, ObsidianBorder), modifier = Modifier.height(48.dp)) {
                Text("-15s", fontFamily = JetBrainsMonoFamily, color = TextIvory)
            }
            Button(
                onClick = onTogglePause,
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange, contentColor = Color(0xFF1A0A02)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(if (timer.running) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (timer.running) "PAUSE" else "RESUME", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = { onAdjust(15) }, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, ObsidianBorder), modifier = Modifier.height(48.dp)) {
                Text("+15s", fontFamily = JetBrainsMonoFamily, color = TextIvory)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onSkip,
            colors = ButtonDefaults.buttonColors(containerColor = ObsidianCard, contentColor = HunterGold),
            border = BorderStroke(1.dp, HunterGold.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Icon(Icons.Filled.SkipNext, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("BACK TO WORKOUT", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * 15. WORKOUT COMPLETION (Victory Pose + XP breakdown)
 */
@Composable
fun WorkoutCompletionScreen(
    state: VTaperMainState,
    onDone: () -> Unit,
) {
    val summary = state.lastCompletion
    val rank = state.profile?.rank ?: "E"
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(EmberOrange.copy(alpha = 0.14f), ObsidianBg, ObsidianBg)))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("GATE CLEARED", fontFamily = ChakraPetchFamily, fontSize = 12.sp, letterSpacing = 2.5.sp, color = HunterGold)
        Spacer(modifier = Modifier.height(6.dp))
        Text("VICTORY!", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp, color = TextIvory)
        Spacer(modifier = Modifier.height(16.dp))
        Image(
            painter = painterResource(id = RpgEngine.characterDrawableForRank(rank)),
            contentDescription = "Victory Pose",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .size(168.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, HunterGold, RoundedCornerShape(24.dp))
        )
        Spacer(modifier = Modifier.height(18.dp))
        if (summary != null) {
            Text(summary.programDayTitle, style = MaterialTheme.typography.titleMedium, color = EmberOrange, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                DetailMiniStat("SETS", "${summary.totalSets}", TextIvory, Modifier.weight(1f))
                DetailMiniStat("REPS", "${summary.totalReps}", StatusEmerald, Modifier.weight(1f))
                DetailMiniStat("KCAL", "${summary.caloriesBurned}", EmberOrange, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(12.dp))
            ObsidianCard(borderColor = HunterGold) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("XP AWARDED", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = HunterGold)
                    Text("+${summary.xpEarned} XP", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = HunterGold)
                }
                if (summary.evolvedToStage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("EVOLVED TO STAGE ${summary.evolvedToStage}!", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = StatusCyan)
                }
            }
        }
        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = onDone,
            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange, contentColor = Color(0xFF1A0A02)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Text("RETURN TO DASHBOARD", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * 29. WORKOUT HISTORY
 */
@Composable
fun WorkoutHistoryScreen(state: VTaperMainState, onBack: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("Workout History", "${state.workouts.size} completed sessions", onBack) }
        if (state.workouts.isEmpty()) {
            item {
                ObsidianCard(modifier = Modifier.padding(16.dp)) {
                    Text("No sessions logged yet. Clear your first daily gate to build your history!", color = TextSteel)
                }
            }
        } else {
            items(state.workouts) { log ->
                ObsidianCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.programDayTitle, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextIvory)
                            Text("${log.dateKey} • ${log.categorySummary}", style = MaterialTheme.typography.labelSmall, color = TextDim)
                        }
                        Text("+${log.xpEarned} XP", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = HunterGold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("${log.totalSets} sets • ${log.totalReps} reps • ${log.durationSeconds / 60} min • ${log.caloriesBurned} kcal", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = EmberOrange)
                    if (log.exerciseSummary.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(log.exerciseSummary, style = MaterialTheme.typography.labelSmall, color = TextSteel, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
