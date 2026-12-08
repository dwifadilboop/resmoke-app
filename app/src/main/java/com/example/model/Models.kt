package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val anonymousAlias: String = "PejuangNapas",
    val avatarIconId: String = "leaf",
    val avatarColorId: String = "mint",
    val mascotColorId: String = "mint",
    val mascotAccessoryId: String = "none",
    val dailyCigaretteBaseline: Long = 10L,
    val dailySpendBaselineIdr: Long = 25000L,
    val quitStartEpochMs: Long = System.currentTimeMillis(),
    val totalMissionsCompleted: Long = 0L,
    val currentStreakDays: Long = 1L,
    val earnedBadgeIds: List<String> = emptyList(),
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CravingLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val urgeFrequency: Long = 0L,
    val intensity: String = "RINGAN",
    val resistedCount: Long = 0L,
    val estimatedSpendIdr: Long = 0L,
    val estimatedSavedIdr: Long = 0L,
    val triggerNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MissionProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val missionId: String = "",
    val difficultyTier: String = "LIGHT",
    val completedCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorAlias: String = "",
    val authorAvatarId: String = "leaf",
    val authorAvatarColorId: String = "mint",
    val daysSmokeFree: Long = 0L,
    val moneySavedIdr: Long = 0L,
    val missionsCount: Long = 0L,
    val badgeLabel: String = "Awal Baru",
    val progressMessage: String = "",
    val supportCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorUid: String = "",
    val authorAlias: String = "",
    val authorAvatarId: String = "leaf",
    val authorAvatarColorId: String = "mint",
    val commentText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppReview(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorAlias: String = "",
    val authorAvatarId: String = "leaf",
    val authorAvatarColorId: String = "mint",
    val rating: Long = 5L,
    val suggestionText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class MissionTier(val label: String, val badgeText: String) {
    LIGHT("Ringan", "Pemula Segar"),
    MODERATE("Sedang", "Aktif Konsisten"),
    INTENSE("Intens", "Pejuang Tangguh")
}

data class ExerciseMission(
    val id: String,
    val title: String,
    val subtitle: String,
    val tier: MissionTier,
    val durationSeconds: Int,
    val steps: List<String>,
    val lungBenefit: String
)

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val requiredMissions: Int,
    val requiresIntense: Boolean = false
)

data class RecoveryMilestone(
    val id: String,
    val timeLabel: String,
    val hoursRequired: Double,
    val title: String,
    val description: String
)

data class EducationArticle(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val deepPoints: List<String>,
    val sourceNote: String,
    @DrawableRes val imageRes: Int
)

data class YearlySmokingStat(
    val year: Int,
    val conventionalSmokingPercent: Float,
    val teenVapePercent: Float,
    val youthExposureNote: String
)

data class AvatarOption(
    val id: String,
    val label: String
)

data class AvatarColorOption(
    val id: String,
    val label: String,
    val hexColor: Long
)

data class ChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)
