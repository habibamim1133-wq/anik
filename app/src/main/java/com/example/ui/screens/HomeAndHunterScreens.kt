package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppRoute
import com.example.data.UserProfile
import com.example.domain.MissionDef
import com.example.domain.ProgramDay
import com.example.domain.RpgEngine
import com.example.domain.VTaperCatalog
import com.example.ui.components.AnimatedHunterCard
import com.example.ui.components.MuscleRadarGraph
import com.example.ui.components.ObsidianCard
import com.example.ui.components.StatTile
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
import com.example.ui.theme.rankColor
import com.example.viewmodel.VTaperMainState
import java.util.Calendar

@Composable
fun SubScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextIvory)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = TextIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.labelMedium, color = TextSteel)
            }
        }
        if (trailing != null) trailing()
    }
}

/**
 * 7. HOME DASHBOARD (combines Arise Hunter Card + Obsidian Dashboard + Today's Workout)
 */
@Composable
fun HomeDashboardScreen(
    state: VTaperMainState,
    onNavigate: (AppRoute) -> Unit,
    onStartWorkoutDay: (ProgramDay) -> Unit,
) {
    val profile = state.profile ?: UserProfile()
    val cal = Calendar.getInstance()
    val todayDayOfWeek = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7) // 0=Mon..6=Sun
    val schedule = profile.scheduleDayOrder()
    val todayProgramDay = VTaperCatalog.programDay(schedule.getOrElse(todayDayOfWeek) { 1 })
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val caloriesToday = state.mealsForSelectedDate.sumOf { it.calories }
    val waterMlToday = state.todayWater?.totalMl ?: 0

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 106.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Greeting + Settings + AI Coach quick icons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ARISE, ${profile.displayName.uppercase()}",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = TextIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Rank ${profile.rank} • ${RpgEngine.evolutionForRank(profile.rank).title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = rankColor(profile.rank)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = { onNavigate(AppRoute.AI_COACH) },
                        modifier = Modifier.testTag("home_ai_coach_btn")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "AI Coach", tint = HunterGold)
                    }
                    IconButton(
                        onClick = { onNavigate(AppRoute.SETTINGS) },
                        modifier = Modifier.testTag("home_settings_btn")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = TextSteel)
                    }
                }
            }
        }

        // Day strip inspired by reference screenshot 2
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmberOrange.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = EmberOrange, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${profile.streakDays}d Streak", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = EmberOrange)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayNames.forEachIndexed { idx, label ->
                        val active = idx == todayDayOfWeek
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) StatusEmerald else ObsidianCard)
                                .border(1.dp, if (active) StatusEmerald else ObsidianBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = if (active) ObsidianBg else TextSteel
                            )
                        }
                    }
                }
            }
        }

        // Hero Arise-style Animated Hunter Character Card
        item {
            AnimatedHunterCard(
                displayName = profile.displayName,
                rank = profile.rank,
                level = profile.level,
                streakDays = profile.streakDays,
                xp = profile.xp,
                compact = true,
                onCardClick = { onNavigate(AppRoute.HUNTER) }
            )
        }

        // 2x2 Statistics Grid (Screenshot 2 inspired)
        item {
            Text(
                text = "Daily Statistics",
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = TextIvory
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("Calories", "$caloriesToday", "kcal", Icons.Filled.LocalFireDepartment, EmberOrange, Modifier.weight(1f))
                StatTile("Water", "${waterMlToday / 250}", "glasses", Icons.Filled.WaterDrop, StatusCyan, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatTile("Workouts", "${profile.totalWorkouts}", "done", Icons.Filled.FitnessCenter, HunterGold, Modifier.weight(1f))
                StatTile("Total Reps", "${profile.totalReps}", "reps", Icons.Filled.Bolt, StatusEmerald, Modifier.weight(1f))
            }
        }

        // Today's V-Taper Workout Hero Card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Today's Workout", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextIvory)
                Text(
                    "View Split",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmberOrange,
                    modifier = Modifier.clickable { onNavigate(AppRoute.TRAIN) }.padding(4.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            ObsidianCard(
                borderColor = EmberOrange.copy(alpha = 0.55f),
                onClick = { onStartWorkoutDay(todayProgramDay) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DAY ${todayProgramDay.dayNumber} • ${todayProgramDay.focusTag}",
                            fontFamily = ChakraPetchFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            color = HunterGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = todayProgramDay.title,
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = TextIvory
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (todayProgramDay.exerciseIds.isEmpty()) "Active rest, stretching & 3L hydration"
                            else "${todayProgramDay.exerciseIds.size} home exercises • ~${todayProgramDay.estimatedMinutes} min",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSteel
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(EmberOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Start Today's Workout", tint = Color(0xFF1A0A02), modifier = Modifier.size(30.dp))
                    }
                }
            }
        }

        // Quick RPG Shortcuts Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item { QuickChipCard("Daily Missions", Icons.Filled.Star, HunterGold) { onNavigate(AppRoute.DAILY_MISSIONS) } }
                item { QuickChipCard("Achievements", Icons.Filled.EmojiEvents, EmberOrange) { onNavigate(AppRoute.ACHIEVEMENTS) } }
                item { QuickChipCard("Evolution", Icons.Filled.Bolt, StatusCyan) { onNavigate(AppRoute.CHARACTER_EVOLUTION) } }
                item { QuickChipCard("AI Coach", Icons.Filled.AutoAwesome, StatusEmerald) { onNavigate(AppRoute.AI_COACH) } }
            }
        }
    }
}

