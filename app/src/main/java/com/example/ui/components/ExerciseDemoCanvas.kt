package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.AppRoute
import com.example.domain.AchievementDef
import com.example.domain.DemoPose
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.HunterGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextSteel
import com.example.ui.theme.rankColor
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated procedural vector-figure workout demonstration tailored to each home exercise.
 */
@Composable
fun ExerciseDemoCanvas(
    pose: DemoPose,
    modifier: Modifier = Modifier,
    accent: Color = EmberOrange,
) {
    val infinite = rememberInfiniteTransition(label = "exerciseDemo")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "demoPhase"
    )
    val glow by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "demoGlow"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(175.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.16f * glow), ObsidianBg)
                )
            )
            .border(1.dp, ObsidianBorder, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(18.dp)) {
            val w = size.width
            val h = size.height
            val floorY = h * 0.85f
            val limbColor = TextIvory
            val strokeW = 10f

            // Floor line
            drawLine(
                color = ObsidianBorder,
                start = Offset(w * 0.08f, floorY),
                end = Offset(w * 0.92f, floorY),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )

            when (pose) {
                DemoPose.PUSH_UP, DemoPose.SHOULDER_TAP -> {
                    val drop = phase * h * 0.22f
                    val shoulder = Offset(w * 0.62f, h * 0.48f + drop)
                    val hip = Offset(w * 0.36f, h * 0.56f + drop * 0.65f)
                    val foot = Offset(w * 0.16f, floorY - 4f)
                    val hand = Offset(w * 0.66f, floorY - 4f)
                    val head = Offset(w * 0.72f, shoulder.y - h * 0.09f)
                    drawLine(accent, hip, shoulder, strokeW + 2f, StrokeCap.Round)
                    drawLine(limbColor, foot, hip, strokeW, StrokeCap.Round)
                    drawLine(limbColor, shoulder, hand, strokeW - 1f, StrokeCap.Round)
                    drawCircle(accent, radius = 15f, center = head)
                    if (pose == DemoPose.SHOULDER_TAP) {
                        val tapEnd = Offset(shoulder.x - 10f, shoulder.y - 6f * phase)
                        drawLine(HunterGold, shoulder, tapEnd, strokeW - 2f, StrokeCap.Round)
                    }
                }
                DemoPose.PIKE_PUSH_UP -> {
                    val drop = phase * h * 0.2f
                    val hip = Offset(w * 0.45f, h * 0.22f + drop * 0.2f)
                    val shoulder = Offset(w * 0.64f, h * 0.52f + drop)
                    val hand = Offset(w * 0.72f, floorY - 4f)
                    val foot = Offset(w * 0.24f, floorY - 4f)
                    val head = Offset(w * 0.69f, shoulder.y + 18f)
                    drawLine(accent, hip, shoulder, strokeW + 2f, StrokeCap.Round)
                    drawLine(limbColor, foot, hip, strokeW, StrokeCap.Round)
                    drawLine(limbColor, shoulder, hand, strokeW - 1f, StrokeCap.Round)
                    drawCircle(HunterGold, radius = 14f, center = head)
                }
                DemoPose.ROW, DemoPose.PULL_UP_ALT -> {
                    val pull = phase * h * 0.18f
                    val hip = Offset(w * 0.36f, h * 0.58f)
                    val shoulder = Offset(w * 0.58f, h * 0.38f)
                    val head = Offset(w * 0.67f, h * 0.28f)
                    val knee = Offset(w * 0.34f, floorY - 4f)
                    val hand = Offset(w * 0.58f - pull * 0.3f, h * 0.72f - pull)
                    val elbow = Offset(shoulder.x - pull * 0.65f, shoulder.y + 16f - pull * 0.5f)
                    drawLine(limbColor, knee, hip, strokeW, StrokeCap.Round)
                    drawLine(accent, hip, shoulder, strokeW + 2f, StrokeCap.Round)
                    drawLine(limbColor, shoulder, elbow, strokeW - 1f, StrokeCap.Round)
                    drawLine(HunterGold, elbow, hand, strokeW - 1f, StrokeCap.Round)
                    drawCircle(accent, radius = 14f, center = head)
                    // Backpack block
                    drawCircle(HunterGold.copy(alpha = 0.85f), radius = 13f, center = Offset(hand.x, hand.y + 12f))
                }
                DemoPose.CURL, DemoPose.TRICEPS -> {
                    val cx = w * 0.5f
                    val shoulder = Offset(cx, h * 0.34f)
                    val hip = Offset(cx, h * 0.58f)
                    val foot = Offset(cx, floorY - 4f)
                    val head = Offset(cx, h * 0.20f)
                    val angle = -0.25 + phase * 1.65
                    val elbow = Offset(cx + 12f, h * 0.49f)
                    val hand = Offset(
                        elbow.x + (cos(angle) * 34f).toFloat(),
                        elbow.y - (sin(angle) * 34f).toFloat()
                    )
                    drawLine(limbColor, foot, hip, strokeW, StrokeCap.Round)
                    drawLine(accent, hip, shoulder, strokeW + 2f, StrokeCap.Round)
                    drawLine(limbColor, shoulder, elbow, strokeW - 1f, StrokeCap.Round)
                    drawLine(HunterGold, elbow, hand, strokeW - 1f, StrokeCap.Round)
                    drawCircle(HunterGold, radius = 10f, center = hand)
                    drawCircle(accent, radius = 14f, center = head)
                }
                DemoPose.PLANK, DemoPose.SUPERMAN -> {
                    val lift = if (pose == DemoPose.SUPERMAN) phase * 18f else 0f
                    val foot = Offset(w * 0.18f, floorY - 12f - lift)
                    val hip = Offset(w * 0.44f, h * 0.62f)
                    val shoulder = Offset(w * 0.68f, h * 0.60f - lift)
                    val head = Offset(w * 0.78f, shoulder.y - 10f)
                    drawLine(limbColor, foot, hip, strokeW, StrokeCap.Round)
                    drawLine(accent, hip, shoulder, strokeW + 2f, StrokeCap.Round)
                    if (pose == DemoPose.PLANK) {
                        drawLine(HunterGold, shoulder, Offset(w * 0.68f, floorY - 4f), strokeW - 1f, StrokeCap.Round)
                    } else {
                        drawLine(HunterGold, shoulder, Offset(w * 0.86f, h * 0.46f - lift), strokeW - 2f, StrokeCap.Round)
                    }
                    drawCircle(accent, radius = 14f, center = head)
                }
                DemoPose.CRUNCH, DemoPose.LEG_RAISE, DemoPose.GLUTE_BRIDGE -> {
                    val lift = phase * h * 0.25f
                    val hip = Offset(w * 0.46f, floorY - 12f - if (pose == DemoPose.GLUTE_BRIDGE) lift * 0.7f else 0f)
                    val shoulder = Offset(w * 0.28f, floorY - 14f - if (pose == DemoPose.CRUNCH) lift * 0.6f else 0f)
                    val knee = if (pose == DemoPose.LEG_RAISE) {
                        Offset(w * 0.65f, floorY - 12f - lift)
                    } else {
                        Offset(w * 0.62f, h * 0.56f)
                    }
                    val foot = if (pose == DemoPose.LEG_RAISE) {
                        Offset(w * 0.78f, floorY - 12f - lift * 1.35f)
                    } else {
                        Offset(w * 0.72f, floorY - 4f)
                    }
                    drawLine(accent, shoulder, hip, strokeW + 2f, StrokeCap.Round)
                    drawLine(limbColor, hip, knee, strokeW, StrokeCap.Round)
                    drawLine(HunterGold, knee, foot, strokeW, StrokeCap.Round)
                    drawCircle(accent, radius = 14f, center = Offset(shoulder.x - 14f, shoulder.y - 8f))
                }
                DemoPose.SQUAT, DemoPose.LUNGE, DemoPose.CALF_RAISE -> {
                    val cx = w * 0.5f
                    val squatDrop = when (pose) {
                        DemoPose.CALF_RAISE -> -phase * 14f
                        else -> phase * h * 0.22f
                    }
                    val hip = Offset(cx - if (pose == DemoPose.SQUAT) phase * 18f else 0f, h * 0.52f + squatDrop)
                    val shoulder = Offset(cx + if (pose == DemoPose.SQUAT) phase * 10f else 0f, h * 0.29f + squatDrop)
                    val head = Offset(shoulder.x, shoulder.y - 20f)
                    val kneeL = Offset(cx + 18f, h * 0.68f + squatDrop * 0.4f)
                    val footL = Offset(cx + if (pose == DemoPose.LUNGE) 28f else 4f, floorY - 4f - if (pose == DemoPose.CALF_RAISE) phase * 12f else 0f)
                    drawLine(accent, hip, shoulder, strokeW + 2f, StrokeCap.Round)
                    drawLine(limbColor, hip, kneeL, strokeW, StrokeCap.Round)
                    drawLine(HunterGold, kneeL, footL, strokeW, StrokeCap.Round)
                    if (pose == DemoPose.LUNGE) {
                        val backKnee = Offset(cx - 20f, h * 0.72f + squatDrop * 0.5f)
                        val backFoot = Offset(cx - 34f, floorY - 4f)
                        drawLine(limbColor.copy(alpha = 0.75f), hip, backKnee, strokeW - 1f, StrokeCap.Round)
                        drawLine(limbColor.copy(alpha = 0.75f), backKnee, backFoot, strokeW - 1f, StrokeCap.Round)
                    }
                    drawCircle(accent, radius = 14f, center = head)
                }
            }
        }
        Text(
            text = "LIVE FORM DEMO",
            fontFamily = ChakraPetchFamily,
            fontSize = 9.sp,
            letterSpacing = 1.4.sp,
            color = accent.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        )
    }
}

