package com.example.ai

import android.util.Log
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
import kotlinx.coroutines.withTimeout

private const val TAG = "ZyloAiRepository"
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
    "deadline exceeded"
)

enum class ZyloAiPersona {
    AI_DOST,
    META_AI
}

data class AiChatMessage(
    val id: Long = System.nanoTime(),
    val isFromUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

class ZyloAiRepository {

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        systemText: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemText) }
    )

    private val aiDostSystem =
        "You are AI Dost inside the ZYLO app. You are a warm, witty, supportive Indian best friend who speaks natural Hinglish and English. Help the user with study tips (Padhai Mode), reel ideas, captions, daily motivation, and friendly advice. Keep answers concise, engaging, and upbeat."

    private val metaAiSystem =
        "You are Meta AI inside the ZYLO social app. You help users with smart search answers, trending #hashtags, viral Reel scripts, photo captions, and creator insights. Be accurate, concise, and helpful."

    private val aiDostPrimary by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, aiDostSystem)
    }
    private val aiDostFallback by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, aiDostSystem)
    }

    private val metaAiPrimary by lazy {
        buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, metaAiSystem)
    }
    private val metaAiFallback by lazy {
        buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, metaAiSystem)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        persona: ZyloAiPersona,
        history: List<AiChatMessage>,
        userPrompt: String,
        onChunk: (String) -> Unit
    ): String {
        val primary = if (persona == ZyloAiPersona.AI_DOST) aiDostPrimary else metaAiPrimary
        val fallback = if (persona == ZyloAiPersona.AI_DOST) aiDostFallback else metaAiFallback

        val sdkHistory: List<Content> = history.map { msg ->
            content(if (msg.isFromUser) "user" else "model") {
                text(msg.text)
            }
        }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = sdkHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun streamQuickAssist(
        prompt: String,
        onChunk: (String) -> Unit
    ): String {
        return runWithFallback(metaAiPrimary, metaAiFallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
