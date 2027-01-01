package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.controller.TtsController
import com.example.controller.TtsStatus
import com.example.data.CurriculumRepository
import com.example.data.ProgressPreferences
import com.example.model.AccentPalette
import com.example.model.CardMastery
import com.example.model.CustomNoteEntry
import com.example.model.PhraseEntry
import com.example.model.QuizMode
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import com.example.model.UserProfile
import com.example.model.UserProgressState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class LearningViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = ProgressPreferences(application.applicationContext)
    private val ttsController = TtsController(application.applicationContext)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val saveDispatcher = Dispatchers.IO.limitedParallelism(1)
    private var pendingSaveJob: Job? = null

    private val _state = MutableStateFlow(
        runCatching { prefs.load() }.getOrElse { UserProgressState() }
    )
    val state: StateFlow<UserProgressState> = _state.asStateFlow()

    val ttsStatus: StateFlow<TtsStatus> = ttsController.status
    val activeLocaleLabel: StateFlow<String> = ttsController.activeLocaleLabel
    val speakingId: StateFlow<String?> = ttsController.speakingId
    val lastTtsError: StateFlow<String?> = ttsController.lastErrorDetail

    init {
        viewModelScope.launch {
            delay(300L)
            ttsController.start()
        }
    }

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _selectedBreakdownPhrase = MutableStateFlow<PhraseEntry?>(null)
    val selectedBreakdownPhrase: StateFlow<PhraseEntry?> = _selectedBreakdownPhrase.asStateFlow()

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun openBreakdown(phrase: PhraseEntry) {
        _selectedBreakdownPhrase.value = phrase
    }

    fun closeBreakdown() {
        _selectedBreakdownPhrase.value = null
    }

    fun saveProfile(profile: UserProfile) {
        updateAndSave { current ->
            current.copy(profile = profile)
        }
        _snackbarMessage.value = "Ku soo dhawoow ${profile.name}! Profile-kaaga waa la keydiyay."
    }

    fun addCustomNote(arabic: String, transliteration: String, somali: String) {
        if (arabic.isBlank() && transliteration.isBlank()) return
        if (somali.isBlank()) return
        val note = CustomNoteEntry(
            id = UUID.randomUUID().toString(),
            arabic = arabic.trim(),
            transliteration = transliteration.trim(),
            somali = somali.trim(),
            createdAt = System.currentTimeMillis()
        )
        updateAndSave { current ->
            bumpDailyActivity(current, 1).copy(
                customNotes = listOf(note) + current.customNotes,
                totalXp = current.totalXp + 10
            )
        }
        _snackbarMessage.value = "Eray cusub waa lagu daray Buugga! +10 XP"
    }

    fun deleteCustomNote(noteId: String) {
        updateAndSave { current ->
            current.copy(customNotes = current.customNotes.filterNot { it.id == noteId })
        }
        _snackbarMessage.value = "Qoraalka waa la tirtiray"
    }

    fun recordMatchGameWin(mistakes: Int) {
        val xpGain = (35 - (mistakes * 3)).coerceAtLeast(15)
        updateAndSave { current ->
            bumpDailyActivity(current, 3).copy(totalXp = current.totalXp + xpGain)
        }
        _snackbarMessage.value = "Hambalyo! Cayaarta waad ku guuleysatay! +$xpGain XP"
    }

    fun speakArabic(
        arabicText: String,
        utteranceKey: String,
        slowMode: Boolean = false
    ) {
        val prefsVal = _state.value.preferences
        ttsController.speak(
            text = arabicText,
            utteranceKey = utteranceKey,
            speechRate = prefsVal.ttsSpeechRate,
            pitch = prefsVal.ttsPitch,
            slowMode = slowMode,
            onErrorMessage = { message ->
                _snackbarMessage.value = message
            }
        )
    }

    fun testVoice() {
        speakArabic(
            arabicText = "أهلين وسهلين، شنو جوك اليوم؟ مية مية، منور!",
            utteranceKey = "settings_test",
            slowMode = false
        )
    }

    fun stopSpeaking() {
        ttsController.stop()
    }

    fun toggleBookmark(phraseId: String) {
        updateAndSave { current ->
            val updated = current.bookmarkedPhraseIds.toMutableSet()
            val added = if (updated.contains(phraseId)) {
                updated.remove(phraseId); false
            } else {
                updated.add(phraseId); true
            }
            _snackbarMessage.value = if (added) "Waa la keydiyay Qaamuuska" else "Waa laga saaray kuwii keydsanaa"
            current.copy(bookmarkedPhraseIds = updated)
        }
    }

    fun completeLesson(lessonId: String, phraseCount: Int) {
        updateAndSave { current ->
            val isNew = !current.completedLessonIds.contains(lessonId)
            val xpGain = if (isNew) 40 else 10
            val withStreak = bumpDailyActivity(current, phraseCount)
            _snackbarMessage.value = if (isNew) {
                "Casharka waa dhammaaday! +$xpGain XP (Mnawwir!)"
            } else {
                "Dib ayaad u eegtay casharka! +$xpGain XP"
            }
            withStreak.copy(
                completedLessonIds = current.completedLessonIds + lessonId,
                totalXp = current.totalXp + xpGain
            )
        }
    }

    fun completeDialogue(dialogueId: String) {
        updateAndSave { current ->
            val isNew = !current.completedDialogueIds.contains(dialogueId)
            val xpGain = if (isNew) 30 else 10
            val withStreak = bumpDailyActivity(current, 3)
            _snackbarMessage.value = if (isNew) "Wada-sheekeysiga waa dhammaaday! +$xpGain XP" else "Dib ayaad u eegtay! +$xpGain XP"
            withStreak.copy(
                completedDialogueIds = current.completedDialogueIds + dialogueId,
                totalXp = current.totalXp + xpGain
            )
        }
    }

    fun rateFlashcard(phraseId: String, mastery: CardMastery) {
        updateAndSave { current ->
            val newMap = current.cardMasteryMap.toMutableMap()
            val previous = newMap[phraseId] ?: CardMastery.NEW
            newMap[phraseId] = mastery
            val xpGain = when {
                mastery == CardMastery.MASTERED && previous != CardMastery.MASTERED -> 15
                mastery == CardMastery.LEARNING -> 5
                else -> 2
            }
            bumpDailyActivity(current, 1).copy(
                cardMasteryMap = newMap,
                totalXp = current.totalXp + xpGain
            )
        }
    }

    fun recordQuizResult(mode: QuizMode, levelFilter: Int?, percentScore: Int, correctCount: Int) {
        val key = "${mode.name}_${levelFilter ?: "ALL"}"
        val xpGain = (correctCount * 10) + if (percentScore >= 80) 25 else 0
        updateAndSave { current ->
            val prevBest = current.quizBestScores[key] ?: 0
            val updatedScores = current.quizBestScores.toMutableMap()
            if (percentScore > prevBest) {
                updatedScores[key] = percentScore
            }
            bumpDailyActivity(current, correctCount.coerceAtLeast(1)).copy(
                quizBestScores = updatedScores,
                totalXp = current.totalXp + xpGain
            )
        }
    }

    fun markSoundLabVisited() {
        if (!_state.value.visitedSoundLab) {
            updateAndSave { current ->
                current.copy(
                    visitedSoundLab = true,
                    totalXp = current.totalXp + 15
                )
            }
        }
    }

    fun isLevelUnlocked(levelId: Int): Boolean {
        val current = _state.value
        if (current.preferences.freeExploreUnlocked || levelId <= 1) return true
        val prevLevel = CurriculumRepository.getLevel(levelId - 1) ?: return true
        return prevLevel.lessons.any { it.id in current.completedLessonIds }
    }

    fun getLevelProgress(levelId: Int): Float {
        val level = CurriculumRepository.getLevel(levelId) ?: return 0f
        if (level.lessons.isEmpty()) return 0f
        val done = level.lessons.count { it.id in _state.value.completedLessonIds }
        return done.toFloat() / level.lessons.size.toFloat()
    }

    fun getNextRecommendedLessonId(): String {
        val completed = _state.value.completedLessonIds
        return CurriculumRepository.allLessons.firstOrNull { it.id !in completed }?.id
            ?: CurriculumRepository.allLessons.first().id
    }

    fun updateThemeMode(mode: ThemeMode) = updatePrefs { it.copy(themeMode = mode) }
    fun updateAccentPalette(palette: AccentPalette) = updatePrefs { it.copy(accentPalette = palette) }
    fun setShowTashkeel(show: Boolean) = updatePrefs { it.copy(showTashkeel = show) }
    fun setShowTransliteration(show: Boolean) = updatePrefs { it.copy(showTransliteration = show) }
    fun setShowSomaliTranslation(show: Boolean) = updatePrefs { it.copy(showSomaliTranslation = show) }
    fun setShowTeacherNotes(show: Boolean) = updatePrefs { it.copy(showTeacherNotes = show) }
    fun setArabicTextScale(scale: Float) = updatePrefs(debounced = true) { it.copy(arabicTextScale = scale.coerceIn(0.85f, 1.4f)) }
    fun setTtsSpeechRate(rate: Float) = updatePrefs(debounced = true) { it.copy(ttsSpeechRate = rate.coerceIn(0.55f, 1.3f)) }
    fun setTtsPitch(pitch: Float) = updatePrefs(debounced = true) { it.copy(ttsPitch = pitch.coerceIn(0.75f, 1.25f)) }
    fun setDailyGoal(goal: Int) = updatePrefs { it.copy(dailyGoalPhrases = goal) }
    fun setFreeExplore(enabled: Boolean) = updatePrefs { it.copy(freeExploreUnlocked = enabled) }

    fun resetProgress() {
        pendingSaveJob?.cancel()
        val current = _state.value
        _state.value = prefs.resetProgressKeepingPreferencesAndProfile(
            currentPrefs = current.preferences,
            currentProfile = current.profile
        )
        _snackbarMessage.value = "Horumarka waa la nadiifiyay — bilow cusub oo wacan!"
    }

    private fun updatePrefs(
        debounced: Boolean = false,
        transform: (UserPreferences) -> UserPreferences
    ) {
        updateAndSave(debounced = debounced) { current ->
            current.copy(preferences = transform(current.preferences))
        }
    }

    private fun bumpDailyActivity(current: UserProgressState, addedPhrases: Int): UserProgressState {
        val today = ProgressPreferences.currentEpochDay()
        val newStreak = when {
            current.lastStudyEpochDay == today -> current.streakDays.coerceAtLeast(1)
            current.lastStudyEpochDay == today - 1L -> current.streakDays + 1
            else -> 1
        }
        val newTodayCount = if (current.lastStudyEpochDay == today) {
            current.phrasesStudiedToday + addedPhrases
        } else {
            addedPhrases
        }
        return current.copy(
            streakDays = newStreak,
            lastStudyEpochDay = today,
            phrasesStudiedToday = newTodayCount
        )
    }

    private fun updateAndSave(
        debounced: Boolean = false,
        transform: (UserProgressState) -> UserProgressState
    ) {
        var snapshot: UserProgressState? = null
        _state.update { current ->
            val updated = transform(current)
            snapshot = updated
            updated
        }
        val toPersist = snapshot ?: return
        pendingSaveJob?.cancel()
        pendingSaveJob = viewModelScope.launch(saveDispatcher) {
            if (debounced) delay(120L)
            prefs.save(toPersist)
        }
    }

    override fun onCleared() {
        if (pendingSaveJob?.isActive == true) {
            pendingSaveJob?.cancel()
            prefs.save(_state.value)
        }
        ttsController.shutdown()
        super.onCleared()
    }
}
