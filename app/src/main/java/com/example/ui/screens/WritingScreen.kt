package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ai.AsyncUiState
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
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.WritingViewModel

@Composable
fun WritingScreen(
    viewModel: WritingViewModel,
    activeWord: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onBack: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Bài viết (Essay)", "Chat Mirror")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        StudioTopBar(
            title = "Writing",
            subtitle = "Chấm sửa khách quan & Chat phản chiếu tự nhiên",
            onBack = onBack
        )
        PrimaryTabRow(
            selectedTabIndex = tabIndex,
            containerColor = SurfaceWhite,
            contentColor = TealPrimary
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("writing_tab_$idx")
                )
            }
        }

        if (tabIndex == 0) {
            WritingEssayTab(viewModel, activeWord, onWordTap)
        } else {
            WritingChatTab(viewModel, activeWord, onWordTap)
        }
    }
}

@Composable
private fun WritingEssayTab(
    viewModel: WritingViewModel,
    activeWord: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit
) {
    val level by viewModel.level.collectAsStateWithLifecycle()
    val theme by viewModel.topicTheme.collectAsStateWithLifecycle()
    val title by viewModel.essayTitle.collectAsStateWithLifecycle()
    val prompt by viewModel.essayPrompt.collectAsStateWithLifecycle()
    val guidance by viewModel.essayGuidance.collectAsStateWithLifecycle()
    val draft by viewModel.essayDraft.collectAsStateWithLifecycle()
    val isLoadingTopic by viewModel.isLoadingTopic.collectAsStateWithLifecycle()
    val resultState by viewModel.essayResult.collectAsStateWithLifecycle()

    val wordCount = remember(draft) {
        draft.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                StudioCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        CefrLevelSelector(selected = level, onSelect = { viewModel.level.value = it })
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = theme,
                                onValueChange = { viewModel.topicTheme.value = it },
                                label = { Text("Chủ đề") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { viewModel.generateTopic() },
                                enabled = !isLoadingTopic,
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("writing_new_topic_button")
                            ) {
                                if (isLoadingTopic) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Text("Đổi đề")
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = TealSoft.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, color = TealPrimary)
                                Spacer(Modifier.height(4.dp))
                                InteractiveTappableText(
                                    text = prompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    activeWord = activeWord,
                                    onWordTap = { w, ctx -> onWordTap(w, ctx, "Writing Essay · Đề bài") }
                                )
                                if (guidance.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(guidance, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    }
                }
            }

            item {
                StudioCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Bài viết của bạn", style = MaterialTheme.typography.labelLarge)
                            Text("$wordCount từ", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { viewModel.essayDraft.value = it },
                            placeholder = { Text("Viết bài tiếng Anh tại đây...") },
                            minLines = 5,
                            maxLines = 12,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("writing_essay_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.submitEssay() },
                            enabled = resultState !is AsyncUiState.Loading,
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("writing_submit_essay_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Nộp bài & chấm sửa")
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Nguyên tắc: Chỉ nhận xét khách quan bài viết (ngữ pháp, từ vựng, diễn đạt), không đánh giá con người.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            when (val r = resultState) {
                is AsyncUiState.Idle -> {}
                is AsyncUiState.Loading -> {
                    item { AiLoadingCard("Đang chấm tiêu chí & tạo bản sửa hoàn chỉnh...") }
                }
                is AsyncUiState.Error -> {
                    item { AiErrorCard(r.message, onRetry = { viewModel.submitEssay() }) }
                }
                is AsyncUiState.Success -> {
                    val res = r.data
                    item {
                        StudioCard(
                            backgroundColor = SuccessSoft.copy(alpha = 0.5f),
                            borderColor = SuccessGreen.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Điểm bài viết: ${String.format("%.1f", res.overallScore)} / 10",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = SuccessGreen
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ScoreBadge("Nội dung", res.taskScore, Modifier.weight(1f))
                                    ScoreBadge("Ngữ pháp", res.grammarScore, Modifier.weight(1f))
                                    ScoreBadge("Từ vựng", res.vocabScore, Modifier.weight(1f))
                                    ScoreBadge("Mạch lạc", res.coherenceScore, Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(res.summaryVi, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }
                    }

                    item {
                        StudioCard(
                            borderColor = TealPrimary.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Bản sửa hoàn chỉnh (chạm từ để tra & lưu)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TealPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                InteractiveTappableText(
                                    text = res.correctedText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    activeWord = activeWord,
                                    onWordTap = { w, ctx -> onWordTap(w, ctx, "Writing Essay · Bản sửa") }
                                )
                            }
                        }
                    }

                    if (res.errors.isNotEmpty()) {
                        item {
                            Text("Chi tiết lỗi & hướng dẫn cách sửa", style = MaterialTheme.typography.titleMedium)
                        }
                        items(res.errors) { err ->
                            StudioCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Surface(color = ErrorSoft, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = err.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ErrorRed,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text("Gốc: \"${err.original}\"", style = MaterialTheme.typography.bodyMedium, color = ErrorRed)
                                    Text("Sửa: \"${err.correction}\"", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = SuccessGreen)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Giải thích: ${err.explanationVi}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                    Text("Cách sửa: ${err.howToFixVi}", style = MaterialTheme.typography.bodySmall, color = TealPrimary)
                                }
                            }
                        }
                    }

                    if (res.nextStepsVi.isNotBlank()) {
                        item {
                            StudioCard(backgroundColor = SkySoft.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Gợi ý cho lần viết tiếp theo", style = MaterialTheme.typography.titleSmall, color = SkySecondary)
                                    Spacer(Modifier.height(4.dp))
                                    Text(res.nextStepsVi, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreBadge(label: String, score: Double, modifier: Modifier = Modifier) {
    Surface(color = SurfaceWhite, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, BorderSlate), modifier = modifier) {
        Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(String.format("%.1f", score), style = MaterialTheme.typography.titleSmall, color = TealPrimary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun WritingChatTab(
    viewModel: WritingViewModel,
    activeWord: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit
) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isSending by viewModel.isChatSending.collectAsStateWithLifecycle()
    val error by viewModel.chatError.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = SkySoft.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Chế độ Chat Mirror: Mỗi tin nhắn sẽ được phản chiếu lại phiên bản tiếng Anh tự nhiên + trả lời như trò chuyện thật (không phân tích từng lỗi). Chạm từ bất kỳ để tra & lưu.",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (msg.isUser) TealPrimary else SurfaceWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = if (msg.isUser) null else BorderStroke(1.dp, BorderSlate),
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (msg.isUser) {
                                    Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = SurfaceWhite)
                                } else {
                                    if (!msg.correctedEcho.isNullOrBlank()) {
                                        Surface(
                                            color = TealSoft.copy(alpha = 0.55f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(8.dp)) {
                                                Text(
                                                    text = "Bản tiếng Anh đã sửa:",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TealPrimary
                                                )
                                                InteractiveTappableText(
                                                    text = msg.correctedEcho,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                                    activeWord = activeWord,
                                                    onWordTap = { w, ctx -> onWordTap(w, ctx, "Writing Chat · Echo") }
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                    }
                                    InteractiveTappableText(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        activeWord = activeWord,
                                        onWordTap = { w, ctx -> onWordTap(w, ctx, "Writing Chat") }
                                    )
                                }
                            }
                        }
                    }
                }
                if (error != null) {
                    item {
                        Text(error.orEmpty(), color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (isSending) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = TealPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("AI đang trả lời...", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }

        Surface(color = SurfaceWhite, border = BorderStroke(1.dp, BorderSlate), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Nhắn tin tiếng Anh...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("writing_chat_input")
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            val txt = input
                            input = ""
                            viewModel.sendChatMessage(txt)
                        }
                    },
                    enabled = !isSending,
                    modifier = Modifier.testTag("writing_chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gửi tin nhắn", tint = TealPrimary)
                }
            }
        }
    }
}
