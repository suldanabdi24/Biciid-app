package com.example.controller

import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale
import javax.net.ssl.HttpsURLConnection

sealed interface AudioFetchResult {
    data class Success(val file: File, val fromCache: Boolean, val sourceLabel: String) : AudioFetchResult
    data class Failure(val reason: String, val userMessage: String) : AudioFetchResult
}

/**
 * Downloads and caches Arabic TTS MP3 clips over strict HTTPS.
 * Strips diacritics before querying so short-vowel marks don't break online readers,
 * validates that responses are actual audio bytes (not HTML/JSON error pages), and
 * atomically caches clips in cacheDir/tts_cache/ for future offline replay.
 */
object OnlineArabicAudioFetcher {

    private val DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u0640]")
    private val MULTI_SPACE_REGEX = Regex("\\s+")

    private const val MAX_AUDIO_BYTES = 2L * 1024L * 1024L
    private const val MAX_CACHE_BYTES = 12L * 1024L * 1024L
    private const val MAX_CACHED_FILES = 140
    private const val MAX_REDIRECTS = 3
    private const val CONNECT_TIMEOUT_MS = 6_000
    private const val READ_TIMEOUT_MS = 10_000

    private val ALLOWED_HOSTS = setOf(
        "translate.google.com",
        "translate.googleapis.com"
    )

    internal fun normalizeForSpeech(rawText: String): String {
        val stripped = rawText
            .replace(DIACRITICS_REGEX, "")
            .replace(MULTI_SPACE_REGEX, " ")
            .trim()
        if (stripped.length <= 180) return stripped
        val cut = stripped.lastIndexOf(' ', startIndex = 180)
        return if (cut > 40) stripped.substring(0, cut).trim() else stripped.take(180)
    }

    internal fun cacheFileFor(cacheDir: File, normalizedText: String): File {
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(normalizedText.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return File(cacheDir, "$hash.mp3")
    }

    internal fun hasCachedClip(cacheDir: File, rawText: String): Boolean {
        val normalized = normalizeForSpeech(rawText)
        if (normalized.isEmpty()) return false
        val file = cacheFileFor(cacheDir, normalized)
        return file.isFile && file.length() >= 256L
    }

    internal fun isLikelyAudioPayload(
        headerBytes: ByteArray,
        headerLength: Int,
        totalBytes: Long,
        contentType: String
    ): Boolean {
        if (totalBytes < 256L || headerLength < 4) return false
        val lowerType = contentType.lowercase(Locale.ROOT)
        if (lowerType.contains("text/html") || lowerType.contains("application/json") || lowerType.contains("text/plain")) {
            return false
        }
        // Reject obvious HTML/JSON payloads even if Content-Type is missing or misconfigured.
        val head = String(headerBytes, 0, minOf(headerLength, 32), Charsets.ISO_8859_1).trimStart().lowercase(Locale.ROOT)
        if (head.startsWith("<!doc") || head.startsWith("<html") || head.startsWith("{") || head.startsWith("[")) {
            return false
        }
        val isMp3Id3 = headerBytes[0] == 'I'.code.toByte() && headerBytes[1] == 'D'.code.toByte() && headerBytes[2] == '3'.code.toByte()
        val isMp3Frame = (headerBytes[0].toInt() and 0xFF) == 0xFF && (headerBytes[1].toInt() and 0xE0) == 0xE0
        val isOgg = headerBytes[0] == 'O'.code.toByte() && headerBytes[1] == 'g'.code.toByte() && headerBytes[2] == 'g'.code.toByte() && headerBytes[3] == 'S'.code.toByte()
        val isRiff = headerBytes[0] == 'R'.code.toByte() && headerBytes[1] == 'I'.code.toByte() && headerBytes[2] == 'F'.code.toByte() && headerBytes[3] == 'F'.code.toByte()
        if (isMp3Id3 || isMp3Frame || isOgg || isRiff) return true
        return lowerType.contains("audio")
    }

    private data class TtsEndpoint(
        val url: String,
        val label: String,
        val referer: String? = "https://translate.google.com/"
    )

    private fun buildEndpoints(encodedText: String): List<TtsEndpoint> = listOf(
        TtsEndpoint(
            url = "https://translate.google.com/translate_tts?ie=UTF-8&client=tw-ob&tl=ar&q=$encodedText",
            label = "Online Arabic (Google)"
        ),
        TtsEndpoint(
            url = "https://translate.googleapis.com/translate_tts?ie=UTF-8&client=tw-ob&tl=ar&q=$encodedText",
            label = "Online Arabic (Google API)"
        ),
        TtsEndpoint(
            url = "https://translate.googleapis.com/translate_tts?ie=UTF-8&client=gtx&tl=ar&q=$encodedText",
            label = "Online Arabic (GTX)"
        ),
        TtsEndpoint(
            url = "https://translate.google.com/translate_tts?ie=UTF-8&client=gtx&tl=ar&ttsspeed=0.9&q=$encodedText",
            label = "Online Arabic (Google GTX)"
        )
    )

    fun fetchOrGetCached(cacheDir: File, rawText: String): AudioFetchResult {
        cacheDir.mkdirs()
        val normalized = normalizeForSpeech(rawText)
        if (normalized.isEmpty()) {
            return AudioFetchResult.Failure("Empty text", "Ma jiro qoraal Carabi ah oo la akhriyo.")
        }

        val destFile = cacheFileFor(cacheDir, normalized)
        if (destFile.isFile && destFile.length() >= 256L) {
            destFile.setLastModified(System.currentTimeMillis())
            return AudioFetchResult.Success(destFile, fromCache = true, sourceLabel = "Arabic (Cached Audio)")
        }

        val encoded = URLEncoder.encode(normalized, "UTF-8")
        val endpoints = buildEndpoints(encoded)
        var lastReason = "Unknown error"

        for (endpoint in endpoints) {
            when (val attempt = downloadSingleEndpoint(endpoint, cacheDir, destFile)) {
                is AudioFetchResult.Success -> {
                    pruneCacheIfNeeded(cacheDir)
                    return attempt
                }
                is AudioFetchResult.Failure -> {
                    lastReason = attempt.reason
                }
            }
        }

        val friendly = when {
            lastReason.contains("UnknownHost", ignoreCase = true) ||
                lastReason.contains("No address", ignoreCase = true) ->
                "Internet ma jiro — shid Wi-Fi ama Data ama soo deji codka Carabiga Dejinta."
            lastReason.contains("403") || lastReason.contains("429") ->
                "Adeegga codka online wuu xaddiday ($lastReason). Ka soo deji codka Carabiga Dejinta."
            else ->
                "Codka online lama heli karin ($lastReason). Ka soo deji codka Carabiga Dejinta."
        }
        return AudioFetchResult.Failure(lastReason, friendly)
    }

    private fun downloadSingleEndpoint(
        endpoint: TtsEndpoint,
        cacheDir: File,
        destFile: File
    ): AudioFetchResult {
        val tmpFile = File(cacheDir, "${destFile.name}.part")
        tmpFile.delete()

        var currentUrl = endpoint.url
        var conn: HttpsURLConnection? = null
        return try {
            for (redirects in 0..MAX_REDIRECTS) {
                val parsed = URL(currentUrl)
                if (!parsed.protocol.equals("https", ignoreCase = true) || parsed.host.lowercase(Locale.ROOT) !in ALLOWED_HOSTS) {
                    return AudioFetchResult.Failure("Blocked host: ${parsed.host}", "Xiriirka codka lama oggola.")
                }

                conn?.disconnect()
                val connection = (parsed.openConnection() as? HttpsURLConnection)
                    ?: return AudioFetchResult.Failure("Not HTTPS", "Xiriir ammaan ah lama furin.")
                conn = connection
                connection.connectTimeout = CONNECT_TIMEOUT_MS
                connection.readTimeout = READ_TIMEOUT_MS
                connection.instanceFollowRedirects = false
                connection.setRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                )
                connection.setRequestProperty("Accept", "audio/mpeg, audio/*;q=0.9, */*;q=0.5")
                if (endpoint.referer != null) {
                    connection.setRequestProperty("Referer", endpoint.referer)
                }

                val code = connection.responseCode
                if (code in 300..399) {
                    val location = connection.getHeaderField("Location")
                    if (location.isNullOrBlank() || redirects >= MAX_REDIRECTS) {
                        return AudioFetchResult.Failure("HTTP $code redirect", "Xiriirka codka wuu wareegay.")
                    }
                    currentUrl = URL(parsed, location).toString()
                    continue
                }
                if (code !in 200..299) {
                    return AudioFetchResult.Failure("HTTP $code", "Codka online ma soo bixin (HTTP $code).")
                }

                val contentType = connection.contentType.orEmpty()
                val headerSample = ByteArray(64)
                var headerSampleLen = 0
                var total = 0L

                connection.inputStream.use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            if (headerSampleLen < headerSample.size) {
                                val toCopy = minOf(read, headerSample.size - headerSampleLen)
                                System.arraycopy(buffer, 0, headerSample, headerSampleLen, toCopy)
                                headerSampleLen += toCopy
                            }
                            total += read
                            if (total > MAX_AUDIO_BYTES) {
                                return AudioFetchResult.Failure("Audio too large", "Faylka codka aad buu u weyn yahay.")
                            }
                            output.write(buffer, 0, read)
                        }
                        output.flush()
                    }
                }

                if (!isLikelyAudioPayload(headerSample, headerSampleLen, total, contentType)) {
                    tmpFile.delete()
                    return AudioFetchResult.Failure(
                        "Invalid audio (${contentType.ifBlank { "empty" }})",
                        "Jawaab cod ah lagama helin adeegga."
                    )
                }

                if (!tmpFile.renameTo(destFile)) {
                    tmpFile.copyTo(destFile, overwrite = true)
                    tmpFile.delete()
                }
                return AudioFetchResult.Success(destFile, fromCache = false, sourceLabel = endpoint.label)
            }
            AudioFetchResult.Failure("Too many redirects", "Xiriirka codka wuu wareegay.")
        } catch (e: Exception) {
            tmpFile.delete()
            val detail = "${e.javaClass.simpleName}: ${e.message.orEmpty()}".take(80)
            AudioFetchResult.Failure(detail, "Khalad shabakad ah ayaa dhacay.")
        } finally {
            conn?.disconnect()
        }
    }

    private fun pruneCacheIfNeeded(cacheDir: File) {
        runCatching {
            val files = cacheDir.listFiles()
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
}
