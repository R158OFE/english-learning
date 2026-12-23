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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningSoft

@Composable
fun SkillsHubScreen(
    onOpenReading: () -> Unit,
    onOpenListening: () -> Unit,
    onOpenSpeaking: () -> Unit,
    onOpenWriting: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        StudioTopBar(
            title = "Luyện Skill",
            subtitle = "Chọn 1 trong 4 kỹ năng tiếng Anh (A1–C2)",
            onBack = onBack
        )
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SkillMenuCard(
                        title = "Reading (Đọc hiểu AI)",
                        description = "AI tạo truyện hoặc bài viết theo trình độ A1–C2, chủ đề và độ dài. Chạm từng từ để tra nghĩa tiếng Việt theo ngữ cảnh & lưu kho từ.",
                        badge = "Truyện & Bài viết",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        iconBg = TealSoft,
                        iconTint = TealPrimary,
                        onClick = onOpenReading,
                        testTag = "skill_reading_card"
                    )
                }
                item {
                    SkillMenuCard(
                        title = "Listening (Nghe hội thoại)",
                        description = "Hội thoại giữa 2 nhân vật có âm thanh TTS đồng bộ phụ đề, chỉnh tốc độ, ẩn/hiện phụ đề và trả lời A/B/C/D ý chính.",
                        badge = "Âm thanh + Trắc nghiệm",
                        icon = Icons.Default.Headphones,
                        iconBg = SkySoft,
                        iconTint = SkySecondary,
                        onClick = onOpenListening,
                        testTag = "skill_listening_card"
                    )
                }
                item {
                    SkillMenuCard(
                        title = "Speaking (Luyện nói AI)",
                        description = "Hội thoại tự nhiên với AI theo chủ đề và trình độ. Hỗ trợ micro, nhập chữ thay thế, kết thúc phiên và xem lại bản chép lời.",
                        badge = "Giọng nói & Transcript",
                        icon = Icons.Default.Mic,
                        iconBg = IndigoSoft,
                        iconTint = IndigoAccent,
                        onClick = onOpenSpeaking,
                        testTag = "skill_speaking_card"
                    )
                }
                item {
                    SkillMenuCard(
                        title = "Writing (2 chế độ)",
                        description = "1) Bài viết: chấm tiêu chí khách quan, sửa từng lỗi & bản viết hoàn chỉnh.\n2) Chat: phản chiếu câu đã sửa & trò chuyện tự nhiên.",
                        badge = "Essay & Chat Mirror",
                        icon = Icons.Default.EditNote,
                        iconBg = WarningSoft,
                        iconTint = WarningAmber,
                        onClick = onOpenWriting,
                        testTag = "skill_writing_card"
                    )
                }
            }
        }
    }
}

@Composable
private fun SkillMenuCard(
    title: String,
    description: String,
    badge: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderSlate),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = iconBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(color = iconBg.copy(alpha = 0.7f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = iconTint,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(4.dp))
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary
            )
        }
    }
}
