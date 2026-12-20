package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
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

enum class DubLanguageStyle(val id: String, val label: String) {
    HINGLISH("hinglish", "Hinglish (Natural)"),
    PURE_HINDI("hindi", "Shuddh हिन्दी")
}

enum class DubCharacterVoice(
    val id: String,
    val label: String,
    val pitch: Float,
    val baseRate: Float,
    val preferFemaleVoice: Boolean
) {
    AUTO_DETECT("auto", "Auto Detect", 1.0f, 1.04f, false),
    MALE("male", "Boy / Man", 0.87f, 1.03f, false),
    FEMALE("female", "Girl / Woman", 1.18f, 1.05f, true),
    KID_BOY("kid_boy", "Kid Boy", 1.44f, 1.12f, false),
    KID_GIRL("kid_girl", "Kid Girl", 1.56f, 1.14f, true),
    ELDER_MAN("elder_man", "Elder Man", 0.72f, 0.88f, false),
    ELDER_WOMAN("elder_woman", "Elder Woman", 0.96f, 0.90f, true)
}

enum class DubSyncPacing(val id: String, val label: String, val gapMs: Long, val speedMultiplier: Float) {
    LIP_SYNC("lip_sync", "Lip-Sync Auto", 180L, 1.0f),
    RELAXED_GAP("relaxed", "Natural Pause", 290L, 0.93f),
    TIGHT_SYNC("tight", "Tight Sync", 100L, 1.14f)
}

internal data class SpokenSegmentPlan(
    val text: String,
    val character: DubCharacterVoice,
    val rate: Float,
    val pitch: Float,
    val pauseAfterMs: Long
)

