package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SubtitlesOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.TtsSpeaker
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
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoft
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
import com.example.ui.viewmodel.ListeningViewModel

@Composable
fun ListeningScreen(
    viewModel: ListeningViewModel,
    ttsSpeaker: TtsSpeaker,
    activeWord: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onBack: () -> Unit
) {
    val level by viewModel.level.collectAsStateWithLifecycle()
    val topic by viewModel.topic.collectAsStateWithLifecycle()
    val length by viewModel.length.collectAsStateWithLifecycle()
    val showSubtitles by viewModel.showSubtitles.collectAsStateWithLifecycle()
    val speed by viewModel.speed.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val selectedAnswers by viewModel.selectedAnswers.collectAsStateWithLifecycle()
    val submitted by viewModel.submitted.collectAsStateWithLifecycle()

    val isSpeaking by ttsSpeaker.isSpeaking.collectAsStateWithLifecycle()
    val activeTurnIndex by ttsSpeaker.activeTurnIndex.collectAsStateWithLifecycle()
    val ttsAvailable by ttsSpeaker.isAvailable.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { ttsSpeaker.stop() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        StudioTopBar(
            title = "Listening",
            subtitle = "Hội thoại âm thanh + phụ đề đồng bộ & trắc nghiệm ý chính",
            onBack = onBack
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    StudioCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Trình độ CEFR", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(6.dp))
                            CefrLevelSelector(selected = level, onSelect = { viewModel.level.value = it })

                            Spacer(Modifier.height(10.dp))
                            Text("Chủ đề hội thoại", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(6.dp))
                            TopicChipRow(DEFAULT_TOPICS, topic, { viewModel.topic.value = it })
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = topic,
                                onValueChange = { viewModel.topic.value = it },
                                label = { Text("Hoặc chủ đề tùy chọn") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(Modifier.height(10.dp))
                            Text("Độ dài", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(6.dp))
                            LengthSelectorRow(selected = length, onSelect = { viewModel.length.value = it })

                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    ttsSpeaker.stop()
                                    viewModel.generate()
                                },
                                enabled = state !is AsyncUiState.Loading,
                                colors = ButtonDefaults.buttonColors(containerColor = SkySecondary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("listening_generate_button")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Tạo hội thoại nghe AI")
                            }
                        }
                    }
                }

                when (val s = state) {
                    is AsyncUiState.Idle -> {}
                    is AsyncUiState.Loading -> {
                        item { AiLoadingCard("Đang tạo hội thoại & câu hỏi đọc hiểu ý chính...") }
                    }
                    is AsyncUiState.Error -> {
                        item { AiErrorCard(s.message, onRetry = { viewModel.generate() }) }
                    }
                    is AsyncUiState.Success -> {
                        val lesson = s.data
                        item {
                            // Audio Player Control Bar
                            StudioCard(
                                backgroundColor = SkySoft.copy(alpha = 0.6f),
                                borderColor = SkySecondary.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = lesson.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    if (!ttsAvailable) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Lưu ý: Thiết bị chưa có dịch vụ giọng đọc TTS. Bạn vẫn có thể đọc phụ đề, tra từ và làm bài tập.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ErrorRed
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Button(
                                            onClick = {
                                                if (isSpeaking) {
                                                    ttsSpeaker.pauseDialogue()
                                                } else if (activeTurnIndex >= 0) {
                                                    ttsSpeaker.resumeDialogue()
                                                } else {
                                                    ttsSpeaker.setSpeed(speed)
                                                    ttsSpeaker.startDialogue(lesson.lines)
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SkySecondary),
                                            modifier = Modifier.testTag("listening_play_pause_button")
                                        ) {
                                            Icon(
                                                imageVector = if (isSpeaking) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = if (isSpeaking) "Tạm dừng" else "Phát"
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isSpeaking) "Tạm dừng" else "Phát")
                                        }
                                        IconButton(
                                            onClick = {
                                                ttsSpeaker.setSpeed(speed)
                                                ttsSpeaker.replayDialogue()
                                            },
                                            modifier = Modifier.testTag("listening_replay_button")
                                        ) {
                                            Icon(Icons.Default.Replay, contentDescription = "Nghe lại", tint = SkySecondary)
                                        }
                                        Spacer(Modifier.weight(1f))
                                        IconButton(
                                            onClick = { viewModel.showSubtitles.value = !showSubtitles },
                                            modifier = Modifier.testTag("listening_subtitle_toggle")
                                        ) {
                                            Icon(
                                                imageVector = if (showSubtitles) Icons.Default.Subtitles else Icons.Default.SubtitlesOff,
                                                contentDescription = if (showSubtitles) "Ẩn phụ đề" else "Hiện phụ đề",
                                                tint = TealPrimary
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Tốc độ:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { r ->
                                            FilterChip(
                                                selected = speed == r,
                                                onClick = {
                                                    viewModel.speed.value = r
                                                    ttsSpeaker.setSpeed(r)
                                                },
                                                label = { Text("${r}x", style = MaterialTheme.typography.labelSmall) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = SkySecondary,
                                                    selectedLabelColor = SurfaceWhite
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showSubtitles) {
                            itemsIndexed(lesson.lines) { idx, line ->
                                val isActive = idx == activeTurnIndex
                                StudioCard(
                                    backgroundColor = if (isActive) TealSoft.copy(alpha = 0.7f) else SurfaceWhite,
                                    borderColor = if (isActive) TealPrimary else BorderSlate,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = line.speaker,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (isActive) TealPrimary else SkySecondary
                                            )
                                            IconButton(
                                                onClick = {
                                                    ttsSpeaker.setSpeed(speed)
                                                    ttsSpeaker.startDialogue(lesson.lines, idx)
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Default.PlayArrow,
                                                    contentDescription = "Nghe từ lượt này",
                                                    tint = SkySecondary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        InteractiveTappableText(
                                            text = line.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            activeWord = activeWord,
                                            onWordTap = { w, ctx ->
                                                onWordTap(w, ctx, "Listening · ${lesson.title}")
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            item {
                                Surface(
                                    color = SurfaceSoft,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Phụ đề đang ẩn để luyện nghe tập trung. Nhấn biểu tượng CC phía trên để hiện lại và chạm tra từ.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        // Comprehension Questions (A/B/C/D main-idea, NO dictation!)
                        item {
                            Text(
                                text = "Câu hỏi hiểu nội dung (A/B/C/D)",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }

                        itemsIndexed(lesson.questions) { qIdx, q ->
                            val picked = selectedAnswers[q.id]
                            val labels = listOf("A", "B", "C", "D")
                            StudioCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Câu ${qIdx + 1}: ${q.question}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    q.options.forEachIndexed { oIdx, opt ->
                                        val isPicked = picked == oIdx
                                        val isCorrect = oIdx == q.correctIndex
                                        val bg = when {
                                            submitted && isCorrect -> SuccessSoft
                                            submitted && isPicked && !isCorrect -> ErrorSoft
                                            isPicked -> SkySoft
                                            else -> SurfaceWhite
                                        }
                                        val border = when {
                                            submitted && isCorrect -> SuccessGreen
                                            submitted && isPicked && !isCorrect -> ErrorRed
                                            isPicked -> SkySecondary
                                            else -> BorderSlate
                                        }
                                        Surface(
                                            color = bg,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, border),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .clickable(enabled = !submitted) {
                                                    viewModel.selectAnswer(q.id, oIdx)
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "(${labels.getOrElse(oIdx) { "" }}) ",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = border
                                                )
                                                Text(
                                                    text = opt,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextPrimary,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (submitted && isCorrect) {
                                                    Icon(Icons.Default.CheckCircle, contentDescription = "Đáp án đúng", tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                    if (submitted && q.explanationVi.isNotBlank()) {
                                        Spacer(Modifier.height(8.dp))
                                        Surface(
                                            color = TealSoft.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Giải thích: ${q.explanationVi}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextPrimary,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            if (!submitted) {
                                Button(
                                    onClick = { viewModel.submitQuiz() },
                                    enabled = selectedAnswers.size == lesson.questions.size && lesson.questions.isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("listening_submit_button")
                                ) {
                                    Text("Nộp bài & xem giải thích (${selectedAnswers.size}/${lesson.questions.size})")
                                }
                            } else {
                                val correct = lesson.questions.count { selectedAnswers[it.id] == it.correctIndex }
                                Surface(
                                    color = if (correct >= lesson.questions.size / 2 + 1) SuccessSoft else SkySoft,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, BorderSlate),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Kết quả: $correct / ${lesson.questions.size} câu đúng!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(16.dp)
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
