package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BiciidArabicWordmark
import com.example.ui.components.HandDrawnSignature
import com.example.ui.components.LocalRasterImage
import com.example.ui.components.StoreComingSoonRow
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.calligraphicArabicStyle
import kotlinx.coroutines.launch

@Composable
fun OnboardingSlidesScreen(
    onGetIn: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()
    val baro = LocalBaroColors.current
    val isLastPage = pagerState.currentPage == 3

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with subtle brand & Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LocalRasterImage(
                        resId = R.drawable.img_launcher_emblem,
                        contentDescription = "Biciid Arabic B emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = "Biciid",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    BiciidArabicWordmark(
                        height = 24.dp,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                if (!isLastPage) {
                    TextButton(
                        onClick = onGetIn,
                        modifier = Modifier.testTag("onboarding_slide_skip_button")
                    ) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
                            color = baro.mutedText
                        )
                    }
                } else {
                    Spacer(Modifier.height(48.dp))
                }
            }

            // Swipeable Intro Pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    when (page) {
                        0 -> WelcomeSlide()
                        1 -> WhyLibyaAccentSlide()
                        2 -> LearnRoadmapSlide()
                        else -> CreatorSlide()
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Animated Indicator Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                repeat(4) { idx ->
                    val selected = pagerState.currentPage == idx
                    val width by animateDpAsState(
                        targetValue = if (selected) 26.dp else 8.dp,
                        label = "dot_width"
                    )
                    val color by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        label = "dot_color"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Back + Next / Get In Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (pagerState.currentPage > 0) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            modifier = Modifier.testTag("onboarding_slide_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (isLastPage) {
                            onGetIn()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    contentPadding = PaddingValues(vertical = 16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag(
                            if (isLastPage) "onboarding_slide_get_in_button" else "onboarding_slide_next_button"
                        )
                ) {
                    Text(
                        text = if (isLastPage) "Get In • Soo Gal" else "Next • Sii Wad",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeSlide() {
    val baro = LocalBaroColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Framed Generated Calligraphic Arabic ب Emblem
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            modifier = Modifier.size(164.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                LocalRasterImage(
                    resId = R.drawable.img_launcher_emblem,
                    contentDescription = "Biciid calligraphic Arabic B app icon",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BiciidArabicWordmark(
                height = 54.dp,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Ku soo dhawoow Biciid App",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
        }

        Text(
            text = "Barnaamijka ku baraya lahjadda Carabiga ee Liibiya (Tripoli) isagoo macallin Soomaaliyeed si fudud kuugu turjumaya — meel kasta iyo xilli kasta (Offline).",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Welcome to Biciid — your complete Somali teacher for real spoken Libyan Arabic, made for everyday life in Tripoli.",
            style = MaterialTheme.typography.bodySmall,
            color = baro.mutedText,
            textAlign = TextAlign.Center
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 4.dp)
        ) {
            SlideBadgePill("1,000+ Phrases", Icons.Rounded.MenuBook)
            SlideBadgePill("Encrypted Local Data", Icons.Rounded.Lock)
            SlideBadgePill("100% Offline", Icons.Rounded.Shield)
        }
    }
}

@Composable
private fun WhyLibyaAccentSlide() {
    val baro = LocalBaroColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = baro.terracottaContainer,
            modifier = Modifier.size(116.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = "Stay safe by knowing the language",
                    tint = baro.terracotta,
                    modifier = Modifier.size(58.dp)
                )
            }
        }

        Text(
            text = "Waa Maxay Sababta?",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, baro.terracotta.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Liibiya haddii aadan aqoon luqadda — ama xitaa lahjadda dhabta ah — si fudud baa laguu khiyaami karaa (scam), qiime kaa badan baa lagaa qaadi karaa, ama waxyaabo yaab leh oo dhib badan ayaa kugu dhici kara.",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "In Libya, if you don't know the language—or even the local accent—you can easily get scammed, overcharged, or stuck in weird and confusing situations. Speaking like locals protects you!",
                    style = MaterialTheme.typography.bodySmall,
                    color = baro.mutedText
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BenefitRow(
                icon = Icons.Rounded.ShoppingBag,
                title = "Suuqa & Qiimaha (Shopping)",
                subtitle = "Faham qiimaha dhabta ah ee 'b-gaddaash?' oo ka fogow khiyaamo."
            )
            BenefitRow(
                icon = Icons.Rounded.LocalTaxi,
                title = "Taksiga & Waddooyinka (Taxis)",
                subtitle = "Tilmaan toos ah: 'dughri', 'waggif hni' — si deggan u gaar halkaaga."
            )
            BenefitRow(
                icon = Icons.Rounded.Shield,
                title = "Isku-kalsooni & Xushmad",
                subtitle = "Luqaddu waa furaha badbaadada, shaqada iyo is-fahamka dadka."
            )
        }
    }
}

@Composable
private fun LearnRoadmapSlide() {
    val baro = LocalBaroColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            LocalRasterImage(
                resId = R.drawable.img_tripoli_hero,
                contentDescription = "Tripoli street life",
                modifier = Modifier.fillMaxSize()
            )
        }

        Text(
            text = "Maxaad Baran Doontaa?",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Waxaad ku bilaabanaysaa erayada ugu muhiimsan ee nolosha Liibiya, kaddibna tallaabo-tallaabo ayaad u gaaraysaa heer sare.",
            style = MaterialTheme.typography.bodyMedium,
            color = baro.mutedText,
            textAlign = TextAlign.Center
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BenefitRow(
                icon = Icons.Rounded.CheckCircle,
                title = "1,000+ Jumladood & Heerarka 1–5",
                subtitle = "Erayada bilowga, suuqa, taksiga, shaaha, guriga, shaqada, caafimaadka & badbaadada."
            )
            BenefitRow(
                icon = Icons.Rounded.MenuBook,
                title = "Codka Carabiga & Erayo + Notes",
                subtitle = "Dhageyso dhawaaqa caadi & gaabis ah, kaydso xusuustaada si qarsoodi ah (encrypted)."
            )
            BenefitRow(
                icon = Icons.Rounded.Favorite,
                title = "Sheekooyin, Kaarar & Imtixaan",
                subtitle = "Tababar maalinle ah oo kuu dhisaya hadal dabiici ah oo Tripoli ah."
            )
        }
    }
}

