package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.VocabEntity
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelSun
import com.example.ui.theme.PixelSunBorder
import com.example.ui.theme.PixelSunText
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessSoft
import com.example.ui.theme.SurfaceSoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabScreen(
    allVocab: List<VocabEntity>,
    onSpeak: (String) -> Unit,
    onToggleMastered: (VocabEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onBack: (() -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("Tất cả") }
    var showFlashcards by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    val filtered = remember(allVocab, searchQuery, filterMode) {
        allVocab.filter { item ->
            val matchFilter = when (filterMode) {
                "Chưa nhớ" -> !item.mastered
                "Đã nhớ" -> item.mastered
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isBlank() ||
                item.word.lowercase().contains(q) ||
                item.meaningVi.lowercase().contains(q) ||
                item.source.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        StudioTopBar(
            title = "Từ vựng đã lưu",
            subtitle = "${allVocab.size} từ · Đã nhớ ${allVocab.count { it.mastered }} từ",
            onBack = onBack,
            trailing = {
                if (filtered.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { showFlashcards = true },
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .testTag("vocab_flashcard_button")
                    ) {
                        Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Flashcard")
                    }
                }
            }
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Tìm từ, nghĩa tiếng Việt hoặc nguồn...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vocab_search_input")
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Tất cả", "Chưa nhớ", "Đã nhớ").forEach { mode ->
                            FilterChip(
                                selected = filterMode == mode,
                                onClick = { filterMode = mode },
                                label = { Text(mode) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TealPrimary,
                                    selectedLabelColor = SurfaceWhite
                                )
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        StudioCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.BookmarkBorder,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = if (allVocab.isEmpty()) "Kho từ đang trống" else "Không tìm thấy từ phù hợp",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Chạm vào bất kỳ từ nào trong Reading, Listening, Writing hoặc Farm NPC để tra và lưu vào đây.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { item ->
                        StudioCard(
                            borderColor = if (item.mastered) SuccessGreen.copy(alpha = 0.5f) else BorderSlate,
                            backgroundColor = if (item.mastered) SuccessSoft.copy(alpha = 0.25f) else SurfaceWhite,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = item.word,
                                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary
                                            )
                                            if (item.partOfSpeech.isNotBlank()) {
                                                Surface(color = TealSoft, shape = RoundedCornerShape(6.dp)) {
                                                    Text(
                                                        text = item.partOfSpeech,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TealPrimary,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        if (item.phonetic.isNotBlank()) {
                                            Text(
                                                text = item.phonetic,
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onSpeak(item.word) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Phát âm", tint = SkySecondary)
                                    }
                                    IconButton(onClick = { onToggleMastered(item) }) {
                                        Icon(
                                            imageVector = if (item.mastered) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = if (item.mastered) "Đã nhớ" else "Đánh dấu đã nhớ",
                                            tint = if (item.mastered) SuccessGreen else TextSecondary
                                        )
                                    }
                                    IconButton(onClick = { onDelete(item.id) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Xóa từ", tint = ErrorRed)
                                    }
                                }

                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = item.meaningVi,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = TealPrimary
                                )

                                if (item.exampleEn.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Surface(color = SurfaceSoft, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "VD: \"${item.exampleEn}\"",
                                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                                color = TextPrimary
                                            )
                                            if (item.exampleVi.isNotBlank()) {
                                                Text(item.exampleVi, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            }
                                        }
                                    }
                                }

                                if (item.contextSentence.isNotBlank() && item.contextSentence != item.exampleEn) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Câu gốc: \"${item.contextSentence}\"",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 2
                                    )
                                }

                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = SkySoft, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = item.source.ifBlank { "English Studio" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SkySecondary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = dateFormatter.format(Date(item.savedAt)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFlashcards && filtered.isNotEmpty()) {
        var cardIdx by remember { mutableIntStateOf(0) }
        var flipped by remember { mutableStateOf(false) }
        val card = filtered[cardIdx % filtered.size]

        ModalBottomSheet(
            onDismissRequest = { showFlashcards = false },
            containerColor = SurfaceWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Ôn Flashcard (${(cardIdx % filtered.size) + 1}/${filtered.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TealPrimary
                )
                Spacer(Modifier.height(14.dp))
                Surface(
                    color = if (flipped) TealSoft.copy(alpha = 0.45f) else PixelSun.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, if (flipped) TealPrimary else PixelSunBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clickable { flipped = !flipped }
                ) {
                    AnimatedContent(targetState = flipped, label = "flip") { isBack ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (!isBack) {
                                Text(
                                    text = card.word,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = PixelSunText
                                )
                                if (card.phonetic.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = card.phonetic,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                        color = TextSecondary
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("Chạm thẻ để xem nghĩa", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            } else {
                                Text(
                                    text = card.meaningVi,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TealPrimary,
                                    textAlign = TextAlign.Center
                                )
                                if (card.partOfSpeech.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(card.partOfSpeech, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                }
                                if (card.exampleEn.isNotBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "\"${card.exampleEn}\"",
                                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                        color = TextPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { onSpeak(card.word) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Phát âm")
                    }
                    Button(
                        onClick = {
                            onToggleMastered(card)
                            flipped = false
                            cardIdx++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(if (card.mastered) "Tiếp theo" else "Đã nhớ!")
                    }
                }
            }
        }
    }
}
