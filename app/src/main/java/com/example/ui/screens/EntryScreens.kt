package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.onGoogleSignInClicked
import com.example.domain.BudgetTier
import com.example.domain.DietPreference
import com.example.ui.components.ObsidianCard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.HunterGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextSteel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val inf = rememberInfiniteTransition(label = "splash")
    val pulse by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    LaunchedEffect(Unit) {
        delay(1300L)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(ObsidianBg, Color(0xFF131621), ObsidianBg))
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_art),
                contentDescription = "V-Taper emblem",
                modifier = Modifier
                    .size(116.dp)
                    .graphicsLayer { scaleX = pulse; scaleY = pulse }
                    .clip(RoundedCornerShape(28.dp))
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "V-TAPER",
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                letterSpacing = 4.sp,
                color = TextIvory
            )
            Text(
                text = "PROJECT • ARISE AT HOME",
                fontFamily = ChakraPetchFamily,
                fontSize = 12.sp,
                letterSpacing = 2.5.sp,
                color = EmberOrange
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onSignInClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Layered fan of hunter evolution art inspired by Arise welcome screen
        Image(
            painter = painterResource(id = R.drawable.img_hunter_rank_ss),
            contentDescription = "V-Taper Monarch hero artwork",
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBg.copy(alpha = 0.25f),
                            ObsidianBg.copy(alpha = 0.65f),
                            ObsidianBg.copy(alpha = 0.96f),
                            ObsidianBg
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EmberOrange.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "ZERO GYM REQUIRED",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp,
                        color = EmberOrange,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = HunterGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, HunterGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "E → SS RANK",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp,
                        color = HunterGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "V-TAPER PROJECT",
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = TextIvory,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Build broad shoulders, wide lats, and visible abs at home—and evolve your anime hunter from E-Rank to Shadow Monarch.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSteel,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(26.dp))
            Button(
                onClick = onGetStarted,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmberOrange,
                    contentColor = Color(0xFF1A0A02)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("welcome_start_button")
            ) {
                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "BEGIN AWAKENING",
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onSignInClick,
                border = BorderStroke(1.dp, ObsidianBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(
                    "Already a Hunter? Sign In",
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = TextIvory
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(ObsidianBg, ObsidianSurface, ObsidianBg))
            )
            .systemBarsPadding()
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextIvory)
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 440.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hunter_rank_a),
                contentDescription = "Hunter Sign In visual",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier
                    .size(156.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.5.dp, EmberOrange.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
            )
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "HUNTER ACCESS",
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = TextIvory
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Sign in with Google to sync your workouts, Bangladesh meal plans, body metrics, XP, and Rank securely to the cloud.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSteel,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    errorMsg = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMsg = msg
                        },
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmberOrange,
                    contentColor = Color(0xFF1A0A02)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color(0xFF1A0A02),
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        "SIGN IN WITH GOOGLE",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusCrimson.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StatusCrimson,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                MiniTrustBadge(Icons.Filled.Shield, "Cloud Sync")
                MiniTrustBadge(Icons.Filled.FitnessCenter, "No Gym")
                MiniTrustBadge(Icons.Filled.Restaurant, "BD Budget")
            }
        }
    }
}

@Composable
private fun MiniTrustBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = HunterGold, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSteel)
    }
}

data class OnboardingDraft(
    val displayName: String = "Arise",
    val age: String = "21",
    val heightCm: String = "175",
    val weightKg: String = "68",
    val targetWeightKg: String = "72",
    val experienceLevel: String = "BEGINNER",
    val dietPreference: String = DietPreference.STANDARD.id,
    val budgetTier: String = BudgetTier.ULTRA_BUDGET.id,
)

