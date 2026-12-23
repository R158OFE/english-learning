package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.grammar.GrammarLesson
import com.example.data.grammar.GrammarRepository
import com.example.ui.components.InteractiveTappableText
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.BorderSlate
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorSoft
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.JetBrainsMonoFamily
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

@Composable
fun GrammarScreen(
    activeWord: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedLesson by remember { mutableStateOf<GrammarLesson?>(null) }

    if (selectedLesson != null) {
        BackHandler { selectedLesson = null }
        GrammarLessonDetailScreen(
            lesson = selectedLesson!!,
            activeWord = activeWord,
            onWordTap = onWordTap,
            onSpeak = onSpeak,
            onBack = { selectedLesson = null }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        StudioTopBar(
            title = "Grammar Hub",
            subtitle = "Lộ trình từ cơ bản (A1) đến nâng cao (C1–C2)",
            onBack = onBack
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(GrammarRepository.lessons) { lesson ->
                    StudioCard(
                        onClick = { selectedLesson = lesson },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grammar_lesson_${lesson.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = IndigoSoft,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lesson.level,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = IndigoAccent
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lesson ${lesson.number}: ${lesson.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = lesson.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TealPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = lesson.meaningVi,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GrammarLessonDetailScreen(
    lesson: GrammarLesson,
    activeWord: String?,
    onWordTap: (word: String, contextSentence: String, source: String) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    val exerciseAnswers = remember(lesson.id) { mutableStateMapOf<Int, Int>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        StudioTopBar(
            title = "Lesson ${lesson.number}: ${lesson.title}",
            subtitle = "${lesson.subtitle} · Trình độ ${lesson.level}",
            onBack = onBack
        )
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionCard("1. Bản chất & Ý nghĩa", IndigoSoft, IndigoAccent) {
                        Text("Bản chất:", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Text(lesson.essenceVi, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        Text("Ý nghĩa:", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Text(lesson.meaningVi, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }

                item {
                    SectionCard("2. Công thức", TealSoft, TealPrimary) {
                        FormulaRow("(+)", lesson.formulaAffirmative)
                        Spacer(Modifier.height(6.dp))
                        FormulaRow("(-)", lesson.formulaNegative)
                        Spacer(Modifier.height(6.dp))
                        FormulaRow("(?)", lesson.formulaQuestion)
                    }
                }

                item {
                    SectionCard("3. Lý do dùng & Cách dùng", SkySoft, SkySecondary) {
                        Text("Tại sao dùng cấu trúc này?", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Text(lesson.whyUseVi, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        Text("Quy tắc sử dụng:", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        lesson.usageRulesVi.forEach { rule ->
                            Text("• $rule", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }

                item {
                    SectionCard("4. Ví dụ minh họa (chạm từ để tra)", TealSoft, TealPrimary) {
                        lesson.examples.forEachIndexed { idx, ex ->
                            if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BorderSlate)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    InteractiveTappableText(
                                        text = ex.en,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        activeWord = activeWord,
                                        onWordTap = { w, ctx -> onWordTap(w, ctx, "Grammar · ${lesson.title}") }
                                    )
                                    Text(
                                        text = ex.vi,
                                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                        color = TextSecondary
                                    )
                                }
                                IconButton(onClick = { onSpeak(ex.en) }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Nghe ví dụ",
                                        tint = SkySecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SectionCard("5. So sánh: ${lesson.compareWithTitle}", SurfaceSoft, TextPrimary) {
                        lesson.comparisonRows.forEachIndexed { idx, row ->
                            if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = BorderSlate)
                            Text(row.aspect, style = MaterialTheme.typography.labelLarge, color = TealPrimary)
                            Spacer(Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(color = TealSoft.copy(alpha = 0.5f), shape = RoundedCornerShape(6.dp), modifier = Modifier.weight(1f)) {
                                    Text(row.current, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.padding(8.dp))
                                }
                                Surface(color = SurfaceSoft, shape = RoundedCornerShape(6.dp), modifier = Modifier.weight(1f)) {
                                    Text(row.other, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.padding(8.dp))
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "6. Bài tập áp dụng",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                itemsIndexed(lesson.exercises) { eIdx, ex ->
                    val chosen = exerciseAnswers[eIdx]
                    StudioCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Bài ${eIdx + 1}: ${ex.question}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Spacer(Modifier.height(8.dp))
                            ex.options.forEachIndexed { oIdx, opt ->
                                val isChosen = chosen == oIdx
                                val isCorrect = oIdx == ex.correctIndex
                                val bg = when {
                                    chosen != null && isCorrect -> SuccessSoft
                                    isChosen && !isCorrect -> ErrorSoft
                                    else -> SurfaceWhite
                                }
                                val border = when {
                                    chosen != null && isCorrect -> SuccessGreen
                                    isChosen && !isCorrect -> ErrorRed
                                    else -> BorderSlate
                                }
                                Surface(
                                    color = bg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable { exerciseAnswers[eIdx] = oIdx }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(11.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                        if (chosen != null && isCorrect) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = "Đúng", tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                        } else if (isChosen && !isCorrect) {
                                            Icon(Icons.Default.Close, contentDescription = "Sai", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            if (chosen != null) {
                                Spacer(Modifier.height(6.dp))
                                Surface(color = TealSoft.copy(alpha = 0.4f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = ex.explanationVi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(10.dp)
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

@Composable
private fun SectionCard(
    title: String,
    badgeBg: androidx.compose.ui.graphics.Color,
    badgeText: androidx.compose.ui.graphics.Color,
    content: @Composable () -> Unit
) {
    StudioCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = badgeText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun FormulaRow(sign: String, formula: String) {
    Surface(
        color = SurfaceSoft,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, BorderSlate),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = sign,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                color = TealPrimary,
                modifier = Modifier.width(34.dp)
            )
            Text(
                text = formula,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = TextPrimary
            )
        }
    }
}
