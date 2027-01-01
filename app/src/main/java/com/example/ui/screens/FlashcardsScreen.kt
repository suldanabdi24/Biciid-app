package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumRepository
import com.example.model.CardMastery
import com.example.model.FlashcardFilter
import com.example.model.PhraseEntry
import com.example.model.UserProgressState
import com.example.ui.components.LocalRasterImage
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.arabicScriptStyle

@Composable
fun FlashcardsScreen(
    levelFilter: Int?,
    state: UserProgressState,
    speakingId: String?,
    onSpeakPhrase: (PhraseEntry, String, Boolean) -> Unit,
    onRateCard: (String, CardMastery) -> Unit,
    onBack: () -> Unit
) {
    val baro = LocalBaroColors.current
    var filter by rememberSaveable { mutableStateOf(FlashcardFilter.ALL) }
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var isFlipped by rememberSaveable { mutableStateOf(false) }

    val deck = remember(levelFilter, filter, state.cardMasteryMap, state.bookmarkedPhraseIds) {
        val base = if (levelFilter != null) {
            CurriculumRepository.allPhrases.filter { it.levelId == levelFilter }
        } else {
            CurriculumRepository.allPhrases
        }
        when (filter) {
            FlashcardFilter.ALL -> base
            FlashcardFilter.REVIEW_NEEDED -> base.filter {
                (state.cardMasteryMap[it.id] ?: CardMastery.NEW) != CardMastery.MASTERED
            }
            FlashcardFilter.MASTERED -> base.filter {
                state.cardMasteryMap[it.id] == CardMastery.MASTERED
            }
            FlashcardFilter.BOOKMARKED -> base.filter {
                it.id in state.bookmarkedPhraseIds
            }
        }
    }

    val safeIndex = if (deck.isEmpty()) 0 else currentIndex.coerceIn(0, deck.lastIndex)
    val card = deck.getOrNull(safeIndex)

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "flashcard_flip"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = if (levelFilter != null) "Level $levelFilter Flashcards" else "Smart Flashcards",
            subtitle = if (deck.isEmpty()) "0 cards" else "Card ${safeIndex + 1} of ${deck.size}",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = {
                        currentIndex = 0
                        isFlipped = false
                    },
                    modifier = Modifier.testTag("flashcard_reset_deck")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Restart deck"
                    )
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(FlashcardFilter.entries) { itemFilter ->
                        FilterChip(
                            selected = filter == itemFilter,
                            onClick = {
                                filter = itemFilter
                                currentIndex = 0
                                isFlipped = false
                            },
                            label = { Text(itemFilter.label) },
                            modifier = Modifier.testTag("flashcard_filter_${itemFilter.name.lowercase()}")
                        )
                    }
                }

                if (card == null) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LocalRasterImage(
                                resId = R.drawable.img_libyan_tea,
                                contentDescription = stringResource(R.string.cd_tea_study),
                                modifier = Modifier
                                    .size(width = 180.dp, height = 135.dp)
                                    .clip(MaterialTheme.shapes.large)
                            )
                            Text(
                                text = "No cards in this filter",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Try switching to All cards or save phrases from lessons.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = baro.mutedText,
                                textAlign = TextAlign.Center
                            )
                            FilledTonalButton(onClick = { filter = FlashcardFilter.ALL }) {
                                Text("Show All Cards")
                            }
                        }
                    }
                } else {
                    val mastery = state.cardMasteryMap[card.id] ?: CardMastery.NEW
                    val speechKey = "fc_${card.id}"

                    Spacer(Modifier.height(4.dp))

                    // Interactive Flippable Card
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = if (rotation <= 90f) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        tonalElevation = 2.dp,
                        border = BorderStroke(
                            1.5.dp,
                            if (rotation <= 90f) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .graphicsLayer {
                                rotationY = rotation
                                cameraDistance = 12f * density
                            }
                            .clickable { isFlipped = !isFlipped }
                            .testTag("flashcard_flip_surface")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (rotation <= 90f) {
                                // Front: Tripoli Arabic + Audio
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = when (mastery) {
                                            CardMastery.MASTERED -> baro.successContainer
                                            CardMastery.LEARNING -> baro.goldContainer
                                            CardMastery.NEW -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        }
                                    ) {
                                        Text(
                                            text = "Level ${card.levelId} • ${mastery.somaliLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when (mastery) {
                                                CardMastery.MASTERED -> baro.success
                                                CardMastery.LEARNING -> baro.onGoldContainer
                                                CardMastery.NEW -> baro.mutedText
                                            },
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }

                                    Text(
                                        text = if (state.preferences.showTashkeel) card.arabicTashkeel else card.arabicPlain,
                                        style = arabicScriptStyle(baseSizeSp = 31f, scale = state.preferences.arabicTextScale),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilledTonalIconButton(
                                            onClick = { onSpeakPhrase(card, speechKey, false) },
                                            modifier = Modifier.testTag("flashcard_speak_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = stringResource(R.string.cd_speak_normal)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onSpeakPhrase(card, speechKey, true) },
                                            modifier = Modifier.testTag("flashcard_slow_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.SlowMotionVideo,
                                                contentDescription = stringResource(R.string.cd_speak_slow),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Tap card to reveal Somali translation",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = baro.mutedText
                                    )
                                }
                            } else {
                                // Back: Somali + Transliteration + Macallin note (mirrored back cleanly)
                                Column(
                                    modifier = Modifier.graphicsLayer { rotationY = 180f },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = card.transliteration,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = card.somali,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Literal: \"${card.literalMeaning}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                        textAlign = TextAlign.Center
                                    )
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Macallin: ${card.teacherTip}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Rating Buttons
                    Text(
                        text = "How well do you know this phrase?",
                        style = MaterialTheme.typography.labelMedium,
                        color = baro.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onRateCard(card.id, CardMastery.NEW)
                                isFlipped = false
                                currentIndex = if (safeIndex + 1 < deck.size) safeIndex + 1 else 0
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = baro.terracottaContainer,
                                contentColor = baro.onTerracottaContainer
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("flashcard_rate_hard")
                        ) {
                            Text("Hard", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = {
                                onRateCard(card.id, CardMastery.LEARNING)
                                isFlipped = false
                                currentIndex = if (safeIndex + 1 < deck.size) safeIndex + 1 else 0
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = baro.goldContainer,
                                contentColor = baro.onGoldContainer
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("flashcard_rate_review")
                        ) {
                            Text("Review", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = {
                                onRateCard(card.id, CardMastery.MASTERED)
                                isFlipped = false
                                currentIndex = if (safeIndex + 1 < deck.size) safeIndex + 1 else 0
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = baro.successContainer,
                                contentColor = baro.success
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("flashcard_rate_mastered")
                        ) {
                            Text("Got it!", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
