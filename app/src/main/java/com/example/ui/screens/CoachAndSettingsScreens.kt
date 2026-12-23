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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CoachUiState
import com.example.data.UserProfile
import com.example.domain.BudgetTier
import com.example.domain.DietPreference
import com.example.ui.components.ObsidianCard
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.HunterGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusCyan
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextIvory
import com.example.ui.theme.TextSteel
import com.example.viewmodel.VTaperMainState

/**
 * 28. AI FITNESS COACH (Live Streaming Gemini Coach via Firebase AI Logic)
 */
@Composable
fun AiCoachScreen(
    state: VTaperMainState,
    onSendMessage: (String) -> Unit,
    onClearError: () -> Unit,
    onBack: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    val quickPrompts = listOf(
        "Build me a 150 BDT high-protein day",
        "Best home move for wider shoulders?",
        "How do I make my waist look narrower?",
        "Modify Day 1 for a beginner"
    )
    val isBusy = state.coachUiState is CoachUiState.Thinking || state.coachUiState is CoachUiState.Streaming

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .imePadding()
    ) {
        SubScreenHeader("AI Fitness Coach", "Coach Vanguard • Live V-Taper Mentor", onBack)

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.coachMessages.isEmpty() && state.coachUiState is CoachUiState.Idle) {
                item {
                    ObsidianCard(borderColor = HunterGold.copy(alpha = 0.55f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = HunterGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Coach Vanguard Ready", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = HunterGold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Ask anything about zero-equipment V-Taper form, home progressions, recovery, or affordable Bangladesh protein meal combos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSteel
                        )
                    }
                }
            }

            items(state.coachMessages, key = { it.id.ifBlank { "${it.role}_${it.text.hashCode()}" } }) { msg ->
                val isUser = msg.role == "user"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUser) EmberOrange else ObsidianCard,
                        border = BorderStroke(1.dp, if (isUser) EmberOrange else ObsidianBorder),
                        modifier = Modifier.fillMaxWidth(0.86f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isUser) "YOU" else "COACH VANGUARD",
                                fontFamily = ChakraPetchFamily,
                                fontSize = 9.sp,
                                letterSpacing = 1.2.sp,
                                color = if (isUser) Color(0xFF1A0A02).copy(alpha = 0.7f) else HunterGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUser) Color(0xFF1A0A02) else TextIvory
                            )
                        }
                    }
                }
            }

            when (val cs = state.coachUiState) {
                is CoachUiState.Thinking -> item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = HunterGold, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Coach Vanguard is analyzing your V-Taper plan...", style = MaterialTheme.typography.labelMedium, color = HunterGold)
                    }
                }
                is CoachUiState.Streaming -> item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, HunterGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(0.88f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("COACH VANGUARD • STREAMING", fontFamily = ChakraPetchFamily, fontSize = 9.sp, color = StatusCyan)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(cs.partialText, style = MaterialTheme.typography.bodyMedium, color = TextIvory)
                        }
                    }
                }
                is CoachUiState.Error -> item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StatusCrimson.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(cs.message, style = MaterialTheme.typography.bodyMedium, color = StatusCrimson, modifier = Modifier.weight(1f))
                            Text("DISMISS", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = TextIvory, modifier = Modifier.clickable { onClearError() }.padding(8.dp))
                        }
                    }
                }
                CoachUiState.Idle -> {}
            }
        }

        // Quick prompt pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, ObsidianBorder),
                    modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable(enabled = !isBusy) { onSendMessage(prompt) }
                ) {
                    Text(prompt, style = MaterialTheme.typography.labelMedium, color = TextSteel, modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
                }
            }
        }

        // Message composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask Coach Vanguard...", color = TextDim) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmberOrange,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedContainerColor = ObsidianCard,
                    unfocusedContainerColor = ObsidianCard,
                    focusedTextColor = TextIvory,
                    unfocusedTextColor = TextIvory,
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val toSend = input.trim()
                    if (toSend.isNotEmpty()) {
                        input = ""
                        onSendMessage(toSend)
                    }
                },
                enabled = !isBusy && input.isNotBlank(),
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if (!isBusy && input.isNotBlank()) EmberOrange else ObsidianElevated)
                    .testTag("coach_send_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = Color(0xFF1A0A02))
            }
        }
    }
}

/**
 * 30. SETTINGS
 */
@Composable
fun SettingsScreen(
    state: VTaperMainState,
    onUpdateSettings: (
        displayName: String?,
        budgetTier: String?,
        dietPreference: String?,
        restTimerSeconds: Int?,
        hapticsEnabled: Boolean?,
        soundEnabled: Boolean?,
    ) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
) {
    val profile = state.profile ?: UserProfile()
    var nameInput by remember(profile.displayName) { mutableStateOf(profile.displayName) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item { SubScreenHeader("Settings", "Customize training, budget & account", onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ObsidianCard {
                    Text("Hunter Identity", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = HunterGold)
                    Spacer(modifier = Modifier.height(8.dp))
                    ObsidianTextField("Display Name", nameInput, { nameInput = it })
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onUpdateSettings(nameInput, null, null, null, null, null) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmberOrange, contentColor = Color(0xFF1A0A02)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("SAVE NAME", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
                    }
                }

                ObsidianCard {
                    Text("Default Rest Timer", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = TextIvory)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(45, 60, 75, 90).forEach { sec ->
                            SelectablePill(
                                "${sec}s",
                                profile.restTimerSeconds == sec,
                                { onUpdateSettings(null, null, null, sec, null, null) },
                                Modifier.weight(1f)
                            )
                        }
                    }
                }

                ObsidianCard {
                    Text("Bangladesh Nutrition Budget", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = TextIvory)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        BudgetTier.entries.forEach { tier ->
                            SelectablePill(
                                tier.label.substringBefore(" "),
                                profile.budgetTier == tier.id,
                                { onUpdateSettings(null, tier.id, null, null, null, null) },
                                Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Diet Preference", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = TextIvory)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        DietPreference.entries.forEach { pref ->
                            SelectablePill(
                                pref.label,
                                profile.dietPreference == pref.id,
                                { onUpdateSettings(null, null, pref.id, null, null, null) },
                                Modifier.weight(1f)
                            )
                        }
                    }
                }

                ObsidianCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Haptic Feedback", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = TextIvory)
                            Text("Subtle pulse on completed sets", style = MaterialTheme.typography.labelSmall, color = TextSteel)
                        }
                        Switch(
                            checked = profile.hapticsEnabled,
                            onCheckedChange = { onUpdateSettings(null, null, null, null, it, null) },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmberOrange, checkedTrackColor = EmberOrange.copy(alpha = 0.35f))
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Sound Cues", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold, color = TextIvory)
                            Text("Timer and level-up alerts", style = MaterialTheme.typography.labelSmall, color = TextSteel)
                        }
                        Switch(
                            checked = profile.soundEnabled,
                            onCheckedChange = { onUpdateSettings(null, null, null, null, null, it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmberOrange, checkedTrackColor = EmberOrange.copy(alpha = 0.35f))
                        )
                    }
                }

                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = StatusCrimson.copy(alpha = 0.16f), contentColor = StatusCrimson),
                    border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sign_out_btn")
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SIGN OUT", fontFamily = ChakraPetchFamily, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
