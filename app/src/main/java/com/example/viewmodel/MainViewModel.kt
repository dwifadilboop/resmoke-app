package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HirupNapasRepository
import com.example.data.SeedContent
import com.example.model.BadgeDefinition
import com.example.model.CravingLog
import com.example.model.ExerciseMission
import com.example.model.MissionProgress
import com.example.model.UiState
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AutoSaveStatus {
    data object Idle : AutoSaveStatus
    data object Saving : AutoSaveStatus
    data object Saved : AutoSaveStatus
    data class Error(val message: String) : AutoSaveStatus
}

class MainViewModel(
    private val repository: HirupNapasRepository,
    private val currentUserId: String
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreException(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing profile", root)
            emit(UiState.Error(root.message ?: "Gagal memuat profil anonim."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val cravingLogsState: StateFlow<UiState<List<CravingLog>>> = repository.observeCravingLogs(currentUserId)
        .map<List<CravingLog>, UiState<List<CravingLog>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreException(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing craving logs", root)
            emit(UiState.Error(root.message ?: "Gagal memuat catatan harian."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val missionProgressState: StateFlow<UiState<List<MissionProgress>>> = repository.observeMissionProgress(currentUserId)
        .map<List<MissionProgress>, UiState<List<MissionProgress>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreException(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing missions", root)
            emit(UiState.Error(root.message ?: "Gagal memuat progres misi."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _autoSaveStatus = MutableStateFlow<AutoSaveStatus>(AutoSaveStatus.Idle)
    val autoSaveStatus: StateFlow<AutoSaveStatus> = _autoSaveStatus.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _unlockedBadgeCelebration = MutableStateFlow<BadgeDefinition?>(null)
    val unlockedBadgeCelebration: StateFlow<BadgeDefinition?> = _unlockedBadgeCelebration.asStateFlow()

    private val _missionAppreciationCount = MutableStateFlow<Long?>(null)
    val missionAppreciationCount: StateFlow<Long?> = _missionAppreciationCount.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureOrInitUserProfile(currentUserId)
        }
    }

    fun autoSaveIdentity(
        alias: String,
        avatarIconId: String,
        avatarColorId: String,
        mascotColorId: String,
        mascotAccessoryId: String,
        dailyCigarettes: Long,
        dailySpendIdr: Long
    ) {
        viewModelScope.launch {
            _autoSaveStatus.value = AutoSaveStatus.Saving
            val res = repository.updateProfileIdentity(
                userId = currentUserId,
                alias = alias,
                avatarIconId = avatarIconId,
                avatarColorId = avatarColorId,
                mascotColorId = mascotColorId,
                mascotAccessoryId = mascotAccessoryId,
                dailyCigarettes = dailyCigarettes,
                dailySpendIdr = dailySpendIdr,
                onboardingCompleted = true
            )
            _autoSaveStatus.value = res.fold(
                onSuccess = { AutoSaveStatus.Saved },
                onFailure = { AutoSaveStatus.Error(it.localizedMessage ?: "Waduh, gagal nyimpen otomatis nih.") }
            )
        }
    }

    fun submitDailyCravingLog(
        urgeFrequency: Long,
        intensity: String,
        resistedCount: Long,
        estimatedSpendIdr: Long,
        estimatedSavedIdr: Long,
        triggerNote: String
    ) {
        viewModelScope.launch {
            val res = repository.addCravingLog(
                userId = currentUserId,
                urgeFrequency = urgeFrequency,
                intensity = intensity,
                resistedCount = resistedCount,
                estimatedSpendIdr = estimatedSpendIdr,
                estimatedSavedIdr = estimatedSavedIdr,
                triggerNote = triggerNote
            )
            _actionMessage.value = res.fold(
                onSuccess = {
                    if (estimatedSpendIdr == 0L && resistedCount > 0L) {
                        "Keren banget! Catatan tersimpan dan kamu berhasil nahan godaan hari ini!"
                    } else {
                        "Sip, catatan hari ini udah kesimpan. Kapan pun dorongan datang lagi, pencet aja tombol napas darurat ya!"
                    }
                },
                onFailure = { it.localizedMessage ?: "Gagal nyimpen catatan harian." }
            )
        }
    }

    fun completeMission(mission: ExerciseMission) {
        viewModelScope.launch {
            val currentProfile = (profileState.value as? UiState.Success)?.data
            val res = repository.completeExerciseMission(currentUserId, mission, currentProfile)
            res.fold(
                onSuccess = { badge ->
                    if (badge != null) {
                        _unlockedBadgeCelebration.value = badge
                    } else {
                        val total = (currentProfile?.totalMissionsCompleted ?: 0L) + 1L
                        _missionAppreciationCount.value = total
                    }
                },
                onFailure = {
                    _actionMessage.value = it.localizedMessage ?: "Gagal menyimpan misi olahraga."
                }
            )
        }
    }

    fun dismissCelebration() {
        _unlockedBadgeCelebration.value = null
        _missionAppreciationCount.value = null
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun computeSmokeFreeStats(profile: UserProfile?, logs: List<CravingLog>): Triple<Long, Double, Long> {
        if (profile == null) return Triple(0L, 0.0, 0L)
        val elapsedMs = (System.currentTimeMillis() - profile.quitStartEpochMs).coerceAtLeast(0L)
        val hours = elapsedMs / 3_600_000.0
        val days = (elapsedMs / 86_400_000L).coerceAtLeast(profile.currentStreakDays)
        val baselineSavings = ((elapsedMs / 86_400_000.0) * profile.dailySpendBaselineIdr).toLong()
        val loggedSavings = logs.sumOf { it.estimatedSavedIdr }
        val loggedSpend = logs.sumOf { it.estimatedSpendIdr }
        val totalSaved = (baselineSavings + loggedSavings - loggedSpend).coerceAtLeast(0L)
        return Triple(days, hours, totalSaved)
    }

    fun highestBadgeLabel(profile: UserProfile?): String {
        val earned = profile?.earnedBadgeIds.orEmpty()
        return SeedContent.badgeDefinitions.lastOrNull { it.id in earned }?.title ?: "Pejuang Baru"
    }

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "MainViewModel"
    }
}
