package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val COACH_TAG = "AiCoachRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiCoachRepository {

    private fun buildSystemPrompt(profile: UserProfile?): Content = content {
        val contextBlock = if (profile != null) {
            """
            Trainee Profile:
            - Name: ${profile.displayName}
            - Rank: ${profile.rank} (Level ${profile.level}, ${profile.xp} XP, ${profile.streakDays}-day streak)
            - Height: ${profile.heightCm} cm | Weight: ${profile.currentWeightKg} kg -> Target: ${profile.targetWeightKg} kg
            - Experience: ${profile.experienceLevel}
            - Daily Targets: ${profile.dailyCaloriesTarget} kcal | ${profile.dailyProteinG}g protein | ${profile.dailyCarbsG}g carbs | ${profile.dailyFatG}g fat | ${profile.dailyWaterMl} ml water
            - Nutrition Budget: ${profile.budgetTier} | Diet Pref: ${profile.dietPreference}
            - Workouts Completed: ${profile.totalWorkouts} | Total Reps: ${profile.totalReps}
            """.trimIndent()
        } else {
            "Trainee Profile: New E-Rank home athlete pursuing a lean V-Taper physique."
        }
        text(
            """
            You are Coach Vanguard, the AI Fitness Coach inside V-TAPER PROJECT (an anime-inspired home bodyweight workout RPG).
            Your mission is to help the user build a lean, aesthetic male V-Taper physique at home (broad shoulders, wide back, upper chest, defined arms, tight waist, visible abs, balanced legs) WITHOUT requiring gym equipment.
            Keep advice practical, encouraging, concise, and punchy—like an elite shonen training mentor.
            Always respect Bangladesh-affordable food options (eggs, milk, rice, chicken, fish, dal, banana, oats, vegetables, peanuts) when giving meal tips.
            Never invent dangerous prescriptions or fake medical claims. Give clear sets/reps/form cues when asked.

            $contextBlock
            """.trimIndent()
        )
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    suspend fun streamReply(
        profile: UserProfile?,
        history: List<CoachMessage>,
        userMessage: String,
        onPartial: (String) -> Unit,
    ): String {
        val systemPrompt = buildSystemPrompt(profile)
        val primary = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, systemPrompt)
        val fallback = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, systemPrompt)

        val chatHistory = history.takeLast(12).map { msg ->
            val role = if (msg.role == "model") "model" else "user"
            content(role) { text(msg.text) }
        }

        suspend fun runWithModel(model: GenerativeModel): String {
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            return buffer.toString()
        }

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { runWithModel(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(COACH_TAG, "Primary coach model timed out; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(COACH_TAG, "Primary coach model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { runWithModel(fallback) }
    }
}
