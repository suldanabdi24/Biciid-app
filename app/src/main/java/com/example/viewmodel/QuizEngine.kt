package com.example.viewmodel

import com.example.data.CurriculumRepository
import com.example.model.PhraseEntry
import com.example.model.QuizMode
import com.example.model.QuizQuestion
import kotlin.random.Random

object QuizEngine {

    fun generateQuestions(
        mode: QuizMode,
        levelFilter: Int?, // null means all levels
        count: Int = if (mode == QuizMode.SPEED_DRILL) 20 else 8
    ): List<QuizQuestion> {
        val pool = if (levelFilter != null) {
            CurriculumRepository.allPhrases.filter { it.levelId == levelFilter }
        } else {
            CurriculumRepository.allPhrases
        }
        if (pool.isEmpty()) return emptyList()

        val allPool = CurriculumRepository.allPhrases
        val effectiveCount = count.coerceAtMost(pool.size)
        val selected = when (mode) {
            QuizMode.SENTENCE_BUILDER -> pool.filter { it.arabicPlain.split(" ").size in 2..6 }
                .ifEmpty { pool }
                .shuffled(Random)
                .take(effectiveCount)
            else -> pool.shuffled(Random).take(effectiveCount)
        }

        return selected.mapIndexed { idx, phrase ->
            when (mode) {
                QuizMode.MULTIPLE_CHOICE -> buildMcq(idx, phrase, allPool, mode, reverse = idx % 2 == 1)
                QuizMode.LISTENING -> buildListening(idx, phrase, allPool)
                QuizMode.SENTENCE_BUILDER -> buildSentenceBuilder(idx, phrase)
                QuizMode.SPEED_DRILL -> buildMcq(idx, phrase, allPool, mode, reverse = false)
            }
        }
    }

    private fun buildMcq(
        index: Int,
        phrase: PhraseEntry,
        allPool: List<PhraseEntry>,
        mode: QuizMode,
        reverse: Boolean
    ): QuizQuestion {
        val distractors = allPool
            .filter { it.id != phrase.id }
            .shuffled(Random)
            .take(3)

        val candidates = (distractors + phrase).shuffled(Random)
        val correctIndex = candidates.indexOfFirst { it.id == phrase.id }.coerceAtLeast(0)

        return if (reverse) {
            QuizQuestion(
                id = "q_${mode.name}_$index",
                phrase = phrase,
                mode = mode,
                promptText = phrase.somali,
                options = candidates.map { "${it.arabicPlain}\n${it.transliteration}" },
                correctIndex = correctIndex
            )
        } else {
            QuizQuestion(
                id = "q_${mode.name}_$index",
                phrase = phrase,
                mode = mode,
                promptText = phrase.arabicTashkeel,
                options = candidates.map { it.somali },
                correctIndex = correctIndex
            )
        }
    }

    private fun buildListening(
        index: Int,
        phrase: PhraseEntry,
        allPool: List<PhraseEntry>
    ): QuizQuestion {
        val distractors = allPool
            .filter { it.id != phrase.id }
            .shuffled(Random)
            .take(3)
        val candidates = (distractors + phrase).shuffled(Random)
        val correctIndex = candidates.indexOfFirst { it.id == phrase.id }.coerceAtLeast(0)

        return QuizQuestion(
            id = "q_listen_$index",
            phrase = phrase,
            mode = QuizMode.LISTENING,
            promptText = "Dhageyso codka oo dooro macnaha saxda ah",
            options = candidates.map { it.somali },
            correctIndex = correctIndex
        )
    }

    private fun buildSentenceBuilder(
        index: Int,
        phrase: PhraseEntry
    ): QuizQuestion {
        val cleanedWords = phrase.arabicPlain
            .replace("؟", "")
            .replace("،", "")
            .replace("!", "")
            .replace(".", "")
            .split(" ")
            .filter { it.isNotBlank() }

        val shuffled = cleanedWords.shuffled(Random).let { attempt ->
            if (attempt == cleanedWords && cleanedWords.size > 1) attempt.reversed() else attempt
        }

        return QuizQuestion(
            id = "q_build_$index",
            phrase = phrase,
            mode = QuizMode.SENTENCE_BUILDER,
            promptText = phrase.somali,
            shuffledWords = shuffled,
            expectedWords = cleanedWords
        )
    }
}
