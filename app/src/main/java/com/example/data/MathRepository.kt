package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.GameMode
import com.example.data.model.LeaderboardEntry
import com.example.data.model.MatchRecord
import com.example.data.model.MathAvatar
import com.example.data.model.MathTopic
import com.example.data.model.PlayerProfile
import com.example.data.model.RankTier
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.max

class MathRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Vui lòng đăng nhập bằng Google trước khi truy cập dữ liệu.")
    }

    fun observeProfile(userId: String): Flow<PlayerProfile?> {
        val path = "profiles/$userId"
        return db.collection("profiles").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(
                    PlayerProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                }
                throw error
            }
    }

    fun observeLeaderboard(currentUserId: String): Flow<List<LeaderboardEntry>> {
        val path = "leaderboard"
        return db.collection("leaderboard")
            .whereEqualTo("showOnBoard", true)
            .limit(100)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    LeaderboardEntry::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(compareByDescending<LeaderboardEntry> { it.lp }.thenByDescending { it.wins })
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == currentUserId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    fun observeMatchHistory(userId: String): Flow<List<MatchRecord>> {
        val path = "users/$userId/matches"
        return db.collection("users").document(userId).collection("matches")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(20)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    MatchRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun ensureProfileExists(
        userId: String,
        suggestedDisplayName: String?,
    ): Result<PlayerProfile> {
        val profilePath = "profiles/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Phiên đăng nhập không khớp." }

            val profileRef = db.collection("profiles").document(uid)
            val existingSnap = profileRef.get().await()
            if (existingSnap.exists()) {
                val profile = existingSnap.toObject(
                    PlayerProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (profile != null) {
                    return Result.success(profile)
                }
            }

            val cleanName = sanitizeDisplayName(suggestedDisplayName)
            val batch = db.batch()
            val profilePayload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "gradeLevel" to 12,
                "avatarKey" to MathAvatar.SIGMA.key,
                "lp" to 0,
                "peakLp" to 0,
                "tier" to RankTier.BRONZE.name,
                "wins" to 0,
                "losses" to 0,
                "totalAnswered" to 0,
                "totalCorrect" to 0,
                "currentStreak" to 0,
                "bestStreak" to 0,
                "showOnBoard" to true,
                "lastTopic" to MathTopic.ALL.id,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(profileRef, profilePayload)

            val boardRef = db.collection("leaderboard").document(uid)
            val boardPayload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "gradeLevel" to 12,
                "avatarKey" to MathAvatar.SIGMA.key,
                "lp" to 0,
                "tier" to RankTier.BRONZE.name,
                "wins" to 0,
                "bestStreak" to 0,
                "showOnBoard" to true,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(boardRef, boardPayload)
            batch.commit().await()

            Result.success(
                PlayerProfile(
                    id = uid,
                    userId = uid,
                    displayName = cleanName,
                    gradeLevel = 12L,
                    avatarKey = MathAvatar.SIGMA.key,
                    lp = 0L,
                    peakLp = 0L,
                    tier = RankTier.BRONZE.name,
                    showOnBoard = true,
                    lastTopic = MathTopic.ALL.id,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profilePath)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        userId: String,
        displayName: String,
        gradeLevel: Int,
        avatarKey: String,
        showOnBoard: Boolean,
        currentProfile: PlayerProfile,
    ): Result<Unit> {
        val path = "profiles/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Phiên đăng nhập không khớp." }

            val cleanName = sanitizeDisplayName(displayName)
            val safeGrade = if (gradeLevel in listOf(10, 11, 12)) gradeLevel else 12
            val safeAvatar = MathAvatar.fromKey(avatarKey).key

            val batch = db.batch()
            val profileRef = db.collection("profiles").document(uid)
            batch.update(
                profileRef,
                mapOf(
                    "displayName" to cleanName,
                    "gradeLevel" to safeGrade,
                    "avatarKey" to safeAvatar,
                    "showOnBoard" to showOnBoard,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )

            val boardRef = db.collection("leaderboard").document(uid)
            val boardPayload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "gradeLevel" to safeGrade,
                "avatarKey" to safeAvatar,
                "lp" to currentProfile.lp.toInt().coerceIn(0, 99999),
                "tier" to RankTier.fromLp(currentProfile.lp.toInt()).name,
                "wins" to currentProfile.wins.toInt().coerceAtLeast(0),
                "bestStreak" to currentProfile.bestStreak.toInt().coerceAtLeast(0),
                "showOnBoard" to showOnBoard,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(boardRef, boardPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordMatchResult(
        userId: String,
        currentProfile: PlayerProfile,
        mode: GameMode,
        topic: MathTopic,
        gradeFilter: Int,
        totalQuestions: Int,
        correctCount: Int,
        bestCombo: Int,
        lpDelta: Int,
        durationSeconds: Int,
        victory: Boolean,
    ): Result<Int> {
        val path = "users/$userId/matches"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Phiên đăng nhập không khớp." }

            val safeTotal = totalQuestions.coerceIn(1, 20)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val safeCombo = bestCombo.coerceIn(0, safeTotal)
            val safeDelta = lpDelta.coerceIn(-100, 200)
            val safeDuration = durationSeconds.coerceIn(1, 1800)
            val safeGradeFilter = if (gradeFilter in listOf(0, 10, 11, 12)) gradeFilter else 0

            val oldLp = currentProfile.lp.toInt().coerceIn(0, 99999)
            val newLp = (oldLp + safeDelta).coerceIn(0, 99999)
            val newPeakLp = max(currentProfile.peakLp.toInt(), newLp).coerceIn(newLp, 99999)
            val newTier = RankTier.fromLp(newLp).name
            val newWins = currentProfile.wins.toInt() + if (victory) 1 else 0
            val newLosses = currentProfile.losses.toInt() + if (victory) 0 else 1
            val newTotalAnswered = currentProfile.totalAnswered.toInt() + safeTotal
            val newTotalCorrect = (currentProfile.totalCorrect.toInt() + safeCorrect).coerceAtMost(newTotalAnswered)
            val newStreak = if (victory) currentProfile.currentStreak.toInt() + 1 else 0
            val newBestStreak = max(currentProfile.bestStreak.toInt(), newStreak)
            val safeTopic = topic.id
            val cleanName = sanitizeDisplayName(currentProfile.displayName)
            val safeGrade = if (currentProfile.gradeLevel.toInt() in listOf(10, 11, 12)) {
                currentProfile.gradeLevel.toInt()
            } else {
                12
            }
            val safeAvatar = MathAvatar.fromKey(currentProfile.avatarKey).key

            val batch = db.batch()

            val matchRef = db.collection("users").document(uid).collection("matches").document()
            batch.set(
                matchRef,
                mapOf(
                    "mode" to mode.id,
                    "topic" to safeTopic,
                    "gradeFilter" to safeGradeFilter,
                    "totalQuestions" to safeTotal,
                    "correctCount" to safeCorrect,
                    "bestCombo" to safeCombo,
                    "lpDelta" to safeDelta,
                    "lpAfter" to newLp,
                    "durationSeconds" to safeDuration,
                    "victory" to victory,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )

            val profileRef = db.collection("profiles").document(uid)
            val existingProfile = profileRef.get().await()
            if (existingProfile.exists()) {
                batch.update(
                    profileRef,
                    mapOf(
                        "lp" to newLp,
                        "peakLp" to newPeakLp,
                        "tier" to newTier,
                        "wins" to newWins,
                        "losses" to newLosses,
                        "totalAnswered" to newTotalAnswered,
                        "totalCorrect" to newTotalCorrect,
                        "currentStreak" to newStreak,
                        "bestStreak" to newBestStreak,
                        "lastTopic" to safeTopic,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            } else {
                batch.set(
                    profileRef,
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "gradeLevel" to safeGrade,
                        "avatarKey" to safeAvatar,
                        "lp" to newLp,
                        "peakLp" to newPeakLp,
                        "tier" to newTier,
                        "wins" to newWins,
                        "losses" to newLosses,
                        "totalAnswered" to newTotalAnswered,
                        "totalCorrect" to newTotalCorrect,
                        "currentStreak" to newStreak,
                        "bestStreak" to newBestStreak,
                        "showOnBoard" to currentProfile.showOnBoard,
                        "lastTopic" to safeTopic,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            val boardRef = db.collection("leaderboard").document(uid)
            batch.set(
                boardRef,
                mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "gradeLevel" to safeGrade,
                    "avatarKey" to safeAvatar,
                    "lp" to newLp,
                    "tier" to newTier,
                    "wins" to newWins,
                    "bestStreak" to newBestStreak,
                    "showOnBoard" to currentProfile.showOnBoard,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )

            batch.commit().await()
            Result.success(newLp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMatchRecord(userId: String, matchId: String): Result<Unit> {
        val path = "users/$userId/matches/$matchId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Phiên đăng nhập không khớp." }
            require(matchId.isNotBlank()) { "Thiếu mã trận đấu." }
            db.collection("users").document(uid).collection("matches").document(matchId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun sanitizeDisplayName(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        return when {
            trimmed.isEmpty() -> "Thí sinh THPT"
            trimmed.length > 50 -> trimmed.take(50)
            else -> trimmed
        }
    }
}
