package com.example.data.repository

import android.util.Log
import com.example.data.model.SiteLanguage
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAiRepository"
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

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String
)

class GeminiAiRepository {

    private val systemPrompt = content {
        text(
            """
            You are the AI engineering assistant embedded in Engineer Ali Amrollahi's (علی امراللهی) personal portfolio app and website (engaliamrollahi.github.io).
            Profile facts to answer accurately:
            - Ali Amrollahi is an Electrical Engineer, Solar Plant Manager / Control Room Specialist, Android & Web Developer, and PhD student in Power Systems at the University of Yazd (PhD 2026–Present / ۱۴۰۵ — اکنون, MSc Power Systems at University of Yazd 2024–2026 / ۱۴۰۳ — ۱۴۰۵, BSc Electronics at Ardakan University 2018–2023 / ۱۳۹۷ — ۱۴۰۲).
            - Experience:
              1) Management & Operations — Omid Chadormalu Solar Plant (10 MW industrial PV plant): inverter & monitoring telemetry, initial comms troubleshooting, alarm review, preventive maintenance coordination, wind-stow tracker tracking, panel crack inspections, shift/daily/technical reports.
              2) Chadormalu Combined-Cycle Power Plant: start-up, sync, loading/shutdown, protections/trips, lubrication & auxiliaries, turbine/governor valve monitoring.
              3) Instrumentation, Calibration & Industrial Projects: Chadormalu direct-reduction plant and Shakhes Sanat Kavir collaboration (measurement devices, calibration, PLC & industrial automation, pneumatics).
            - PhD Research: Adaptive Active and Reactive Power Control of a Solar Power Plant on Improving Voltage and Frequency Stability in a Distribution Network (MATLAB / Simulink).
            - 11 Featured Software/GitHub Projects: Chadormalu Super App, War Chess, Bashghahchi, Moshaereh, Goal List, Esm Famil, Personal Website App, UnHider, Battery Health Reporter, Show IP, Personal Website (EngAliAmrollahi.github.io).
            - 3 Engineering/Academic Projects: Intelligent Detection Device, AC–AC Converter, SMS Location Reporting.
            - Links: GitHub https://github.com/engaliamrollahi, Website https://engaliamrollahi.github.io, Online CV https://cvbuilder.me/resume/fa/634fe4d8-b482-4466-a8d0-229762e5b4d3.
            Respond clearly, concisely, and accurately in Persian by default when asked in Persian, or in English when asked in English.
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
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps responses fast & reliable.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun streamReply(
        history: List<AiChatMessage>,
        userPrompt: String,
        preferredLanguage: SiteLanguage
    ): Flow<String> = flow {
        val sdkHistory: List<Content> = history.takeLast(8).map { msg ->
            content(if (msg.isUser) "user" else "model") {
                text(msg.text)
            }
        }
        val contextualPrompt = if (preferredLanguage == SiteLanguage.FA) {
            userPrompt
        } else {
            "[Respond in English unless asked otherwise]\n$userPrompt"
        }

        val fullText = runWithFallback { model ->
            val chat = model.startChat(history = sdkHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(contextualPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emit(buffer.toString())
                }
            }
            buffer.toString()
        }

        if (fullText.isBlank()) {
            error(
                if (preferredLanguage == SiteLanguage.FA)
                    "پاسخی از مدل Gemini دریافت نشد."
                else
                    "Model returned an empty response."
            )
        }
    }
}
