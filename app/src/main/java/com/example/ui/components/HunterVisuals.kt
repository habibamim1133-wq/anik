package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BodyMetric
import com.example.domain.RpgEngine
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.HunterGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextSteel
import com.example.ui.theme.rankColor
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ObsidianCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ObsidianBorder,
    containerColor: Color = ObsidianCard,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier.clip(shape).then(clickMod),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun StatTile(
    label: String,
    value: String,
    unit: String = "",
    icon: ImageVector? = null,
    accent: Color = EmberOrange,
    modifier: Modifier = Modifier,
) {
    ObsidianCard(
        modifier = modifier,
        containerColor = ObsidianCard,
        borderColor = ObsidianBorder,
        cornerRadius = 18.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSteel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent.copy(alpha = 0.85f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextIvory,
                maxLines = 1
            )
            if (unit.isNotBlank()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

/**
 * Arise-style animated anime hunter character card with idle breathing,
 * drifting aura particles, diagonal light shimmer, and tap-to-flex response.
 */
@Composable
fun AnimatedHunterCard(
    displayName: String,
    rank: String,
    level: Int,
    streakDays: Int,
    xp: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onCardClick: () -> Unit = {},
) {
    val accent = rankColor(rank)
    val evo = RpgEngine.evolutionForRank(rank)
    val (currentXp, neededXp) = RpgEngine.xpProgressWithinLevel(xp)
    val xpFraction by animateFloatAsState(
        targetValue = (currentXp.toFloat() / neededXp.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "xpBar"
    )

    var flexBurst by remember { mutableStateOf(false) }
    LaunchedEffect(flexBurst) {
        if (flexBurst) {
            delay(360L)
            flexBurst = false
        }
    }
    val flexScale by animateFloatAsState(
        targetValue = if (flexBurst) 1.045f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "flexScale"
    )

    val infinite = rememberInfiniteTransition(label = "hunterIdle")
    val breath by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.028f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val floatY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    val particlePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particles"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        ObsidianSurface,
                        ObsidianCard,
                        Color(0xFF0E1118)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(
                        accent.copy(alpha = glowPulse),
                        EmberOrange.copy(alpha = 0.45f),
                        HunterGold.copy(alpha = glowPulse * 0.85f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                flexBurst = true
                onCardClick()
            }
            .padding(14.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Left vertical label inspired by Arise card
                Text(
                    text = "HUNTER ▸▸",
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    color = TextSteel.copy(alpha = 0.8f),
                    maxLines = 1,
                    modifier = Modifier
                        .graphicsLayer { rotationZ = -90f }
                        .width(86.dp),
                    textAlign = TextAlign.Center
                )

                // Framed character viewport with live Canvas aura
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(if (compact) 0.86f else 0.78f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(ObsidianBg)
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                ) {
                    Image(
                        painter = painterResource(id = evo.drawableRes),
                        contentDescription = "$displayName Stage ${evo.stage} anime hunter portrait",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = flexScale * (1f + (breath - 1f) * 0.35f)
                                scaleY = flexScale * breath
                                translationY = floatY
                            }
                    )

                    // Subtle vignette + rising ember/gold aura particles
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    ObsidianBg.copy(alpha = 0.72f)
                                )
                            )
                        )
                        val count = 14
                        for (i in 0 until count) {
                            val seedX = ((i * 73 + 19) % 100) / 100f
                            val speed = 0.6f + (i % 4) * 0.25f
                            val progress = (particlePhase * speed + i * 0.17f) % 1f
                            val y = size.height * (1f - progress)
                            val x = size.width * seedX + sin(progress * 6.28f + i).toFloat() * 10f
                            val alpha = sin(progress * PI).toFloat() * (if (flexBurst) 0.9f else 0.55f)
                            val radius = (2.5f + (i % 3) * 1.6f) * (if (flexBurst) 1.35f else 1f)
                            drawCircle(
                                color = (if (i % 2 == 0) accent else HunterGold).copy(alpha = alpha),
                                radius = radius,
                                center = Offset(x, y)
                            )
                        }
                        // Diagonal energy sheen sweep
                        val sheenX = size.width * (particlePhase * 2.2f - 0.6f)
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(Color.Transparent, accent.copy(alpha = 0.22f), Color.Transparent),
                                start = Offset(sheenX - 60f, 0f),
                                end = Offset(sheenX + 60f, size.height)
                            ),
                            start = Offset(sheenX, 0f),
                            end = Offset(sheenX - 110f, size.height),
                            strokeWidth = 36f
                        )
                    }

                    // Stage & Name overlay footer inside frame
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = evo.title.uppercase(),
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            color = accent
                        )
                        Text(
                            text = displayName,
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right vertical label inspired by Arise card
                Text(
                    text = "V-TAPER ▸▸",
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    color = accent.copy(alpha = 0.88f),
                    maxLines = 1,
                    modifier = Modifier
                        .graphicsLayer { rotationZ = 90f }
                        .width(86.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // RANK / LEVEL / STREAK trio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HunterMiniBox(label = "RANK", value = rank, accent = accent, modifier = Modifier.weight(1f))
                HunterMiniBox(label = "LEVEL", value = "$level", accent = HunterGold, modifier = Modifier.weight(1f))
                HunterMiniBox(label = "STREAK", value = "${streakDays}d", accent = EmberOrange, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Animated XP Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "XP",
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = HunterGold
                )
                Text(
                    text = "$currentXp / $neededXp (${(xpFraction * 100).toInt()}%)",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = TextSteel
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(ObsidianBg)
                    .border(0.5.dp, ObsidianBorder, CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(xpFraction)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(EmberOrange, HunterGold))
                        )
                )
            }
        }
    }
}

