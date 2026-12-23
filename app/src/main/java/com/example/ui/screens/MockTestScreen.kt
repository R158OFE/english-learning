package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.AsyncUiState
import com.example.data.local.ExamHistoryEntity
import com.example.ui.components.AiErrorCard
import com.example.ui.components.AiLoadingCard
import com.example.ui.components.CefrLevelSelector
import com.example.ui.components.InteractiveTappableText
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioTopBar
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
import com.example.ui.viewmodel.MockTestViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val MOCK_SKILLS = listOf("Tổng hợp", "Reading", "Grammar", "Vocabulary", "Listening")

@Composable
fun MockTestScreen(
    viewModel: MockTestViewModel,
    history: List<ExamHistoryEntity>,
    activeWord: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onBack: () -> Unit
) {
    val level by viewModel.level.collectAsStateWithLifecycle()
    val skill by viewModel.skill.collectAsStateWithLifecycle()
    val count by viewModel.questionCount.collectAsStateWithLifecycle()
    val testState by viewModel.testState.collectAsStateWithLifecycle()
    val answers by viewModel.answers.collectAsStateWithLifecycle()
    val submitted by viewModel.submitted.collectAsStateWithLifecycle()
    val dateFmt = remember { SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        StudioTopBar(
            title = "Luyện đề",
            subtitle = "Tạo đề A1–C2 · Chấm điểm · Ôn lại câu sai",
            onBack = {
                if (testState is AsyncUiState.Success) {
                    viewModel.clearActiveTest()
                } else {
                    onBack()
                }
            }
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (testState !is AsyncUiState.Success) {
                    item {
                        StudioCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Trình độ đề thi", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                CefrLevelSelector(selected = level, onSelect = { viewModel.level.value = it })

                                Spacer(Modifier.height(10.dp))
                                Text("Kỹ năng trọng tâm", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MOCK_SKILLS.forEach { sk ->
                                        FilterChip(
                                            selected = skill == sk,
                                            onClick = { viewModel.skill.value = sk },
                                            label = { Text(sk) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = SkySecondary,
                                                selectedLabelColor = SurfaceWhite
                                            )
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))
                                Text("Số lượng câu hỏi", style = MaterialTheme.typography.labelLarge)
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(5, 8, 10).forEach { c ->
                                        FilterChip(
                                            selected = count == c,
                                            onClick = { viewModel.questionCount.value = c },
                                            label = { Text("$c câu") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = TealPrimary,
                                                selectedLabelColor = SurfaceWhite
                                            )
                                        )
                                    }
                                }

                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = { viewModel.generateTest() },
                                    enabled = testState !is AsyncUiState.Loading,
                                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("mocktest_generate_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Tạo đề luyện bằng AI")
                                }
                            }
                        }
                    }

                    if (testState is AsyncUiState.Loading) {
                        item { AiLoadingCard("Đang tạo đề luyện $skill ($level · $count câu)...") }
                    }
                    if (testState is AsyncUiState.Error) {
                        item {
                            AiErrorCard((testState as AsyncUiState.Error).message) { viewModel.generateTest() }
                        }
                    }

                    item {
                        Text(
                            text = "Lịch sử làm đề (${history.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    if (history.isEmpty()) {
                        item {
                            StudioCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Chưa có đề nào được lưu. Tạo đề đầu tiên ở phía trên để bắt đầu theo dõi điểm số và ôn lại câu sai!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(history, key = { it.id }) { h ->
                            val wrongList = remember(h.wrongQuestionsJson) {
                                MockTestViewModel.parseQuestionsJson(h.wrongQuestionsJson)
                            }
                            StudioCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(h.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "${h.level} · ${h.skill} · ${dateFmt.format(Date(h.createdAt))}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                        Surface(
                                            color = if (h.score * 2 >= h.totalQuestions) SuccessSoft else ErrorSoft,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "${h.score}/${h.totalQuestions}",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (h.score * 2 >= h.totalQuestions) SuccessGreen else ErrorRed,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        IconButton(onClick = { viewModel.deleteHistory(h.id) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Xóa lịch sử", tint = TextSecondary)
                                        }
                                    }
                                    if (wrongList.isNotEmpty()) {
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { viewModel.retryWrongFromHistory(h) },
                                            modifier = Modifier.testTag("mocktest_retry_wrong_${h.id}")
                                        ) {
                                            Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Ôn lại ${wrongList.size} câu sai")
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val test = (testState as AsyncUiState.Success).data
                    item {
                        StudioCard(
                            backgroundColor = SkySoft.copy(alpha = 0.55f),
                            borderColor = SkySecondary.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(test.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        text = "${test.level} · ${test.skill} · ${test.questions.size} câu",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Timer, contentDescription = null, tint = SkySecondary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${test.durationMinutes}p", style = MaterialTheme.typography.labelLarge, color = SkySecondary)
                                }
                            }
                        }
                    }

                    val labels = listOf("A", "B", "C", "D")
                    itemsIndexed(test.questions) { qIdx, q ->
                        val picked = answers[q.id]
                        StudioCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                if (q.passageOrContext.isNotBlank()) {
                                    Surface(color = SurfaceSoft, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        InteractiveTappableText(
                                            text = q.passageOrContext,
                                            style = MaterialTheme.typography.bodySmall,
                                            activeWord = activeWord,
                                            onWordTap = { w, ctx -> onWordTap(w, ctx, "Mock Test · ${test.skill}") },
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }
                                Text(
                                    text = "Câu ${qIdx + 1}: ${q.question}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Spacer(Modifier.height(8.dp))
                                q.options.forEachIndexed { oIdx, opt ->
                                    val isPicked = picked == oIdx
                                    val isCorrect = oIdx == q.correctIndex
                                    val bg = when {
                                        submitted && isCorrect -> SuccessSoft
                                        submitted && isPicked && !isCorrect -> ErrorSoft
                                        isPicked -> TealSoft
                                        else -> SurfaceWhite
                                    }
                                    val border = when {
                                        submitted && isCorrect -> SuccessGreen
                                        submitted && isPicked && !isCorrect -> ErrorRed
                                        isPicked -> TealPrimary
                                        else -> BorderSlate
                                    }
                                    Surface(
                                        color = bg,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, border),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                            .clickable(enabled = !submitted) {
                                                viewModel.selectAnswer(q.id, oIdx)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("(${labels.getOrElse(oIdx) { "" }}) ", style = MaterialTheme.typography.labelLarge, color = border)
                                            Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                            if (submitted && isCorrect) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = "Đúng", tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                                if (submitted && q.explanationVi.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Surface(color = TealSoft.copy(alpha = 0.4f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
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
                                onClick = { viewModel.submitTest() },
                                enabled = answers.size == test.questions.size,
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("mocktest_submit_button")
                            ) {
                                Text("Nộp bài & chấm điểm (${answers.size}/${test.questions.size})")
                            }
                        } else {
                            val score = test.questions.count { answers[it.id] == it.correctIndex }
                            StudioCard(
                                backgroundColor = SuccessSoft.copy(alpha = 0.5f),
                                borderColor = SuccessGreen,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Hoàn thành! Điểm số: $score / ${test.questions.size}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SuccessGreen
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text("Kết quả đã được lưu tự động vào lịch sử luyện đề trên thiết bị.", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = { viewModel.clearActiveTest() },
                                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Quay lại danh sách đề & lịch sử")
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
