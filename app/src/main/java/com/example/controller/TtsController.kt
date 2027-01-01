package com.example.controller

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.ConnectivityManager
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.net.ssl.HttpsURLConnection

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
 * 1. Uses on-device Arabic TTS (preferring ar-LY → ar-TN → ar-DZ → ar-MA → ar-EG → ar-SA → ar,
 *    local voices first and network voices when online).
 * 2. Automatically falls back to HTTPS online Arabic audio playback (cached locally in
 *    cacheDir/tts_cache/ for future offline replay) whenever device TTS is missing, uninitialized,
 *    or errors out at runtime.
 */
class TtsController(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var onlineJob: Job? = null

    @Volatile
    private var hasDeviceArabicVoice = false

    @Volatile
    private var deviceVoiceUsesNetwork = false

    private val utteranceRequests = ConcurrentHashMap<String, SpeechRequest>()

    private val _status = MutableStateFlow(TtsStatus.INITIALIZING)
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    private val _activeLocaleLabel = MutableStateFlow("Checking device voices...")
    val activeLocaleLabel: StateFlow<String> = _activeLocaleLabel.asStateFlow()

    private val _speakingId = MutableStateFlow<String?>(null)
    val speakingId: StateFlow<String?> = _speakingId.asStateFlow()

    private val ttsCacheDir: File
        get() = File(appContext.cacheDir, "tts_cache").apply { mkdirs() }

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (_: Exception) {
            updateFallbackReadiness("Voice engine unavailable")
        }
    }

    override fun onInit(initStatus: Int) {
        val engine = tts
        if (initStatus != TextToSpeech.SUCCESS || engine == null) {
            hasDeviceArabicVoice = false
            updateFallbackReadiness("Voice engine unavailable")
            return
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) {
                if (utteranceId != null) utteranceRequests.remove(utteranceId)
                _speakingId.value = null
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                handleTtsError(utteranceId)
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                handleTtsError(utteranceId)
            }
        })

        val preferredLocales = listOf(
            "ar-LY" to "Arabic (Libya)",
            "ar-TN" to "Arabic (Tunisia)",
            "ar-DZ" to "Arabic (Algeria)",
            "ar-MA" to "Arabic (Morocco)",
            "ar-EG" to "Arabic (Egypt)",
            "ar-SA" to "Arabic (Standard)",
            "ar" to "Arabic"
        )

        // First inspect installed/network voices directly (works even when isLanguageAvailable lies).
        val chosenVoice: Pair<Voice, String>? = runCatching {
            val arabicVoices = engine.voices
                ?.filter { it.locale.language.equals("ar", ignoreCase = true) }
                .orEmpty()
            pickBestVoice(arabicVoices, preferredLocales, allowNetwork = isOnline())
                ?: pickBestVoice(arabicVoices, preferredLocales, allowNetwork = true)
        }.getOrNull()

        if (chosenVoice != null) {
            val (voice, label) = chosenVoice
            val setResult = runCatching { engine.voice = voice }.isSuccess
            if (setResult) {
                hasDeviceArabicVoice = true
                deviceVoiceUsesNetwork = voice.isNetworkConnectionRequired
                _activeLocaleLabel.value = if (deviceVoiceUsesNetwork) "$label (Online)" else label
                _status.value = TtsStatus.READY
                return
            }
        }

        // Legacy fallback using isLanguageAvailable
        for ((tag, label) in preferredLocales) {
            val locale = Locale.forLanguageTag(tag)
            val result = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (result >= TextToSpeech.LANG_AVAILABLE) {
                engine.language = locale
                hasDeviceArabicVoice = true
                deviceVoiceUsesNetwork = false
                _activeLocaleLabel.value = label
                _status.value = TtsStatus.READY
                return
            }
        }

        hasDeviceArabicVoice = false
        updateFallbackReadiness("No Arabic voice installed")
    }

    private fun pickBestVoice(
        voices: List<Voice>,
        preferredLocales: List<Pair<String, String>>,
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

    private fun handleTtsError(utteranceId: String?) {
        val req = utteranceId?.let { utteranceRequests.remove(it) }
        if (req != null) {
            // Seamlessly fall back to cached or HTTPS Arabic audio on the main coroutine scope.
            scope.launch {
                playOnlineOrCachedArabic(req)
            }
        } else {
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

        stopInternal()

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
            engine!!.setSpeechRate(finalRate.coerceIn(0.45f, 1.4f))
            engine.setPitch(request.pitch)

            val uid = "${utteranceKey}_${UUID.randomUUID()}"
            utteranceRequests[uid] = request
            _speakingId.value = utteranceKey

            val params = Bundle().apply {
                if (isOnline()) {
                    putString(TextToSpeech.Engine.KEY_FEATURE_NETWORK_SYNTHESIS, "true")
                }
            }
            val res = runCatching {
                engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, params, uid)
            }.getOrDefault(TextToSpeech.ERROR)

            if (res != TextToSpeech.ERROR) {
                return true
            }
            utteranceRequests.remove(uid)
        }

        // Fall back to cached MP3 or HTTPS online Arabic reader
        val cached = cacheFileFor(cleanText)
        if (cached.isFile && cached.length() > 0L) {
            _status.value = TtsStatus.READY
            playOnlineOrCachedArabic(request)
            return true
        }
        if (isOnline()) {
            _activeLocaleLabel.value = "Arabic (Online Voice)"
            _status.value = TtsStatus.READY
            playOnlineOrCachedArabic(request)
            return true
        }

        _speakingId.value = null
        onErrorMessage?.invoke("Codka Carabiga offline kuma jiro — internet-ka shid si aad toos u maqasho.")
        return false
    }

    private fun playOnlineOrCachedArabic(request: SpeechRequest) {
        onlineJob?.cancel()
        _speakingId.value = request.utteranceKey

        onlineJob = scope.launch {
            try {
                val audioFile = withContext(Dispatchers.IO) {
                    val target = cacheFileFor(request.text)
                    if (target.isFile && target.length() > 0L) {
                        target.setLastModified(System.currentTimeMillis())
                        return@withContext target
                    }
                    if (!isOnline()) return@withContext null
                    downloadOnlineArabicAudio(request.text, target)
                }

                if (audioFile == null || !audioFile.isFile || audioFile.length() == 0L) {
                    _speakingId.value = null
                    val msg = if (isOnline()) {
                        "Codka Carabiga online hadda lama heli karo. Mar kale isku day."
                    } else {
                        "Internet-ka shid si aad u maqasho codka Carabiga."
                    }
                    request.onErrorMessage?.invoke(msg)
                    return@launch
                }

                _activeLocaleLabel.value = "Arabic (Online Voice)"
                _status.value = TtsStatus.READY
                playAudioFile(audioFile, request)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                _speakingId.value = null
                request.onErrorMessage?.invoke("Khalad baa ka dhacay akhrinta codka Carabiga.")
            }
        }
    }

    private fun downloadOnlineArabicAudio(text: String, destFile: File): File? {
        val clipped = text.take(180)
        val encoded = URLEncoder.encode(clipped, "UTF-8")
        val urlStr = "https://translate.googleapis.com/translate_tts?ie=UTF-8&client=tw-ob&tl=ar&q=$encoded"
        val tmpFile = File(ttsCacheDir, "${destFile.name}.part")
        tmpFile.delete()

        val conn = (URL(urlStr).openConnection() as? HttpsURLConnection) ?: return null
        return try {
            conn.connectTimeout = 8_000
            conn.readTimeout = 12_000
            conn.instanceFollowRedirects = true
            conn.setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Mobile Safari/537.36"
            )
            conn.setRequestProperty("Accept", "audio/mpeg, audio/*;q=0.9")

            if (conn.responseCode !in 200..299) return null
            val contentType = conn.contentType.orEmpty().lowercase(Locale.ROOT)
            if (contentType.isNotBlank() && !contentType.contains("audio") && !contentType.contains("octet-stream")) {
                return null
            }

            conn.inputStream.use { input ->
                FileOutputStream(tmpFile).use { output ->
                    val buffer = ByteArray(8 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > MAX_AUDIO_BYTES) return null
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            }

            if (tmpFile.length() < 256L) {
                tmpFile.delete()
                return null
            }
            if (!tmpFile.renameTo(destFile)) {
                tmpFile.copyTo(destFile, overwrite = true)
                tmpFile.delete()
            }
            pruneAudioCacheIfNeeded()
            destFile
        } catch (_: Exception) {
            tmpFile.delete()
            null
        } finally {
            conn.disconnect()
        }
    }

    private fun playAudioFile(file: File, request: SpeechRequest) {
        releaseMediaPlayer()
        val finalSpeed = if (request.slowMode) {
            (request.speechRate * 0.68f).coerceIn(0.5f, 1.0f)
        } else {
            request.speechRate.coerceIn(0.6f, 1.35f)
        }

        val player = MediaPlayer()
        mediaPlayer = player
        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        player.setOnCompletionListener {
            _speakingId.value = null
            releaseMediaPlayer()
        }
        player.setOnErrorListener { _, _, _ ->
            _speakingId.value = null
            releaseMediaPlayer()
            request.onErrorMessage?.invoke("Codka lama ciyaari karin.")
            true
        }
        player.setOnPreparedListener { mp ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                runCatching {
                    mp.playbackParams = PlaybackParams().setSpeed(finalSpeed)
                }
            }
            mp.start()
        }
        try {
            player.setDataSource(file.absolutePath)
            player.prepareAsync()
        } catch (_: Exception) {
            _speakingId.value = null
            releaseMediaPlayer()
            request.onErrorMessage?.invoke("Faylka codka lama furi karin.")
        }
    }

    private fun cacheFileFor(text: String): File {
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return File(ttsCacheDir, "$hash.mp3")
    }

    private fun pruneAudioCacheIfNeeded() {
        runCatching {
            val files = ttsCacheDir.listFiles()
                ?.filter { it.isFile && it.name.endsWith(".mp3") }
                ?.sortedBy { it.lastModified() }
                .orEmpty()
            var totalBytes = files.sumOf { it.length() }
            var remaining = files.size
            for (file in files) {
                if (remaining <= MAX_CACHED_FILES && totalBytes <= MAX_CACHE_BYTES) break
                totalBytes -= file.length()
                remaining -= 1
                file.delete()
            }
        }
    }

    private fun isOnline(): Boolean {
        val cm = appContext.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun releaseMediaPlayer() {
        val mp = mediaPlayer ?: return
        mediaPlayer = null
        runCatching {
            mp.reset()
            mp.release()
        }
    }

    private fun stopInternal() {
        onlineJob?.cancel()
        onlineJob = null
        utteranceRequests.clear()
        runCatching { tts?.stop() }
        releaseMediaPlayer()
        _speakingId.value = null
    }

    fun stop() {
        stopInternal()
    }

    fun shutdown() {
        stopInternal()
        scope.cancel()
        runCatching { tts?.shutdown() }
        tts = null
    }

    companion object {
        private const val MAX_AUDIO_BYTES = 2L * 1024L * 1024L
        private const val MAX_CACHE_BYTES = 10L * 1024L * 1024L
        private const val MAX_CACHED_FILES = 120
    }
}