@Composable
private fun HunterMiniBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianBg.copy(alpha = 0.85f))
            .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = ChakraPetchFamily,
            fontSize = 9.sp,
            letterSpacing = 1.2.sp,
            color = TextDim
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = accent
        )
    }
}

/**
 * Hexagonal Muscle Training Radar Graph inspired by reference screenshot 3.
 */
@Composable
fun MuscleRadarGraph(
    chest: Int,
    shoulders: Int,
    back: Int,
    arms: Int,
    abs: Int,
    legs: Int,
    modifier: Modifier = Modifier,
) {
    val labels = listOf("Chest", "Arms", "Back", "Legs", "Abs", "Shoulders")
    val values = listOf(chest, arms, back, legs, abs, shoulders)
    val maxVal = (values.maxOrNull() ?: 0).coerceAtLeast(100).toFloat()

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(210.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension * 0.42f

                // Concentric hex webs
                listOf(0.25f, 0.5f, 0.75f, 1f).forEach { ring ->
                    val path = Path()
                    for (i in 0 until 6) {
                        val angle = (-PI / 2.0 + i * PI / 3.0)
                        val pt = Offset(
                            center.x + (cos(angle) * radius * ring).toFloat(),
                            center.y + (sin(angle) * radius * ring).toFloat()
                        )
                        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    path.close()
                    drawPath(
                        path = path,
                        color = ObsidianBorder.copy(alpha = if (ring == 1f) 0.9f else 0.45f),
                        style = Stroke(width = if (ring == 1f) 2f else 1f)
                    )
                }

                // Spokes
                for (i in 0 until 6) {
                    val angle = (-PI / 2.0 + i * PI / 3.0)
                    val end = Offset(
                        center.x + (cos(angle) * radius).toFloat(),
                        center.y + (sin(angle) * radius).toFloat()
                    )
                    drawLine(ObsidianBorder.copy(alpha = 0.5f), center, end, strokeWidth = 1f)
                }

                // Data Polygon
                val poly = Path()
                val pts = mutableListOf<Offset>()
                for (i in 0 until 6) {
                    val ratio = ((values[i].toFloat() / maxVal).coerceIn(0.12f, 1f))
                    val angle = (-PI / 2.0 + i * PI / 3.0)
                    val pt = Offset(
                        center.x + (cos(angle) * radius * ratio).toFloat(),
                        center.y + (sin(angle) * radius * ratio).toFloat()
                    )
                    pts.add(pt)
                    if (i == 0) poly.moveTo(pt.x, pt.y) else poly.lineTo(pt.x, pt.y)
                }
                poly.close()
                drawPath(
                    path = poly,
                    brush = Brush.radialGradient(
                        listOf(HunterGold.copy(alpha = 0.58f), EmberOrange.copy(alpha = 0.25f)),
                        center = center,
                        radius = radius
                    )
                )
                drawPath(
                    path = poly,
                    color = HunterGold,
                    style = Stroke(width = 3f)
                )
                pts.forEach { pt ->
                    drawCircle(color = HunterGold, radius = 5f, center = pt)
                    drawCircle(color = TextIvory, radius = 2.2f, center = pt)
                }
            }

            // Perimeter labels positioned cleanly
            labels.forEachIndexed { idx, lbl ->
                val angle = -PI / 2.0 + idx * PI / 3.0
                val xOff = (cos(angle) * 112.0).toFloat().dp
                val yOff = (sin(angle) * 102.0).toFloat().dp
                Column(
                    modifier = Modifier.graphicsLayer {
                        translationX = xOff.toPx()
                        translationY = yOff.toPx()
                    },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = lbl,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextIvory
                    )
                    Text(
                        text = "${values[idx]}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = HunterGold
                    )
                }
            }
        }
    }
}

