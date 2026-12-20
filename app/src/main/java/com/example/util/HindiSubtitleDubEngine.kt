package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

sealed interface HindiTranslatorState {
    data object Idle : HindiTranslatorState
    data object DownloadingModel : HindiTranslatorState
    data object Ready : HindiTranslatorState
    data class Error(val message: String) : HindiTranslatorState
}

/**
 * Real on-device English -> Hindi Subtitle Translator (ML Kit Offline Translate)
 * paired with Android native TextToSpeech (hi-IN) for smart spoken Hindi Voice Dub Assist.
 * Zero cloud API keys or heavy streaming required.
 */
class HindiSubtitleDubEngine(
    context: Context,
    private val onSpeakingStateChanged: (Boolean) -> Unit
) {
    private val appContext = context.applicationContext

    private val translator: Translator = Translation.getClient(
        TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.HINDI)
            .build()
    )

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var isModelDownloaded = false
    private var lastSpokenText = ""
    private var lastSpeakTimestampMs = 0L

    private val cacheLock = Any()
    private val translationCache = object : LinkedHashMap<String, String>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?): Boolean = size > 450
    }

    fun initTts() {
        if (tts != null) return
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val hiLocale = Locale.forLanguageTag("hi-IN")
                    val langRes = engine.setLanguage(hiLocale)
                    isTtsReady = langRes != TextToSpeech.LANG_MISSING_DATA &&
                        langRes != TextToSpeech.LANG_NOT_SUPPORTED
                    if (!isTtsReady) {
                        engine.language = Locale.ENGLISH
                    }
                    engine.setSpeechRate(1.10f)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            onSpeakingStateChanged(true)
                        }

                        override fun onDone(utteranceId: String?) {
                            onSpeakingStateChanged(false)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            onSpeakingStateChanged(false)
                        }

                        override fun onStop(utteranceId: String?, interrupted: Boolean) {
                            onSpeakingStateChanged(false)
                        }
                    })
                }
            }
        }
    }

    suspend fun ensureHindiModelReady(onProgress: (HindiTranslatorState) -> Unit): Boolean {
        if (isModelDownloaded) {
            onProgress(HindiTranslatorState.Ready)
            return true
        }
        onProgress(HindiTranslatorState.DownloadingModel)
        return suspendCancellableCoroutine { cont ->
            val conditions = DownloadConditions.Builder().build()
            translator.downloadModelIfNeeded(conditions)
                .addOnSuccessListener {
                    isModelDownloaded = true
                    onProgress(HindiTranslatorState.Ready)
                    if (cont.isActive) cont.resume(true)
                }
                .addOnFailureListener { exc ->
                    onProgress(
                        HindiTranslatorState.Error(
                            exc.localizedMessage ?: "Hindi offline language pack (~30 MB) download failed. Check internet once."
                        )
                    )
                    if (cont.isActive) cont.resume(false)
                }
        }
    }

    suspend fun translateCueToHindi(rawCueText: String): String {
        val cleaned = cleanSubtitleMarkup(rawCueText)
        if (cleaned.isBlank()) return ""
        if (containsDevanagari(cleaned)) return cleaned

        synchronized(cacheLock) {
            translationCache[cleaned]?.let { return it }
        }

        if (!isModelDownloaded) {
            return cleaned
        }

        return suspendCancellableCoroutine { cont ->
            translator.translate(cleaned)
                .addOnSuccessListener { hindiText ->
                    val out = hindiText.trim().ifBlank { cleaned }
                    synchronized(cacheLock) {
                        translationCache[cleaned] = out
                    }
                    if (cont.isActive) cont.resume(out)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(cleaned)
                }
        }
    }

    fun speakHindiDialogue(hindiText: String) {
        val clean = cleanSubtitleMarkup(hindiText)
        if (clean.isBlank()) return
        initTts()
        val engine = tts ?: return
        if (!isTtsReady) return

        val now = System.currentTimeMillis()
        if (clean == lastSpokenText && now - lastSpeakTimestampMs < 2500L) {
            return
        }
        lastSpokenText = clean
        lastSpeakTimestampMs = now

        val utteranceId = "naxora_hi_$now"
        engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopSpeaking() {
        runCatching {
            tts?.stop()
        }
        onSpeakingStateChanged(false)
    }

    fun release() {
        stopSpeaking()
        runCatching { tts?.shutdown() }
        tts = null
        runCatching { translator.close() }
    }

    companion object {
        internal fun cleanSubtitleMarkup(raw: String): String {
            return raw
                .replace(Regex("\\{\\\\[^}]+\\}"), "")
                .replace(Regex("<[^>]+>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        internal fun containsDevanagari(text: String): Boolean {
            return text.any { ch -> ch in '\u0900'..'\u097F' }
        }
    }
}