@Composable
private fun QuickChipCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.height(48.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextIvory)
        }
    }
}

/**
 * 8. ANIME BOY CHARACTER PROFILE (Hunter Tab)
 */
@Composable
fun CharacterProfileScreen(
    state: VTaperMainState,
    onNavigate: (AppRoute) -> Unit,
) {
    val profile = state.profile ?: UserProfile()
    val nextRank = RpgEngine.nextRankAfter(profile.rank)
    val unlockedCount = profile.unlockedAchievementSet().size

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 106.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("HUNTER PROFILE", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextIvory)
                    Text("Tap your hunter to flex aura", style = MaterialTheme.typography.labelMedium, color = TextSteel)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = rankColor(profile.rank).copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, rankColor(profile.rank))
                ) {
                    Text(
                        "${profile.rank}-RANK",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = rankColor(profile.rank),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            AnimatedHunterCard(
                displayName = profile.displayName,
                rank = profile.rank,
                level = profile.level,
                streakDays = profile.streakDays,
                xp = profile.xp,
                onCardClick = {}
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                HunterLinkTile("XP Hub", "${profile.xp} XP", HunterGold, Modifier.weight(1f)) { onNavigate(AppRoute.XP_DASHBOARD) }
                HunterLinkTile("Level", "Lv. ${profile.level}", EmberOrange, Modifier.weight(1f)) { onNavigate(AppRoute.CHARACTER_LEVEL) }
                HunterLinkTile("Ranks", nextRank?.code ?: "MAX", rankColor(profile.rank), Modifier.weight(1f)) { onNavigate(AppRoute.RANK_PROGRESSION) }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                HunterLinkTile("Missions", "Quests", StatusEmerald, Modifier.weight(1f)) { onNavigate(AppRoute.DAILY_MISSIONS) }
                HunterLinkTile("Badges", "$unlockedCount/${RpgEngine.achievements.size}", HunterGold, Modifier.weight(1f)) { onNavigate(AppRoute.ACHIEVEMENTS) }
                HunterLinkTile("Evolution", "Stage ${RpgEngine.evolutionForRank(profile.rank).stage}/4", StatusCyan, Modifier.weight(1f)) { onNavigate(AppRoute.CHARACTER_EVOLUTION) }
            }
        }

        item {
            ObsidianCard {
                Text("Muscle Training Graph", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory)
                Text("Powered by your completed home workout reps", style = MaterialTheme.typography.labelMedium, color = TextSteel)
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
    }
}

@Composable
private fun HunterLinkTile(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    ObsidianCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        borderColor = accent.copy(alpha = 0.4f),
        onClick = onClick
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = TextSteel)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = accent, maxLines = 1)
    }
}

/**
 * 22. XP DASHBOARD
 */
@Composable
fun XpDashboardScreen(state: VTaperMainState, onBack: () -> Unit) {
    val profile = state.profile ?: UserProfile()
    val (curr, need) = RpgEngine.xpProgressWithinLevel(profile.xp)
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("XP Dashboard", "Verified earning history", onBack) }
        item {
            ObsidianCard(modifier = Modifier.padding(horizontal = 16.dp), borderColor = HunterGold.copy(alpha = 0.6f)) {
                Text("TOTAL EXPERIENCE", fontFamily = ChakraPetchFamily, fontSize = 11.sp, letterSpacing = 1.4.sp, color = HunterGold)
                Text("${profile.xp} XP", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 34.sp, color = TextIvory)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (curr.toFloat() / need.toFloat()).coerceIn(0f, 1f) },
                    color = HunterGold,
                    trackColor = ObsidianBg,
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("$curr / $need XP to Level ${profile.level + 1}", style = MaterialTheme.typography.labelSmall, color = TextSteel)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Recent XP Ledger", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(modifier = Modifier.height(8.dp))
        }
        if (state.xpLedger.isEmpty()) {
            item {
                ObsidianCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("No XP events yet. Complete a workout, log a meal, or drink water to start earning!", color = TextSteel)
                }
            }
        } else {
            items(state.xpLedger) { entry ->
                ObsidianCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), cornerRadius = 14.dp) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.source, style = MaterialTheme.typography.titleMedium, color = TextIvory, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(entry.dateKey, style = MaterialTheme.typography.labelSmall, color = TextDim)
                        }
                        Text("+${entry.amount} XP", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = HunterGold)
                    }
                }
            }
        }
    }
}