/**
 * Calorie & Macro Donut Ring inspired by reference screenshot 2.
 */
@Composable
fun CalorieDonutRing(
    eaten: Int,
    burned: Int,
    target: Int,
    carbsG: Int,
    carbsTarget: Int,
    proteinG: Int,
    proteinTarget: Int,
    fatG: Int,
    fatTarget: Int,
    modifier: Modifier = Modifier,
) {
    val left = (target - eaten + burned).coerceAtLeast(0)
    val sweepRatio by animateFloatAsState(
        targetValue = (eaten.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "calRing"
    )
    ObsidianCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Eaten", style = MaterialTheme.typography.labelMedium, color = TextSteel)
                Text(
                    "$eaten kcal",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextIvory
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Burned", style = MaterialTheme.typography.labelMedium, color = TextSteel)
                Text(
                    "$burned kcal",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = EmberOrange
                )
            }

            Box(modifier = Modifier.size(118.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 12.dp.toPx()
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
                        sweepAngle = 360f * sweepRatio,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                        topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(size.width - stroke, size.height - stroke)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$left",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TextIvory
                    )
                    Text(
                        text = "kcal left",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSteel
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MacroBar("Carbs", carbsG, carbsTarget, HunterGold, Modifier.weight(1f))
            MacroBar("Protein", proteinG, proteinTarget, EmberOrange, Modifier.weight(1f))
            MacroBar("Fats", fatG, fatTarget, StatusCyan, Modifier.weight(1f))
        }
    }
}

@Composable
fun MacroBar(
    label: String,
    current: Int,
    target: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val pct by animateFloatAsState(
        targetValue = (current.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "macro_$label"
    )
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextIvory)
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(ObsidianElevated)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(pct)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "${current}/${target}g",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 10.sp,
            color = TextSteel
        )
    }
}

@Composable
fun WaterWaveRing(
    currentMl: Int,
    targetMl: Int,
    modifier: Modifier = Modifier,
) {
    val ratio by animateFloatAsState(
        targetValue = (currentMl.toFloat() / targetMl.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "waterRing"
    )
    Box(modifier = modifier.size(180.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 14.dp.toPx()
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
                brush = Brush.sweepGradient(listOf(StatusCyan, StatusEmerald, StatusCyan)),
                startAngle = -90f,
                sweepAngle = 360f * ratio,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${currentMl}",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = StatusCyan
            )
            Text(
                text = "of $targetMl ml",
                style = MaterialTheme.typography.labelMedium,
                color = TextSteel
            )
            Text(
                text = "${(ratio * 100).toInt()}%",
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = StatusEmerald
            )
        }
    }
}

@Composable
fun WeightLineChart(
    metrics: List<BodyMetric>,
    modifier: Modifier = Modifier,
) {
    val ordered = remember(metrics) { metrics.sortedBy { it.dateKey }.takeLast(10) }
    if (ordered.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianElevated.copy(alpha = 0.45f)),
            contentAlignment = Alignment.Center
        ) {
            Text("Log your first weight to plot progress", color = TextSteel, style = MaterialTheme.typography.bodyMedium)
        }
        return
    }
    val minW = (ordered.minOf { it.weightKg } - 1.5).coerceAtLeast(20.0)
    val maxW = (ordered.maxOf { it.weightKg } + 1.5).coerceAtLeast(minW + 2.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            val stepX = if (ordered.size == 1) 0f else size.width / (ordered.size - 1)
            val points = ordered.mapIndexed { idx, m ->
                val x = if (ordered.size == 1) size.width / 2f else idx * stepX
                val yNorm = ((m.weightKg - minW) / (maxW - minW)).toFloat().coerceIn(0f, 1f)
                Offset(x, size.height * (1f - yNorm))
            }
            if (points.size > 1) {
                val fillPath = Path().apply {
                    moveTo(points.first().x, size.height)
                    points.forEach { lineTo(it.x, it.y) }
                    lineTo(points.last().x, size.height)
                    close()
                }
                drawPath(
                    fillPath,
                    brush = Brush.verticalGradient(listOf(HunterGold.copy(alpha = 0.3f), Color.Transparent))
                )
                for (i in 0 until points.lastIndex) {
                    drawLine(HunterGold, points[i], points[i + 1], strokeWidth = 4f, cap = StrokeCap.Round)
                }
            }
            points.forEach { pt ->
                drawCircle(EmberOrange, radius = 7f, center = pt)
                drawCircle(TextIvory, radius = 3f, center = pt)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(ordered.first().dateKey, style = MaterialTheme.typography.labelSmall, color = TextDim)
            Text(ordered.last().dateKey, style = MaterialTheme.typography.labelSmall, color = HunterGold)
        }
    }
}
