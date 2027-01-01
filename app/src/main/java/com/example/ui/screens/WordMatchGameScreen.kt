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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurriculumRepository
import com.example.model.PhraseEntry
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.arabicScriptStyle
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun WordMatchGameScreen(
    levelFilter: Int?,
    arabicScale: Float,
    onSpeakPhrase: (PhraseEntry, String, Boolean) -> Unit,
    onWin: (Int) -> Unit,
    onBack: () -> Unit
) {
    val baro = LocalBaroColors.current
    var roundSeed by remember { mutableIntStateOf(0) }

    val pairs = remember(roundSeed, levelFilter) {
        val pool = if (levelFilter != null) {
            CurriculumRepository.allPhrases.filter { it.levelId == levelFilter }
        } else {
            CurriculumRepository.allPhrases
        }
        pool.shuffled(Random).take(6)
    }
    val leftArabic = remember(pairs) { pairs.shuffled(Random) }
    val rightSomali = remember(pairs) { pairs.shuffled(Random) }

    val matchedIds = remember(roundSeed) { mutableStateListOf<String>() }
    var selectedArabicId by remember(roundSeed) { mutableStateOf<String?>(null) }
    var selectedSomaliId by remember(roundSeed) { mutableStateOf<String?>(null) }
    var wrongFlash by remember(roundSeed) { mutableStateOf(false) }
    var mistakes by remember(roundSeed) { mutableIntStateOf(0) }
    var rewarded by remember(roundSeed) { mutableStateOf(false) }

    val allDone = matchedIds.size == pairs.size && pairs.isNotEmpty()

    LaunchedEffect(selectedArabicId, selectedSomaliId) {
        val aId = selectedArabicId
        val sId = selectedSomaliId
        if (aId != null && sId != null) {
            if (aId == sId) {
                matchedIds.add(aId)
                selectedArabicId = null
                selectedSomaliId = null
            } else {
                wrongFlash = true
                mistakes += 1
                delay(450L)
                wrongFlash = false
                selectedArabicId = null
                selectedSomaliId = null
            }
        }
    }

    LaunchedEffect(allDone) {
        if (allDone && !rewarded) {
            rewarded = true
            onWin(mistakes)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Isku-Aadi Erayada",
            subtitle = "Liibiyaan ↔ Soomaali • ${matchedIds.size}/${pairs.size}",
            onBack = onBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (allDone) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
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
                        text = "Hambalyo! Aad baad u wacan tahay!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Waxaad isku aadisay ${pairs.size} lammaane (Khaladaad: $mistakes).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = baro.mutedText,
                        modifier = Modifier.padding(top = 6.dp, bottom = 22.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onBack) { Text("Dib u noqo") }
                        Button(
                            onClick = { roundSeed += 1 },
                            modifier = Modifier.testTag("match_play_again_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mar kale ciyaar")
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Taabo erayga Liibiyaanka ah, kaddib dooro macnihiisa Soomaaliga ah. Khaladaad: $mistakes",
                        style = MaterialTheme.typography.bodySmall,
                        color = baro.mutedText
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Left Column: Libyan Arabic
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Liibiyaan",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            leftArabic.forEach { item ->
                                val isMatched = item.id in matchedIds
                                val isSelected = selectedArabicId == item.id
                                val isWrong = wrongFlash && isSelected
                                Surface(
                                    onClick = {
                                        if (!isMatched && !wrongFlash) {
                                            selectedArabicId = item.id
                                            onSpeakPhrase(item, "match_${item.id}", false)
                                        }
                                    },
                                    enabled = !isMatched,
                                    shape = MaterialTheme.shapes.medium,
                                    color = when {
                                        isMatched -> baro.successContainer.copy(alpha = 0.6f)
                                        isWrong -> MaterialTheme.colorScheme.errorContainer
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = when {
                                            isMatched -> baro.success
                                            isWrong -> MaterialTheme.colorScheme.error
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("match_ar_${item.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        if (isMatched) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = baro.success,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.arabicPlain,
                                                style = arabicScriptStyle(baseSizeSp = 17f, scale = arabicScale),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth(),
                                                maxLines = 2
                                            )
                                            Text(
                                                text = item.transliteration,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = baro.mutedText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Right Column: Somali Meaning
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Soomaali",
                                style = MaterialTheme.typography.labelLarge,
                                color = baro.terracotta
                            )
                            rightSomali.forEach { item ->
                                val isMatched = item.id in matchedIds
                                val isSelected = selectedSomaliId == item.id
                                val isWrong = wrongFlash && isSelected
                                Surface(
                                    onClick = {
                                        if (!isMatched && !wrongFlash) {
                                            selectedSomaliId = item.id
                                        }
                                    },
                                    enabled = !isMatched,
                                    shape = MaterialTheme.shapes.medium,
                                    color = when {
                                        isMatched -> baro.successContainer.copy(alpha = 0.6f)
                                        isWrong -> MaterialTheme.colorScheme.errorContainer
                                        isSelected -> baro.terracottaContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = when {
                                            isMatched -> baro.success
                                            isWrong -> MaterialTheme.colorScheme.error
                                            isSelected -> baro.terracotta
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("match_so_${item.id}")
                                ) {
                                    Text(
                                        text = item.somali,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 18.dp),
                                        maxLines = 3
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
