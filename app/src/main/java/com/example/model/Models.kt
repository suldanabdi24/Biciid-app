package com.example.model

enum class ThemeMode(val label: String) {
    SYSTEM("Auto"),
    LIGHT("Day"),
    DARK("Dark")
}

enum class AccentPalette(val label: String, val somaliLabel: String) {
    SAHARA_TEAL("Badda", "Badda & Ciidda"),
    MEDITERRANEAN_BLUE("Buluug", "Buluugga Badda"),
    OASIS_EMERALD("Cagaar", "Cagaarka Beeraha"),
    AMBER_SUN("Dahab", "Qorraxda Dahabiga")
}

enum class CardMastery(val code: Int, val somaliLabel: String) {
    NEW(0, "Cusub"),
    LEARNING(1, "Barasho"),
    MASTERED(2, "La Bartay");

    companion object {
        fun fromCode(code: Int): CardMastery = entries.firstOrNull { it.code == code } ?: NEW
    }
}

enum class QuizMode(val title: String, val somaliSubtitle: String) {
    MULTIPLE_CHOICE("Imtixaan Doorasho", "Dooro jawaabta saxda ah"),
    LISTENING("Imtixaan Dhageysi", "Dhageyso codka oo faham"),
    SENTENCE_BUILDER("Isku-xirka Erayada", "Dhis jumlad Liibiyaan ah"),
    SPEED_DRILL("Tartan 60 Ilbiriqsi", "Jawaab degdeg ah XP badan")
}

enum class FlashcardFilter(val label: String) {
    ALL("Dhammaan"),
    REVIEW_NEEDED("Dib-u-eegis"),
    MASTERED("La Bartay"),
    BOOKMARKED("Keydsan")
}

data class UserProfile(
    val name: String = "",
    val age: String = "",
    val avatarPath: String = "",
    val avatarVersion: Long = 0L,
    val locationLabel: String = "",
    val isOnboarded: Boolean = false
)

data class CustomNoteEntry(
    val id: String,
    val arabic: String,
    val transliteration: String,
    val somali: String,
    val createdAt: Long
)

data class WordToken(
    val arabic: String,
    val transliteration: String,
    val somaliMeaning: String,
    val grammarNote: String = ""
)

data class PhraseEntry(
    val id: String,
    val levelId: Int,
    val lessonId: String,
    val category: String,
    val arabicTashkeel: String,
    val arabicPlain: String,
    val transliteration: String,
    val somali: String,
    val literalMeaning: String,
    val teacherTip: String,
    val tokens: List<WordToken>,
    val isCognate: Boolean = false,
    val replyArabic: String = "",
    val replyPlain: String = "",
    val replyTranslit: String = "",
    val replySomali: String = "",
    val fushaContrast: String = ""
)

data class LibyanReply(
    val id: String,
    val contextLabel: String,
    val heardArabic: String,
    val heardPlain: String,
    val heardTranslit: String,
    val heardSomali: String,
    val replyArabic: String,
    val replyPlain: String,
    val replyTranslit: String,
    val replySomali: String,
    val socialTip: String
)

data class DialectContrast(
    val id: String,
    val meaningSomali: String,
    val fushaArabic: String,
    val tripoliArabic: String,
    val tripoliPlain: String,
    val tripoliTranslit: String
)

data class Lesson(
    val id: String,
    val levelId: Int,
    val order: Int,
    val titleSomali: String,
    val titleArabic: String,
    val description: String,
    val teacherIntro: String,
    val phrases: List<PhraseEntry>
)

data class LevelInfo(
    val id: Int,
    val titleSomali: String,
    val titleArabic: String,
    val difficultyLabel: String,
    val summary: String,
    val lessons: List<Lesson>
)

data class DialogueLine(
    val speakerLabel: String,
    val isSpeakerA: Boolean,
    val arabicTashkeel: String,
    val arabicPlain: String,
    val transliteration: String,
    val somali: String,
    val tip: String = ""
)

data class DialogueCheckQuestion(
    val questionSomali: String,
    val options: List<String>,
    val correctIndex: Int
)

data class DialogueScenario(
    val id: String,
    val levelId: Int,
    val titleSomali: String,
    val titleArabic: String,
    val setting: String,
    val summary: String,
    val lines: List<DialogueLine>,
    val checks: List<DialogueCheckQuestion>
)

data class SoundRule(
    val id: String,
    val arabicSymbol: String,
    val title: String,
    val somaliBridge: String,
    val explanation: String,
    val exampleArabic: String,
    val examplePlain: String,
    val exampleTranslit: String,
    val exampleSomali: String
)

data class CognatePair(
    val id: String,
    val arabicTashkeel: String,
    val arabicPlain: String,
    val transliteration: String,
    val somaliWord: String,
    val meaning: String
)

data class BadgeItem(
    val id: String,
    val title: String,
    val somaliTitle: String,
    val requirement: String,
    val isUnlocked: Boolean
)

data class QuizQuestion(
    val id: String,
    val phrase: PhraseEntry,
    val mode: QuizMode,
    val promptText: String,
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val shuffledWords: List<String> = emptyList(),
    val expectedWords: List<String> = emptyList()
)

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentPalette: AccentPalette = AccentPalette.SAHARA_TEAL,
    val showTashkeel: Boolean = true,
    val showTransliteration: Boolean = true,
    val showSomaliTranslation: Boolean = true,
    val showTeacherNotes: Boolean = true,
    val arabicTextScale: Float = 1.0f,
    val ttsSpeechRate: Float = 0.92f,
    val ttsPitch: Float = 1.0f,
    val dailyGoalPhrases: Int = 10,
    val freeExploreUnlocked: Boolean = false
)

data class UserProgressState(
    val completedLessonIds: Set<String> = emptySet(),
    val completedDialogueIds: Set<String> = emptySet(),
    val bookmarkedPhraseIds: Set<String> = emptySet(),
    val cardMasteryMap: Map<String, CardMastery> = emptyMap(),
    val quizBestScores: Map<String, Int> = emptyMap(),
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val lastStudyEpochDay: Long = -1L,
    val phrasesStudiedToday: Int = 0,
    val visitedSoundLab: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val profile: UserProfile = UserProfile(),
    val customNotes: List<CustomNoteEntry> = emptyList()
) {
    val masteredCount: Int get() = cardMasteryMap.values.count { it == CardMastery.MASTERED }
    val learningCount: Int get() = cardMasteryMap.values.count { it == CardMastery.LEARNING }
    val userLevel: Int get() = (totalXp / 150) + 1
    val xpIntoCurrentLevel: Int get() = totalXp % 150
}
