package com.example.firebase

import android.content.Context
import com.example.R
import com.example.data.BaseLanguage
import com.example.data.CommunityContribution
import com.example.data.CustomUnitDoc
import com.example.data.KOKBOROK_DIALECTS
import com.example.data.KokQuestJsonParser
import com.example.data.LessonUnit
import com.example.data.ScriptMode
import com.example.data.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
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

class KokQuestRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        return cleaned.ifBlank { "unit_${System.currentTimeMillis()}" }
    }

    /**
     * Ensures /users/{uid} exists with valid schema defaults upon first sign-in.
     */
    suspend fun ensureUserProfileExists(displayName: String?): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = displayName?.trim().orEmpty().ifBlank { "KokQuest Learner" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "xp" to 0L,
                    "hearts" to 5L,
                    "streakDays" to 1L,
                    "lastActiveDate" to todayDateString(),
                    "scriptMode" to ScriptMode.ROMAN.name,
                    "baseLanguage" to BaseLanguage.EN.name,
                    "completedLessonIds" to emptyList<String>(),
                    "unlockedLessonIds" to listOf("u1_l1", "u3_l1"),
                    "wrongExerciseIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateUserProgress(updates: Map<String, Any>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val safeUpdates = updates.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(safeUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeCustomUnits(): Flow<List<LessonUnit>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/customUnits"
        emitAll(
            db.collection("users").document(uid).collection("customUnits")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CustomUnitDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                        .mapNotNull { KokQuestJsonParser.customUnitDocToLessonUnit(it) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveCustomUnits(units: List<LessonUnit>): Result<Int> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customUnits"
        return try {
            val uid = requireUserId()
            require(units.isNotEmpty()) { "No units provided to import." }
            var savedCount = 0
            for (unit in units) {
                val safeId = sanitizeDocId("${unit.unitId}_${unit.lessonId}")
                val docRef = db.collection("users").document(uid)
                    .collection("customUnits").document(safeId)
                docPath = docRef.path
                val exercisesList = unit.exercises.take(50).map { KokQuestJsonParser.exerciseToFirestoreMap(it) }
                require(exercisesList.isNotEmpty()) { "Unit '${unit.unitTitle}' has no valid exercises." }

                val existingDoc = docRef.get().await()
                if (existingDoc.exists()) {
                    docRef.update(
                        mapOf(
                            "unitId" to unit.unitId.take(80),
                            "unitTitle" to unit.unitTitle.take(140),
                            "lessonId" to unit.lessonId.take(80),
                            "exercises" to exercisesList,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "unitId" to unit.unitId.take(80),
                            "unitTitle" to unit.unitTitle.take(140),
                            "lessonId" to unit.lessonId.take(80),
                            "exercises" to exercisesList,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                savedCount++
            }
            Result.success(savedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeContributions(): Flow<List<CommunityContribution>> = flow {
        val uid = requireUserId()
        val path = "contributions"
        emitAll(
            // Explicitly matches allow list: if isSignedIn() && resource.data.visibility == 'PUBLIC'
            db.collection("contributions")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CommunityContribution::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addContribution(
        authorName: String,
        kokborokRoman: String,
        kokborokBengali: String,
        translationEn: String,
        translationBn: String,
        translationHi: String,
        dialect: String,
        toneNote: String,
        culturalNote: String,
        needsNativeReview: Boolean
    ): Result<Unit> {
        var docPath = "contributions"
        return try {
            val uid = requireUserId()
            val cleanRoman = kokborokRoman.trim().take(200)
            val cleanEn = translationEn.trim().take(240)
            require(cleanRoman.isNotEmpty()) { "Kokborok phrase (Roman script) is required." }
            require(cleanEn.isNotEmpty()) { "English translation is required." }
            val safeDialect = if (dialect in KOKBOROK_DIALECTS) dialect else "Standard"
            val safeAuthor = authorName.trim().ifBlank { "Community Speaker" }.take(80)

            val docRef = db.collection("contributions").document()
            docPath = docRef.path
            val payload = mapOf(
                "authorUid" to uid,
                "authorName" to safeAuthor,
                "visibility" to "PUBLIC",
                "kokborokRoman" to cleanRoman,
                "kokborokBengali" to kokborokBengali.trim().take(200),
                "translationEn" to cleanEn,
                "translationBn" to translationBn.trim().take(240),
                "translationHi" to translationHi.trim().take(240),
                "dialect" to safeDialect,
                "toneNote" to toneNote.trim().take(300),
                "culturalNote" to culturalNote.trim().take(400),
                "needsNativeReview" to needsNativeReview,
                "flagCount" to 0L,
                "flaggedReason" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun flagContributionForReview(
        contributionId: String,
        currentFlagCount: Long,
        reason: String
    ): Result<Unit> {
        var docPath = "contributions/$contributionId"
        return try {
            requireUserId()
            val cleanReason = reason.trim().take(300)
            require(contributionId.isNotBlank()) { "Contribution ID is required." }
            require(cleanReason.length >= 3) { "Please enter a brief spelling or tone correction note (at least 3 characters)." }
            val docRef = db.collection("contributions").document(contributionId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "needsNativeReview" to true,
                    "flagCount" to (currentFlagCount + 1L),
                    "flaggedReason" to cleanReason,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
