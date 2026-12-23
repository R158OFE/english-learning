package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.SpeechInputHelper
import com.example.ui.components.CefrLevelSelector
import com.example.ui.components.DEFAULT_TOPICS
import com.example.ui.components.InteractiveTappableText
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioTopBar
import com.example.ui.components.TopicChipRow
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.SpeakingViewModel

@Composable
fun SpeakingScreen(
    viewModel: SpeakingViewModel,
    activeWord: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val level by viewModel.level.collectAsStateWithLifecycle()
    val topic by viewModel.topic.collectAsStateWithLifecycle()
    val sessionActive by viewModel.sessionActive.collectAsStateWithLifecycle()
    val isSending by viewModel.isSending.collectAsStateWithLifecycle()
    val transcript by viewModel.transcript.collectAsStateWithLifecycle()
    val errorText by viewModel.errorText.collectAsStateWithLifecycle()

    var isListeningMic by remember { mutableStateOf(false) }
    var partialText by remember { mutableStateOf("") }
    var typedInput by remember { mutableStateOf("") }
    var micNotice by remember { mutableStateOf<String?>(null) }

    val speechHelper = remember {
        SpeechInputHelper(
            context = context,
            onPartialText = { partialText = it },
            onFinalText = { spoken ->
                partialText = ""
                viewModel.sendUserSpeech(spoken, onSpeak)
            },
            onError = { msg -> micNotice = msg },
            onListeningChanged = { isListeningMic = it }
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micNotice = null
            speechHelper.startListening()
        } else {
            micNotice = "Bạn đã từ chối quyền micro. Bạn vẫn có thể luyện nói bằng ô nhập chữ bên dưới."
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            speechHelper.release()
            onStopSpeak()
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(transcript.size) {
        if (transcript.isNotEmpty()) listState.animateScrollToItem(transcript.lastIndex)
    }

    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val micScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListeningMic) 1.12f else 1f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        StudioTopBar(
            title = "Speaking",
            subtitle = "Hội thoại AI tự nhiên · Micro hoặc nhập chữ",
            onBack = onBack,
            trailing = {
                if (sessionActive) {
                    IconButton(
                        onClick = {
                            speechHelper.stopListening()
                            onStopSpeak()
                            viewModel.endSession()
                        },
                        modifier = Modifier.testTag("speaking_end_session")
                    ) {
                        Icon(Icons.Default.CallEnd, contentDescription = "Kết thúc phiên", tint = ErrorRed)
                    }
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    StudioCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            CefrLevelSelector(selected = level, onSelect = { viewModel.level.value = it })
                            Spacer(Modifier.height(8.dp))
                            TopicChipRow(DEFAULT_TOPICS, topic, { viewModel.topic.value = it })
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.startSession(onSpeak) },
                                    colors = ButtonDefaults.buttonColors(containerColor = IndigoAccent),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("speaking_start_button")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (sessionActive) "Bắt đầu lại" else "Bắt đầu phiên nói")
                                }
                                if (sessionActive) {
                                    OutlinedButton(
                                        onClick = {
                                            speechHelper.stopListening()
                                            onStopSpeak()
                                            viewModel.endSession()
                                        },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Kết thúc")
                                    }
                                }
                            }
                        }
                    }
                }

                if (!speechHelper.isRecognitionAvailable || micNotice != null) {
                    item {
                        Surface(
                            color = IndigoSoft.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = micNotice ?: "Thiết bị không hỗ trợ nhận dạng giọng nói trực tiếp. Hãy nhập câu trả lời ở ô bên dưới.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                if (errorText != null) {
                    item {
                        Surface(
                            color = ErrorSoft,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorText.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                if (transcript.isNotEmpty()) {
                    item {
                        Text(
                            text = if (sessionActive) "Bản chép lời trực tiếp" else "Bản chép lời phiên đã kết thúc (xem lại)",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                    }
                }

                items(transcript) { turn ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (turn.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (turn.isUser) TealPrimary else SurfaceWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = if (turn.isUser) null else BorderStroke(1.dp, BorderSlate),
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (turn.isUser) {
                                    Text(
                                        text = turn.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SurfaceWhite
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "AI Partner",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = IndigoAccent
                                        )
                                        IconButton(onClick = { onSpeak(turn.text) }) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Nghe lại câu AI",
                                                tint = SkySecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    InteractiveTappableText(
                                        text = turn.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        activeWord = activeWord,
                                        onWordTap = { w, ctx ->
                                            onWordTap(w, ctx, "Speaking · $topic")
                                        }
                                    )
                                    if (!turn.tipVi.isNullOrBlank()) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "Gợi ý: ${turn.tipVi}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TealPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (partialText.isNotBlank()) {
                    item {
                        Surface(
                            color = TealSoft.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Đang nghe: \"$partialText\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = TealPrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                if (isSending) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = IndigoAccent)
                            Spacer(Modifier.width(8.dp))
                            Text("AI đang suy nghĩ câu trả lời...", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }

        // Bottom Controls: Text fallback + centered Mic toggle
        Surface(
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderSlate),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = typedInput,
                        onValueChange = { typedInput = it },
                        placeholder = { Text("Nhập câu trả lời nếu không dùng mic...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("speaking_text_input")
                    )
                    IconButton(
                        onClick = {
                            if (typedInput.isNotBlank()) {
                                val msg = typedInput
                                typedInput = ""
                                viewModel.sendUserSpeech(msg, onSpeak)
                            }
                        },
                        modifier = Modifier.testTag("speaking_send_text_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Gửi câu trả lời", tint = TealPrimary)
                    }
                    FloatingActionButton(
                        onClick = {
                            if (isListeningMic) {
                                speechHelper.stopListening()
                            } else {
                                onStopSpeak()
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    micNotice = null
                                    speechHelper.startListening()
                                } else {
                                    permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        shape = CircleShape,
                        containerColor = if (isListeningMic) ErrorRed else IndigoAccent,
                        contentColor = SurfaceWhite,
                        modifier = Modifier
                            .size(54.dp)
                            .scale(micScale)
                            .testTag("speaking_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isListeningMic) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = if (isListeningMic) "Tắt micro" else "Bật micro"
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isListeningMic) "Đang lắng nghe... nhấn lại để dừng" else "Nhấn micro để nói (tự nhiên, không ngắt lời)",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isListeningMic) ErrorRed else TextSecondary
                )
            }
        }
    }
}
