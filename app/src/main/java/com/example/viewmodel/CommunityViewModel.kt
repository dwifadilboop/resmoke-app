package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HirupNapasRepository
import com.example.model.AppReview
import com.example.model.CommunityComment
import com.example.model.CommunityPost
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.util.ContentSafetyFilter
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CommunityViewModel(
    private val repository: HirupNapasRepository,
    private val currentUserId: String
) : ViewModel() {

    val postsState: StateFlow<UiState<List<CommunityPost>>> = repository.observeCommunityPosts()
        .map<List<CommunityPost>, UiState<List<CommunityPost>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreException(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing community posts", root)
            emit(UiState.Error(root.message ?: "Gagal memuat feed komunitas."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val reviewsState: StateFlow<UiState<List<AppReview>>> = repository.observeAppReviews()
        .map<List<AppReview>, UiState<List<AppReview>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreException(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing app reviews", root)
            emit(UiState.Error(root.message ?: "Gagal memuat penilaian aplikasi."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _selectedPostIdForComments = MutableStateFlow<String?>(null)
    val selectedPostIdForComments: StateFlow<String?> = _selectedPostIdForComments.asStateFlow()

    val commentsState: StateFlow<UiState<List<CommunityComment>>> = _selectedPostIdForComments
        .flatMapLatest { postId ->
            if (postId == null) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observePostComments(postId)
                    .map<List<CommunityComment>, UiState<List<CommunityComment>>> { UiState.Success(it) }
                    .catch { error ->
                        val fsError = unwrapFirestoreException(error)
                        if (fsError == null && error is CancellationException) throw error
                        val root = fsError ?: error
                        Log.w(TAG, "Error observing comments", root)
                        emit(UiState.Error(root.message ?: "Gagal memuat komentar."))
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))

    private val _feedbackBanner = MutableStateFlow<String?>(null)
    val feedbackBanner: StateFlow<String?> = _feedbackBanner.asStateFlow()

    private val _isErrorBanner = MutableStateFlow(false)
    val isErrorBanner: StateFlow<Boolean> = _isErrorBanner.asStateFlow()

    private val _showCreatorThankYou = MutableStateFlow(false)
    val showCreatorThankYou: StateFlow<Boolean> = _showCreatorThankYou.asStateFlow()

    fun toggleCommentsForPost(postId: String) {
        _selectedPostIdForComments.value = if (_selectedPostIdForComments.value == postId) null else postId
    }

    fun publishProgressPost(
        profile: UserProfile,
        daysSmokeFree: Long,
        moneySavedIdr: Long,
        badgeLabel: String,
        message: String
    ) {
        val mod = ContentSafetyFilter.checkText(message)
        if (!mod.isClean) {
            _isErrorBanner.value = true
            _feedbackBanner.value = mod.message
            return
        }
        viewModelScope.launch {
            val res = repository.publishCommunityPost(
                profile = profile,
                daysSmokeFree = daysSmokeFree,
                moneySavedIdr = moneySavedIdr,
                badgeLabel = badgeLabel,
                message = message
            )
            res.fold(
                onSuccess = {
                    _isErrorBanner.value = false
                    _feedbackBanner.value = "Mantap! Progresmu udah tampil di komunitas secara anonim."
                },
                onFailure = {
                    _isErrorBanner.value = true
                    _feedbackBanner.value = it.localizedMessage ?: "Yah, gagal ngirim postingan nih."
                }
            )
        }
    }

    fun supportPost(postId: String) {
        viewModelScope.launch {
            val res = repository.supportCommunityPost(postId)
            res.onFailure {
                _isErrorBanner.value = true
                _feedbackBanner.value = it.localizedMessage ?: "Gagal ngirim dukungan."
            }
        }
    }

    fun addTypedComment(postId: String, profile: UserProfile, commentText: String, onSuccess: () -> Unit) {
        val mod = ContentSafetyFilter.checkText(commentText)
        if (!mod.isClean) {
            _isErrorBanner.value = true
            _feedbackBanner.value = mod.message
            return
        }
        viewModelScope.launch {
            val res = repository.addPostComment(postId, profile, commentText)
            res.fold(
                onSuccess = {
                    _isErrorBanner.value = false
                    _feedbackBanner.value = "Komentar semangatmu udah terkirim!"
                    onSuccess()
                },
                onFailure = {
                    _isErrorBanner.value = true
                    _feedbackBanner.value = it.localizedMessage ?: "Komentar ditolak atau gagal terkirim."
                }
            )
        }
    }

    fun submitReview(profile: UserProfile, rating: Int, suggestionText: String, onSuccess: () -> Unit) {
        val mod = ContentSafetyFilter.checkText(suggestionText)
        if (!mod.isClean) {
            _isErrorBanner.value = true
            _feedbackBanner.value = mod.message
            return
        }
        viewModelScope.launch {
            val res = repository.submitAppReview(profile, rating, suggestionText)
            res.fold(
                onSuccess = {
                    _isErrorBanner.value = false
                    _feedbackBanner.value = "Makasih banyak atas rating dan saranmu! Salam hangat dari DWI FADIL."
                    _showCreatorThankYou.value = true
                    onSuccess()
                },
                onFailure = {
                    _isErrorBanner.value = true
                    _feedbackBanner.value = it.localizedMessage ?: "Gagal ngirim ulasan."
                }
            )
        }
    }

    fun dismissCreatorThankYou() {
        _showCreatorThankYou.value = false
    }

    fun clearBanner() {
        _feedbackBanner.value = null
    }

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "CommunityVM"
    }
}
