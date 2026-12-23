package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.AsyncUiState
import com.example.ui.components.AiErrorCard
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.CefrLevelSelector
import com.example.ui.components.DEFAULT_TOPICS
import com.example.ui.components.InteractiveTappableText
import com.example.ui.components.LengthSelectorRow
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioTopBar
import com.example.ui.components.TopicChipRow
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.PixelSun
import com.example.ui.theme.PixelSunText
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ReadingViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadingScreen(
    viewModel: ReadingViewModel,
    activeWord: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    val level by viewModel.level.collectAsStateWithLifecycle()
    val topic by viewModel.topic.collectAsStateWithLifecycle()
    val length by viewModel.length.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Preserved across opening/closing the tap-to-define bottom sheet!
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        StudioTopBar(
            title = "Reading",
            subtitle = "Chạm vào bất kỳ từ nào để tra nghĩa & lưu từ",
            onBack = onBack
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    StudioCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Trình độ CEFR", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Spacer(Modifier.height(6.dp))
                            CefrLevelSelector(selected = level, onSelect = { viewModel.level.value = it })

                            Spacer(Modifier.height(12.dp))
                            Text("Chủ đề", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Spacer(Modifier.height(6.dp))
                            TopicChipRow(
                                topics = DEFAULT_TOPICS,
                                selected = topic,
                                onSelect = { viewModel.topic.value = it }
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = topic,
                                onValueChange = { viewModel.topic.value = it },
                                label = { Text("Hoặc tự nhập chủ đề bất kỳ") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reading_topic_input")
                            )

                            Spacer(Modifier.height(12.dp))
                            Text("Độ dài bài đọc", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Spacer(Modifier.height(6.dp))
                            LengthSelectorRow(selected = length, onSelect = { viewModel.length.value = it })

                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = { viewModel.generate() },
                                enabled = state !is AsyncUiState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("reading_generate_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Tạo bài đọc bằng AI", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                when (val s = state) {
                    is AsyncUiState.Idle -> {
                        item {
                            Surface(
                                color = TealSoft.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.TouchApp, contentDescription = null, tint = TealPrimary)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "Chọn trình độ và chủ đề phía trên rồi nhấn \"Tạo bài đọc bằng AI\". Khi đóng bảng tra từ, vị trí đọc của bạn được giữ nguyên.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    is AsyncUiState.Loading -> {
                        item {
                            AiLoadingCard("Đang tạo bài đọc trình độ $level về \"$topic\"...")
                        }
                    }

                    is AsyncUiState.Error -> {
                        item {
                            AiErrorCard(s.message, onRetry = { viewModel.generate() })
                        }
                    }

                    is AsyncUiState.Success -> {
                        val passage = s.data
                        val keySet = passage.keyWords.toSet()

                        item {
                            StudioCard(
                                backgroundColor = SurfaceWhite,
                                borderColor = TealPrimary.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(color = TealSoft, shape = RoundedCornerShape(6.dp)) {
                                                Text(
                                                    text = passage.level,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TealPrimary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                            Surface(color = SkySoft, shape = RoundedCornerShape(6.dp)) {
                                                Text(
                                                    text = "Chạm từ để tra",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SkySecondary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = passage.title,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = TextPrimary
                                        )
                                    }
                                    IconButton(
                                        onClick = { onSpeak(passage.paragraphs.joinToString(" ")) },
                                        modifier = Modifier.testTag("reading_listen_all")
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Nghe cả bài đọc",
                                            tint = SkySecondary
                                        )
                                    }
                                }
                            }
                        }

                        itemsIndexed(passage.paragraphs) { _, para ->
                            StudioCard(modifier = Modifier.fillMaxWidth()) {
                                InteractiveTappableText(
                                    text = para,
                                    highlightedWords = keySet,
                                    activeWord = activeWord,
                                    onWordTap = { word, ctx ->
                                        onWordTap(word, ctx, "Reading · ${passage.title}")
                                    },
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        if (passage.keyWords.isNotEmpty()) {
                            item {
                                StudioCard(
                                    backgroundColor = PixelSun.copy(alpha = 0.25f),
                                    borderColor = BorderSlate,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "Từ khóa nổi bật (chạm để tra nhanh)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PixelSunText
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            passage.keyWords.forEach { kw ->
                                                val ctx = passage.paragraphs.firstOrNull {
                                                    it.contains(kw, ignoreCase = true)
                                                } ?: passage.title
                                                AssistChip(
                                                    onClick = { onWordTap(kw, ctx, "Reading · ${passage.title}") },
                                                    label = { Text(kw) },
                                                    colors = AssistChipDefaults.assistChipColors(
                                                        containerColor = PixelSun,
                                                        labelColor = PixelSunText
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
        }
    }
}
