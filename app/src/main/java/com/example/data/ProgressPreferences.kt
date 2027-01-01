package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AccentPalette
import com.example.model.CardMastery
import com.example.model.CustomNoteEntry
import com.example.model.ThemeMode
import com.example.model.UserPreferences
import com.example.model.UserProfile
import com.example.model.UserProgressState

/**
 * Pure SharedPreferences storage layer — zero database, 100% offline.
 */
class ProgressPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile private var lastProfileName: String? = null
    @Volatile private var lastProfileAge: String? = null
    @Volatile private var lastProfileAvatarPath: String? = null
    @Volatile private var lastProfileLocation: String? = null
    @Volatile private var lastEncodedNotes: String? = null

    fun load(): UserProgressState {
        val completedLessons = prefs.getStringSet(KEY_COMPLETED_LESSONS, emptySet())?.toSet() ?: emptySet()
        val completedDialogues = prefs.getStringSet(KEY_COMPLETED_DIALOGUES, emptySet())?.toSet() ?: emptySet()
        val bookmarks = prefs.getStringSet(KEY_BOOKMARKS, emptySet())?.toSet() ?: emptySet()
        val masteryMap = decodeIntMap(prefs.getString(KEY_MASTERY_MAP, "") ?: "")
            .mapValues { CardMastery.fromCode(it.value) }
        val quizScores = decodeIntMap(prefs.getString(KEY_QUIZ_SCORES, "") ?: "")

        val themeMode = ThemeMode.entries.firstOrNull {
            it.name == prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
        } ?: ThemeMode.SYSTEM
        val accentPalette = AccentPalette.entries.firstOrNull {
            it.name == prefs.getString(KEY_ACCENT_PALETTE, AccentPalette.SAHARA_TEAL.name)
        } ?: AccentPalette.SAHARA_TEAL

        val preferences = UserPreferences(
            themeMode = themeMode,
            accentPalette = accentPalette,
            showTashkeel = prefs.getBoolean(KEY_SHOW_TASHKEEL, true),
            showTransliteration = prefs.getBoolean(KEY_SHOW_TRANSLIT, true),
            showSomaliTranslation = prefs.getBoolean(KEY_SHOW_SOMALI, true),
            showTeacherNotes = prefs.getBoolean(KEY_SHOW_NOTES, true),
            arabicTextScale = prefs.getFloat(KEY_ARABIC_SCALE, 1.0f).coerceIn(0.85f, 1.4f),
            ttsSpeechRate = prefs.getFloat(KEY_TTS_RATE, 0.92f).coerceIn(0.55f, 1.3f),
            ttsPitch = prefs.getFloat(KEY_TTS_PITCH, 1.0f).coerceIn(0.75f, 1.25f),
            dailyGoalPhrases = prefs.getInt(KEY_DAILY_GOAL, 10),
            freeExploreUnlocked = prefs.getBoolean(KEY_FREE_EXPLORE, false)
        )

        val profile = UserProfile(
            name = LocalCryptoHelper.decrypt(prefs.getString(KEY_PROFILE_NAME, "") ?: ""),
            age = LocalCryptoHelper.decrypt(prefs.getString(KEY_PROFILE_AGE, "") ?: ""),
            avatarPath = LocalCryptoHelper.decrypt(prefs.getString(KEY_PROFILE_AVATAR_PATH, "") ?: ""),
            avatarVersion = prefs.getLong(KEY_PROFILE_AVATAR_VERSION, 0L),
            locationLabel = LocalCryptoHelper.decrypt(prefs.getString(KEY_PROFILE_LOCATION, "") ?: ""),
            isOnboarded = prefs.getBoolean(KEY_PROFILE_ONBOARDED, false)
        )

        val rawNotes = LocalCryptoHelper.decrypt(prefs.getString(KEY_CUSTOM_NOTES, "") ?: "")
        val customNotes = decodeNotes(rawNotes)

        lastProfileName = profile.name
        lastProfileAge = profile.age
        lastProfileAvatarPath = profile.avatarPath
        lastProfileLocation = profile.locationLabel
        lastEncodedNotes = encodeNotes(customNotes)

        val today = currentEpochDay()
        val lastDay = prefs.getLong(KEY_LAST_DAY, -1L)
        val studiedToday = if (lastDay == today) prefs.getInt(KEY_STUDIED_TODAY, 0) else 0
        val storedStreak = prefs.getInt(KEY_STREAK, 0)
        val effectiveStreak = when {
            lastDay == -1L -> 0
            lastDay == today || lastDay == today - 1 -> storedStreak
            else -> 0
        }

        return UserProgressState(
            completedLessonIds = completedLessons,
            completedDialogueIds = completedDialogues,
            bookmarkedPhraseIds = bookmarks,
            cardMasteryMap = masteryMap,
            quizBestScores = quizScores,
            totalXp = prefs.getInt(KEY_TOTAL_XP, 0),
            streakDays = effectiveStreak,
            lastStudyEpochDay = lastDay,
            phrasesStudiedToday = studiedToday,
            visitedSoundLab = prefs.getBoolean(KEY_VISITED_SOUND_LAB, false),
            preferences = preferences,
            profile = profile,
            customNotes = customNotes
        )
    }

    fun save(state: UserProgressState) {
        val editor = prefs.edit()
            .putStringSet(KEY_COMPLETED_LESSONS, state.completedLessonIds)
            .putStringSet(KEY_COMPLETED_DIALOGUES, state.completedDialogueIds)
            .putStringSet(KEY_BOOKMARKS, state.bookmarkedPhraseIds)
            .putString(KEY_MASTERY_MAP, encodeIntMap(state.cardMasteryMap.mapValues { it.value.code }))
            .putString(KEY_QUIZ_SCORES, encodeIntMap(state.quizBestScores))
            .putInt(KEY_TOTAL_XP, state.totalXp)
            .putInt(KEY_STREAK, state.streakDays)
            .putLong(KEY_LAST_DAY, state.lastStudyEpochDay)
            .putInt(KEY_STUDIED_TODAY, state.phrasesStudiedToday)
            .putBoolean(KEY_VISITED_SOUND_LAB, state.visitedSoundLab)
            .putString(KEY_THEME_MODE, state.preferences.themeMode.name)
            .putString(KEY_ACCENT_PALETTE, state.preferences.accentPalette.name)
            .putBoolean(KEY_SHOW_TASHKEEL, state.preferences.showTashkeel)
            .putBoolean(KEY_SHOW_TRANSLIT, state.preferences.showTransliteration)
            .putBoolean(KEY_SHOW_SOMALI, state.preferences.showSomaliTranslation)
            .putBoolean(KEY_SHOW_NOTES, state.preferences.showTeacherNotes)
            .putFloat(KEY_ARABIC_SCALE, state.preferences.arabicTextScale)
            .putFloat(KEY_TTS_RATE, state.preferences.ttsSpeechRate)
            .putFloat(KEY_TTS_PITCH, state.preferences.ttsPitch)
            .putInt(KEY_DAILY_GOAL, state.preferences.dailyGoalPhrases)
            .putBoolean(KEY_FREE_EXPLORE, state.preferences.freeExploreUnlocked)
            .putLong(KEY_PROFILE_AVATAR_VERSION, state.profile.avatarVersion)
            .putBoolean(KEY_PROFILE_ONBOARDED, state.profile.isOnboarded)

        if (state.profile.name != lastProfileName) {
            editor.putString(KEY_PROFILE_NAME, LocalCryptoHelper.encrypt(state.profile.name))
            lastProfileName = state.profile.name
        }
        if (state.profile.age != lastProfileAge) {
            editor.putString(KEY_PROFILE_AGE, LocalCryptoHelper.encrypt(state.profile.age))
            lastProfileAge = state.profile.age
        }
        if (state.profile.avatarPath != lastProfileAvatarPath) {
            editor.putString(KEY_PROFILE_AVATAR_PATH, LocalCryptoHelper.encrypt(state.profile.avatarPath))
            lastProfileAvatarPath = state.profile.avatarPath
        }
        if (state.profile.locationLabel != lastProfileLocation) {
            editor.putString(KEY_PROFILE_LOCATION, LocalCryptoHelper.encrypt(state.profile.locationLabel))
            lastProfileLocation = state.profile.locationLabel
        }
        val encodedNotes = encodeNotes(state.customNotes)
        if (encodedNotes != lastEncodedNotes) {
            editor.putString(KEY_CUSTOM_NOTES, LocalCryptoHelper.encrypt(encodedNotes))
            lastEncodedNotes = encodedNotes
        }

        editor.apply()
    }

    fun resetProgressKeepingPreferencesAndProfile(
        currentPrefs: UserPreferences,
        currentProfile: UserProfile
    ): UserProgressState {
        val fresh = UserProgressState(
            preferences = currentPrefs,
            profile = currentProfile
        )
        save(fresh)
        return fresh
    }

    private fun encodeIntMap(map: Map<String, Int>): String =
        map.entries.joinToString(separator = ";") { "${it.key}=${it.value}" }

    private fun decodeIntMap(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";")
            .mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size == 2) {
                    val value = parts[1].toIntOrNull()
                    if (value != null) parts[0] to value else null
                } else null
            }
            .toMap()
    }

    private fun sanitize(input: String): String =
        input.replace(FIELD_SEP, " ").replace(REC_SEP, " ").trim()

    private fun encodeNotes(notes: List<CustomNoteEntry>): String =
        notes.joinToString(separator = REC_SEP) { note ->
            listOf(
                sanitize(note.id),
                sanitize(note.arabic),
                sanitize(note.transliteration),
                sanitize(note.somali),
                note.createdAt.toString()
            ).joinToString(separator = FIELD_SEP)
        }

    private fun decodeNotes(raw: String): List<CustomNoteEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.split(REC_SEP).mapNotNull { rec ->
            val parts = rec.split(FIELD_SEP)
            if (parts.size == 5) {
                CustomNoteEntry(
                    id = parts[0],
                    arabic = parts[1],
                    transliteration = parts[2],
                    somali = parts[3],
                    createdAt = parts[4].toLongOrNull() ?: 0L
                )
            } else null
        }
    }

    companion object {
        private const val PREFS_NAME = "biciid_progress_prefs"
        private const val FIELD_SEP = "\u001F"
        private const val REC_SEP = "\u001E"
        private const val KEY_COMPLETED_LESSONS = "completed_lessons"
        private const val KEY_COMPLETED_DIALOGUES = "completed_dialogues"
        private const val KEY_BOOKMARKS = "bookmarked_phrases"
        private const val KEY_MASTERY_MAP = "card_mastery_map"
        private const val KEY_QUIZ_SCORES = "quiz_best_scores"
        private const val KEY_TOTAL_XP = "total_xp"
        private const val KEY_STREAK = "streak_days"
        private const val KEY_LAST_DAY = "last_study_day"
        private const val KEY_STUDIED_TODAY = "studied_today"
        private const val KEY_VISITED_SOUND_LAB = "visited_sound_lab"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ACCENT_PALETTE = "accent_palette"
        private const val KEY_SHOW_TASHKEEL = "show_tashkeel"
        private const val KEY_SHOW_TRANSLIT = "show_transliteration"
        private const val KEY_SHOW_SOMALI = "show_somali"
        private const val KEY_SHOW_NOTES = "show_teacher_notes"
        private const val KEY_ARABIC_SCALE = "arabic_scale"
        private const val KEY_TTS_RATE = "tts_rate"
        private const val KEY_TTS_PITCH = "tts_pitch"
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val KEY_FREE_EXPLORE = "free_explore"
        private const val KEY_PROFILE_NAME = "profile_name"
        private const val KEY_PROFILE_AGE = "profile_age"
        private const val KEY_PROFILE_AVATAR_PATH = "profile_avatar_path"
        private const val KEY_PROFILE_AVATAR_VERSION = "profile_avatar_version"
        private const val KEY_PROFILE_LOCATION = "profile_location"
        private const val KEY_PROFILE_ONBOARDED = "profile_onboarded"
        private const val KEY_CUSTOM_NOTES = "custom_notes"

        fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L
    }
}
