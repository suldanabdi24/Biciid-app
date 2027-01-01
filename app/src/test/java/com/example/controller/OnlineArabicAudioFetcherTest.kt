package com.example.controller

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class OnlineArabicAudioFetcherTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun normalizeForSpeech_stripsDiacriticsAndCollapsesWhitespace() {
        val raw = "  أَهْلَيْنْ   وَسَهْلَيْنْ\u0640!  "
        val normalized = OnlineArabicAudioFetcher.normalizeForSpeech(raw)
        assertEquals("أهلين وسهلين!", normalized)
    }

    @Test
    fun normalizeForSpeech_clipsLongTextAtWordBoundary() {
        val longPhrase = List(40) { "مرحبا" }.joinToString(" ")
        val normalized = OnlineArabicAudioFetcher.normalizeForSpeech(longPhrase)
        assertTrue(normalized.length <= 180)
        assertFalse(normalized.endsWith(" "))
    }

    @Test
    fun cacheFileFor_sharesKeyAcrossTashkeelAndPlainVariants() {
        val dir = tempFolder.newFolder("tts_cache")
        val plain = OnlineArabicAudioFetcher.normalizeForSpeech("شنو جوك اليوم")
        val tashkeel = OnlineArabicAudioFetcher.normalizeForSpeech("شِنُو جَوَّكْ اليَوْمْ")
        assertEquals(
            OnlineArabicAudioFetcher.cacheFileFor(dir, plain).name,
            OnlineArabicAudioFetcher.cacheFileFor(dir, tashkeel).name
        )
        assertNotEquals(
            OnlineArabicAudioFetcher.cacheFileFor(dir, plain).name,
            OnlineArabicAudioFetcher.cacheFileFor(dir, "بالسلامة").name
        )
    }

    @Test
    fun isLikelyAudioPayload_acceptsMp3Id3AndFrameHeaders() {
        val id3 = ByteArray(16).apply {
            this[0] = 'I'.code.toByte()
            this[1] = 'D'.code.toByte()
            this[2] = '3'.code.toByte()
        }
        assertTrue(OnlineArabicAudioFetcher.isLikelyAudioPayload(id3, id3.size, 2048L, "audio/mpeg"))

        val frame = ByteArray(16).apply {
            this[0] = 0xFF.toByte()
            this[1] = 0xF3.toByte()
        }
        assertTrue(OnlineArabicAudioFetcher.isLikelyAudioPayload(frame, frame.size, 1024L, "application/octet-stream"))
    }

    @Test
    fun isLikelyAudioPayload_rejectsHtmlJsonAndTinyResponses() {
        val html = "<!DOCTYPE html><html>blocked</html>".toByteArray(Charsets.ISO_8859_1)
        assertFalse(OnlineArabicAudioFetcher.isLikelyAudioPayload(html, html.size, 4096L, "audio/mpeg"))
        assertFalse(OnlineArabicAudioFetcher.isLikelyAudioPayload(html, html.size, 4096L, "text/html"))

        val json = """{"error":"forbidden"}""".toByteArray(Charsets.ISO_8859_1)
        assertFalse(OnlineArabicAudioFetcher.isLikelyAudioPayload(json, json.size, 1024L, "application/json"))

        val tiny = byteArrayOf('I'.code.toByte(), 'D'.code.toByte(), '3'.code.toByte(), 0)
        assertFalse(OnlineArabicAudioFetcher.isLikelyAudioPayload(tiny, tiny.size, 128L, "audio/mpeg"))
    }
}
