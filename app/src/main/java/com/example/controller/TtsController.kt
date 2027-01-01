package com.example.controller

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

enum class TtsStatus {
    INITIALIZING,
    READY,
    MISSING_ARABIC_VOICE,
    ERROR
}

private data class SpeechRequest(
    val text: String,
    val utteranceKey: String,
    val speechRate: Float,
    val pitch: Float,
    val slowMode: Boolean,
    val onErrorMessage: ((String) -> Unit)?
)

/**
 * Hybrid Arabic Pronunciation Reader:
 * 1. Inspects the default TTS engine — and falls back to Google Speech Services
 *    (`com.google.android.tts`) if the default engine has no *installed* Arabic voice.
 * 2. Strictly excludes voices marked `KEY_FEATURE_NOT_INSTALLED` so Android never
 *    returns SUCCESS with silent audio.
 * 3. Adds a 2.2s `onStart` watchdog on device TTS: if the engine hangs silently or
 *    errors out, it seamlessly falls back to cached/HTTPS online Arabic audio.
 * 4. Requests AudioFocus, checks muted media volume, plays via FileDescriptor,
 *    and calls MediaPlayer.start() before applying PlaybackParams speed changes.
 */
class TtsController(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val audioManager = appContext.getSystemService(AudioManager::class.java)
    private val connectivityManager = appContext.getSystemService(ConnectivityManager::class.java)

    private var tts: TextToSpeech? = null
    private var triedGoogleEngineFallback = false
    private var mediaPlayer: MediaPlayer? = null
    private var onlineJob: Job? = null
    private var ttsWatchdogJob: Job? = null
    private var focusRequest: AudioFocusRequest? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    @Volatile
    private var hasDeviceArabicVoice = false

    @Volatile
    private var deviceVoiceUsesNetwork = false

    @Volatile
    private var deviceVoiceLabel: String? = null

    @Volatile
    private var activeTtsUtteranceId: String? = null

    @Volatile
    private var isStarted = false

    @Volatile
    private var isShutDown = false

    private val utteranceRequests = ConcurrentHashMap<String, SpeechRequest>()

    private val _status = MutableStateFlow(TtsStatus.INITIALIZING)
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    private val _activeLocaleLabel = MutableStateFlow("Checking device voices...")
    val activeLocaleLabel: StateFlow<String> = _activeLocaleLabel.asStateFlow()

    private val _speakingId = MutableStateFlow<String?>(null)
    val speakingId: StateFlow<String?> = _speakingId.asStateFlow()

    private val _lastErrorDetail = MutableStateFlow<String?>(null)
    val lastErrorDetail: StateFlow<String?> = _lastErrorDetail.asStateFlow()

    private val ttsCacheDir: File
        get() = File(appContext.cacheDir, "tts_cache").apply { mkdirs() }

    private val preferredLocales = listOf(
        "ar-LY" to "Arabic (Libya)",
        "ar-TN" to "Arabic (Tunisia)",
        "ar-DZ" to "Arabic (Algeria)",
        "ar-MA" to "Arabic (Morocco)",
        "ar-EG" to "Arabic (Egypt)",
        "ar-SA" to "Arabic (Standard)",
        "ar" to "Arabic"
    )

    /**
     * Starts ConnectivityManager listener and TextToSpeech binding lazily after the first UI
     * frame has drawn so cold launch never stalls waiting on TTS Binder IPC.
     */
    fun start() {
        if (isStarted || isShutDown) return
        isStarted = true
        registerNetworkCallback()
        try {
            tts = TextToSpeech(appContext, this)
        } catch (_: Throwable) {
            updateFallbackReadiness("Voice engine unavailable")
        }
    }

    private fun registerNetworkCallback() {
        val cm = connectivityManager ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                scope.launch {
                    if (!hasDeviceArabicVoice || deviceVoiceUsesNetwork) {
                        _activeLocaleLabel.value = deviceVoiceLabel?.let { "$it (Online)" } ?: "Arabic (Online Voice)"
                        _status.value = TtsStatus.READY
                    }
                }
            }

            override fun onLost(network: Network) {
                scope.launch {
                    if (!hasDeviceArabicVoice && !isOnline()) {
                        _activeLocaleLabel.value = "No Arabic voice installed (Offline)"
                        _status.value = TtsStatus.MISSING_ARABIC_VOICE
                    }
                }
            }
        }
        runCatching {
            cm.registerDefaultNetworkCallback(callback)
            networkCallback = callback
        }
    }

    override fun onInit(initStatus: Int) {
        if (isShutDown) return
        val engine = tts
        if (initStatus != TextToSpeech.SUCCESS || engine == null) {
            if (tryBindGoogleTtsEngine()) return
            hasDeviceArabicVoice = false
            updateFallbackReadiness("Voice engine unavailable")
            return
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                if (utteranceId != null && utteranceId == activeTtsUtteranceId) {
                    ttsWatchdogJob?.cancel()
                    ttsWatchdogJob = null
                    _lastErrorDetail.value = null
                }
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId != null) utteranceRequests.remove(utteranceId)
                if (utteranceId == activeTtsUtteranceId) {
                    ttsWatchdogJob?.cancel()
                    ttsWatchdogJob = null
                    activeTtsUtteranceId = null
                    abandonAudioFocus()
                    _speakingId.value = null
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handleTtsError(utteranceId, "TTS error")
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                handleTtsError(utteranceId, "TTS error code $errorCode")
            }
        })

        val voicesResult = configureInstalledArabicVoice(engine)
        if (voicesResult) {
            return
        }

        // If default engine (e.g., Samsung/Xiaomi/Pico) lacks an installed Arabic voice,
        // try Google Speech Services before falling back to HTTPS online audio.
        if (tryBindGoogleTtsEngine()) return

        hasDeviceArabicVoice = false
        deviceVoiceLabel = null
        updateFallbackReadiness("No Arabic voice installed")
    }

    private fun tryBindGoogleTtsEngine(): Boolean {
        if (triedGoogleEngineFallback) return false
        val currentDefault = runCatching { tts?.defaultEngine }.getOrNull()
        if (currentDefault == GOOGLE_TTS_PACKAGE) return false
        triedGoogleEngineFallback = true
        return try {
            val previous = tts
            tts = TextToSpeech(appContext, this, GOOGLE_TTS_PACKAGE)
            runCatching { previous?.shutdown() }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun configureInstalledArabicVoice(engine: TextToSpeech): Boolean {
        val arabicVoices = runCatching {
            engine.voices
                ?.filter { it.locale.language.equals("ar", ignoreCase = true) }
                .orEmpty()
        }.getOrDefault(emptyList())

        // CRITICAL: exclude voices flagged KEY_FEATURE_NOT_INSTALLED — Android returns SUCCESS
        // from engine.speak() for uninstalled voices and then plays total silence!
        val installedVoices = arabicVoices.filterNot { isVoiceNotInstalled(it) }

        val chosenLocal = pickBestVoice(installedVoices, allowNetwork = false)
        val chosenNetwork = if (chosenLocal == null && isOnline()) {
            pickBestVoice(installedVoices, allowNetwork = true)
        } else {
            null
        }
        val chosenVoice = chosenLocal ?: chosenNetwork

        if (chosenVoice != null) {
            val (voice, label) = chosenVoice
            val setResult = runCatching { engine.setVoice(voice) }
                .getOrDefault(TextToSpeech.ERROR) == TextToSpeech.SUCCESS
            if (setResult) {
                hasDeviceArabicVoice = true
                deviceVoiceUsesNetwork = voice.isNetworkConnectionRequired
                deviceVoiceLabel = label
                _activeLocaleLabel.value = if (deviceVoiceUsesNetwork) "$label (Online)" else label
                _status.value = TtsStatus.READY
                return true
            }
        }

        // Legacy fallback ONLY when engine.voices didn't expose usable voice entries AND
        // isLanguageAvailable reports LANG_COUNTRY_VAR_AVAILABLE/LANG_COUNTRY_AVAILABLE/LANG_AVAILABLE
        // (never LANG_MISSING_DATA or LANG_NOT_SUPPORTED).
        if (arabicVoices.isEmpty()) {
            for ((tag, label) in preferredLocales) {
                val locale = Locale.forLanguageTag(tag)
                val result = runCatching { engine.isLanguageAvailable(locale) }
                    .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                if (result >= TextToSpeech.LANG_AVAILABLE) {
                    val status = runCatching { engine.setLanguage(locale) }
                        .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
                    if (status >= TextToSpeech.LANG_AVAILABLE) {
                        hasDeviceArabicVoice = true
                        deviceVoiceUsesNetwork = false
                        deviceVoiceLabel = label
                        _activeLocaleLabel.value = label
                        _status.value = TtsStatus.READY
                        return true
                    }
                }
            }
        }

        return false
    }

    private fun isVoiceNotInstalled(voice: Voice): Boolean {
        val features = voice.features ?: return false
        return features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
    }

    private fun pickBestVoice(
        voices: List<Voice>,
        allowNetwork: Boolean
    ): Pair<Voice, String>? {
        if (voices.isEmpty()) return null
        val pool = if (allowNetwork) voices else voices.filter { !it.isNetworkConnectionRequired }
        if (pool.isEmpty()) return null

        for ((tag, label) in preferredLocales) {
            val targetLocale = Locale.forLanguageTag(tag)
            val match = pool.firstOrNull { voice ->
                if (tag == "ar") {
                    voice.locale.language.equals("ar", ignoreCase = true)
                } else {
                    voice.locale.language.equals(targetLocale.language, ignoreCase = true) &&
                        voice.locale.country.equals(targetLocale.country, ignoreCase = true)
                }
            }
            if (match != null) return match to label
        }
        return null
    }

    private fun updateFallbackReadiness(offlineReason: String) {
        if (isOnline()) {
            _activeLocaleLabel.value = "Arabic (Online Voice)"
            _status.value = TtsStatus.READY
        } else {
            _activeLocaleLabel.value = offlineReason
            _status.value = TtsStatus.MISSING_ARABIC_VOICE
        }
    }

    private fun handleTtsError(utteranceId: String?, reason: String) {
        val req = utteranceId?.let { utteranceRequests.remove(it) }
        if (utteranceId == activeTtsUtteranceId) {
            ttsWatchdogJob?.cancel()
            ttsWatchdogJob = null
            activeTtsUtteranceId = null
        }
        if (req != null) {
            _lastErrorDetail.value = reason
            scope.launch {
                playOnlineOrCachedArabic(req)
            }
        } else {
            abandonAudioFocus()
            _speakingId.value = null
        }
    }

    fun speak(
        text: String,
        utteranceKey: String,
        speechRate: Float = 0.92f,
        pitch: Float = 1.0f,
        slowMode: Boolean = false,
        onErrorMessage: ((String) -> Unit)? = null
    ): Boolean {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return false
        if (!isStarted && !isShutDown) start()

        stopInternal()
        _lastErrorDetail.value = null

        val isMediaMuted = isMediaVolumeMuted()
        if (isMediaMuted) {
            _lastErrorDetail.value = "Media volume is 0"
            onErrorMessage?.invoke("Codka Media-ga taleefankaaga wuu dansan yahay (0%) — kor u qaad volume-ka.")
        }

        val request = SpeechRequest(
            text = cleanText,
            utteranceKey = utteranceKey,
            speechRate = speechRate.coerceIn(0.55f, 1.3f),
            pitch = pitch.coerceIn(0.75f, 1.25f),
            slowMode = slowMode,
            onErrorMessage = onErrorMessage
        )

        val engine = tts
        val canTryDeviceTts = engine != null &&
            hasDeviceArabicVoice &&
            (!deviceVoiceUsesNetwork || isOnline())

        if (canTryDeviceTts) {
            val finalRate = if (slowMode) (request.speechRate * 0.65f).coerceAtLeast(0.45f) else request.speechRate
            runCatching {
                engine!!.setSpeechRate(finalRate.coerceIn(0.45f, 1.4f))
                engine.setPitch(request.pitch)
            }

            val uid = "${utteranceKey}_${UUID.randomUUID()}"
            utteranceRequests[uid] = request
            activeTtsUtteranceId = uid
            _speakingId.value = utteranceKey
            requestAudioFocus()

            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                if (deviceVoiceUsesNetwork && isOnline()) {
                    putString(TextToSpeech.Engine.KEY_FEATURE_NETWORK_SYNTHESIS, "true")
                }
            }
            val res = runCatching {
                engine!!.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, uid)
            }.getOrDefault(TextToSpeech.ERROR)

            if (res != TextToSpeech.ERROR) {
                startTtsWatchdog(uid, request)
                return true
            }
            utteranceRequests.remove(uid)
            activeTtsUtteranceId = null
            abandonAudioFocus()
        }

        // Fall back directly to cached clip or HTTPS online Arabic audio.
        // Do NOT hard-block on ConnectivityManager — let the HTTPS call report real errors if offline.
        playOnlineOrCachedArabic(request)
        return true
    }

    private fun startTtsWatchdog(uid: String, request: SpeechRequest) {
        ttsWatchdogJob?.cancel()
        ttsWatchdogJob = scope.launch {
            delay(TTS_START_TIMEOUT_MS)
            if (activeTtsUtteranceId == uid) {
                // Device TTS accepted speak() but never started audio — switch to online fallback.
                utteranceRequests.remove(uid)
                activeTtsUtteranceId = null
                runCatching { tts?.stop() }
                abandonAudioFocus()
                _lastErrorDetail.value = "Device TTS timed out"
                playOnlineOrCachedArabic(request)
            }
        }
    }

    private fun playOnlineOrCachedArabic(request: SpeechRequest) {
        onlineJob?.cancel()
        _speakingId.value = request.utteranceKey

        onlineJob = scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    OnlineArabicAudioFetcher.fetchOrGetCached(ttsCacheDir, request.text)
                }

                when (result) {
                    is AudioFetchResult.Success -> {
                        _lastErrorDetail.value = null
                        _activeLocaleLabel.value = result.sourceLabel
                        _status.value = TtsStatus.READY
                        playAudioFile(result.file, request)
                    }
                    is AudioFetchResult.Failure -> {
                        _lastErrorDetail.value = result.reason
                        _speakingId.value = null
                        if (!isOnline()) {
                            _status.value = TtsStatus.MISSING_ARABIC_VOICE
                            _activeLocaleLabel.value = "No Arabic voice installed (Offline)"
                        }
                        request.onErrorMessage?.invoke(result.userMessage)
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _lastErrorDetail.value = "${e.javaClass.simpleName}: ${e.message.orEmpty()}".take(80)
                _speakingId.value = null
                request.onErrorMessage?.invoke("Khalad baa ka dhacay akhrinta codka Carabiga.")
            }
        }
    }

    private fun playAudioFile(file: File, request: SpeechRequest) {
        releaseMediaPlayer()
        val finalSpeed = if (request.slowMode) {
            (request.speechRate * 0.68f).coerceIn(0.55f, 1.0f)
        } else {
            request.speechRate.coerceIn(0.65f, 1.3f)
        }

        val player = MediaPlayer()
        mediaPlayer = player
        requestAudioFocus()
        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        player.setOnCompletionListener {
            abandonAudioFocus()
            _speakingId.value = null
            releaseMediaPlayer()
        }
        player.setOnErrorListener { _, what, extra ->
            _lastErrorDetail.value = "MediaPlayer ($what/$extra)"
            abandonAudioFocus()
            _speakingId.value = null
            releaseMediaPlayer()
            request.onErrorMessage?.invoke("Codka lama ciyaari karin (err $what).")
            true
        }
        player.setOnPreparedListener { mp ->
            runCatching {
                // Start BEFORE adjusting PlaybackParams — avoids silent playback on some OEMs.
                mp.start()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && abs(finalSpeed - 1.0f) > 0.06f) {
                    runCatching {
                        mp.playbackParams = PlaybackParams().setSpeed(finalSpeed)
                        if (!mp.isPlaying) mp.start()
                    }
                }
            }.onFailure { e ->
                _lastErrorDetail.value = "Start failed: ${e.javaClass.simpleName}"
                abandonAudioFocus()
                _speakingId.value = null
                releaseMediaPlayer()
                request.onErrorMessage?.invoke("Codka lama bilaabi karin.")
            }
        }
        try {
            FileInputStream(file).use { fis ->
                player.setDataSource(fis.fd)
            }
            player.prepareAsync()
        } catch (e: Exception) {
            _lastErrorDetail.value = "DataSource: ${e.javaClass.simpleName}"
            abandonAudioFocus()
            _speakingId.value = null
            releaseMediaPlayer()
            request.onErrorMessage?.invoke("Faylka codka lama furi karin.")
        }
    }

    private fun isMediaVolumeMuted(): Boolean {
        val am = audioManager ?: return false
        return runCatching {
            am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
        }.getOrDefault(false)
    }

    private fun requestAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setOnAudioFocusChangeListener { }
                    .build()
                    .also { focusRequest = it }
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
    }

    private fun isOnline(): Boolean {
        val cm = connectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun releaseMediaPlayer() {
        val mp = mediaPlayer ?: return
        mediaPlayer = null
        runCatching {
            if (mp.isPlaying) mp.stop()
        }
        runCatching {
            mp.reset()
            mp.release()
        }
    }

    private fun stopInternal() {
        ttsWatchdogJob?.cancel()
        ttsWatchdogJob = null
        activeTtsUtteranceId = null
        onlineJob?.cancel()
        onlineJob = null
        utteranceRequests.clear()
        runCatching { tts?.stop() }
        releaseMediaPlayer()
        abandonAudioFocus()
        _speakingId.value = null
    }

    fun stop() {
        stopInternal()
    }

    fun shutdown() {
        isShutDown = true
        stopInternal()
        networkCallback?.let { cb ->
            runCatching { connectivityManager?.unregisterNetworkCallback(cb) }
        }
        networkCallback = null
        scope.cancel()
        runCatching { tts?.shutdown() }
        tts = null
    }

    companion object {
        private const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"
        private const val TTS_START_TIMEOUT_MS = 2_200L
    }
}
