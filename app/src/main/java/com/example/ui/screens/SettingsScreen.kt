package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.controller.TtsStatus
import com.example.model.AccentPalette
import com.example.model.ThemeMode
import com.example.model.UserProgressState
import com.example.ui.components.HandDrawnSignature
import com.example.ui.components.StoreComingSoonRow
import com.example.ui.theme.AmberPrimaryLight
import com.example.ui.theme.EmeraldPrimaryLight
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.MedBluePrimaryLight
import com.example.ui.theme.TealPrimaryLight
import com.example.ui.theme.arabicScriptStyle
import com.example.ui.theme.calligraphicArabicStyle
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: UserProgressState,
    ttsStatus: TtsStatus,
    activeLocaleLabel: String,
    lastTtsError: String? = null,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentPaletteChange: (AccentPalette) -> Unit,
    onToggleTashkeel: (Boolean) -> Unit,
    onToggleTranslit: (Boolean) -> Unit,
    onToggleSomali: (Boolean) -> Unit,
    onToggleNotes: (Boolean) -> Unit,
    onArabicScaleChange: (Float) -> Unit,
    onTtsRateChange: (Float) -> Unit,
    onTtsPitchChange: (Float) -> Unit,
    onDailyGoalChange: (Int) -> Unit,
    onFreeExploreChange: (Boolean) -> Unit,
    onTestVoice: () -> Unit,
    onResetProgress: () -> Unit
) {
    val baro = LocalBaroColors.current
    val context = LocalContext.current
    val prefs = state.preferences
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(stringResource(R.string.reset_confirm_title)) },
            text = { Text(stringResource(R.string.reset_confirm_body)) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Dejinta & Midabbada",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Waxay ku kaydsamaan SharedPreferences • Offline",
                        style = MaterialTheme.typography.bodyMedium,
                        color = baro.mutedText,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Theme & Accent Studio
            item {
                SettingsCard(title = "Muuqaalka & Midabbada", icon = Icons.Rounded.Palette) {
                    Text(
                        text = "Qaabka Shaashadda (Theme)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Auto (Mobilka) • Day (Maalin) • Dark (Habeen)",
                        style = MaterialTheme.typography.bodySmall,
                        color = baro.mutedText,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 14.dp)
                    ) {
                        ThemeMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = prefs.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size),
                                modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}")
                            ) {
                                Text(mode.label)
                            }
                        }
                    }

                    Text(
                        text = "Midabka Aasaasiga ah",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AccentPalette.entries.forEach { palette ->
                            val swatch = when (palette) {
                                AccentPalette.SAHARA_TEAL -> TealPrimaryLight
                                AccentPalette.MEDITERRANEAN_BLUE -> MedBluePrimaryLight
                                AccentPalette.OASIS_EMERALD -> EmeraldPrimaryLight
                                AccentPalette.AMBER_SUN -> AmberPrimaryLight
                            }
                            val selected = prefs.accentPalette == palette
                            Surface(
                                onClick = { onAccentPaletteChange(palette) },
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) swatch else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("accent_${palette.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(swatch),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = palette.label.split(" ").first(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // On-Device Arabic Voice Pronunciation
            item {
                SettingsCard(title = "Codka Carabiga (TTS)", icon = Icons.Rounded.RecordVoiceOver) {
                    val statusText = when (ttsStatus) {
                        TtsStatus.READY -> "Codka shaqaynaya: $activeLocaleLabel"
                        TtsStatus.MISSING_ARABIC_VOICE -> "Codka Carabiga ma jiro — ka soo deji Dejinta taleefanka."
                        TtsStatus.INITIALIZING -> "Waxaan baaraynaa codadka qalabka..."
                        TtsStatus.ERROR -> "Codka hadda lama heli karo."
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (ttsStatus == TtsStatus.READY) baro.successContainer else baro.goldContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = if (ttsStatus == TtsStatus.READY) baro.success else baro.onGoldContainer
                            )
                            if (!lastTtsError.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Faahfaahin: $lastTtsError",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.testTag("tts_error_detail")
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Speech Speed: ${(prefs.ttsSpeechRate * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = prefs.ttsSpeechRate,
                        onValueChange = onTtsRateChange,
                        valueRange = 0.55f..1.30f,
                        modifier = Modifier.testTag("tts_rate_slider")
                    )

                    Text(
                        text = "Voice Pitch: ${(prefs.ttsPitch * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = prefs.ttsPitch,
                        onValueChange = onTtsPitchChange,
                        valueRange = 0.75f..1.25f,
                        modifier = Modifier.testTag("tts_pitch_slider")
                    )

                    Button(
                        onClick = onTestVoice,
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_voice_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Tijaabi Codka Tripoli")
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                                runCatching { context.startActivity(installIntent) }
                                    .onFailure {
                                        runCatching {
                                            context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                                        }.onFailure {
                                            runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                                        }
                                    }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("install_arabic_voice_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Soo deji Codka", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                                }.onFailure {
                                    runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_tts_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Dejinta Codka", maxLines = 1)
                        }
                    }
                }
            }

            // Study Flexibility & Immersion Controls
            item {
                SettingsCard(title = "Fududeynta Barashada", icon = Icons.Rounded.Tune) {
                    Text(
                        text = "Cabbirka Qoraalka Carabiga (${(prefs.arabicTextScale * 100).roundToInt()}%)",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "أَهْلَيْنْ وَسَهْلَيْنْ",
                        style = arabicScriptStyle(baseSizeSp = 24f, scale = prefs.arabicTextScale),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                    Slider(
                        value = prefs.arabicTextScale,
                        onValueChange = onArabicScaleChange,
                        valueRange = 0.85f..1.4f,
                        modifier = Modifier.testTag("arabic_scale_slider")
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 6.dp))

                    SettingSwitchRow(
                        title = "Shaqalka Carabiga (Tashkeel)",
                        subtitle = "Muuji calaamadaha dhawaaqa ee Tripoli",
                        checked = prefs.showTashkeel,
                        onCheckedChange = onToggleTashkeel,
                        tag = "switch_tashkeel"
                    )
                    SettingSwitchRow(
                        title = "Dhawaaqa Laatiinka",
                        subtitle = "Muuji sida loogu dhawaaqo (gaddaash, halba)",
                        checked = prefs.showTransliteration,
                        onCheckedChange = onToggleTranslit,
                        tag = "switch_translit"
                    )
                    SettingSwitchRow(
                        title = "Turjumaadda Soomaaliga",
                        subtitle = "Qari haddii aad rabto tijaabo adag",
                        checked = prefs.showSomaliTranslation,
                        onCheckedChange = onToggleSomali,
                        tag = "switch_somali"
                    )
                    SettingSwitchRow(
                        title = "Talooyinka Macallinka",
                        subtitle = "Sharaxaadda dhaqanka & erayada wadaagga ah",
                        checked = prefs.showTeacherNotes,
                        onCheckedChange = onToggleNotes,
                        tag = "switch_notes"
                    )
                    SettingSwitchRow(
                        title = "Fur Dhammaan Heerarka",
                        subtitle = "Si xor ah u gal dhammaan 5-ta heer",
                        checked = prefs.freeExploreUnlocked,
                        onCheckedChange = onFreeExploreChange,
                        tag = "switch_free_explore"
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(vertical = 8.dp))

                    Text(
                        text = "Yoolka Maalintii (jumlado)",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 20).forEach { goal ->
                            FilterChip(
                                selected = prefs.dailyGoalPhrases == goal,
                                onClick = { onDailyGoalChange(goal) },
                                label = { Text("$goal / day") },
                                modifier = Modifier.testTag("daily_goal_$goal")
                            )
                        }
                    }
                }
            }

            // About Biciid Section with Welcome Dedication, Copyright & Hand-Drawn Signature
            item {
                SettingsCard(title = "Ku saabsan Biciid • About", icon = Icons.Rounded.Info) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "ب",
                                    style = calligraphicArabicStyle(sizeSp = 32f),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Biciid App",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "بِعِيدْ",
                                    style = calligraphicArabicStyle(sizeSp = 22f),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "Luqaddu waa furaha • Offline Mobile Storage",
                                style = MaterialTheme.typography.bodySmall,
                                color = baro.mutedText
                            )
                        }
                    }

                    Text(
                        text = "Ku soo dhawoow Biciid App! Barnaamijkan waxaa loo sameeyay dadka cusub ee yimaada Liibiya si ay si fudud ugu fahmaan oo ugu hadlaan lahjadda Carabiga ee Liibiya, una helaan habka ugu wanaagsan ee ay dalkan ugu noolaan karaan iyagoo ku hadlaya luqadda dadka — maxaa yeelay luqaddu waa furaha.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Welcome to Biciid App! Built to help newcomers arriving in Libya understand and speak the Libyan Arabic accent, giving you the best way to survive and connect by speaking their language — because language is the key.",
                        style = MaterialTheme.typography.bodySmall,
                        color = baro.mutedText
                    )

                    Spacer(Modifier.height(12.dp))

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = baro.terracottaContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = baro.terracotta,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Waan jeclahay dadkayga Soomaali / Somaliland, Allaah ha idin dhowro. I love my Somali/Somaliland people, may Allah protect you.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = baro.onTerracottaContainer
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = baro.successContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Encrypted storage",
                                tint = baro.success,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Ammaan & Sir ah: Profile-kaaga iyo xusuustaada waxaa lagu ilaaliyaa AES-256-GCM encryption gudaha taleefankaaga (Android Keystore).",
                                style = MaterialTheme.typography.bodySmall,
                                color = baro.success
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    StoreComingSoonRow()

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(vertical = 14.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("about_copyright_section"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "© ENG.ZULTAN ABDIRISAK FARAH",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        HandDrawnSignature(
                            modifier = Modifier
                                .width(132.dp)
                                .height(46.dp),
                            inkColor = MaterialTheme.colorScheme.onSurface,
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Biciid • Tripoli Arabic & Somali Teacher",
                            style = MaterialTheme.typography.labelSmall,
                            color = baro.mutedText,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Reset Local Progress
            item {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_progress_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Nadiifi Horumarka Barashada")
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = LocalBaroColors.current.mutedText
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