@Composable
fun OnboardingOverviewScreen(
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "STEP 1 OF 3",
            fontFamily = ChakraPetchFamily,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            color = HunterGold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Your V-Taper Protocol",
            fontFamily = ChakraPetchFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = TextIvory,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        listOf(
            Triple(Icons.Filled.FitnessCenter, "Equipment-Free Home Splits", "7-day V-Taper program targeting broad delts, wide lats, chest, arms, abs & balanced legs."),
            Triple(Icons.Filled.LocalFireDepartment, "Anime RPG Awakening", "Earn XP from real workouts, climb E → SS Rank, unlock achievements & evolve your hunter."),
            Triple(Icons.Filled.Restaurant, "Bangladesh-Friendly Fuel", "Track affordable local staples like eggs, dal, rice, chicken, fish, banana, oats & peanuts."),
        ).forEach { (icon, title, desc) ->
            ObsidianCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmberOrange.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = EmberOrange, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(title, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextIvory)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(desc, style = MaterialTheme.typography.bodyMedium, color = TextSteel)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange, contentColor = Color(0xFF1A0A02)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_next_btn")
        ) {
            Text("SET UP BODY PROFILE", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BodyProfileSetupScreen(
    draft: OnboardingDraft,
    onDraftChange: (OnboardingDraft) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextIvory)
        }
        Text("STEP 2 OF 3", fontFamily = ChakraPetchFamily, fontSize = 11.sp, letterSpacing = 2.sp, color = HunterGold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Personal Body Profile", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = TextIvory)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Used to personalize your home workout targets, daily calories, protein, and hydration.", style = MaterialTheme.typography.bodyMedium, color = TextSteel)
        Spacer(modifier = Modifier.height(18.dp))

        ObsidianTextField("Hunter Name", draft.displayName, { onDraftChange(draft.copy(displayName = it)) })
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ObsidianTextField("Age", draft.age, { onDraftChange(draft.copy(age = it.filter(Char::isDigit))) }, KeyboardType.Number, Modifier.weight(1f))
            ObsidianTextField("Height (cm)", draft.heightCm, { onDraftChange(draft.copy(heightCm = it)) }, KeyboardType.Decimal, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ObsidianTextField("Current kg", draft.weightKg, { onDraftChange(draft.copy(weightKg = it)) }, KeyboardType.Decimal, Modifier.weight(1f))
            ObsidianTextField("Target kg", draft.targetWeightKg, { onDraftChange(draft.copy(targetWeightKg = it)) }, KeyboardType.Decimal, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(26.dp))
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange, contentColor = Color(0xFF1A0A02)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("body_profile_next_btn")
        ) {
            Text("CONFIGURE GOALS & BUDGET", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun GoalSetupScreen(
    draft: OnboardingDraft,
    onDraftChange: (OnboardingDraft) -> Unit,
    onBack: () -> Unit,
    onComplete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextIvory)
        }
        Text("STEP 3 OF 3", fontFamily = ChakraPetchFamily, fontSize = 11.sp, letterSpacing = 2.sp, color = HunterGold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Fitness & Budget Setup", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = TextIvory)
        Spacer(modifier = Modifier.height(18.dp))

        Text("Training Experience", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextIvory)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("BEGINNER" to "Beginner", "INTERMEDIATE" to "Inter.", "ADVANCED" to "Advanced").forEach { (id, label) ->
                SelectablePill(label, draft.experienceLevel == id, { onDraftChange(draft.copy(experienceLevel = id)) }, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text("Bangladesh Nutrition Budget", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextIvory)
        Spacer(modifier = Modifier.height(8.dp))
        BudgetTier.entries.forEach { tier ->
            val active = draft.budgetTier == tier.id
            ObsidianCard(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                borderColor = if (active) EmberOrange else ObsidianBorder,
                containerColor = if (active) EmberOrange.copy(alpha = 0.12f) else ObsidianCard,
                onClick = { onDraftChange(draft.copy(budgetTier = tier.id)) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tier.label, fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = TextIvory)
                        Text(tier.subtitle, style = MaterialTheme.typography.labelMedium, color = TextSteel)
                    }
                    if (active) Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmberOrange)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text("Dietary Preference", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextIvory)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            DietPreference.entries.forEach { pref ->
                SelectablePill(pref.label, draft.dietPreference == pref.id, { onDraftChange(draft.copy(dietPreference = pref.id)) }, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(26.dp))
        Button(
            onClick = onComplete,
            colors = ButtonDefaults.buttonColors(containerColor = HunterGold, contentColor = Color(0xFF1A1200)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("complete_onboarding_btn")
        ) {
            Text("AWAKEN MY HUNTER", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
fun ObsidianTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextSteel) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = EmberOrange,
            unfocusedBorderColor = ObsidianBorder,
            focusedContainerColor = ObsidianCard,
            unfocusedContainerColor = ObsidianCard,
            focusedTextColor = TextIvory,
            unfocusedTextColor = TextIvory,
            cursorColor = EmberOrange,
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) EmberOrange else ObsidianCard)
            .border(1.dp, if (selected) EmberOrange else ObsidianBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = ChakraPetchFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (selected) Color(0xFF1A0A02) else TextSteel,
            maxLines = 1
        )
    }
}
