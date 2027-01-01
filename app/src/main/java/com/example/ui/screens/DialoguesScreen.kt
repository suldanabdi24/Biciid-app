package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumRepository
import com.example.model.UserProgressState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.arabicScriptStyle

@Composable
fun DialogueListScreen(
    state: UserProgressState,
    onOpenDialogue: (String) -> Unit,
    onBack: () -> Unit
) {
    val baro = LocalBaroColors.current

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Real-Life Dialogues",
            subtitle = "Tripoli conversations with audio & check",
            onBack = onBack
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CurriculumRepository.dialogues, key = { it.id }) { scenario ->
                    val isDone = scenario.id in state.completedDialogueIds
                    Surface(
                        onClick = { onOpenDialogue(scenario.id) },
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        border = BorderStroke(
                            1.dp,
                            if (isDone) baro.success.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialogue_card_${scenario.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isDone) baro.successContainer else baro.goldContainer,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.Forum,
                                        contentDescription = null,
                                        tint = if (isDone) baro.success else baro.onGoldContainer,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = scenario.titleSomali,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${scenario.titleArabic} • ${scenario.setting}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = scenario.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = baro.mutedText,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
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
fun DialoguePlayerScreen(
    dialogueId: String,
    state: UserProgressState,
    speakingId: String?,
    onSpeakArabic: (String, String, Boolean) -> Unit,
    onCompleteDialogue: (String) -> Unit,
    onBack: () -> Unit
) {
    val scenario = CurriculumRepository.dialogues.firstOrNull { it.id == dialogueId }
    val baro = LocalBaroColors.current
    var showSomali by rememberSaveable { mutableStateOf(true) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }

    if (scenario == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(title = "Dialogue", onBack = onBack)
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Dialogue not found.")
            }
        }
        return
    }

    val isDone = scenario.id in state.completedDialogueIds

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = scenario.titleSomali,
            subtitle = "${scenario.setting} • Level ${scenario.levelId}",
            onBack = onBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = showSomali,
                            onClick = { showSomali = !showSomali },
                            label = { Text(if (showSomali) "Somali Visible" else "Arabic Only") },
                            modifier = Modifier.testTag("dialogue_toggle_somali")
                        )
                        Text(
                            text = "${scenario.lines.size} turns",
                            style = MaterialTheme.typography.labelMedium,
                            color = baro.mutedText
                        )
                    }
                }

                itemsIndexed(scenario.lines) { idx, line ->
                    val speechKey = "dlg_${scenario.id}_$idx"
                    val isSpeaking = speakingId == speechKey
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (line.isSpeakerA) Arrangement.Start else Arrangement.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (line.isSpeakerA) 4.dp else 18.dp,
                                bottomEnd = if (line.isSpeakerA) 18.dp else 4.dp
                            ),
                            color = if (line.isSpeakerA) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth(0.92f)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = line.speakerLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (line.isSpeakerA) baro.terracotta else MaterialTheme.colorScheme.primary
                                    )
                                    FilledTonalIconButton(
                                        onClick = { onSpeakArabic(line.arabicPlain, speechKey, false) },
                                        modifier = Modifier.testTag("dialogue_speak_$idx")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = stringResource(R.string.cd_speak_normal),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (state.preferences.showTashkeel) line.arabicTashkeel else line.arabicPlain,
                                    style = arabicScriptStyle(baseSizeSp = 21f, scale = state.preferences.arabicTextScale),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = line.transliteration,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                AnimatedVisibility(visible = showSomali) {
                                    Column {
                                        Text(
                                            text = line.somali,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                        if (line.tip.isNotBlank()) {
                                            Text(
                                                text = "Tip: ${line.tip}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = baro.mutedText,
                                                modifier = Modifier.padding(top = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Comprehension Check
                item {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Quick Check • Hubi Fahamkaaga",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                itemsIndexed(scenario.checks) { qIdx, check ->
                    val chosen = selectedAnswers[qIdx]
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = check.questionSomali,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            check.options.forEachIndexed { optIdx, optText ->
                                val isSelected = chosen == optIdx
                                val isCorrect = optIdx == check.correctIndex
                                val bg = when {
                                    chosen == null -> MaterialTheme.colorScheme.surfaceContainerLow
                                    isCorrect -> baro.successContainer
                                    isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                                }
                                Surface(
                                    onClick = { selectedAnswers[qIdx] = optIdx },
                                    shape = MaterialTheme.shapes.small,
                                    color = bg,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("dialogue_q${qIdx}_opt$optIdx")
                                ) {
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { onCompleteDialogue(scenario.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDone) baro.success else MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complete_dialogue_button")
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (isDone) "Dialogue Completed (Review +10 XP)" else "Mark Dialogue Complete (+30 XP)")
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
