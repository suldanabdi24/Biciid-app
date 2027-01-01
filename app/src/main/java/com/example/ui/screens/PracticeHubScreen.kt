package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumRepository
import com.example.model.QuizMode
import com.example.model.UserProgressState
import com.example.ui.components.LocalRasterImage
import com.example.ui.theme.LocalBaroColors

@Composable
fun PracticeHubScreen(
    state: UserProgressState,
    onOpenFlashcards: (Int?) -> Unit,
    onOpenDialogues: () -> Unit,
    onOpenMatchGame: (Int?) -> Unit,
    onOpenNotebook: () -> Unit,
    onStartQuiz: (QuizMode, Int?) -> Unit
) {
    val baro = LocalBaroColors.current
    var selectedLevel by rememberSaveable { mutableStateOf<Int?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Fagaaraha Tababarka",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Xooji dhegeysiga, xasuusta iyo hadalka Tripoli",
                        style = MaterialTheme.typography.bodyMedium,
                        color = baro.mutedText,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Tea & Study Feature Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        LocalRasterImage(
                            resId = R.drawable.img_libyan_tea,
                            contentDescription = stringResource(R.string.cd_tea_study),
                            modifier = Modifier
                                .size(width = 104.dp, height = 78.dp)
                                .clip(MaterialTheme.shapes.medium)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Horumarkaaga",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${state.masteredCount} la bartay • ${state.learningCount} dib-u-eegis • ${state.bookmarkedPhraseIds.size} keydsan",
                                style = MaterialTheme.typography.bodySmall,
                                color = baro.mutedText,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Text(
                                text = "Hoos ka dooro heerka aad rabto inaad ku tababarato.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }

            // Level Scope Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedLevel == null,
                            onClick = { selectedLevel = null },
                            label = { Text("Dhammaan") },
                            modifier = Modifier.testTag("practice_scope_all")
                        )
                    }
                    items(CurriculumRepository.levels, key = { it.id }) { lvl ->
                        FilterChip(
                            selected = selectedLevel == lvl.id,
                            onClick = { selectedLevel = lvl.id },
                            label = { Text("Heerka ${lvl.id}") },
                            modifier = Modifier.testTag("practice_scope_${lvl.id}")
                        )
                    }
                }
            }

            // Core Practice Modes (2x2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PracticeModeCard(
                            title = "Kaararka",
                            subtitle = "Rogo oo qiimee",
                            badgeText = "${state.masteredCount} la bartay",
                            icon = Icons.Rounded.Style,
                            container = MaterialTheme.colorScheme.primaryContainer,
                            content = MaterialTheme.colorScheme.onPrimaryContainer,
                            tag = "practice_flashcards_card",
                            onClick = { onOpenFlashcards(selectedLevel) },
                            modifier = Modifier.weight(1f)
                        )
                        PracticeModeCard(
                            title = "Wada-sheekeysi",
                            subtitle = "Tripoli dhab ah",
                            badgeText = "${state.completedDialogueIds.size}/${CurriculumRepository.dialogues.size} dhammaatay",
                            icon = Icons.Rounded.Forum,
                            container = baro.goldContainer,
                            content = baro.onGoldContainer,
                            tag = "practice_dialogues_card",
                            onClick = onOpenDialogues,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PracticeModeCard(
                            title = "Isku-Aadi Erayada",
                            subtitle = "Cayaar xasuus",
                            badgeText = "6 lammaane",
                            icon = Icons.Rounded.Extension,
                            container = baro.terracottaContainer,
                            content = baro.onTerracottaContainer,
                            tag = "practice_match_card",
                            onClick = { onOpenMatchGame(selectedLevel) },
                            modifier = Modifier.weight(1f)
                        )
                        PracticeModeCard(
                            title = "Buugga Xusuusta",
                            subtitle = "Qoro erayo cusub",
                            badgeText = "${state.customNotes.size} qoraal",
                            icon = Icons.Rounded.EditNote,
                            container = MaterialTheme.colorScheme.surfaceContainerHigh,
                            content = MaterialTheme.colorScheme.onSurface,
                            tag = "practice_notebook_card",
                            onClick = onOpenNotebook,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Noocyada Imtixaanka",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(QuizMode.entries, key = { it.name }) { mode ->
                val scoreKey = "${mode.name}_${selectedLevel ?: "ALL"}"
                val bestScore = state.quizBestScores[scoreKey]
                val (icon, tintBg, tintFg) = when (mode) {
                    QuizMode.MULTIPLE_CHOICE -> Triple(Icons.Rounded.Quiz, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    QuizMode.LISTENING -> Triple(Icons.Rounded.Headphones, baro.terracottaContainer, baro.onTerracottaContainer)
                    QuizMode.SENTENCE_BUILDER -> Triple(Icons.Rounded.Extension, baro.goldContainer, baro.onGoldContainer)
                    QuizMode.SPEED_DRILL -> Triple(Icons.Rounded.Bolt, baro.successContainer, baro.success)
                }

                Surface(
                    onClick = { onStartQuiz(mode, selectedLevel) },
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_mode_${mode.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = tintBg,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = tintFg,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = mode.somaliSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = baro.mutedText
                            )
                        }
                        if (bestScore != null) {
                            Surface(
                                shape = CircleShape,
                                color = baro.goldContainer
                            ) {
                                Text(
                                    text = "Ugu fiican $bestScore%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = baro.onGoldContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = baro.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PracticeModeCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    container: Color,
    content: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = container,
        modifier = modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(28.dp)
            )
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = content, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = content.copy(alpha = 0.85f), maxLines = 1)
            }
            Surface(
                shape = CircleShape,
                color = content.copy(alpha = 0.14f)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = content,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}
