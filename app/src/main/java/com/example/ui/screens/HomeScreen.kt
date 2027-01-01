package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.controller.TtsStatus
import com.example.data.CurriculumRepository
import com.example.data.ProgressPreferences
import com.example.model.PhraseEntry
import com.example.model.UserProgressState
import com.example.ui.components.DailyGoalRing
import com.example.ui.components.LocalRasterImage
import com.example.ui.components.TtsWarningBanner
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.arabicScriptStyle
import com.example.ui.theme.calligraphicArabicStyle

@Composable
fun HomeScreen(
    state: UserProgressState,
    ttsStatus: TtsStatus,
    speakingId: String?,
    nextLessonId: String,
    onContinueLesson: (String) -> Unit,
    onOpenSoundLab: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenDialogues: () -> Unit,
    onOpenQuiz: () -> Unit,
    onOpenMatchGame: () -> Unit,
    onOpenNotebook: () -> Unit,
    onOpenSettings: () -> Unit,
    onSpeakPhrase: (PhraseEntry, String, Boolean) -> Unit,
    onOpenBreakdown: (PhraseEntry) -> Unit
) {
    val baro = LocalBaroColors.current
    val phraseOfDay = remember(state.lastStudyEpochDay) {
        CurriculumRepository.getPhraseOfTheDay(ProgressPreferences.currentEpochDay())
    }
    val nextLesson = remember(nextLessonId) { CurriculumRepository.getLesson(nextLessonId) }
    val badges = remember(state) { CurriculumRepository.computeBadges(state) }
    val totalLessons = CurriculumRepository.allLessons.size
    val completedCount = state.completedLessonIds.size
    val displayName = state.profile.name.ifBlank { "Saaxiib" }
    val locText = state.profile.locationLabel

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Personalized Calligraphic Biciid Hero Banner
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9.4f)
                    ) {
                        LocalRasterImage(
                            resId = R.drawable.img_tripoli_hero,
                            contentDescription = stringResource(R.string.cd_hero_tripoli),
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.08f),
                                            Color.Black.copy(alpha = 0.45f),
                                            Color.Black.copy(alpha = 0.82f)
                                        )
                                    )
                                )
                        )
                        // Top Somali Teacher Badge
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LocalRasterImage(
                                    resId = R.drawable.img_teacher_avatar,
                                    contentDescription = stringResource(R.string.cd_teacher_avatar),
                                    modifier = Modifier.size(20.dp).clip(CircleShape)
                                )
                                Text(
                                    text = if (locText.isNotBlank()) "Macallin Soomaali • $locText" else "Macallin Soomaaliyeed • Tripoli",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "بِعِيدْ",
                                    style = calligraphicArabicStyle(sizeSp = 32f),
                                    color = Color.White
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "ب",
                                        style = calligraphicArabicStyle(sizeSp = 22f),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Soo dhawoow, $displayName!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Bilow: suuqa, taksiga, shaaha & erayada Tripoli",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }

            if (ttsStatus == TtsStatus.MISSING_ARABIC_VOICE) {
                item {
                    TtsWarningBanner(onOpenSettings = onOpenSettings)
                }
            }

            // Daily Progress, Streak & XP Strip
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DailyGoalRing(
                            current = state.phrasesStudiedToday,
                            goal = state.preferences.dailyGoalPhrases
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = baro.terracotta,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "${state.streakDays} Maalmood",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = baro.goldContainer
                                ) {
                                    Text(
                                        text = "Heer ${state.userLevel} • ${state.totalXp} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = baro.onGoldContainer,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { state.xpIntoCurrentLevel / 150f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                strokeCap = StrokeCap.Round
                            )
                            Text(
                                text = "$completedCount / $totalLessons cashar • ${state.masteredCount} kaar la bartay",
                                style = MaterialTheme.typography.bodySmall,
                                color = baro.mutedText
                            )
                        }
                    }
                }
            }

            // Continue Learning CTA Card
            if (nextLesson != null) {
                item {
                    Surface(
                        onClick = { onContinueLesson(nextLesson.id) },
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("continue_lesson_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SII WAD HEERKA ${nextLesson.levelId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = nextLesson.titleSomali,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Text(
                                    text = "${nextLesson.titleArabic} • ${nextLesson.phrases.size} jumladood",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Button(
                                onClick = { onContinueLesson(nextLesson.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier.testTag("continue_lesson_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Bilow")
                            }
                        }
                    }
                }
            }

            // Phrase of the Day Card
            item {
                Surface(
                    onClick = { onOpenBreakdown(phraseOfDay) },
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("phrase_of_day_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = baro.gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Erayga Maanta • Macallinka",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                onClick = { onSpeakPhrase(phraseOfDay, "potd", false) },
                                shape = CircleShape,
                                color = if (speakingId == "potd") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.testTag("potd_speak_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = stringResource(R.string.cd_speak_normal),
                                        tint = if (speakingId == "potd") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Dhageyso",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (speakingId == "potd") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (state.preferences.showTashkeel) phraseOfDay.arabicTashkeel else phraseOfDay.arabicPlain,
                            style = arabicScriptStyle(baseSizeSp = 24f, scale = state.preferences.arabicTextScale),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                        Text(
                            text = phraseOfDay.transliteration,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Text(
                            text = phraseOfDay.somali,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Row(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Taabo si aad u kala qaybiso erayada",
                                style = MaterialTheme.typography.labelSmall,
                                color = baro.mutedText
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = baro.mutedText,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Quick Practice & Tools (3x2)
            item {
                Text(
                    text = "Qalabka Barashada",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionTile(
                            title = "Codka & Jawaabaha",
                            subtitle = "ق → G & 10 jawaabood",
                            icon = Icons.Rounded.RecordVoiceOver,
                            containerColor = baro.terracottaContainer,
                            contentColor = baro.onTerracottaContainer,
                            tag = "home_sound_lab_tile",
                            onClick = onOpenSoundLab,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = "Kaararka",
                            subtitle = "${state.masteredCount}/${CurriculumRepository.allPhrases.size} la bartay",
                            icon = Icons.Rounded.Style,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            tag = "home_flashcards_tile",
                            onClick = onOpenFlashcards,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionTile(
                            title = "Wada-sheekeysi",
                            subtitle = "${state.completedDialogueIds.size}/${CurriculumRepository.dialogues.size} sheeko",
                            icon = Icons.Rounded.Forum,
                            containerColor = baro.goldContainer,
                            contentColor = baro.onGoldContainer,
                            tag = "home_dialogues_tile",
                            onClick = onOpenDialogues,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = "Imtixaan Degdeg",
                            subtitle = "Cod & doorasho",
                            icon = Icons.Rounded.Bolt,
                            containerColor = baro.successContainer,
                            contentColor = baro.success,
                            tag = "home_quiz_tile",
                            onClick = onOpenQuiz,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickActionTile(
                            title = "Isku-Aadi Erayada",
                            subtitle = "Cayaar xasuus ah",
                            icon = Icons.Rounded.Extension,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            tag = "home_match_tile",
                            onClick = onOpenMatchGame,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = "Buugga Xusuusta",
                            subtitle = "${state.customNotes.size} eray kuu gaar ah",
                            icon = Icons.Rounded.EditNote,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            tag = "home_notebook_tile",
                            onClick = onOpenNotebook,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Badges Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Abaalmarinnada",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${badges.count { it.isUnlocked }}/${badges.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(badges, key = { it.id }) { badge ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = if (badge.isUnlocked) baro.goldContainer else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (badge.isUnlocked) baro.gold.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.width(126.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (badge.isUnlocked) baro.gold else MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (badge.isUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = if (badge.isUnlocked) Color.White else baro.mutedText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = badge.somaliTitle,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (badge.isUnlocked) baro.onGoldContainer else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                                Text(
                                    text = badge.requirement,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = baro.mutedText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        modifier = modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(26.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = contentColor,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
        }
    }
}
