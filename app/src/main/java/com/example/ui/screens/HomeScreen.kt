package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.FarmBorder
import com.example.ui.theme.FarmEarth
import com.example.ui.theme.FarmGrass
import com.example.ui.theme.FarmGrassLight
import com.example.ui.theme.FarmGrassMid
import com.example.ui.theme.FarmMeadow
import com.example.ui.theme.FarmSkyBottom
import com.example.ui.theme.FarmSkyTop
import com.example.ui.theme.FarmWood
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.PixelFontFamily
import com.example.ui.theme.PixelSun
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
fun HomeScreen(
    vocabCount: Int,
    examCount: Int,
    soundEnabled: Boolean = true,
    hapticEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
    onToggleHaptic: () -> Unit = {},
    onOpenSkills: () -> Unit,
    onOpenGrammar: () -> Unit,
    onOpenVocab: () -> Unit,
    onOpenMockTest: () -> Unit,
    onOpenFarm: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                // Header card
                Surface(
                    color = SurfaceWhite,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderSlate),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(TealPrimary.copy(alpha = 0.08f), SkySecondary.copy(alpha = 0.05f))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "English Studio",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = TealPrimary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = onToggleSound,
                                        modifier = Modifier.testTag("home_toggle_sound")
                                    ) {
                                        Icon(
                                            imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                            contentDescription = if (soundEnabled) "Tắt âm bấm nhẹ" else "Bật âm bấm nhẹ",
                                            tint = if (soundEnabled) TealPrimary else TextSecondary
                                        )
                                    }
                                    IconButton(
                                        onClick = onToggleHaptic,
                                        modifier = Modifier.testTag("home_toggle_haptic")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Vibration,
                                            contentDescription = if (hapticEnabled) "Tắt rung nhẹ" else "Bật rung nhẹ",
                                            tint = if (hapticEnabled) TealPrimary else TextSecondary.copy(alpha = 0.45f)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Học tiếng Anh cá nhân với AI — chạm bất kỳ từ nào để tra nghĩa theo ngữ cảnh & lưu nhanh.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StatPill(
                                    label = "Từ đã lưu",
                                    value = vocabCount.toString(),
                                    containerColor = TealSoft,
                                    textColor = TealPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatPill(
                                    label = "Đề đã luyện",
                                    value = examCount.toString(),
                                    containerColor = SkySoft,
                                    textColor = SkySecondary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "4 mục học tập chính",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                // 2x2 Primary Hub Grid
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HomeTileCard(
                        number = "1",
                        title = "Luyện Skill",
                        subtitle = "Reading · Listening · Speaking · Writing",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        iconBg = TealSoft,
                        iconTint = TealPrimary,
                        onClick = onOpenSkills,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_skills_card")
                    )
                    HomeTileCard(
                        number = "2",
                        title = "Grammar",
                        subtitle = "Bài học bản chất, công thức & bài tập",
                        icon = Icons.Default.School,
                        iconBg = IndigoSoft,
                        iconTint = IndigoAccent,
                        onClick = onOpenGrammar,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_grammar_card")
                    )
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HomeTileCard(
                        number = "3",
                        title = "Từ vựng đã lưu",
                        subtitle = "$vocabCount từ · Ôn flashcard & phát âm",
                        icon = Icons.Default.Bookmark,
                        iconBg = WarningSoft,
                        iconTint = WarningAmber,
                        onClick = onOpenVocab,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_vocab_card")
                    )
                    HomeTileCard(
                        number = "4",
                        title = "Luyện đề",
                        subtitle = "Tạo đề A1–C2 · Chấm & ôn câu sai",
                        icon = Icons.Default.Quiz,
                        iconBg = SkySoft,
                        iconTint = SkySecondary,
                        onClick = onOpenMockTest,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_mocktest_card")
                    )
                }
            }

            item {
                Spacer(Modifier.height(2.dp))
                // Prominent 2D Pixel Farm Entry Card (from PDF spec)
                Surface(
                    color = FarmMeadow,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(2.dp, FarmBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenFarm)
                        .testTag("home_farm_card")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                        ) {
                            PixelFarmPreviewBanner(modifier = Modifier.fillMaxSize())
                            Surface(
                                color = PixelSun,
                                border = BorderStroke(2.dp, FarmBorder),
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "2D OPEN-WORLD RPG",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = PixelFontFamily,
                                        color = FarmBorder,
                                        fontSize = 11.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(FarmMeadow)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Sunny Valley RPG",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = PixelFontFamily,
                                        color = FarmBorder,
                                        fontSize = 14.sp
                                    )
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "Khám phá bản đồ mở · Trồng trọt · 6 NPC AI · Học từ SRS",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FarmGrass
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = FarmGrass,
                                border = BorderStroke(2.dp, FarmBorder),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.PlayArrow,
                                        contentDescription = "Vào nông trại",
                                        tint = SurfaceWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "CHƠI",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = PixelFontFamily,
                                            color = SurfaceWhite,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    containerColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = textColor)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = textColor
            )
        }
    }
}

