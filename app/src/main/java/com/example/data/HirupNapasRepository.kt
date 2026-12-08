package com.example.data

import com.example.model.AppReview
import com.example.model.BadgeDefinition
import com.example.model.CommunityComment
import com.example.model.CommunityPost
import com.example.model.CravingLog
import com.example.model.ExerciseMission
import com.example.model.MissionProgress
import com.example.model.UserProfile
import com.example.util.ContentSafetyFilter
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
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class HirupNapasRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk terlebih dahulu sebelum mengakses data.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akses profil lintas pengguna ditolak." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureOrInitUserProfile(userId: String): Result<UserProfile> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak cocok." }
            val docRef = db.collection("users").document(userId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (existing != null) return Result.success(existing)
            }
            val defaultAlias = SeedContent.generateRandomAlias()
            val payload = mapOf(
                "userId" to userId,
                "anonymousAlias" to defaultAlias,
                "avatarIconId" to "none",
                "avatarColorId" to "mint",
                "mascotColorId" to "mint",
                "mascotAccessoryId" to "none",
                "dailyCigaretteBaseline" to 10L,
                "dailySpendBaselineIdr" to 25000L,
                "quitStartEpochMs" to System.currentTimeMillis(),
                "totalMissionsCompleted" to 0L,
                "currentStreakDays" to 1L,
                "earnedBadgeIds" to emptyList<String>(),
                "onboardingCompleted" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            val created = docRef.get().await().toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: UserProfile(userId = userId, anonymousAlias = defaultAlias)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileIdentity(
        userId: String,
        alias: String,
        avatarIconId: String,
        avatarColorId: String,
        mascotColorId: String,
        mascotAccessoryId: String,
        dailyCigarettes: Long,
        dailySpendIdr: Long,
        onboardingCompleted: Boolean = true
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna berubah." }
            val trimmedAlias = alias.trim()
            require(trimmedAlias.length in 2..30) { "Nama samaran harus 2–30 karakter ya." }
            val mod = ContentSafetyFilter.checkText(trimmedAlias)
            require(mod.isClean) { mod.message ?: "Nama samaran kurang pantas." }
            require(dailyCigarettes in 0L..200L) { "Jumlah batang/sesi per hari harus 0–200." }
            require(dailySpendIdr in 0L..5_000_000L) { "Perkiraan biaya harian tidak valid." }

            db.collection("users").document(userId).update(
                mapOf(
                    "anonymousAlias" to trimmedAlias,
                    "avatarIconId" to avatarIconId,
                    "avatarColorId" to avatarColorId,
                    "mascotColorId" to mascotColorId,
                    "mascotAccessoryId" to mascotAccessoryId,
                    "dailyCigaretteBaseline" to dailyCigarettes,
                    "dailySpendBaselineIdr" to dailySpendIdr,
                    "onboardingCompleted" to onboardingCompleted,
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

    fun observeCravingLogs(userId: String): Flow<List<CravingLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akses catatan lintas pengguna ditolak." }
        val path = "users/$userId/craving_logs"
        emitAll(
            db.collection("users").document(userId).collection("craving_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CravingLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun addCravingLog(
        userId: String,
        urgeFrequency: Long,
        intensity: String,
        resistedCount: Long,
        estimatedSpendIdr: Long,
        estimatedSavedIdr: Long,
        triggerNote: String
    ): Result<Unit> {
        val logId = "log_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "users/$userId/craving_logs/$logId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak sesuai." }
            require(urgeFrequency in 0L..100L) { "Frekuensi keinginan harus 0–100." }
            require(resistedCount in 0L..100L) { "Jumlah berhasil ditahan harus 0–100." }
            require(estimatedSpendIdr in 0L..5_000_000L) { "Pengeluaran tidak valid." }
            require(estimatedSavedIdr in 0L..5_000_000L) { "Penghematan tidak valid." }
            val safeNote = triggerNote.trim().take(160)
            val safeIntensity = if (intensity in listOf("RINGAN", "SEDANG", "KUAT")) intensity else "RINGAN"

            val payload = mapOf(
                "userId" to uid,
                "urgeFrequency" to urgeFrequency,
                "intensity" to safeIntensity,
                "resistedCount" to resistedCount,
                "estimatedSpendIdr" to estimatedSpendIdr,
                "estimatedSavedIdr" to estimatedSavedIdr,
                "triggerNote" to safeNote,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("craving_logs").document(logId)
                .set(payload).await()

            if (resistedCount > 0L && estimatedSpendIdr == 0L) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "currentStreakDays" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeMissionProgress(userId: String): Flow<List<MissionProgress>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akses progres misi ditolak." }
        val path = "users/$userId/mission_progress"
        emitAll(
            db.collection("users").document(userId).collection("mission_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MissionProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun completeExerciseMission(
        userId: String,
        mission: ExerciseMission,
        currentProfile: UserProfile?
    ): Result<BadgeDefinition?> {
        val docPath = "users/$userId/mission_progress/${mission.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak sesuai." }

            val missionRef = db.collection("users").document(uid)
                .collection("mission_progress").document(mission.id)
            val existingSnap = missionRef.get().await()
            if (existingSnap.exists()) {
                missionRef.update(
                    mapOf(
                        "completedCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                missionRef.set(
                    mapOf(
                        "userId" to uid,
                        "missionId" to mission.id,
                        "difficultyTier" to mission.tier.name,
                        "completedCount" to 1L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val previousCount = currentProfile?.totalMissionsCompleted ?: 0L
            val newTotal = previousCount + 1L
            val currentBadges = currentProfile?.earnedBadgeIds ?: emptyList()

            val newlyUnlocked = SeedContent.badgeDefinitions.firstOrNull { badge ->
                badge.id !in currentBadges &&
                    newTotal >= badge.requiredMissions &&
                    (!badge.requiresIntense || mission.tier.name == "INTENSE")
            }

            val updatedBadges = if (newlyUnlocked != null && currentBadges.size < 30) {
                currentBadges + newlyUnlocked.id
            } else {
                currentBadges
            }

            db.collection("users").document(uid).update(
                mapOf(
                    "totalMissionsCompleted" to newTotal,
                    "earnedBadgeIds" to updatedBadges,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(newlyUnlocked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeCommunityPosts(): Flow<List<CommunityPost>> = flow {
        val uid = requireUserId()
        val path = "community_posts"
        emitAll(
            db.collection("community_posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun publishCommunityPost(
        profile: UserProfile,
        daysSmokeFree: Long,
        moneySavedIdr: Long,
        badgeLabel: String,
        message: String
    ): Result<Unit> {
        val postId = "post_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "community_posts/$postId"
        return try {
            val uid = requireUserId()
            val trimmedMsg = message.trim()
            require(trimmedMsg.length in 3..280) { "Cerita perkembangan harus 3–280 karakter." }
            val mod = ContentSafetyFilter.checkText(trimmedMsg)
            require(mod.isClean) { mod.message ?: "Postingan mengandung kata yang tidak pantas." }

            val avatarAccessory = profile.mascotAccessoryId.ifBlank { profile.avatarIconId }.ifBlank { "none" }
            val avatarColor = profile.mascotColorId.ifBlank { profile.avatarColorId }.ifBlank { "mint" }
            val payload = mapOf(
                "authorUid" to uid,
                "authorAlias" to profile.anonymousAlias.take(30),
                "authorAvatarId" to avatarAccessory,
                "authorAvatarColorId" to avatarColor,
                "daysSmokeFree" to daysSmokeFree.coerceIn(0L, 36500L),
                "moneySavedIdr" to moneySavedIdr.coerceIn(0L, 1_000_000_000L),
                "missionsCount" to profile.totalMissionsCompleted.coerceIn(0L, 100_000L),
                "badgeLabel" to badgeLabel.take(40),
                "progressMessage" to trimmedMsg,
                "supportCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("community_posts").document(postId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun supportCommunityPost(postId: String): Result<Unit> {
        val docPath = "community_posts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank()) { "ID postingan tidak valid." }
            db.collection("community_posts").document(postId).update(
                mapOf(
                    "supportCount" to FieldValue.increment(1L),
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

    fun observePostComments(postId: String): Flow<List<CommunityComment>> = flow {
        val uid = requireUserId()
        val path = "community_posts/$postId/comments"
        emitAll(
            db.collection("community_posts").document(postId).collection("comments")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun addPostComment(
        postId: String,
        profile: UserProfile,
        commentText: String
    ): Result<Unit> {
        val commentId = "cmt_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "community_posts/$postId/comments/$commentId"
        return try {
            val uid = requireUserId()
            val trimmed = commentText.trim()
            require(trimmed.length in 2..200) { "Komentar harus 2–200 karakter." }
            val mod = ContentSafetyFilter.checkText(trimmed)
            require(mod.isClean) { mod.message ?: "Komentar ditolak oleh filter keamanan." }

            val avatarAccessory = profile.mascotAccessoryId.ifBlank { profile.avatarIconId }.ifBlank { "none" }
            val avatarColor = profile.mascotColorId.ifBlank { profile.avatarColorId }.ifBlank { "mint" }
            val payload = mapOf(
                "postId" to postId,
                "authorUid" to uid,
                "authorAlias" to profile.anonymousAlias.take(30),
                "authorAvatarId" to avatarAccessory,
                "authorAvatarColorId" to avatarColor,
                "commentText" to trimmed,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("community_posts").document(postId)
                .collection("comments").document(commentId)
                .set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeAppReviews(): Flow<List<AppReview>> = flow {
        val uid = requireUserId()
        val path = "app_reviews"
        emitAll(
            db.collection("app_reviews")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AppReview::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun submitAppReview(
        profile: UserProfile,
        rating: Int,
        suggestionText: String
    ): Result<Unit> {
        val reviewId = "rev_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docPath = "app_reviews/$reviewId"
        return try {
            val uid = requireUserId()
            require(rating in 1..5) { "Rating harus 1–5 bintang." }
            val trimmed = suggestionText.trim()
            require(trimmed.length in 3..280) { "Saran/ulasan harus 3–280 karakter." }
            val mod = ContentSafetyFilter.checkText(trimmed)
            require(mod.isClean) { mod.message ?: "Saran mengandung kata yang kurang pantas." }

            val avatarAccessory = profile.mascotAccessoryId.ifBlank { profile.avatarIconId }.ifBlank { "none" }
            val avatarColor = profile.mascotColorId.ifBlank { profile.avatarColorId }.ifBlank { "mint" }
            val payload = mapOf(
                "authorUid" to uid,
                "authorAlias" to profile.anonymousAlias.take(30),
                "authorAvatarId" to avatarAccessory,
                "authorAvatarColorId" to avatarColor,
                "rating" to rating.toLong(),
                "suggestionText" to trimmed,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_reviews").document(reviewId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private fun handleFlowError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
