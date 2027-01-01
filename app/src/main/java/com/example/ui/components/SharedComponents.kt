package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.PhraseEntry
import com.example.model.UserPreferences
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.arabicScriptStyle

@Composable
fun LocalRasterImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

/**
 * Calligraphic 3D Arabic "بَعِيد" wordmark.
 * Uses BlendMode.Modulate so the embossed bevel highlights and dark contours are preserved
 * while seamlessly adapting to the active Light/Dark theme and accent palette.
 */
@Composable
fun BiciidArabicWordmark(
    height: Dp = 28.dp,
    tint: Color = MaterialTheme.colorScheme.primary,
    contentDescription: String = "بَعِيد",
    modifier: Modifier = Modifier
) {
    val animatedTint by animateColorAsState(
        targetValue = tint,
        animationSpec = tween(durationMillis = 220),
        label = "biciid_wordmark_tint"
    )
    Image(
        painter = painterResource(id = R.drawable.img_biciid_wordmark),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        colorFilter = if (animatedTint == Color.White) {
            null
        } else {
            ColorFilter.tint(animatedTint, BlendMode.Modulate)
        },
        modifier = modifier
            .height(height)
            .aspectRatio(720f / 248f)
    )
}

@Composable
fun DailyGoalRing(
    current: Int,
    goal: Int,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
    strokeWidth: Dp = 7.dp
) {
    val targetFraction = (current.toFloat() / goal.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "goal_ring"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val progressColor = if (targetFraction >= 1f) {
        LocalBaroColors.current.success
    } else {
        MaterialTheme.colorScheme.primary
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            if (animatedFraction > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedFraction,
                    useCenter = false,
                    style = stroke
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$current/$goal",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "today",
                style = MaterialTheme.typography.labelSmall,
                color = LocalBaroColors.current.mutedText
            )
        }
    }
}

