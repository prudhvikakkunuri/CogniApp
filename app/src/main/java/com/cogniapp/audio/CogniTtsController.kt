package com.cogniapp.audio

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

/**
 * Controller providing calm, offline Text-to-Speech (Read Aloud) capabilities for CogniApp.
 *
 * Locked to a single default US English voice ("English (US) - Voice 24", 0-based index 23
 * in the sorted offline English voices list) with a safe [Locale.US] / [Locale.getDefault] fallback
 * if that specific voice is unavailable on the current device or emulator.
 *
 * Implements:
 * - Automatic selection of offline English (US) Voice 24 on initialization with safe language fallback.
 * - Calm speech pacing (rate = 0.88f) and gentle pitch (pitch = 0.98f).
 * - Media speech audio attributes ([AudioAttributes.USAGE_MEDIA], [AudioAttributes.CONTENT_TYPE_SPEECH])
 *   so spoken clues play reliably over the main speaker during gameplay.
 * - Queued playback if [speak] is called before [onInit] completes.
 * - Active speaking state tracking with [UtteranceProgressListener].
 * - Immediate stop and safe lifecycle cleanup.
 */
class CogniTtsController(
    private val context: Context
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var pendingTextToSpeak: String? = null

    var onSpeakingStateChanged: ((Boolean) -> Unit)? = null

    @Volatile
    private var isCurrentlySpeaking: Boolean = false

    companion object {
        const val CALM_SPEECH_RATE = 0.88f
        const val CALM_PITCH = 0.98f
        const val TARGET_VOICE_NUMBER = 24
        const val TARGET_VOICE_INDEX = TARGET_VOICE_NUMBER - 1
        const val UTTERANCE_ID = "CogniTtsUtterance"

        /**
         * Resolves "English (US) - Voice 24" (index 23 in sorted offline English voices).
         * Returns null if fewer than 24 offline English voices exist or index 23 is not en-US,
         * allowing a safe [Locale.US] fallback.
         */
        fun resolveTargetUsVoice(rawVoices: Collection<Voice>?): Voice? {
            if (rawVoices.isNullOrEmpty()) return null
            val offlineEnglishVoices = rawVoices.filter { voice ->
                voice.locale.language.equals("en", ignoreCase = true) &&
                    !voice.isNetworkConnectionRequired
            }.sortedBy { it.name }

            val candidate = offlineEnglishVoices.getOrNull(TARGET_VOICE_INDEX) ?: return null
            return if (candidate.locale.country.equals("US", ignoreCase = true)) {
                candidate
            } else {
                null
            }
        }
    }

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {
            tts = null
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            try {
                // Configure media speech audio attributes so clues play reliably over the main speaker
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
                tts?.setAudioAttributes(audioAttributes)

                // Apply safe Locale.US first, falling back to device default if en-US data is missing
                val langResult = tts?.setLanguage(Locale.US)
                if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                    langResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    tts?.setLanguage(Locale.getDefault())
                }

                tts?.setSpeechRate(CALM_SPEECH_RATE)
                tts?.setPitch(CALM_PITCH)

                // Lock to English (US) - Voice 24 if available on device; otherwise keep Locale.US fallback
                val targetVoice = resolveTargetUsVoice(tts?.voices)
                if (targetVoice != null) {
                    tts?.voice = targetVoice
                }

                // Track utterance progress for Read Aloud button states
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isCurrentlySpeaking = true
                        onSpeakingStateChanged?.invoke(true)
                    }

                    override fun onDone(utteranceId: String?) {
                        isCurrentlySpeaking = false
                        onSpeakingStateChanged?.invoke(false)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        isCurrentlySpeaking = false
                        onSpeakingStateChanged?.invoke(false)
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        isCurrentlySpeaking = false
                        onSpeakingStateChanged?.invoke(false)
                    }
                })
            } catch (_: Exception) {}

            // Play any speech queued before initialization finished
            pendingTextToSpeak?.let { text ->
                pendingTextToSpeak = null
                speak(text)
            }
        }
    }

    /**
     * Speaks the given text using the configured single en-US voice and calm speech rate.
     * Queues the utterance if called before [onInit] completes.
     */
    fun speak(text: String) {
        if (text.isBlank()) return
        if (!isInitialized || tts == null) {
            pendingTextToSpeak = text
            return
        }
        try {
            val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
            if (result == TextToSpeech.ERROR) {
                isCurrentlySpeaking = false
                onSpeakingStateChanged?.invoke(false)
            }
        } catch (_: Exception) {
            isCurrentlySpeaking = false
            onSpeakingStateChanged?.invoke(false)
        }
    }

    /**
     * Whether TTS is currently playing audio.
     */
    fun isSpeaking(): Boolean = isCurrentlySpeaking

    /**
     * Stops current speech playback immediately.
     */
    fun stop() {
        pendingTextToSpeak = null
        try {
            tts?.stop()
        } catch (_: Exception) {}
        isCurrentlySpeaking = false
        onSpeakingStateChanged?.invoke(false)
    }

    /**
     * Releases TTS resources on component destruction.
     */
    fun shutdown() {
        pendingTextToSpeak = null
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
        isInitialized = false
        isCurrentlySpeaking = false
    }
}
