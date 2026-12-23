package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.AsyncUiState
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoft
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
import com.example.ui.viewmodel.LookupSheetState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordLookupBottomSheet(
    state: LookupSheetState,
    onDismiss: () -> Unit,
    onSpeak: (String) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit
) {
    if (!state.isVisible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = PixelSun,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, PixelSunBorder)
                    ) {
                        Text(
                            text = state.selectedWord,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                color = PixelSunText
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    FilledTonalIconButton(
                        onClick = { onSpeak(state.selectedWord) },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = SkySoft,
                            contentColor = SkySecondary
                        ),
                        modifier = Modifier.testTag("lookup_speak_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Phát âm từ"
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("lookup_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Đóng bảng tra từ")
                }
            }

            if (state.source.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Nguồn: ${state.source}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            Spacer(Modifier.height(14.dp))

            when (val defState = state.definitionState) {
                is AsyncUiState.Loading, is AsyncUiState.Idle -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = TealPrimary,
                                modifier = Modifier.size(32.dp),
                                strokeWidth = 3.dp
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Đang tra nghĩa theo ngữ cảnh...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }

                is AsyncUiState.Error -> {
                    Surface(
                        color = ErrorSoft,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = defState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ErrorRed
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onRetry,
                                modifier = Modifier.testTag("lookup_retry_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Thử lại")
                            }
                        }
                    }
                }

                is AsyncUiState.Success -> {
                    val def = defState.data
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (def.partOfSpeech.isNotBlank()) {
                            Surface(
                                color = TealSoft,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = def.partOfSpeech,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TealPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        if (def.phonetic.isNotBlank()) {
                            Text(
                                text = def.phonetic,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = def.meaningVi,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )

                    if (def.explanationVi.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = def.explanationVi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    if (def.exampleEn.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = SurfaceSoft,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderSlate),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ví dụ",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TealPrimary
                                    )
                                    IconButton(
                                        onClick = { onSpeak(def.exampleEn) },
                                        modifier = Modifier.testTag("lookup_speak_example")
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Nghe ví dụ",
                                            tint = SkySecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "\"${def.exampleEn}\"",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                    color = TextPrimary
                                )
                                if (def.exampleVi.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = def.exampleVi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onSave,
                        enabled = !state.isSaved,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TealPrimary,
                            disabledContainerColor = SuccessSoft,
                            disabledContentColor = SuccessGreen
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("lookup_save_vocab_button")
                    ) {
                        Icon(
                            imageVector = if (state.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.isSaved) "Đã lưu vào kho từ" else "Lưu vào kho từ chung",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
