package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BaseLanguage
import com.example.data.Exercise
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TUTOR_TAG = "AiTutorViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

sealed interface AiTutorUiState {
    data object Idle : AiTutorUiState
    data object Loading : AiTutorUiState
    data class Streaming(val text: String) : AiTutorUiState
    data class Success(val text: String) : AiTutorUiState
    data class Error(val message: String) : AiTutorUiState
}

class AiTutorViewModel : ViewModel() {

    private val systemTutorInstruction = content {
        text(
            "You are KokQuest's warm, concise Kokborok linguistics tutor. " +
                "Explain the grammar, root-and-suffix breakdown, tone cues, and cultural usage of the exact Kokborok phrase provided. " +
                "STRICT GUARDRAIL: Never invent, guess, or hallucinate unverified Kokborok words or example sentences beyond the vocabulary explicitly supplied in the prompt. " +
                "Keep your response concise (4-6 short bullet points or 2 short paragraphs), friendly, and written strictly in the learner's requested base language."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemTutorInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<AiTutorUiState>(AiTutorUiState.Idle)
    val uiState: StateFlow<AiTutorUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TUTOR_TAG, "Primary model timed out; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TUTOR_TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun explainAnswer(
        exercise: Exercise,
        userAnswer: String,
        wasCorrect: Boolean,
        baseLanguage: BaseLanguage
    ) {
        activeJob?.cancel()
        val langName = when (baseLanguage) {
            BaseLanguage.EN -> "English"
            BaseLanguage.BN -> "Bengali (বাংলা)"
            BaseLanguage.HI -> "Hindi (हिन्दी)"
        }
        val tokenBreakdown = if (exercise.tokens.isEmpty()) {
            "Not tokenized"
        } else {
            exercise.tokens.joinToString(" + ") { tok ->
                "${tok.textRoman} (${tok.textBengali}) [${tok.role}: ${tok.gloss}]"
            }
        }
        val prompt = buildString {
            appendLine("Explain this Kokborok exercise in $langName:")
            appendLine("- Exercise Type: ${exercise.type.raw}")
            appendLine("- Correct Kokborok (Roman): ${exercise.kokborokRoman}")
            appendLine("- Correct Kokborok (Bengali): ${exercise.kokborokBengali}")
            appendLine("- Translations: EN=\"${exercise.translations.en}\", BN=\"${exercise.translations.bn}\", HI=\"${exercise.translations.hi}\"")
            appendLine("- Root/Suffix Breakdown: $tokenBreakdown")
            appendLine("- Tone Note: ${exercise.toneNote.ifBlank { "Standard tone" }}")
            appendLine("- Cultural Note: ${exercise.culturalNote.ifBlank { "Everyday usage" }}")
            appendLine("- Dialect: ${exercise.dialect}")
            appendLine("- Learner's Answer: \"$userAnswer\" (${if (wasCorrect) "Correct" else "Incorrect"})")
            appendLine()
            appendLine("Briefly explain why the correct answer works, clarify any mistake the learner made, highlight how the root/suffixes or tone work, and do NOT invent any new Kokborok words outside the data above.")
        }

        activeJob = viewModelScope.launch {
            _uiState.value = AiTutorUiState.Loading
            try {
                val fullText = runWithFallback { model ->
                    _uiState.value = AiTutorUiState.Loading
                    val buffer = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.value = AiTutorUiState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString()
                }
                if (fullText.isNotBlank()) {
                    _uiState.value = AiTutorUiState.Success(fullText)
                } else {
                    _uiState.value = AiTutorUiState.Error("Tutor returned an empty explanation. Please tap Retry.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TUTOR_TAG, "AI Tutor timed out after fallback", e)
                _uiState.value = AiTutorUiState.Error("The AI Tutor took too long to respond. Please tap Retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TUTOR_TAG, "AI Tutor generation failed", e)
                _uiState.value = AiTutorUiState.Error(
                    e.localizedMessage ?: "Unable to fetch explanation right now."
                )
            }
        }
    }

    fun reset() {
        activeJob?.cancel()
        _uiState.value = AiTutorUiState.Idle
    }
}
