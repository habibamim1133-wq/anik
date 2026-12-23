package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun todayDateKey(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

class FitnessRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.handleFirestoreStream(operation: OperationType, path: String, uid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val ex = firestoreError ?: (error as? Exception)
            if (ex != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(ex, operation, path)
            }
            throw error
        }

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .handleFirestoreStream(OperationType.GET, path, uid)
        )
    }

    fun observeWorkouts(): Flow<List<WorkoutLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/workoutLogs"
        emitAll(
            userDoc(uid).collection("workoutLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(WorkoutLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreStream(OperationType.LIST, path, uid)
        )
    }

    fun observeMeals(): Flow<List<MealLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/mealLogs"
        emitAll(
            userDoc(uid).collection("mealLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(MealLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreStream(OperationType.LIST, path, uid)
        )
    }

    fun observeWaterLogs(): Flow<List<WaterLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/waterLogs"
        emitAll(
            userDoc(uid).collection("waterLogs")
                .orderBy("dateKey", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(WaterLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreStream(OperationType.LIST, path, uid)
        )
    }

    fun observeBodyMetrics(): Flow<List<BodyMetric>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/bodyMetrics"
        emitAll(
            userDoc(uid).collection("bodyMetrics")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(BodyMetric::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreStream(OperationType.LIST, path, uid)
        )
    }

    fun observeXpLedger(): Flow<List<XpEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/xpLedger"
        emitAll(
            userDoc(uid).collection("xpLedger")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(XpEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreStream(OperationType.LIST, path, uid)
        )
    }

    fun observeCoachMessages(): Flow<List<CoachMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/coachMessages"
        emitAll(
            userDoc(uid).collection("coachMessages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(CoachMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleFirestoreStream(OperationType.LIST, path, uid)
        )
    }

    suspend fun createInitialProfile(profile: UserProfile): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val payload = mapOf(
                "userId" to uid,
                "displayName" to profile.displayName.trim().ifBlank { "Hunter" }.take(60),
                "age" to profile.age.coerceIn(13, 100),
                "heightCm" to profile.heightCm.coerceIn(100.0, 250.0),
                "currentWeightKg" to profile.currentWeightKg.coerceIn(25.0, 300.0),
                "targetWeightKg" to profile.targetWeightKg.coerceIn(25.0, 300.0),
                "experienceLevel" to profile.experienceLevel,
                "dietPreference" to profile.dietPreference,
                "budgetTier" to profile.budgetTier,
                "unitSystem" to profile.unitSystem,
                "dailyCaloriesTarget" to profile.dailyCaloriesTarget.coerceIn(1200, 6000),
                "dailyProteinG" to profile.dailyProteinG.coerceIn(40, 350),
                "dailyCarbsG" to profile.dailyCarbsG.coerceIn(50, 800),
                "dailyFatG" to profile.dailyFatG.coerceIn(20, 250),
                "dailyWaterMl" to profile.dailyWaterMl.coerceIn(1000, 8000),
                "restTimerSeconds" to profile.restTimerSeconds.coerceIn(15, 300),
                "xp" to profile.xp.coerceAtLeast(0),
                "level" to profile.level.coerceAtLeast(1),
                "rank" to profile.rank,
                "streakDays" to profile.streakDays.coerceAtLeast(0),
                "totalWorkouts" to profile.totalWorkouts.coerceAtLeast(0),
                "totalReps" to profile.totalReps.coerceAtLeast(0),
                "chestScore" to profile.chestScore,
                "shouldersScore" to profile.shouldersScore,
                "backScore" to profile.backScore,
                "armsScore" to profile.armsScore,
                "absScore" to profile.absScore,
                "legsScore" to profile.legsScore,
                "bonusStatStrength" to profile.bonusStatStrength,
                "bonusStatEndurance" to profile.bonusStatEndurance,
                "bonusStatAesthetics" to profile.bonusStatAesthetics,
                "bonusStatDiscipline" to profile.bonusStatDiscipline,
                "availableStatPoints" to profile.availableStatPoints,
                "onboardingDone" to profile.onboardingDone,
                "hapticsEnabled" to profile.hapticsEnabled,
                "soundEnabled" to profile.soundEnabled,
                "lastWorkoutDateKey" to profile.lastWorkoutDateKey.take(16),
                "scheduleCsv" to profile.scheduleCsv.take(120),
                "unlockedAchievementsCsv" to profile.unlockedAchievementsCsv.take(2000),
                "claimedMissionsCsv" to profile.claimedMissionsCsv.take(2000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userDoc(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val sanitized = fields.toMutableMap().apply {
                remove("userId")
                remove("createdAt")
                put("updatedAt", FieldValue.serverTimestamp())
            }
            userDoc(uid).update(sanitized).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addWorkoutLog(log: WorkoutLog): Result<Unit> {
        var path = "users/unknown/workoutLogs"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("workoutLogs").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to log.dateKey.ifBlank { todayDateKey() }.take(16),
                "programDayTitle" to log.programDayTitle.ifBlank { "Home Workout" }.take(80),
                "categorySummary" to log.categorySummary.take(120),
                "durationSeconds" to log.durationSeconds.coerceIn(1, 36000),
                "totalSets" to log.totalSets.coerceIn(0, 500),
                "totalReps" to log.totalReps.coerceIn(0, 50000),
                "caloriesBurned" to log.caloriesBurned.coerceIn(0, 10000),
                "xpEarned" to log.xpEarned.coerceIn(0, 50000),
                "chestReps" to log.chestReps.coerceIn(0, 10000),
                "shouldersReps" to log.shouldersReps.coerceIn(0, 10000),
                "backReps" to log.backReps.coerceIn(0, 10000),
                "armsReps" to log.armsReps.coerceIn(0, 10000),
                "absReps" to log.absReps.coerceIn(0, 10000),
                "legsReps" to log.legsReps.coerceIn(0, 10000),
                "exerciseSummary" to log.exerciseSummary.take(1000),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addMealLog(meal: MealLog): Result<Unit> {
        var path = "users/unknown/mealLogs"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("mealLogs").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to meal.dateKey.ifBlank { todayDateKey() }.take(16),
                "mealSlot" to meal.mealSlot,
                "foodName" to meal.foodName.trim().ifBlank { "Meal" }.take(80),
                "servingLabel" to meal.servingLabel.take(60),
                "servings" to meal.servings.coerceIn(0.1, 20.0),
                "calories" to meal.calories.coerceIn(0, 5000),
                "proteinG" to meal.proteinG.coerceIn(0, 300),
                "carbsG" to meal.carbsG.coerceIn(0, 600),
                "fatG" to meal.fatG.coerceIn(0, 300),
                "costBdt" to meal.costBdt.coerceIn(0, 10000),
                "tag" to meal.tag.take(40),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMealLog(mealId: String): Result<Unit> {
        var path = "users/unknown/mealLogs/$mealId"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("mealLogs").document(mealId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertWaterLog(dateKey: String, totalMl: Int, glasses: Int, targetMl: Int, exists: Boolean): Result<Unit> {
        var path = "users/unknown/waterLogs/$dateKey"
        return try {
            val uid = requireUserId()
            val safeDate = dateKey.ifBlank { todayDateKey() }.take(16)
            val docRef = userDoc(uid).collection("waterLogs").document(safeDate)
            path = docRef.path
            val safeMl = totalMl.coerceIn(0, 20000)
            val safeGlasses = glasses.coerceIn(0, 100)
            val safeTarget = targetMl.coerceIn(1000, 10000)
            if (exists) {
                docRef.update(
                    mapOf(
                        "totalMl" to safeMl,
                        "glasses" to safeGlasses,
                        "targetMl" to safeTarget,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to safeDate,
                        "totalMl" to safeMl,
                        "glasses" to safeGlasses,
                        "targetMl" to safeTarget,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun addBodyMetric(metric: BodyMetric): Result<Unit> {
        var path = "users/unknown/bodyMetrics"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("bodyMetrics").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to metric.dateKey.ifBlank { todayDateKey() }.take(16),
                "weightKg" to metric.weightKg.coerceIn(25.0, 300.0),
                "shouldersCm" to metric.shouldersCm.coerceIn(0.0, 250.0),
                "chestCm" to metric.chestCm.coerceIn(0.0, 250.0),
                "waistCm" to metric.waistCm.coerceIn(0.0, 250.0),
                "armsCm" to metric.armsCm.coerceIn(0.0, 100.0),
                "thighsCm" to metric.thighsCm.coerceIn(0.0, 150.0),
                "vTaperRatio" to metric.vTaperRatio.coerceIn(0.0, 5.0),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addXpEntry(source: String, amount: Int, dateKey: String = todayDateKey()): Result<Unit> {
        var path = "users/unknown/xpLedger"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("xpLedger").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to dateKey.take(16),
                "source" to source.ifBlank { "Training" }.take(80),
                "amount" to amount.coerceIn(1, 50000),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addCoachMessage(role: String, text: String): Result<Unit> {
        var path = "users/unknown/coachMessages"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("coachMessages").document()
            path = docRef.path
            val safeRole = if (role == "model") "model" else "user"
            val payload = mapOf(
                "userId" to uid,
                "role" to safeRole,
                "text" to text.trim().ifBlank { "..." }.take(8000),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
