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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumRepository
import com.example.model.PhraseEntry
import com.example.model.UserProgressState
import com.example.ui.components.LocalRasterImage
import com.example.ui.components.PhraseCard
import com.example.ui.theme.LocalBaroColors

@Composable
fun PhrasebookScreen(
    state: UserProgressState,
    speakingId: String?,
    onSpeakPhrase: (PhraseEntry, String, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenBreakdown: (PhraseEntry) -> Unit,
    onSaveToNote: (PhraseEntry) -> Unit
) {
    val baro = LocalBaroColors.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var savedOnly by rememberSaveable { mutableStateOf(false) }
    var visibleCount by rememberSaveable { mutableIntStateOf(PHRASE_PAGE_SIZE) }

    LaunchedEffect(query, selectedCategory, savedOnly) {
        visibleCount = PHRASE_PAGE_SIZE
    }

    val activeBookmarks = if (savedOnly) state.bookmarkedPhraseIds else emptySet()
    val results by produceState(
        initialValue = emptyList<PhraseEntry>(),
        query,
        selectedCategory,
        savedOnly,
        activeBookmarks
    ) {
        if (query.isNotBlank()) delay(140L)
        value = withContext(Dispatchers.Default) {
            val q = query.trim().lowercase()
            CurriculumRepository.allPhrases.filter { phrase ->
                val matchesSaved = !savedOnly || phrase.id in activeBookmarks
                val matchesCat = selectedCategory == "All" || phrase.category == selectedCategory
                val matchesQuery = q.isEmpty() ||
                    phrase.arabicPlain.contains(q) ||
                    phrase.arabicTashkeel.contains(q) ||
                    phrase.transliteration.lowercase().contains(q) ||
                    phrase.somali.lowercase().contains(q) ||
                    phrase.category.lowercase().contains(q)
                matchesSaved && matchesCat && matchesQuery
            }
        }
    }
    val visibleResults = results.take(visibleCount)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Qaamuuska Tripoli",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${results.size} jumladood • Raadin Soomaali & Carabi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = baro.mutedText,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Raadi Soomaali, dhawaaq, ama Carabi...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { query = "" },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("phrasebook_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = savedOnly,
                            onClick = { savedOnly = !savedOnly },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Keydsan (${state.bookmarkedPhraseIds.size})") },
                            modifier = Modifier.testTag("phrasebook_saved_chip")
                        )
                    }
                    items(CurriculumRepository.categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("phrasebook_cat_${cat.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }

            if (results.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LocalRasterImage(
                                resId = R.drawable.img_libyan_tea,
                                contentDescription = stringResource(R.string.cd_tea_study),
                                modifier = Modifier
                                    .size(width = 168.dp, height = 126.dp)
                                    .clip(MaterialTheme.shapes.large)
                            )
                            Text(
                                text = if (savedOnly) "Weli jumlado ma keydin" else "Wax la mid ah lama helin",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (savedOnly) {
                                    "Taabo calaamadda keydinta (bookmark) si aad halkaan ugu hesho jumladahaaga."
                                } else {
                                    "Nadiifi raadinta ama dooro qaybta All."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = baro.mutedText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(visibleResults, key = { it.id }, contentType = { "phrase_card" }) { phrase ->
                    val speechKey = "dict_${phrase.id}"
                    PhraseCard(
                        phrase = phrase,
                        preferences = state.preferences,
                        isBookmarked = phrase.id in state.bookmarkedPhraseIds,
                        isSpeaking = speakingId == speechKey,
                        onSpeakNormal = { onSpeakPhrase(phrase, speechKey, false) },
                        onSpeakSlow = { onSpeakPhrase(phrase, speechKey, true) },
                        onToggleBookmark = { onToggleBookmark(phrase.id) },
                        onOpenBreakdown = { onOpenBreakdown(phrase) },
                        onSpeakReply = if (phrase.replyPlain.isNotBlank()) {
                            { onSpeakPhrase(phrase.copy(arabicPlain = phrase.replyPlain), "reply_$speechKey", false) }
                        } else null,
                        onSaveToNote = { onSaveToNote(phrase) }
                    )
                }
                if (visibleCount < results.size) {
                    item(key = "phrasebook_load_more") {
                        val remaining = results.size - visibleCount
                        OutlinedButton(
                            onClick = { visibleCount += PHRASE_PAGE_SIZE },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phrasebook_load_more_button")
                        ) {
                            Text("Muuji ${remaining.coerceAtMost(PHRASE_PAGE_SIZE)} jumladood kale ($remaining oo haray)")
                        }
                    }
                }
            }
        }
    }
}

private const val PHRASE_PAGE_SIZE = 40
