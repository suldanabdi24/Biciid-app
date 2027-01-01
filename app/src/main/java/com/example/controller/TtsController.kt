package com.example.controller

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

enum class TtsStatus {
    INITIALIZING,
    READY,
    MISSING_ARABIC_VOICE,
    ERROR
}

class TtsController(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private val _status = MutableStateFlow(TtsStatus.INITIALIZING)
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    private val _activeLocaleLabel = MutableStateFlow("Checking device voices...")
    val activeLocaleLabel: StateFlow<String> = _activeLocaleLabel.asStateFlow()

    private val _speakingId = MutableStateFlow<String?>(null)
    val speakingId: StateFlow<String?> = _speakingId.asStateFlow()

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (_: Exception) {
            _status.value = TtsStatus.ERROR
            _activeLocaleLabel.value = "Voice engine unavailable"
        }
    }

    override fun onInit(initStatus: Int) {
        val engine = tts
        if (initStatus != TextToSpeech.SUCCESS || engine == null) {
            _status.value = TtsStatus.ERROR
            _activeLocaleLabel.value = "Voice engine unavailable"
            return
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) {
                _speakingId.value = null
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _speakingId.value = null
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _speakingId.value = null
            }
        })

        // Prefer Tripoli/Libyan Arabic, then closest Maghrebi/North African/Arabic voices
        val preferredLocales = listOf(
            Locale.forLanguageTag("ar-LY") to "Arabic (Libya)",
            Locale.forLanguageTag("ar-TN") to "Arabic (Tunisia)",
            Locale.forLanguageTag("ar-EG") to "Arabic (Egypt)",
            Locale.forLanguageTag("ar-SA") to "Arabic (Standard)",
            Locale.forLanguageTag("ar") to "Arabic"
        )

        var selectedLocale: Locale? = null
        var selectedLabel = ""

        for ((locale, label) in preferredLocales) {
            val result = engine.isLanguageAvailable(locale)
            if (result >= TextToSpeech.LANG_AVAILABLE) {
                selectedLocale = locale
                selectedLabel = label
                break
            }
        }

        if (selectedLocale != null) {
            engine.language = selectedLocale
            _activeLocaleLabel.value = selectedLabel
            _status.value = TtsStatus.READY
        } else {
            _activeLocaleLabel.value = "No Arabic voice installed"
            _status.value = TtsStatus.MISSING_ARABIC_VOICE
        }
    }

    fun speak(
        text: String,
        utteranceKey: String,
        speechRate: Float = 0.92f,
        pitch: Float = 1.0f,
        slowMode: Boolean = false
    ): Boolean {
        val engine = tts ?: return false
        if (_status.value != TtsStatus.READY) {
            return false
        }
        val finalRate = if (slowMode) (speechRate * 0.65f).coerceAtLeast(0.45f) else speechRate
        engine.setSpeechRate(finalRate.coerceIn(0.45f, 1.4f))
        engine.setPitch(pitch.coerceIn(0.75f, 1.25f))
        engine.stop()
        _speakingId.value = utteranceKey
        val uid = "${utteranceKey}_${UUID.randomUUID()}"
        val res = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, uid)
        if (res == TextToSpeech.ERROR) {
            _speakingId.value = null
            return false
        }
        return true
    }

    fun stop() {
        tts?.stop()
        _speakingId.value = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