/**
 * 23. CHARACTER LEVEL & STAT ALLOCATION
 */
@Composable
fun CharacterLevelScreen(
    state: VTaperMainState,
    onAllocateStat: (String) -> Unit,
    onBack: () -> Unit,
) {
    val profile = state.profile ?: UserProfile()
    val stats = listOf(
        Triple("STR", "Strength", profile.bonusStatStrength + profile.chestScore / 25 + profile.backScore / 25),
        Triple("END", "Endurance", profile.bonusStatEndurance + profile.totalWorkouts * 2),
        Triple("AES", "Aesthetics (V-Taper)", profile.bonusStatAesthetics + profile.shouldersScore / 20 + profile.absScore / 25),
        Triple("DIS", "Discipline", profile.bonusStatDiscipline + profile.streakDays * 3),
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("Character Level", "Allocate earned stat points", onBack) }
        item {
            ObsidianCard(modifier = Modifier.padding(horizontal = 16.dp), borderColor = EmberOrange.copy(alpha = 0.6f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("CURRENT LEVEL", fontFamily = ChakraPetchFamily, fontSize = 11.sp, color = EmberOrange)
                        Text("Lv. ${profile.level}", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp, color = TextIvory)
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = HunterGold.copy(alpha = 0.18f), border = BorderStroke(1.dp, HunterGold)) {
                        Text(
                            "${profile.availableStatPoints} PTS",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = HunterGold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
        items(stats) { (key, label, value) ->
            ObsidianCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(label, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory)
                        Text("Power Rating: $value", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = HunterGold)
                    }
                    IconButton(
                        onClick = { onAllocateStat(key) },
                        enabled = profile.availableStatPoints > 0,
                        modifier = Modifier.clip(CircleShape).background(if (profile.availableStatPoints > 0) EmberOrange else ObsidianElevated)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Upgrade $label", tint = if (profile.availableStatPoints > 0) Color(0xFF1A0A02) else TextDim)
                    }
                }
            }
        }
    }
}

/**
 * 24. RANK PROGRESSION (E -> SS)
 */
@Composable
fun RankProgressionScreen(state: VTaperMainState, onBack: () -> Unit) {
    val profile = state.profile ?: UserProfile()
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("Rank Progression", "Ascend from E to SS Rank", onBack) }
        items(RpgEngine.ranks) { tier ->
            val unlocked = profile.xp >= tier.minXp
            val current = profile.rank == tier.code
            val accent = rankColor(tier.code)
            ObsidianCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                borderColor = when {
                    current -> accent
                    unlocked -> accent.copy(alpha = 0.45f)
                    else -> ObsidianBorder
                }
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (unlocked) accent.copy(alpha = 0.22f) else ObsidianElevated)
                            .border(1.dp, if (unlocked) accent else ObsidianBorder, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tier.code, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = if (unlocked) accent else TextDim)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tier.title, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (unlocked) TextIvory else TextSteel)
                            if (current) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("CURRENT", fontFamily = ChakraPetchFamily, fontSize = 9.sp, color = accent)
                            }
                        }
                        Text(tier.perk, style = MaterialTheme.typography.bodyMedium, color = TextSteel)
                        Text("${tier.minXp} XP • Stage ${tier.evolutionStage}", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = if (unlocked) HunterGold else TextDim)
                    }
                    Icon(
                        if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (unlocked) accent else TextDim
                    )
                }
            }
        }
    }
}

/**
 * 25. DAILY MISSIONS & WEEKLY CHALLENGES
 */