data class NavTab(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

val mainNavTabs = listOf(
    NavTab(AppRoute.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavTab(AppRoute.TRAIN, "Train", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_train"),
    NavTab(AppRoute.DIARY, "Diary", Icons.Filled.Restaurant, Icons.Outlined.Restaurant, "nav_diary"),
    NavTab(AppRoute.STATS, "Stats", Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_stats"),
    NavTab(AppRoute.HUNTER, "Hunter", Icons.Filled.Shield, Icons.Outlined.Shield, "nav_hunter"),
)

/**
 * Floating Obsidian Bottom Pill Navigation Bar inspired by reference screenshot 2.
 */
@Composable
fun FloatingPillBottomNav(
    currentRoute: AppRoute,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = ObsidianSurface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, ObsidianBorder),
            tonalElevation = 8.dp,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                mainNavTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    val pillColor = if (selected) EmberOrange else Color.Transparent
                    val contentColor = if (selected) Color(0xFF1A0A02) else TextSteel
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(pillColor)
                            .clickable { onNavigate(tab.route) }
                            .testTag(tab.testTag)
                            .height(48.dp)
                            .padding(horizontal = if (selected) 14.dp else 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(21.dp)
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.label,
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = contentColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdaptiveNavRail(
    currentRoute: AppRoute,
    onNavigate: (AppRoute) -> Unit,
) {
    NavigationRail(
        containerColor = ObsidianSurface,
        contentColor = TextIvory,
        header = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                contentDescription = "V-Taper",
                tint = EmberOrange,
                modifier = Modifier.padding(vertical = 12.dp).size(28.dp)
            )
        }
    ) {
        mainNavTabs.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(tab.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label, fontFamily = ChakraPetchFamily, fontSize = 11.sp) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = Color(0xFF1A0A02),
                    selectedTextColor = EmberOrange,
                    indicatorColor = EmberOrange,
                    unselectedIconColor = TextSteel,
                    unselectedTextColor = TextSteel
                ),
                modifier = Modifier.testTag(tab.testTag)
            )
        }
    }
}