@Composable
private fun CreatorSlide() {
    val baro = LocalBaroColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.size(104.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                LocalRasterImage(
                    resId = R.drawable.img_launcher_emblem,
                    contentDescription = "Biciid emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }

        Text(
            text = "Sameeyaha App-ka",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Waxaa barnaamijkan Biciid u sameeyay dadka cusub ee yimaada Liibiya si ay luqadda ugu fahmaan una badbaadaan — maxaa yeelay luqaddu waa furaha!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                // Security & Encryption Card
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = baro.successContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, baro.success.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Encrypted and secure",
                            tint = baro.success,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "App-kan waa mid ammaan badan: xogtaada & xusuustaada waxaa lagu ilaaliyaa AES-256-GCM encryption gudaha taleefankaaga (100% offline, cloud tracking ma jiro).",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = baro.success
                        )
                    }
                }

                // Store Badges: Play Store & App Store iOS Coming Soon
                StoreComingSoonRow(modifier = Modifier.padding(top = 2.dp))

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = baro.terracottaContainer.copy(alpha = 0.72f),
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

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Text(
                    text = "© ENG.ZULTAN ABDIRISAK FARAH",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                HandDrawnSignature(
                    modifier = Modifier
                        .width(136.dp)
                        .height(48.dp),
                    inkColor = MaterialTheme.colorScheme.onSurface,
                    accentColor = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Taabo 'Get In' si aad u samaysato profile-kaaga",
                    style = MaterialTheme.typography.labelSmall,
                    color = baro.mutedText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SlideBadgePill(label: String, icon: ImageVector) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun BenefitRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val baro = LocalBaroColors.current
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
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
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = baro.mutedText
                )
            }
        }
    }
}
