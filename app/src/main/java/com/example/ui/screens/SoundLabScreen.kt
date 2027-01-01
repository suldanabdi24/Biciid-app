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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.arabicScriptStyle

@Composable
fun SoundLabScreen(
    arabicScale: Float,
    speakingId: String?,
    onVisited: () -> Unit,
    onSpeakArabic: (String, String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val baro = LocalBaroColors.current

    LaunchedEffect(Unit) { onVisited() }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Tripoli Accent Lab",
            subtitle = "Sounds, real replies & Fusha swaps",
            onBack = onBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf("Sounds", "Replies (10)", "Cognates").forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(idx, 3),
                                modifier = Modifier.testTag("sound_lab_tab_$idx")
                            ) {
                                Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            }
                        }
                    }
                }

                when (selectedTab) {
                    0 -> {
                        items(CurriculumRepository.soundRules, key = { it.id }) { rule ->
                            val key = "rule_${rule.id}"
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Surface(
                                            shape = MaterialTheme.shapes.medium,
                                            color = baro.terracottaContainer
                                        ) {
                                            Text(
                                                text = rule.arabicSymbol,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = baro.onTerracottaContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = rule.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = rule.somaliBridge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Text(
                                        text = rule.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 10.dp)
                                    )
                                    Surface(
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            FilledTonalIconButton(
                                                onClick = { onSpeakArabic(rule.examplePlain, key, false) },
                                                modifier = Modifier.testTag("speak_rule_${rule.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                    contentDescription = stringResource(R.string.cd_speak_normal),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = rule.exampleArabic,
                                                    style = arabicScriptStyle(baseSizeSp = 20f, scale = arabicScale),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    textAlign = TextAlign.End,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Text(
                                                    text = "${rule.exampleTranslit} — ${rule.exampleSomali}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = baro.mutedText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Fusha vs Spoken Tripoli Cheat Sheet
                        item {
                            Text(
                                text = "Textbook Fusha → Real Tripoli Street",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(CurriculumRepository.dialectContrasts, key = { it.id }) { dc ->
                            val key = "dc_${dc.id}"
                            Surface(
                                onClick = { onSpeakArabic(dc.tripoliPlain, key, false) },
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (speakingId == key) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dc.meaningSomali,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Not ${dc.fushaArabic}  •  Say: ${dc.tripoliTranslit}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = baro.mutedText
                                        )
                                    }
                                    Text(
                                        text = dc.tripoliArabic,
                                        style = arabicScriptStyle(baseSizeSp = 19f, scale = arabicScale),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = baro.successContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Forum,
                                        contentDescription = null,
                                        tint = baro.success
                                    )
                                    Text(
                                        text = "How Tripoli locals actually talk back! Tap either line to hear the pronunciation.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        items(CurriculumRepository.libyanReplies, key = { it.id }) { ex ->
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = baro.goldContainer
                                    ) {
                                        Text(
                                            text = ex.contextLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = baro.onGoldContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }

                                    // When you hear
                                    Surface(
                                        onClick = { onSpeakArabic(ex.heardPlain, "heard_${ex.id}", false) },
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = stringResource(R.string.cd_speak_normal),
                                                tint = baro.terracotta,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "They say:",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = baro.terracotta
                                                )
                                                Text(
                                                    text = ex.heardArabic,
                                                    style = arabicScriptStyle(baseSizeSp = 19f, scale = arabicScale),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    textAlign = TextAlign.End,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Text(
                                                    text = "${ex.heardTranslit} — ${ex.heardSomali}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = baro.mutedText
                                                )
                                            }
                                        }
                                    }

                                    // How you reply
                                    Surface(
                                        onClick = { onSpeakArabic(ex.replyPlain, "rep_${ex.id}", false) },
                                        shape = MaterialTheme.shapes.medium,
                                        color = baro.successContainer.copy(alpha = 0.65f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = stringResource(R.string.cd_speak_normal),
                                                tint = baro.success,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "You reply:",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = baro.success
                                                )
                                                Text(
                                                    text = ex.replyArabic,
                                                    style = arabicScriptStyle(baseSizeSp = 19f, scale = arabicScale),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    textAlign = TextAlign.End,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Text(
                                                    text = "${ex.replyTranslit} — ${ex.replySomali}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "Macallin: ${ex.socialTip}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = baro.mutedText
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = baro.goldContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = baro.onGoldContainer
                                    )
                                    Text(
                                        text = "You already know dozens of Tripoli words through Somali! Tap any card to hear the Libyan pronunciation.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = baro.onGoldContainer
                                    )
                                }
                            }
                        }

                        items(CurriculumRepository.cognatePairs, key = { it.id }) { pair ->
                            val key = "cog_${pair.id}"
                            Surface(
                                onClick = { onSpeakArabic(pair.arabicPlain, key, false) },
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (speakingId == key) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cognate_${pair.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                    contentDescription = stringResource(R.string.cd_speak_normal),
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = pair.somaliWord,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${pair.meaning} • ${pair.transliteration}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = baro.mutedText
                                            )
                                        }
                                    }
                                    Text(
                                        text = pair.arabicTashkeel,
                                        style = arabicScriptStyle(baseSizeSp = 22f, scale = arabicScale),
                                        color = MaterialTheme.colorScheme.primary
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
