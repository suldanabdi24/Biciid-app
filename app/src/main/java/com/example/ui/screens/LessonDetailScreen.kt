package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumRepository
import com.example.model.PhraseEntry
import com.example.model.UserProgressState
import com.example.ui.components.LocalRasterImage
import com.example.ui.components.PhraseCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.LocalBaroColors

@Composable
fun LessonDetailScreen(
    lessonId: String,
    state: UserProgressState,
    speakingId: String?,
    onBack: () -> Unit,
    onSpeakPhrase: (PhraseEntry, String, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenBreakdown: (PhraseEntry) -> Unit,
    onToggleTashkeel: (Boolean) -> Unit,
    onToggleTranslit: (Boolean) -> Unit,
    onToggleSomali: (Boolean) -> Unit,
    onToggleNotes: (Boolean) -> Unit,
    onCompleteLesson: (String, Int) -> Unit,
    onSaveToNote: (PhraseEntry) -> Unit
) {
    val lesson = CurriculumRepository.getLesson(lessonId)
    val baro = LocalBaroColors.current

    if (lesson == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(title = "Lesson", onBack = onBack)
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Lesson not found.")
            }
        }
        return
    }

    val isCompleted = lesson.id in state.completedLessonIds
    val prefs = state.preferences

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = lesson.titleSomali,
            subtitle = "Level ${lesson.levelId} • ${lesson.titleArabic}",
            onBack = onBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Macallin intro card
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LocalRasterImage(
                                resId = R.drawable.img_teacher_avatar,
                                contentDescription = stringResource(R.string.cd_teacher_avatar),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Macallin Intro",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = lesson.teacherIntro,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                // Inline study layer toggles for instant flexibility
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = prefs.showTashkeel,
                                onClick = { onToggleTashkeel(!prefs.showTashkeel) },
                                label = { Text("Vowels") },
                                modifier = Modifier.testTag("toggle_vowels_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = prefs.showTransliteration,
                                onClick = { onToggleTranslit(!prefs.showTransliteration) },
                                label = { Text("Translit") },
                                modifier = Modifier.testTag("toggle_translit_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = prefs.showSomaliTranslation,
                                onClick = { onToggleSomali(!prefs.showSomaliTranslation) },
                                label = { Text("Somali") },
                                modifier = Modifier.testTag("toggle_somali_chip")
                            )
                        }
                        item {
                            FilterChip(
                                selected = prefs.showTeacherNotes,
                                onClick = { onToggleNotes(!prefs.showTeacherNotes) },
                                label = { Text("Teacher Tip") },
                                modifier = Modifier.testTag("toggle_notes_chip")
                            )
                        }
                    }
                }

                items(lesson.phrases, key = { it.id }) { phrase ->
                    val speechKey = "lesson_${phrase.id}"
                    PhraseCard(
                        phrase = phrase,
                        preferences = prefs,
                        isBookmarked = phrase.id in state.bookmarkedPhraseIds,
                        isSpeaking = speakingId == speechKey,
                        onSpeakNormal = { onSpeakPhrase(phrase, speechKey, false) },
                        onSpeakSlow = { onSpeakPhrase(phrase, speechKey, true) },
                        onToggleBookmark = { onToggleBookmark(phrase.id) },
                        onOpenBreakdown = { onOpenBreakdown(phrase) },
                        onSpeakReply = if (phrase.replyPlain.isNotBlank()) {
                            { onSpeakPhrase(phrase.copy(arabicPlain = phrase.replyPlain), "reply_$speechKey", false) }
                        } else null,
                        onSaveToNote = { onSaveToNote(phrase) }
                    )
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { onCompleteLesson(lesson.id, lesson.phrases.size) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) baro.success else MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complete_lesson_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isCompleted) "Lesson Completed (Review +10 XP)" else "Complete Lesson (+40 XP)",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
