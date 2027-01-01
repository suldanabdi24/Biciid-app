package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PhraseEntry
import com.example.model.QuizMode
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.arabicScriptStyle
import com.example.viewmodel.QuizEngine
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizSessionScreen(
    mode: QuizMode,
    levelFilter: Int?,
    arabicScale: Float,
    onSpeakPhrase: (PhraseEntry, String, Boolean) -> Unit,
    onFinishQuiz: (QuizMode, Int?, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val baro = LocalBaroColors.current
    var sessionSeed by remember { mutableIntStateOf(0) }
    val questions = remember(mode, levelFilter, sessionSeed) {
        QuizEngine.generateQuestions(mode, levelFilter)
    }

    var currentIndex by remember(sessionSeed) { mutableIntStateOf(0) }
    var correctCount by remember(sessionSeed) { mutableIntStateOf(0) }
    var answeredIndex by remember(sessionSeed) { mutableStateOf<Int?>(null) }
    var builderCheckedCorrect by remember(sessionSeed) { mutableStateOf<Boolean?>(null) }
    var finished by remember(sessionSeed) { mutableStateOf(false) }
    var timeLeft by remember(sessionSeed) { mutableIntStateOf(60) }
    var recorded by remember(sessionSeed) { mutableStateOf(false) }

    val pickedWords = remember(sessionSeed, currentIndex) { mutableStateListOf<Pair<Int, String>>() }

    val activeQuestion = questions.getOrNull(currentIndex)

    // Auto-speak listening quiz question
    LaunchedEffect(activeQuestion?.id, mode) {
        if (mode == QuizMode.LISTENING && activeQuestion != null && !finished) {
            onSpeakPhrase(activeQuestion.phrase, "quiz_${activeQuestion.id}", false)
        }
    }

    // 60-second countdown for Speed Drill
    LaunchedEffect(mode, finished, sessionSeed) {
        if (mode == QuizMode.SPEED_DRILL && !finished) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft -= 1
            }
            finished = true
        }
    }

    // Record result once when quiz finishes
    LaunchedEffect(finished) {
        if (finished && !recorded && questions.isNotEmpty()) {
            recorded = true
            val answeredTotal = if (mode == QuizMode.SPEED_DRILL) {
                (currentIndex + if (answeredIndex != null) 1 else 0).coerceAtLeast(1)
            } else {
                questions.size
            }
            val pct = ((correctCount * 100f) / answeredTotal.toFloat()).toInt().coerceIn(0, 100)
            onFinishQuiz(mode, levelFilter, pct, correctCount)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = mode.title,
            subtitle = if (levelFilter != null) "Level $levelFilter" else "All Levels",
            onBack = onBack,
            trailing = {
                if (mode == QuizMode.SPEED_DRILL && !finished) {
                    Surface(
                        shape = CircleShape,
                        color = if (timeLeft <= 10) MaterialTheme.colorScheme.errorContainer else baro.goldContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = if (timeLeft <= 10) MaterialTheme.colorScheme.error else baro.onGoldContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${timeLeft}s",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (timeLeft <= 10) MaterialTheme.colorScheme.error else baro.onGoldContainer
                            )
                        }
                    }
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (finished || activeQuestion == null) {
                val denom = if (mode == QuizMode.SPEED_DRILL) {
                    currentIndex.coerceAtLeast(1)
                } else {
                    questions.size.coerceAtLeast(1)
                }
                val percent = ((correctCount * 100f) / denom).toInt().coerceIn(0, 100)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 580.dp)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = baro.goldContainer,
                        modifier = Modifier.size(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = baro.gold,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = if (percent >= 80) "Heer Sare! (Excellent!)" else "Aad baad u dadaashay!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "$correctCount / $denom correct ($percent%)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Text(
                        text = "XP added and high score saved to your device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = baro.mutedText,
                        modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = onBack,
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            modifier = Modifier.testTag("quiz_done_back")
                        ) {
                            Text("Back")
                        }
                        Button(
                            onClick = { sessionSeed += 1 },
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                            modifier = Modifier.testTag("quiz_retry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Play Again")
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Progress bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Question ${currentIndex + 1} / ${questions.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = baro.mutedText
                        )
                        Text(
                            text = "Score: $correctCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = baro.success
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        strokeCap = StrokeCap.Round
                    )

                    // Prompt Surface
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            when (mode) {
                                QuizMode.LISTENING -> {
                                    Text(
                                        text = "Dhageyso oo dooro macnaha",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = baro.mutedText
                                    )
                                    FilledTonalButton(
                                        onClick = { onSpeakPhrase(activeQuestion.phrase, "quiz_${activeQuestion.id}", false) },
                                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                                        modifier = Modifier.testTag("quiz_listen_play")
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = stringResource(R.string.cd_speak_normal))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Play Voice")
                                    }
                                    OutlinedButton(
                                        onClick = { onSpeakPhrase(activeQuestion.phrase, "quiz_${activeQuestion.id}", true) },
                                        modifier = Modifier.testTag("quiz_listen_slow")
                                    ) {
                                        Text("Play Slowly (0.65x)")
                                    }
                                }
                                QuizMode.SENTENCE_BUILDER -> {
                                    Text(
                                        text = "Build this phrase in Tripoli Arabic:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = activeQuestion.promptText,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                else -> {
                                    val isArabicPrompt = activeQuestion.promptText == activeQuestion.phrase.arabicTashkeel
                                    Text(
                                        text = if (isArabicPrompt) "What does this mean in Somali?" else "How do you say this in Tripoli Arabic?",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = activeQuestion.promptText,
                                        style = if (isArabicPrompt) {
                                            arabicScriptStyle(baseSizeSp = 28f, scale = arabicScale)
                                        } else {
                                            MaterialTheme.typography.headlineSmall
                                        },
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    if (isArabicPrompt) {
                                        Text(
                                            text = activeQuestion.phrase.transliteration,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = baro.mutedText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Answer Area
                    if (mode == QuizMode.SENTENCE_BUILDER) {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                when (builderCheckedCorrect) {
                                    true -> baro.success
                                    false -> MaterialTheme.colorScheme.error
                                    null -> MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("builder_answer_box")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                if (pickedWords.isEmpty()) {
                                    Text(
                                        text = "Tap word chips below in order...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = baro.mutedText,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp)
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        pickedWords.toList().forEachIndexed { pos, pair ->
                                            Surface(
                                                onClick = {
                                                    if (builderCheckedCorrect == null) pickedWords.removeAt(pos)
                                                },
                                                shape = MaterialTheme.shapes.small,
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = pair.second,
                                                    style = arabicScriptStyle(baseSizeSp = 19f, scale = arabicScale),
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Word Bank Chips
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            activeQuestion.shuffledWords.forEachIndexed { wIdx, word ->
                                val used = pickedWords.any { it.first == wIdx }
                                Surface(
                                    onClick = {
                                        if (!used && builderCheckedCorrect == null) {
                                            pickedWords.add(wIdx to word)
                                        }
                                    },
                                    enabled = !used && builderCheckedCorrect == null,
                                    shape = MaterialTheme.shapes.small,
                                    color = if (used) MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.testTag("builder_chip_$wIdx")
                                ) {
                                    Text(
                                        text = word,
                                        style = arabicScriptStyle(baseSizeSp = 20f, scale = arabicScale),
                                        color = if (used) baro.mutedText.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        if (builderCheckedCorrect != null) {
                            val ok = builderCheckedCorrect == true
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = if (ok) baro.successContainer else MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (ok) "Sax! Correct order!" else "Correct phrase:",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (ok) baro.success else MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = activeQuestion.phrase.arabicPlain,
                                        style = arabicScriptStyle(baseSizeSp = 20f, scale = arabicScale),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (builderCheckedCorrect == null) {
                                OutlinedButton(
                                    onClick = { pickedWords.clear() },
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier.weight(0.4f)
                                ) {
                                    Icon(Icons.Rounded.Backspace, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Clear")
                                }
                                Button(
                                    onClick = {
                                        val isCorrect = pickedWords.map { it.second } == activeQuestion.expectedWords
                                        builderCheckedCorrect = isCorrect
                                        if (isCorrect) correctCount += 1
                                        onSpeakPhrase(activeQuestion.phrase, "builder_check", false)
                                    },
                                    enabled = pickedWords.size == activeQuestion.expectedWords.size,
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier
                                        .weight(0.6f)
                                        .testTag("builder_check_button")
                                ) {
                                    Text("Check Answer")
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (currentIndex + 1 >= questions.size) {
                                            finished = true
                                        } else {
                                            currentIndex += 1
                                            builderCheckedCorrect = null
                                        }
                                    },
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("quiz_next_button")
                                ) {
                                    Text(if (currentIndex + 1 >= questions.size) "See Results" else "Next Question")
                                }
                            }
                        }
                    } else {
                        // Multiple Choice / Listening / Speed Drill options
                        activeQuestion.options.forEachIndexed { idx, opt ->
                            val isChosen = answeredIndex == idx
                            val isCorrect = idx == activeQuestion.correctIndex
                            val bgColor = when {
                                answeredIndex == null -> MaterialTheme.colorScheme.surface
                                isCorrect -> baro.successContainer
                                isChosen && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val borderColor = when {
                                answeredIndex == null -> MaterialTheme.colorScheme.outlineVariant
                                isCorrect -> baro.success
                                isChosen && !isCorrect -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            Surface(
                                onClick = {
                                    if (answeredIndex == null) {
                                        answeredIndex = idx
                                        if (isCorrect) correctCount += 1
                                        if (mode != QuizMode.LISTENING) {
                                            onSpeakPhrase(activeQuestion.phrase, "quiz_fb", false)
                                        }
                                    }
                                },
                                shape = MaterialTheme.shapes.medium,
                                color = bgColor,
                                border = BorderStroke(1.2.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (answeredIndex != null && isCorrect) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Correct",
                                            tint = baro.success
                                        )
                                    }
                                }
                            }
                        }

                        if (answeredIndex != null) {
                            Button(
                                onClick = {
                                    if (currentIndex + 1 >= questions.size) {
                                        finished = true
                                    } else {
                                        currentIndex += 1
                                        answeredIndex = null
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                contentPadding = PaddingValues(vertical = 15.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_button")
                            ) {
                                Text(if (currentIndex + 1 >= questions.size) "See Results" else "Next Question")
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
