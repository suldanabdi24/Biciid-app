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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CustomNoteEntry
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.arabicScriptStyle

@Composable
fun NotebookScreen(
    notes: List<CustomNoteEntry>,
    arabicScale: Float,
    onAddNote: (String, String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onSpeakArabic: (String, String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val baro = LocalBaroColors.current
    var arabic by remember { mutableStateOf("") }
    var translit by remember { mutableStateOf("") }
    var somali by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Buugga Xusuus-Qorka",
            subtitle = "Ku kaydi erayo cusub (SharedPreferences)",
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
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "Ku dar eray Liibiyaan ah oo cusub",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            OutlinedTextField(
                                value = arabic,
                                onValueChange = { arabic = it },
                                label = { Text("Qoraalka Carabiga (tusaale: مية مية)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("note_arabic_input")
                            )
                            OutlinedTextField(
                                value = translit,
                                onValueChange = { translit = it },
                                label = { Text("Dhawaaqa (tusaale: miyya miyya)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("note_translit_input")
                            )
                            OutlinedTextField(
                                value = somali,
                                onValueChange = { somali = it },
                                label = { Text("Macnaha Soomaaliga (tusaale: Aad u fiican)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("note_somali_input")
                            )
                            Button(
                                onClick = {
                                    onAddNote(arabic, translit, somali)
                                    arabic = ""
                                    translit = ""
                                    somali = ""
                                },
                                enabled = somali.isNotBlank() && (arabic.isNotBlank() || translit.isNotBlank()),
                                modifier = Modifier.fillMaxWidth().testTag("note_save_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Keydi Erayga (+10 XP)")
                            }
                        }
                    }
                }

                if (notes.isEmpty()) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Weli wax qoraal ah ma keydin. Qor erayada cusub ee aad ka maqasho suuqa ama saaxiibada Tripoli!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = baro.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    }
                } else {
                    items(notes, key = { it.id }) { note ->
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (note.arabic.isNotBlank()) {
                                    FilledTonalIconButton(
                                        onClick = { onSpeakArabic(note.arabic, "note_${note.id}", false) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = stringResource(R.string.cd_speak_normal),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    if (note.arabic.isNotBlank()) {
                                        Text(
                                            text = note.arabic,
                                            style = arabicScriptStyle(baseSizeSp = 21f, scale = arabicScale),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (note.transliteration.isNotBlank()) {
                                        Text(
                                            text = note.transliteration,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = note.somali,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteNote(note.id) },
                                    modifier = Modifier.testTag("delete_note_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Tirtir",
                                        tint = baro.mutedText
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
