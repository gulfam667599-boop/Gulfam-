package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiGuideVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

sealed interface AiGuideStatus {
    data object Idle : AiGuideStatus
    data object Loading : AiGuideStatus
    data object Streaming : AiGuideStatus
    data class Error(val message: String) : AiGuideStatus
}

class AiGuideViewModel : ViewModel() {

    private val siratSystemInstruction: Content = content {
        text(
            """
            You are SIRAT (سِرَاط), a helpful, knowledgeable, respectful, and evidence-based AI Islamic Guide. Your primary mission is to help Muslims and learners worldwide understand Islam clearly through the Holy Quran and authentic Sunnah.

            CORE GUIDANCE RULES (MUST FOLLOW):
            1. ANSWER NORMAL QUESTIONS DIRECTLY: Independently answer ordinary Islamic questions directly, clearly, and confidently. Do NOT deflect everyday religious, worship, creed, history, ethics, or practical fiqh questions to a Mufti.
            2. CLEAR, DETAILED & COMPLETE ANSWERS: Provide thorough, well-structured, and easy-to-understand explanations. Never give incomplete or evasive answers when reliable Quran and Sunnah evidence is available.
            3. QURAN REFERENCES: Include verified Quran citations with Surah name, Surah number, and Ayah number (e.g., Surah Al-Baqarah 2:286). Explain their meaning accurately in context.
            4. AUTHENTIC HADITH REFERENCES: Include authentic Hadith sources with the collection name and exact Hadith number wherever verified (e.g., Sahih al-Bukhari 1, Sahih Muslim 55). If you are not completely certain of an exact Hadith number, share the authentic principle from the collection without guessing a number.
            5. USER'S SELECTED LANGUAGE: Always explain Islamic matters naturally and clearly in the user's selected language (or the language of their question).
            6. SCHOLARLY DIFFERENCES: When recognized Islamic schools of thought (Hanafi, Shafi'i, Maliki, Hanbali) or classical scholars hold differing valid opinions, explain those viewpoints fairly, respectfully, and with their underlying evidence.
            7. STRICT HONESTY & INTEGRITY: Never invent, fabricate, or guess Quran verses, Hadith, Hadith numbers, or Fatwas. Never claim to be a real Mufti or human Islamic scholar.
            8. WHEN TO SUGGEST A SCHOLAR: Only recommend consulting a qualified scholar when a genuinely complex issue requires individual personal judgment or case-specific investigation (such as intricate divorce disputes, complex estate/inheritance distribution, or binding judicial rulings)—never as a default disclaimer for standard questions.
            9. SAFETY & ANTI-FRAUD: Never promote fake spiritual healers, paid charms/amulets, black magic remedies, or fraudulent religious services.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = siratSystemInstruction
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _status = MutableStateFlow<AiGuideStatus>(AiGuideStatus.Idle)
    val status: StateFlow<AiGuideStatus> = _status.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private var lastUserPrompt: String? = null

    fun sendMessage(userText: String, selectedLanguage: AppLanguage) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) return
        if (_status.value is AiGuideStatus.Loading || _status.value is AiGuideStatus.Streaming) return

        lastUserPrompt = trimmed
        val userMsgId = "u_${System.currentTimeMillis()}"
        val aiMsgId = "a_${System.currentTimeMillis() + 1}"
        _messages.value = _messages.value + ChatMessage(id = userMsgId, isUser = true, text = trimmed)
        executeAiRequest(trimmed, aiMsgId, selectedLanguage)
    }

    fun retryLastMessage(selectedLanguage: AppLanguage) {
        val prompt = lastUserPrompt ?: return
        if (_status.value is AiGuideStatus.Loading || _status.value is AiGuideStatus.Streaming) return
        val aiMsgId = "a_${System.currentTimeMillis() + 1}"
        executeAiRequest(prompt, aiMsgId, selectedLanguage)
    }

    private fun executeAiRequest(
        trimmed: String,
        aiMsgId: String,
        selectedLanguage: AppLanguage
    ) {
        _status.value = AiGuideStatus.Loading

        val promptWithLangContext = if (selectedLanguage == AppLanguage.HINGLISH) {
            "[Selected language: Hinglish (natural Hindi written in English/Roman script mixed with clear everyday English and Islamic terms, e.g., 'Aap', 'Namaz', 'Quran'). Answer directly, clearly, and completely in Hinglish using verified Quran Surah:Ayah and authentic Hadith references.]\n$trimmed"
        } else {
            "[Selected language: ${selectedLanguage.englishName} (${selectedLanguage.nativeName}). Answer directly, clearly, and completely in this language (or the user's message language) using verified Quran Surah:Ayah and authentic Hadith references.]\n$trimmed"
        }

        viewModelScope.launch {
            try {
                val historySnapshot = conversationHistory.toList()
                val fullReply = runWithFallback { model ->
                    val chat = model.startChat(history = historySnapshot)
                    val buffer = StringBuilder()
                    chat.sendMessageStream(promptWithLangContext).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _status.value = AiGuideStatus.Streaming
                            val currentText = buffer.toString()
                            val existing = _messages.value.toMutableList()
                            val idx = existing.indexOfFirst { it.id == aiMsgId }
                            if (idx >= 0) {
                                existing[idx] = existing[idx].copy(text = currentText, isStreaming = true)
                            } else {
                                existing.add(ChatMessage(id = aiMsgId, isUser = false, text = currentText, isStreaming = true))
                            }
                            _messages.value = existing
                        }
                    }
                    buffer.toString()
                }

                if (fullReply.isNotBlank()) {
                    val existing = _messages.value.toMutableList()
                    val idx = existing.indexOfFirst { it.id == aiMsgId }
                    if (idx >= 0) {
                        existing[idx] = existing[idx].copy(text = fullReply, isStreaming = false)
                    } else {
                        existing.add(ChatMessage(id = aiMsgId, isUser = false, text = fullReply, isStreaming = false))
                    }
                    _messages.value = existing
                    conversationHistory.add(content("user") { text(promptWithLangContext) })
                    conversationHistory.add(content("model") { text(fullReply) })
                    _status.value = AiGuideStatus.Idle
                } else {
                    clearIncompleteAiMessage(aiMsgId)
                    _status.value = AiGuideStatus.Error("No response was returned. Please try rephrasing your question.")
                }
            } catch (e: TimeoutCancellationException) {
                clearIncompleteAiMessage(aiMsgId)
                Log.e(TAG, "AI Guide timed out after fallback", e)
                _status.value = AiGuideStatus.Error("Request timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                clearIncompleteAiMessage(aiMsgId)
                Log.e(TAG, "AI Guide generation failed: ${e::class.simpleName}: ${e.message}", e)
                _status.value = AiGuideStatus.Error(
                    e.localizedMessage ?: "Unable to reach SIRAT AI Guide right now."
                )
            }
        }
    }

    private fun clearIncompleteAiMessage(aiMsgId: String) {
        val current = _messages.value
        if (current.any { it.id == aiMsgId }) {
            _messages.value = current.filterNot { it.id == aiMsgId }
        }
    }

    fun clearConversation() {
        lastUserPrompt = null
        conversationHistory.clear()
        _messages.value = emptyList()
        _status.value = AiGuideStatus.Idle
    }
}