/**
 * Arise-style Achievement Unlock Modal inspired by reference screenshot 1.
 */
@Composable
fun AchievementUnlockDialog(
    achievement: AchievementDef,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(ObsidianCard)
                .border(1.5.dp, HunterGold.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ACHIEVEMENT UNLOCKED",
                fontFamily = ChakraPetchFamily,
                fontSize = 11.sp,
                letterSpacing = 1.8.sp,
                color = HunterGold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.radialGradient(listOf(EmberOrange.copy(alpha = 0.45f), ObsidianBg))
                    )
                    .border(1.dp, HunterGold, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = achievement.title,
                    tint = HunterGold,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = achievement.title,
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = TextIvory,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = achievement.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSteel,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "+${achievement.xpBonus} XP",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = EmberOrange
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TextIvory,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Close", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Full-screen cinematic Level-Up / Rank-Up shockwave overlay.
 */
@Composable
fun LevelUpCelebrationOverlay(
    newLevel: Int,
    newRank: String,
    onDismiss: () -> Unit,
) {
    val accent = rankColor(newRank)
    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + scaleIn(initialScale = 0.85f),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg.copy(alpha = 0.90f))
                .clickable(onClick = onDismiss)
                .padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(listOf(accent.copy(alpha = 0.22f), ObsidianCard))
                    )
                    .border(2.dp, accent, RoundedCornerShape(28.dp))
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SYSTEM NOTIFICATION",
                    fontFamily = ChakraPetchFamily,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    color = accent
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "LEVEL UP!",
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = HunterGold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f))
                        .border(2.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$newLevel",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = TextIvory
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "CURRENT RANK: $newRank",
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = accent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "+2 Attribute Stat Points awarded",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSteel
                )
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmberOrange,
                        contentColor = Color(0xFF1A0A02)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("CONTINUE ASCENSION", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