@Composable
private fun HomeTileCard(
    number: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderSlate),
        modifier = modifier
            .height(152.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = iconBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Text(
                    text = "0$number",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextSecondary.copy(alpha = 0.6f)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun PixelFarmPreviewBanner(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val px = 8f

        // Sunlit sky gradient
        drawRect(
            brush = Brush.verticalGradient(listOf(FarmSkyTop, FarmSkyBottom)),
            size = Size(w, h * 0.62f)
        )
        // Pixel sun
        drawRect(color = Color(0xFFFDE047), topLeft = Offset(w - px * 11, px * 2), size = Size(px * 6, px * 6))
        drawRect(color = Color(0xFFFEF08A), topLeft = Offset(w - px * 10, px * 3), size = Size(px * 4, px * 4))

        // Pixel clouds
        drawRect(color = Color.White, topLeft = Offset(w * 0.35f, px * 2.5f), size = Size(px * 8, px * 2))
        drawRect(color = Color.White, topLeft = Offset(w * 0.38f, px * 1.5f), size = Size(px * 4, px * 2))

        // Rolling green pixel grass
        drawRect(color = FarmGrassMid, topLeft = Offset(0f, h * 0.56f), size = Size(w, h * 0.44f))
        drawRect(color = FarmGrassLight, topLeft = Offset(0f, h * 0.56f), size = Size(w, px))

        // Pixel wooden fence
        var fx = px * 2
        while (fx < w - px * 2) {
            drawRect(color = FarmWood, topLeft = Offset(fx, h * 0.48f), size = Size(px, px * 2.5f))
            fx += px * 4
        }
        drawRect(color = FarmEarth, topLeft = Offset(0f, h * 0.52f), size = Size(w, px * 0.6f))

        // Soil plots with golden wheat sprouts
        val plotW = px * 6
        for (i in 0..3) {
            val sx = w * 0.14f + i * (plotW + px * 2.5f)
            val sy = h * 0.69f
            drawRect(color = FarmBorder, topLeft = Offset(sx - 2f, sy - 2f), size = Size(plotW + 4f, px * 3 + 4f))
            drawRect(color = FarmEarth, topLeft = Offset(sx, sy), size = Size(plotW, px * 3))
            // Wheat pixels
            drawRect(color = Color(0xFFFACC15), topLeft = Offset(sx + px, sy - px), size = Size(px, px * 2.5f))
            drawRect(color = Color(0xFFFACC15), topLeft = Offset(sx + px * 3, sy - px * 1.2f), size = Size(px, px * 2.7f))
            drawRect(color = Color(0xFF4ADE80), topLeft = Offset(sx + px * 4.5f, sy - px * 0.7f), size = Size(px, px * 2.2f))
        }

        // Cute tiny barn silhouette on right
        val bx = w * 0.76f
        val by = h * 0.36f
        drawRect(color = Color(0xFFDC2626), topLeft = Offset(bx, by + px * 2), size = Size(px * 8, px * 5))
        drawRect(color = Color(0xFF991B1B), topLeft = Offset(bx - px, by + px), size = Size(px * 10, px * 1.5f))
        drawRect(color = Color(0xFF991B1B), topLeft = Offset(bx + px, by), size = Size(px * 6, px * 1.2f))
        drawRect(color = FarmBorder, topLeft = Offset(bx + px * 2.5f, by + px * 4), size = Size(px * 3, px * 3))
        drawRect(color = Color(0xFFFEF08A), topLeft = Offset(bx + px * 3, by + px * 4.5f), size = Size(px * 2, px * 2))
    }
}
