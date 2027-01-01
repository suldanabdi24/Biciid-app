package com.example.data.phrases

import com.example.model.Lesson
import com.example.model.PhraseEntry
import com.example.model.WordToken

private val HARAKAT_REGEX = Regex("[\u064B-\u065F\u0670\u0640]")

internal fun stripArabicTashkeel(input: String): String =
    input.replace(HARAKAT_REGEX, "").trim()

internal data class RawPhrase(
    val ar: String,
    val tr: String,
    val so: String,
    val en: String,
    val tip: String = ""
)

internal fun buildBankLesson(
    lessonId: String,
    levelId: Int,
    order: Int,
    category: String,
    titleSomali: String,
    titleArabic: String,
    description: String,
    teacherIntro: String,
    rawPhrases: List<RawPhrase>
): Lesson {
    val phrases = rawPhrases.mapIndexed { idx, raw ->
        val plain = stripArabicTashkeel(raw.ar)
        val arWords = plain.replace(Regex("[؟،,.!؛:]"), " ").split(Regex("\\s+")).filter { it.isNotBlank() }
        val trWords = raw.tr.replace(Regex("[?,!.]"), " ").split(Regex("\\s+")).filter { it.isNotBlank() }
        val tokens = if (arWords.size == 1) {
            listOf(WordToken(arWords[0], raw.tr, raw.so, raw.en))
        } else {
            arWords.take(5).mapIndexed { wIdx, word ->
                val trPart = trWords.getOrNull(wIdx) ?: raw.tr
                WordToken(word, trPart, if (wIdx == 0) raw.so else raw.en, if (wIdx == 0) category else "")
            }
        }
        PhraseEntry(
            id = "p_${lessonId}_${idx + 1}",
            levelId = levelId,
            lessonId = lessonId,
            category = category,
            arabicTashkeel = raw.ar,
            arabicPlain = plain,
            transliteration = raw.tr,
            somali = raw.so,
            literalMeaning = raw.en,
            teacherTip = raw.tip.ifBlank { "Tripoli tip: '$plain' — $category (${raw.en})." },
            tokens = tokens,
            isCognate = raw.tip.contains("Soomaali", ignoreCase = true) || raw.tip.contains("cognate", ignoreCase = true)
        )
    }
    return Lesson(
        id = lessonId,
        levelId = levelId,
        order = order,
        titleSomali = titleSomali,
        titleArabic = titleArabic,
        description = description,
        teacherIntro = teacherIntro,
        phrases = phrases
    )
}
