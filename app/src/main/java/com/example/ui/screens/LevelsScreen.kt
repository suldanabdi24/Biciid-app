package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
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
import com.example.data.CurriculumRepository
import com.example.model.UserProgressState
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.arabicScriptStyle

private data class LevelVocabItem(
    val key: String,
    val levelId: Int,
    val levelTitle: String,
    val arabic: String,
    val transliteration: String,
    val somaliMeaning: String,
    val grammarNote: String
)

@Composable
fun LevelsScreen(
    state: UserProgressState,
    speakingId: String?,
    isLevelUnlocked: (Int) -> Boolean,
    getLevelProgress: (Int) -> Float,
    onOpenLesson: (String) -> Unit,
    onOpenSoundLab: () -> Unit,
    onOpenNotebook: () -> Unit,
    onSpeakWord: (String, String) -> Unit,
    onAddNote: (String, String, String) -> Unit
) {
    val baro = LocalBaroColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Casharro, 1 = Erayo
    var vocabLevelFilter by rememberSaveable { mutableIntStateOf(0) } // 0 = All
    var vocabQuery by rememberSaveable { mutableStateOf("") }
    var visibleVocabCount by rememberSaveable { mutableIntStateOf(VOCAB_PAGE_SIZE) }

    LaunchedEffect(vocabLevelFilter, vocabQuery) {
        visibleVocabCount = VOCAB_PAGE_SIZE
    }

    val allVocab by produceState(initialValue = emptyList<LevelVocabItem>(), selectedTab) {
        if (selectedTab == 1 && value.isEmpty()) {
            value = withContext(Dispatchers.Default) {
                val seen = HashSet<String>(4096)
                buildList {
                    CurriculumRepository.levels.forEach { level ->
                        level.lessons.forEach { lesson ->
                            lesson.phrases.forEach { phrase ->
                                phrase.tokens.forEach { token ->
                                    val dedupKey = "${level.id}|${token.arabic.trim()}"
                                    if (seen.add(dedupKey)) {
                                        add(
                                            LevelVocabItem(
                                                key = "vocab_${level.id}_${token.arabic}_${token.transliteration}",
                                                levelId = level.id,
                                                levelTitle = level.titleSomali,
                                                arabic = token.arabic,
                                                transliteration = token.transliteration,
                                                somaliMeaning = token.somaliMeaning,
                                                grammarNote = token.grammarNote
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val filteredVocab by produceState(
        initialValue = emptyList<LevelVocabItem>(),
        allVocab,
        vocabLevelFilter,
        vocabQuery
    ) {
        if (allVocab.isEmpty()) {
            value = emptyList()
            return@produceState
        }
        if (vocabQuery.isNotBlank()) delay(140L)
        value = withContext(Dispatchers.Default) {
            val q = vocabQuery.trim().lowercase()
            allVocab.filter { item ->
                val matchLevel = vocabLevelFilter == 0 || item.levelId == vocabLevelFilter
                val matchQuery = q.isEmpty() ||
                    item.arabic.contains(q) ||
                    item.transliteration.lowercase().contains(q) ||
                    item.somaliMeaning.lowercase().contains(q) ||
                    item.grammarNote.lowercase().contains(q)
                matchLevel && matchQuery
            }
        }
    }
    val visibleVocab = filteredVocab.take(visibleVocabCount)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Heerarka & Erayada",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "5 heer • ${CurriculumRepository.allLessons.size} cashar • ${CurriculumRepository.allPhrases.size} jumladood",
                                style = MaterialTheme.typography.bodyMedium,
                                color = baro.mutedText,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Surface(
                            onClick = onOpenNotebook,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("levels_open_notebook_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = "Open Notebook",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Notes (${state.customNotes.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf("Casharro (Levels)", "Erayo (Vocabulary)").forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(idx, 2),
                                modifier = Modifier.testTag("levels_tab_$idx")
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                // Sound Lab Highlight Banner
                item {
                    Surface(
                        onClick = onOpenSoundLab,
                        shape = MaterialTheme.shapes.large,
                        color = baro.terracottaContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("levels_sound_lab_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = baro.terracotta,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Shaybaarka Codka & Jawaabaha",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = baro.onTerracottaContainer
                                )
                                Text(
                                    text = "Xeerka ق → G, 10 jawaabood & isbarbardhig",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = baro.onTerracottaContainer.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = baro.onTerracottaContainer
                            )
                        }
                    }
                }

                items(CurriculumRepository.levels, key = { it.id }) { level ->
                    val unlocked = isLevelUnlocked(level.id)
                    val progress = getLevelProgress(level.id)
                    val doneCount = level.lessons.count { it.id in state.completedLessonIds }

                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = if (unlocked) 1.dp else 0.dp,
                        border = BorderStroke(
                            1.dp,
                            if (progress >= 1f) baro.success.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = when {
                                        progress >= 1f -> baro.successContainer
                                        unlocked -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                    },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (!unlocked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = "Locked",
                                                tint = baro.mutedText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "${level.id}",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = if (progress >= 1f) baro.success else MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = level.titleSomali,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Text(
                                                text = level.difficultyLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = baro.mutedText,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = level.titleArabic,
                                        style = arabicScriptStyle(baseSizeSp = 17f, scale = 1f, weight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "$doneCount/${level.lessons.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (progress >= 1f) baro.success else baro.mutedText
                                )
                            }

                            Text(
                                text = level.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = baro.mutedText,
                                modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)
                            )

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = if (progress >= 1f) baro.success else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                strokeCap = StrokeCap.Round
                            )

                            if (!unlocked) {
                                Text(
                                    text = "Dhammee 1 cashar oo Heerka ${level.id - 1} ah ama fur Dhammaan Heerarka gudaha Dejinta.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = baro.terracotta,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                level.lessons.forEach { lesson ->
                                    val isDone = lesson.id in state.completedLessonIds
                                    Surface(
                                        onClick = { if (unlocked) onOpenLesson(lesson.id) },
                                        enabled = unlocked,
                                        shape = MaterialTheme.shapes.medium,
                                        color = if (isDone) {
                                            baro.successContainer.copy(alpha = 0.55f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerLow
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (isDone) baro.success.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("lesson_row_${lesson.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = if (isDone) "Completed" else "Open lesson",
                                                tint = when {
                                                    !unlocked -> baro.mutedText.copy(alpha = 0.5f)
                                                    isDone -> baro.success
                                                    else -> MaterialTheme.colorScheme.primary
                                                },
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${lesson.order}. ${lesson.titleSomali}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = if (unlocked) MaterialTheme.colorScheme.onSurface else baro.mutedText
                                                )
                                                Text(
                                                    text = "${lesson.titleArabic} • ${lesson.phrases.size} phrases",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = baro.mutedText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Vocabulary Browser Tab
                item {
                    OutlinedTextField(
                        value = vocabQuery,
                        onValueChange = { vocabQuery = it },
                        placeholder = { Text("Raadi eray Carabi, dhawaaq ama Soomaali...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (vocabQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { vocabQuery = "" },
                                    modifier = Modifier.testTag("vocab_clear_search")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_clear_search))
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vocab_search_input")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = vocabLevelFilter == 0,
                                onClick = { vocabLevelFilter = 0 },
                                label = { Text("Dhammaan") },
                                modifier = Modifier.testTag("vocab_filter_all")
                            )
                        }
                        items(CurriculumRepository.levels, key = { "vf_${it.id}" }) { lvl ->
                            FilterChip(
                                selected = vocabLevelFilter == lvl.id,
                                onClick = { vocabLevelFilter = lvl.id },
                                label = { Text("Heer ${lvl.id}") },
                                modifier = Modifier.testTag("vocab_filter_${lvl.id}")
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "${filteredVocab.size} eray • Taabo codka si aad u maqasho ama +Note si aad u kaydiso",
                        style = MaterialTheme.typography.bodySmall,
                        color = baro.mutedText
                    )
                }

                if (filteredVocab.isEmpty()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Eray la mid ah lama helin. Nadiifi raadinta ama dooro Heer kale.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = baro.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    }
                } else {
                    items(visibleVocab, key = { it.key }, contentType = { "vocab_row" }) { item ->
                        val isSpeaking = speakingId == item.key
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            border = BorderStroke(
                                1.dp,
                                if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalIconButton(
                                    onClick = { onSpeakWord(item.arabic, item.key) },
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = if (isSpeaking) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("vocab_speak_${item.levelId}_${item.transliteration}")
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = stringResource(R.string.cd_speak_normal),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Text(
                                                text = "H${item.levelId}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = baro.mutedText,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                        Text(
                                            text = item.transliteration,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = item.somaliMeaning,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (item.grammarNote.isNotBlank()) {
                                        Text(
                                            text = item.grammarNote,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = baro.mutedText
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = item.arabic,
                                        style = arabicScriptStyle(baseSizeSp = 20f, scale = state.preferences.arabicTextScale),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.End
                                    )
                                    IconButton(
                                        onClick = { onAddNote(item.arabic, item.transliteration, item.somaliMeaning) },
                                        modifier = Modifier.testTag("vocab_note_${item.levelId}_${item.transliteration}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EditNote,
                                            contentDescription = "Ku dar Buugga Xusuusta",
                                            tint = baro.terracotta,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (visibleVocabCount < filteredVocab.size) {
                        item(key = "vocab_load_more") {
                            OutlinedButton(
                                onClick = { visibleVocabCount += VOCAB_PAGE_SIZE },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("vocab_load_more_button")
                            ) {
                                val remaining = filteredVocab.size - visibleVocabCount
                                Text("Muuji ${remaining.coerceAtMost(VOCAB_PAGE_SIZE)} eray kale ($remaining oo haray)")
                            }
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}

private const val VOCAB_PAGE_SIZE = 60