@Composable
fun TtsWarningBanner(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baro = LocalBaroColors.current
    Surface(
        onClick = onOpenSettings,
        shape = MaterialTheme.shapes.medium,
        color = baro.goldContainer,
        border = BorderStroke(1.dp, baro.gold.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tts_warning_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.RecordVoiceOver,
                contentDescription = null,
                tint = baro.onGoldContainer,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = stringResource(R.string.tts_missing_banner),
                style = MaterialTheme.typography.bodySmall,
                color = baro.onGoldContainer,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SubScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("top_bar_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalBaroColors.current.mutedText,
                    maxLines = 1
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun PhraseCard(
    phrase: PhraseEntry,
    preferences: UserPreferences,
    isBookmarked: Boolean,
    isSpeaking: Boolean,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenBreakdown: () -> Unit,
    onSpeakReply: (() -> Unit)? = null,
    onSaveToNote: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val baro = LocalBaroColors.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("phrase_card_${phrase.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top tag row + actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = phrase.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (phrase.isCognate) {
                        Surface(
                            shape = CircleShape,
                            color = baro.goldContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = baro.onGoldContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Cognate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = baro.onGoldContainer
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onSaveToNote != null) {
                        IconButton(
                            onClick = onSaveToNote,
                            modifier = Modifier.testTag("add_note_button_${phrase.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = "Ku dar Buugga Xusuusta",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_button_${phrase.id}")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(
                                if (isBookmarked) R.string.cd_bookmark_remove else R.string.cd_bookmark_add
                            ),
                            tint = if (isBookmarked) baro.terracotta else baro.mutedText
                        )
                    }
                }
            }

            // Tripoli Arabic Text
            Text(
                text = if (preferences.showTashkeel) phrase.arabicTashkeel else phrase.arabicPlain,
                style = arabicScriptStyle(baseSizeSp = 25f, scale = preferences.arabicTextScale),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 6.dp)
            )

            // Somali-ear Transliteration
            AnimatedVisibility(visible = preferences.showTransliteration) {
                Text(
                    text = phrase.transliteration,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            // Natural Somali Translation
            AnimatedVisibility(visible = preferences.showSomaliTranslation) {
                Text(
                    text = phrase.somali,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Fusha vs Tripoli Contrast badge when present
            if (phrase.fushaContrast.isNotBlank() && preferences.showTeacherNotes) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = baro.terracottaContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = phrase.fushaContrast,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = baro.onTerracottaContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Authentic Tripoli Call-and-Response Reply Strip
            if (phrase.replyArabic.isNotBlank()) {
                Surface(
                    onClick = { onSpeakReply?.invoke() ?: onOpenBreakdown() },
                    shape = MaterialTheme.shapes.small,
                    color = baro.successContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, baro.success.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("reply_strip_${phrase.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "How Libyans Reply • Jawaabta",
                                style = MaterialTheme.typography.labelSmall,
                                color = baro.success
                            )
                            Text(
                                text = if (preferences.showTashkeel) phrase.replyArabic else phrase.replyPlain,
                                style = arabicScriptStyle(baseSizeSp = 17f, scale = preferences.arabicTextScale, weight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (preferences.showTransliteration) {
                                Text(
                                    text = phrase.replyTranslit,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (preferences.showSomaliTranslation) {
                                Text(
                                    text = phrase.replySomali,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (onSpeakReply != null) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.cd_speak_normal),
                                tint = baro.success,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Macallin Teacher Note
            AnimatedVisibility(visible = preferences.showTeacherNotes) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        LocalRasterImage(
                            resId = R.drawable.img_teacher_avatar,
                            contentDescription = stringResource(R.string.cd_teacher_avatar),
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Macallin",
                                style = MaterialTheme.typography.labelSmall,
                                color = baro.terracotta
                            )
                            Text(
                                text = phrase.teacherTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Audio + Breakdown Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = onSpeakNormal,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (isSpeaking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (isSpeaking) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("speak_button_${phrase.id}")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_speak_normal),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onSpeakSlow,
                        modifier = Modifier.testTag("slow_speak_button_${phrase.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SlowMotionVideo,
                            contentDescription = stringResource(R.string.cd_speak_slow),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "0.65x slow",
                        style = MaterialTheme.typography.labelSmall,
                        color = baro.mutedText
                    )
                }

                Surface(
                    onClick = onOpenBreakdown,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.testTag("breakdown_button_${phrase.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = stringResource(R.string.cd_breakdown),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Words",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordBreakdownSheet(
    phrase: PhraseEntry,
    arabicScale: Float,
    speakingId: String?,
    onSpeakWord: (String, String) -> Unit,
    onSavePhraseNote: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val baro = LocalBaroColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Word-by-Word Breakdown",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Tap any Tripoli word chip to hear it spoken clearly.",
                style = MaterialTheme.typography.bodySmall,
                color = baro.mutedText,
                modifier = Modifier.padding(top = 2.dp, bottom = 14.dp)
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = phrase.arabicTashkeel,
                        style = arabicScriptStyle(baseSizeSp = 24f, scale = arabicScale),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = phrase.somali,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = "Literal: \"${phrase.literalMeaning}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = baro.mutedText,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                phrase.tokens.forEachIndexed { idx, token ->
                    val tokenKey = "token_${phrase.id}_$idx"
                    val isActive = speakingId == tokenKey
                    Surface(
                        onClick = { onSpeakWord(token.arabic, tokenKey) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.testTag("word_token_$idx")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = token.arabic,
                                style = arabicScriptStyle(baseSizeSp = 20f, scale = arabicScale),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = token.transliteration,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = token.somaliMeaning,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (token.grammarNote.isNotBlank()) {
                                Text(
                                    text = token.grammarNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = baro.mutedText
                                )
                            }
                        }
                    }
                }
            }

            if (phrase.replyArabic.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    onClick = { onSpeakWord(phrase.replyPlain, "reply_${phrase.id}") },
                    shape = MaterialTheme.shapes.medium,
                    color = baro.successContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, baro.success.copy(alpha = 0.35f)),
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
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Typical Tripoli Reply (tap to hear)",
                                style = MaterialTheme.typography.labelSmall,
                                color = baro.success
                            )
                            Text(
                                text = phrase.replyArabic,
                                style = arabicScriptStyle(baseSizeSp = 19f, scale = arabicScale),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "${phrase.replyTranslit} — ${phrase.replySomali}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (onSavePhraseNote != null) {
                Spacer(modifier = Modifier.height(14.dp))
                FilledTonalButton(
                    onClick = onSavePhraseNote,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("breakdown_save_note_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Ku dar Buugga Xusuusta (+10 XP)")
                }
            }
        }
    }
}
