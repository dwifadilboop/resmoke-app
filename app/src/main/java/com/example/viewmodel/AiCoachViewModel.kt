package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AiCoachRepository
import com.example.model.ChatMessage
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AiChatStatus {
    data object Idle : AiChatStatus
    data object Loading : AiChatStatus
    data object Streaming : AiChatStatus
    data class Error(val message: String) : AiChatStatus
}

class AiCoachViewModel(
    private val aiRepository: AiCoachRepository = AiCoachRepository()
) : ViewModel() {

    private val conversationHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome_napi",
                isFromUser = false,
                text = "Hai bestie! Aku Napi dari RESMOKE. Di sini identitasmu 100% aman, dan kamu bebas tanya atau curhat topik APA SAJA—mulai dari soal sekolah/kerjaan, hobi, stres, sampai trik lepas dari rokok & vape. Lagi pengin ngobrolin apa nih hari ini?"
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _status = MutableStateFlow<AiChatStatus>(AiChatStatus.Idle)
    val status: StateFlow<AiChatStatus> = _status.asStateFlow()

    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isBlank() || _status.value is AiChatStatus.Loading || _status.value is AiChatStatus.Streaming) {
            return
        }

        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), isFromUser = true, text = trimmed)
        val botPlaceholderId = UUID.randomUUID().toString()
        val botPlaceholder = ChatMessage(id = botPlaceholderId, isFromUser = false, text = "", isStreaming = true)

        _messages.value = _messages.value + userMsg + botPlaceholder
        _status.value = AiChatStatus.Loading

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamChatReply(
                    history = conversationHistory.toList(),
                    userMessage = trimmed
                ) { partialText ->
                    _status.value = AiChatStatus.Streaming
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == botPlaceholderId) {
                            msg.copy(text = partialText, isStreaming = true)
                        } else msg
                    }
                }

                if (reply.isNotBlank()) {
                    conversationHistory.add(content("user") { text(trimmed) })
                    conversationHistory.add(content("model") { text(reply) })
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == botPlaceholderId) msg.copy(text = reply, isStreaming = false) else msg
                    }
                    _status.value = AiChatStatus.Idle
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "AI coach reply completed (${reply.length} chars)")
                    }
                } else {
                    removeBotPlaceholder(botPlaceholderId)
                    _status.value = AiChatStatus.Error("Asisten AI tidak mengembalikan jawaban. Coba lagi.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                removeBotPlaceholder(botPlaceholderId)
                _status.value = AiChatStatus.Error("Koneksi AI kehabisan waktu. Periksa internet lalu coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                removeBotPlaceholder(botPlaceholderId)
                _status.value = AiChatStatus.Error(
                    e.localizedMessage ?: "Gagal menghubungi asisten AI. Pastikan koneksi internet aktif."
                )
            }
        }
    }

    private fun removeBotPlaceholder(id: String) {
        _messages.value = _messages.value.filterNot { it.id == id }
    }

    fun dismissError() {
        if (_status.value is AiChatStatus.Error) {
            _status.value = AiChatStatus.Idle
        }
    }

    private companion object {
        const val TAG = "AiCoachVM"
    }
}