@Composable
fun DailyMissionsScreen(
    state: VTaperMainState,
    progressProvider: (MissionDef) -> Int,
    claimKeyProvider: (MissionDef) -> String,
    onClaim: (MissionDef) -> Unit,
    onBack: () -> Unit,
) {
    val claimed = state.profile?.claimedMissionSet() ?: emptySet()
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("Daily Missions", "Clear quests to earn bonus XP", onBack) }
        items(RpgEngine.missions) { mission ->
            val current = progressProvider(mission).coerceAtMost(mission.targetValue)
            val isClaimed = claimKeyProvider(mission) in claimed
            val ready = current >= mission.targetValue && !isClaimed
            ObsidianCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                borderColor = when {
                    ready -> HunterGold
                    isClaimed -> StatusEmerald.copy(alpha = 0.45f)
                    else -> ObsidianBorder
                }
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (mission.isWeekly) "WEEKLY CHALLENGE" else "DAILY MISSION",
                            fontFamily = ChakraPetchFamily,
                            fontSize = 9.sp,
                            letterSpacing = 1.2.sp,
                            color = if (mission.isWeekly) HunterGold else EmberOrange
                        )
                        Text(mission.title, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory)
                        Text(mission.description, style = MaterialTheme.typography.bodyMedium, color = TextSteel)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("+${mission.xpReward} XP", fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = HunterGold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (current.toFloat() / mission.targetValue.toFloat()).coerceIn(0f, 1f) },
                    color = if (isClaimed) StatusEmerald else EmberOrange,
                    trackColor = ObsidianBg,
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("$current / ${mission.targetValue}", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = TextSteel)
                    Button(
                        onClick = { onClaim(mission) },
                        enabled = ready,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (ready) HunterGold else ObsidianElevated,
                            contentColor = if (ready) Color(0xFF1A1200) else TextDim
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            when {
                                isClaimed -> "CLAIMED"
                                ready -> "CLAIM XP"
                                else -> "IN PROGRESS"
                            },
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * 26. ACHIEVEMENTS GRID (Inspired by Arise achievement screen in Screenshot 1)
 */
@Composable
fun AchievementsScreen(
    state: VTaperMainState,
    onSelectAchievement: (com.example.domain.AchievementDef) -> Unit,
    onBack: () -> Unit,
) {
    val unlocked = state.profile?.unlockedAchievementSet() ?: emptySet()
    val rows = RpgEngine.achievements.chunked(3)
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            SubScreenHeader(
                title = "Achievements",
                subtitle = "Unlocked ${unlocked.size} / ${RpgEngine.achievements.size}",
                onBack = onBack
            )
        }
        items(rows) { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { ach ->
                    val isUnlocked = ach.id in unlocked
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.92f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isUnlocked) HunterGold.copy(alpha = 0.14f) else ObsidianCard)
                            .border(1.dp, if (isUnlocked) HunterGold else ObsidianBorder, RoundedCornerShape(16.dp))
                            .clickable { onSelectAchievement(ach) }
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isUnlocked) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = ach.title, tint = HunterGold, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(ach.title, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextIvory, textAlign = TextAlign.Center, maxLines = 2)
                            } else {
                                Text("?", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = TextDim)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(ach.title, style = MaterialTheme.typography.labelSmall, color = TextDim, textAlign = TextAlign.Center, maxLines = 2)
                            }
                        }
                    }
                }
                repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

/**
 * 27. CHARACTER EVOLUTION TIMELINE
 */
@Composable
fun CharacterEvolutionScreen(state: VTaperMainState, onBack: () -> Unit) {
    val profile = state.profile ?: UserProfile()
    val currentStage = RpgEngine.evolutionForRank(profile.rank).stage
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SubScreenHeader("Character Evolution", "Your anime physique unlocks with Rank", onBack) }
        items(RpgEngine.evolutionStages) { stage ->
            val unlocked = currentStage >= stage.stage || profile.xp >= stage.minXp
            ObsidianCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                borderColor = if (stage.stage == currentStage) HunterGold else if (unlocked) EmberOrange.copy(alpha = 0.5f) else ObsidianBorder
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ObsidianBg)
                            .border(1.dp, if (unlocked) HunterGold else ObsidianBorder, RoundedCornerShape(16.dp))
                    ) {
                        Image(
                            painter = painterResource(id = stage.drawableRes),
                            contentDescription = stage.title,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (!unlocked) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(ObsidianBg.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = TextSteel, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("STAGE ${stage.stage} • ${stage.rankRange}", fontFamily = ChakraPetchFamily, fontSize = 10.sp, letterSpacing = 1.2.sp, color = if (unlocked) HunterGold else TextDim)
                        Text(stage.title, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextIvory)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(stage.physiqueDesc, style = MaterialTheme.typography.bodyMedium, color = TextSteel)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Aura: ${stage.auraLabel} • ${stage.minXp} XP", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = if (unlocked) EmberOrange else TextDim)
                    }
                }
            }
        }
    }
}