/**
 * Real on-device English -> Conversational Hinglish / Hindi Subtitle Translator (ML Kit Offline)
 * paired with Android multi-voice TextToSpeech (`hi-IN`) featuring:
 * - Conversational Hinglish naturalizer (replaces stiff Sanskritized words with daily Hinglish)
 * - Male / Female / Kid Boy / Kid Girl / Elder Man / Elder Woman voice selection & pitch shaping
 * - Lip-sync dynamic speech rate + natural breath pauses between clauses & dialogue turns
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
    private var maleVoices: List<Voice> = emptyList()
    private var femaleVoices: List<Voice> = emptyList()
    private var defaultHiVoice: Voice? = null

    private var isModelDownloaded = false
    private var lastSpokenKey = ""
    private var lastSpeakTimestampMs = 0L
    private var lastResolvedVoice: DubCharacterVoice = DubCharacterVoice.MALE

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
                    categorizeHindiVoices(engine)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            if (utteranceId?.startsWith("naxora_hi_say_") == true ||
                                utteranceId?.startsWith("naxora_hi_end_") == true
                            ) {
                                onSpeakingStateChanged(true)
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId?.startsWith("naxora_hi_end_") == true) {
                                onSpeakingStateChanged(false)
                            }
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

    private fun categorizeHindiVoices(engine: TextToSpeech) {
        runCatching {
            val hiVoices = engine.voices
                ?.filter { it.locale.language.equals("hi", ignoreCase = true) }
                ?.sortedBy { if (it.isNetworkConnectionRequired) 1 else 0 }
                .orEmpty()

            defaultHiVoice = hiVoices.firstOrNull() ?: engine.defaultVoice
            femaleVoices = hiVoices.filter { v ->
                val n = v.name.lowercase()
                val feats = v.features?.joinToString(" ")?.lowercase().orEmpty()
                "female" in n || "female" in feats ||
                    "-hia" in n || "-hic" in n || "-hie" in n || "-f-" in n || "_f_" in n
            }
            maleVoices = hiVoices.filter { v ->
                val n = v.name.lowercase()
                val feats = v.features?.joinToString(" ")?.lowercase().orEmpty()
                "male" in n || "male" in feats ||
                    "-hib" in n || "-hid" in n || "-hif" in n || "-m-" in n || "_m_" in n
            }.filterNot { it in femaleVoices }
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

    suspend fun translateCueToDisplayText(
        rawCueText: String,
        style: DubLanguageStyle
    ): String {
        val cleaned = cleanSubtitleMarkup(rawCueText)
        if (cleaned.isBlank()) return ""
        if (containsDevanagari(cleaned)) {
            return if (style == DubLanguageStyle.HINGLISH) {
                naturalizeToHinglish(cleaned)
            } else {
                cleaned
            }
        }

        // Preserve line breaks when splitting dialogue turns ("- Hey\n- Wait")
        val lines = rawCueText.lines()
            .map { cleanSubtitleMarkup(it) }
            .filter { it.isNotBlank() }

        val translatedLines = lines.map { line ->
            val cacheKey = "${style.id}::$line"
            val cached = synchronized(cacheLock) { translationCache[cacheKey] }
            if (cached != null) {
                cached
            } else if (!isModelDownloaded) {
                line
            } else {
                val baseHindi = suspendCancellableCoroutine { cont ->
                    translator.translate(line)
                        .addOnSuccessListener { hindiText ->
                            val out = hindiText.trim().ifBlank { line }
                            if (cont.isActive) cont.resume(out)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(line)
                        }
                }
                val finalLine = if (style == DubLanguageStyle.HINGLISH) {
                    naturalizeToHinglish(baseHindi)
                } else {
                    baseHindi
                }
                synchronized(cacheLock) {
                    translationCache[cacheKey] = finalLine
                }
                finalLine
            }
        }

        return translatedLines.joinToString("\n")
    }

    /**
     * Speaks translated Hinglish / Hindi dialogue with character voice matching,
     * lip-sync adaptive rate, and natural breath pauses between turns & clauses.
     * Returns the detected/active character voice for HUD indication.
     */
    fun speakDialogueWithCharacterAndSync(
        rawEnglishCue: String,
        translatedCueText: String,
        characterOverride: DubCharacterVoice,
        syncPacing: DubSyncPacing,
        languageStyle: DubLanguageStyle
    ): DubCharacterVoice {
        val rawLines = rawEnglishCue.lines().map { cleanSubtitleMarkup(it) }.filter { it.isNotBlank() }
        val spokenLines = translatedCueText.lines().map { cleanSubtitleMarkup(it) }.filter { it.isNotBlank() }
        if (spokenLines.isEmpty()) return lastResolvedVoice

        val now = System.currentTimeMillis()
        val dedupeKey = "${characterOverride.id}:${syncPacing.id}:${spokenLines.joinToString("|")}"
        if (dedupeKey == lastSpokenKey && now - lastSpeakTimestampMs < 2000L) {
            return lastResolvedVoice
        }
        lastSpokenKey = dedupeKey
        lastSpeakTimestampMs = now

        initTts()
        val engine = tts
        val plans = buildSpokenSegmentPlans(
            rawLines = rawLines,
            spokenLines = spokenLines,
            characterOverride = characterOverride,
            syncPacing = syncPacing,
            languageStyle = languageStyle,
            previousVoice = lastResolvedVoice
        )
        if (plans.isEmpty()) return lastResolvedVoice
        lastResolvedVoice = plans.first().character

        if (engine == null || !isTtsReady) {
            return lastResolvedVoice
        }

        runCatching {
            engine.stop()
            val chosenVoice = pickPlatformVoice(plans.first().character)
            if (chosenVoice != null) {
                engine.voice = chosenVoice
            }
            // Add a tiny natural pre-breath delay on fresh cues for realistic lip cadence
            if (syncPacing == DubSyncPacing.RELAXED_GAP) {
                engine.playSilentUtterance(110L, TextToSpeech.QUEUE_FLUSH, "naxora_hi_gap_${now}_pre")
            }

            plans.forEachIndexed { idx, seg ->
                val segVoice = pickPlatformVoice(seg.character)
                if (segVoice != null) {
                    engine.voice = segVoice
                }
                engine.setPitch(seg.pitch)
                engine.setSpeechRate(seg.rate)

                val queueMode = if (idx == 0 && syncPacing != DubSyncPacing.RELAXED_GAP) {
                    TextToSpeech.QUEUE_FLUSH
                } else {
                    TextToSpeech.QUEUE_ADD
                }
                val isLast = idx == plans.lastIndex
                val idPrefix = if (isLast) "naxora_hi_end_" else "naxora_hi_say_"
                engine.speak(seg.text, queueMode, null, "${idPrefix}${now}_$idx")

                if (seg.pauseAfterMs > 0L) {
                    engine.playSilentUtterance(seg.pauseAfterMs, TextToSpeech.QUEUE_ADD, "naxora_hi_gap_${now}_$idx")
                }
            }
        }
        return lastResolvedVoice
    }

    private fun pickPlatformVoice(character: DubCharacterVoice): Voice? {
        val wantFemale = character.preferFemaleVoice
        return if (wantFemale) {
            femaleVoices.firstOrNull() ?: defaultHiVoice
        } else {
            maleVoices.firstOrNull() ?: defaultHiVoice
        }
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
        private val SPEAKER_PREFIX_REGEX = Regex(
            """^\s*(?:[-–•]\s*)?(?:\[([^\]]{1,28})\]\s*:?|\(([^)]{1,28})\)\s*:?|([A-Za-z][A-Za-z0-9 .']{0,22}):)\s*(.*)$"""
        )

        internal fun cleanSubtitleMarkup(raw: String): String {
            return raw
                .replace(Regex("\\{\\\\[^}]+\\}"), "")
                .replace(Regex("<[^>]+>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        internal fun stripSpeakerTagsForSpeech(line: String): String {
            var out = line.trim()
            val match = SPEAKER_PREFIX_REGEX.find(out)
            if (match != null) {
                val remainder = match.groupValues[4].trim()
                if (remainder.isNotBlank()) out = remainder
            }
            return out
                .replace(Regex("""^\s*[-–•:]\s*"""), "")
                .replace(Regex("""\[[^\]]*]"""), "")
                .replace(Regex("""\([^)]*\)"""), "")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        internal fun containsDevanagari(text: String): Boolean {
            return text.any { ch -> ch in '\u0900'..'\u097F' }
        }

        /**
         * Converts formal/Sanskritized ML Kit Hindi into crisp everyday Hinglish
         * spoken naturally in Indian films & daily life.
         */
        internal fun naturalizeToHinglish(hindi: String): String {
            var out = hindi
            HINGLISH_REPLACEMENTS.forEach { (pattern, replacement) ->
                out = pattern.replace(out, replacement)
            }
            return out.replace(Regex("\\s+"), " ").trim()
        }

        /**
         * Detects speaker gender & age group (Boy/Man, Girl/Woman, Kid Boy, Kid Girl, Elder Man, Elder Woman)
         * from speaker prefixes, gender grammar clues, and contextual keywords.
         */
        internal fun detectCharacterFromCue(
            rawEnglishLine: String,
            translatedLine: String,
            previousVoice: DubCharacterVoice
        ): DubCharacterVoice {
            val tagMatch = SPEAKER_PREFIX_REGEX.find(rawEnglishLine.trim())
            val explicitSpeakerTag = listOfNotNull(
                tagMatch?.groupValues?.getOrNull(1),
                tagMatch?.groupValues?.getOrNull(2),
                tagMatch?.groupValues?.getOrNull(3)
            ).firstOrNull { it.isNotBlank() }?.lowercase().orEmpty()

            val combined = "$explicitSpeakerTag ${rawEnglishLine.lowercase()} ${translatedLine.lowercase()}"

            // 1. Check explicit Elder speaker tags & roles first
            if (ELDER_FEMALE_REGEX.containsMatchIn(explicitSpeakerTag) ||
                ELDER_FEMALE_REGEX.containsMatchIn(" ${rawEnglishLine.lowercase()} ")
            ) {
                return DubCharacterVoice.ELDER_WOMAN
            }
            if (ELDER_MALE_REGEX.containsMatchIn(explicitSpeakerTag) ||
                ELDER_MALE_REGEX.containsMatchIn(" ${rawEnglishLine.lowercase()} ")
            ) {
                return DubCharacterVoice.ELDER_MAN
            }

            // 2. Check Kid / Child speaker tags & self-references
            if (KID_GIRL_REGEX.containsMatchIn(explicitSpeakerTag) ||
                KID_GIRL_SELF_REGEX.containsMatchIn(combined)
            ) {
                return DubCharacterVoice.KID_GIRL
            }
            if (KID_BOY_REGEX.containsMatchIn(explicitSpeakerTag) ||
                KID_BOY_SELF_REGEX.containsMatchIn(combined)
            ) {
                return DubCharacterVoice.KID_BOY
            }

            // 3. Explicit speaker tag for Female vs Male
            if (explicitSpeakerTag.isNotBlank()) {
                if (FEMALE_TAG_REGEX.containsMatchIn(explicitSpeakerTag)) {
                    return DubCharacterVoice.FEMALE
                }
                if (MALE_TAG_REGEX.containsMatchIn(explicitSpeakerTag)) {
                    return DubCharacterVoice.MALE
                }
            }

            // 4. First-person Hindi grammar & relationship hints ("मैं जा रही हूँ" vs "मैं जा रहा हूँ")
            val hasFemaleSelfCue = FEMALE_SELF_GRAMMAR_REGEX.containsMatchIn(combined)
            val hasMaleSelfCue = MALE_SELF_GRAMMAR_REGEX.containsMatchIn(combined)
            if (hasFemaleSelfCue && !hasMaleSelfCue) return DubCharacterVoice.FEMALE
            if (hasMaleSelfCue && !hasFemaleSelfCue) return DubCharacterVoice.MALE

            // 5. Fallback: if turn starts with "- " dialogue marker, alternate between Male & Female for natural conversation
            if (rawEnglishLine.trimStart().startsWith("-") || rawEnglishLine.trimStart().startsWith("–")) {
                return if (previousVoice.preferFemaleVoice) DubCharacterVoice.MALE else DubCharacterVoice.FEMALE
            }

            return if (previousVoice == DubCharacterVoice.AUTO_DETECT) DubCharacterVoice.MALE else previousVoice
        }

        internal fun buildSpokenSegmentPlans(
            rawLines: List<String>,
            spokenLines: List<String>,
            characterOverride: DubCharacterVoice,
            syncPacing: DubSyncPacing,
            languageStyle: DubLanguageStyle,
            previousVoice: DubCharacterVoice
        ): List<SpokenSegmentPlan> {
            val plans = mutableListOf<SpokenSegmentPlan>()
            var rollingVoice = previousVoice

            spokenLines.forEachIndexed { lineIdx, line ->
                val rawLine = rawLines.getOrNull(lineIdx) ?: rawLines.firstOrNull().orEmpty()
                val resolvedCharacter = if (characterOverride != DubCharacterVoice.AUTO_DETECT) {
                    characterOverride
                } else {
                    detectCharacterFromCue(rawLine, line, rollingVoice)
                }
                rollingVoice = resolvedCharacter

                val speechSafe = stripSpeakerTagsForSpeech(line).let {
                    if (languageStyle == DubLanguageStyle.HINGLISH) naturalizeToHinglish(it) else it
                }
                if (speechSafe.isBlank()) return@forEachIndexed

                // Split sub-clauses on ellipses / dashes / sentence breaks for realistic breath gaps
                val clauses = speechSafe.split(Regex("(?<=\\.{3}|[?!।—])\\s+"))
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .ifEmpty { listOf(speechSafe) }

                val totalWords = speechSafe.split(Regex("\\s+")).count { it.isNotBlank() }
                // Adaptive lip-sync rate: slow & steady on 1-3 words, faster on dense 10+ word lines
                val densityScale = when {
                    totalWords <= 3 -> 0.93f
                    totalWords <= 7 -> 1.03f
                    totalWords <= 12 -> 1.15f
                    else -> 1.26f
                }
                val finalRate = (resolvedCharacter.baseRate * densityScale * syncPacing.speedMultiplier)
                    .coerceIn(0.80f, 1.44f)

                clauses.forEachIndexed { clauseIdx, clause ->
                    val hasEllipsis = "..." in clause || "—" in clause
                    val isEndOfTurn = clauseIdx == clauses.lastIndex && lineIdx < spokenLines.lastIndex
                    val pauseMs = when {
                        isEndOfTurn -> syncPacing.gapMs + 70L
                        hasEllipsis -> syncPacing.gapMs + 50L
                        clauseIdx < clauses.lastIndex -> syncPacing.gapMs
                        else -> 0L
                    }
                    plans += SpokenSegmentPlan(
                        text = clause,
                        character = resolvedCharacter,
                        rate = finalRate,
                        pitch = resolvedCharacter.pitch,
                        pauseAfterMs = pauseMs
                    )
                }
            }
            return plans
        }

        private val HINGLISH_REPLACEMENTS: List<Pair<Regex, String>> = listOf(
            Regex("प्रतीक्षा\\s*(?:करें|करो|कीजिए)?") to "Wait करो",
            Regex("क्षमा\\s*(?:करें|करो|कीजिए|प्रार्थी)\\s*(?:हूँ)?") to "Sorry",
            Regex("मा[फफ़]\\s*कीजिएगा") to "Sorry",
            Regex("मुझे\\s*खेद\\s*है") to "I'm sorry",
            Regex("(?:आपका\\s*)?(?:बहुत[-\\s]*बहुत\\s*)?धन्यवाद") to "Thank you",
            Regex("कृपया") to "Please",
            Regex("अविश्वसनीय") to "Unbelievable",
            Regex("आश्चर्यजनक|अद्भुत") to "Amazing",
            Regex("असंभव") to "Impossible",
            Regex("संभवतः?") to "Possible",
            Regex("कोई\\s*समस्या\\s*नहीं") to "No problem",
            Regex("समस्या(?:एं|एँ)?|कठिनाई") to "Problem",
            Regex("सहायता\\s*(?:करें|करो|कीजिए)?") to "Help करो",
            Regex("चिंता\\s*(?:मत|न)\\s*(?:करें|करो|कीजिए)") to "Tension मत लो",
            Regex("खतरनाक") to "Dangerous",
            Regex("सुरक्षित") to "Safe",
            Regex("निर्णय") to "Decision",
            Regex("योजना") to "Plan",
            Regex("प्रयास\\s*(?:करें|करो|कीजिए)?") to "Try करो",
            Regex("संपर्क\\s*(?:करें|करो|कीजिए)?") to "Contact करो",
            Regex("स्वागत\\s*है") to "Welcome है",
            Regex("अवश्य|निश्चित\\s*रूप\\s*से") to "Definitely",
            Regex("वास्तव\\s*में") to "Seriously",
            Regex("शीघ्र|तत्काल") to "जल्दी",
            Regex("तैयार\\s*हो\\s*जा(?:ओ|इए)") to "Ready हो जाओ",
            Regex("सावधान\\s*(?:रहें|रहो|रहिए)") to "Careful रहो",
            Regex("शुरू\\s*(?:करें|कीजिए)") to "Start करो",
            Regex("समाप्त\\s*(?:करें|हो\\s*गया)?") to "Finish",
            Regex("शुभकामनाएं") to "Best of luck",
            Regex("बधाई\\s*हो") to "Congrats"
        )

        private val ELDER_FEMALE_REGEX = Regex(
            """\b(grandma|grandmother|granny|nana|nani|dadi|old woman|old lady|elderly woman|aunt|auntie|mausi|chachi|bua|दादी|नानी|बुढ़ी|बूढ़ी)\b""",
            RegexOption.IGNORE_CASE
        )
        private val ELDER_MALE_REGEX = Regex(
            """\b(grandpa|grandfather|granddad|dada|nana|old man|elderly man|uncle|chacha|tau|senior|दादा|नाना|बूढ़ा|बुढ़ा)\b""",
            RegexOption.IGNORE_CASE
        )
        private val KID_GIRL_REGEX = Regex(
            """\b(little girl|young girl|baby girl|girl child|daughter|bachi|bachchi|बेटी|बच्ची|छोटी लड़की)\b""",
            RegexOption.IGNORE_CASE
        )
        private val KID_GIRL_SELF_REGEX = Regex(
            """\b(mommy|daddy|mummy|papa)\b.*\b(i am a girl|little girl|बेटी|बच्ची)\b""",
            RegexOption.IGNORE_CASE
        )
        private val KID_BOY_REGEX = Regex(
            """\b(kid|child|children|little boy|young boy|baby boy|boy child|toddler|bacha|bachcha|बच्चा|छोटा लड़का|बेटा)\b""",
            RegexOption.IGNORE_CASE
        )
        private val KID_BOY_SELF_REGEX = Regex(
            """\b(mommy|daddy|homework|playground)\b""",
            RegexOption.IGNORE_CASE
        )
        private val FEMALE_TAG_REGEX = Regex(
            """\b(woman|lady|girl|female|mom|mother|sister|miss|mrs|ms|queen|princess|sarah|emily|emma|sophia|anna|lisa|mary|rachel|maria|claire|chloe|kate|amy|julia|priya|neha|pooja|anita|kavita|maa|माँ|औरत|लड़की)\b""",
            RegexOption.IGNORE_CASE
        )
        private val MALE_TAG_REGEX = Regex(
            """\b(man|guy|boy|male|dad|father|brother|sir|boss|mr|king|prince|captain|detective|john|mike|david|alex|mark|paul|peter|sam|jack|tom|james|chris|robert|rahul|amit|raj|arjun|vikram|आदमी|लड़का)\b""",
            RegexOption.IGNORE_CASE
        )
        private val FEMALE_SELF_GRAMMAR_REGEX = Regex(
            """(i'm a girl|i am a girl|i'm a woman|my husband|my boyfriend|मैं\s+(?:जा|आ|कर|बोल|सोच|देख|रो|हँस)\s*रही|मैं\s+(?:गई|आई|हुई)|मेरी\s+शादी|लड़की\s+हूँ)""",
            RegexOption.IGNORE_CASE
        )
        private val MALE_SELF_GRAMMAR_REGEX = Regex(
            """(i'm a man|i am a man|i'm a boy|my wife|my girlfriend|मैं\s+(?:जा|आ|कर|बोल|सोच|देख|रो|हँस)\s*रहा|मैं\s+(?:गया|आया|हुआ)|लड़का\s+हूँ)""",
            RegexOption.IGNORE_CASE
        )
    }
}
